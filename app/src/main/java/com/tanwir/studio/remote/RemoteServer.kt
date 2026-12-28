package com.tanwir.studio.remote

import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlin.concurrent.thread

/**
 * Server kendali jarak jauh yang berjalan di perangkat presentasi (TV/HP layar).
 * Mendukung lebih dari satu operator tersambung sekaligus (dual device).
 *
 * Keamanan: klien hanya dianggap berwenang setelah mengirim perintah PAIR
 * dengan kode yang cocok. Perintah dari klien tanpa pairing diabaikan.
 * Bila [pairCode] kosong, mode tanpa kode (kompatibel versi lama).
 */
class RemoteServer(
    private val port: Int = DEFAULT_REMOTE_PORT,
    pairCode: String = ""
) {

    /**
     * Kode pairing yang berlaku sekarang. Bisa diganti saat aplikasi berjalan
     * (Iterasi 83: kode disimpan per perangkat supaya remote yang sudah
     * dipasangkan tidak putus setiap kali tayangan dibuka ulang).
     */
    /** Penanda sesi server ini (ikut dikirim ke operator sebagai `RemoteState.sesi`). */
    val sesi: String = java.util.UUID.randomUUID().toString().take(4)

    @Volatile
    var pairCode: String = pairCode
        private set

    /** Ganti kode pairing yang berlaku (dipakai tombol "Kode baru" di layar). */
    fun ubahKode(baru: String) {
        pairCode = baru
        onEvent?.invoke("kode pairing diganti")
        // Operator yang sudah tersambung tetap boleh lanjut; yang belum pairing
        // harus memakai kode baru ini.
    }

    private class Client(val socket: Socket) {
        val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))

        @Volatile
        var alive = true

        @Volatile
        var paired = false

        /** Nama operator yang dipakai untuk jejak aksi (diisi saat pairing). */
        @Volatile
        var operator = ""

        /** Berapa kali penulisan berturut-turut gagal (Iterasi 85). */
        val gagalTulis = java.util.concurrent.atomic.AtomicInteger(0)

        fun sendJson(line: String): Boolean = synchronized(writer) {
            if (!alive) return false
            runCatching {
                writer.write(line)
                writer.write("\n")
                writer.flush()
                gagalTulis.set(0)
                true
            }.getOrElse {
                gagalTulis.incrementAndGet()
                false
            }
        }

        /**
         * Antrean siaran keadaan (Iterasi 86).
         *
         * Kenapa perlu: siaran keadaan dikirim dari thread lain (perubahan slide,
         * denyut 3 detik). Bila HP operator lambat membaca, penulisan bisa
         * **menahan** thread itu — dan lebih buruk lagi, thread pembaca perintah
         * ikut menunggu kunci tulis. Akibatnya perintah operator berikutnya tidak
         * terbaca dan sambungan tampak "menulis gagal" (laporan 0.11.0:
         * `perintah terkirim 52 · gagal kirim 52`).
         *
         * Isi siaran selalu keadaan **terbaru**, jadi antrean hanya perlu 2 slot:
         * yang lama boleh dibuang, yang penting tidak memblokir.
         */
        private val antreanSiaran = java.util.concurrent.LinkedBlockingQueue<String>(2)

        private val pengirim = Thread {
            while (alive) {
                val baris = runCatching {
                    antreanSiaran.poll(300, java.util.concurrent.TimeUnit.MILLISECONDS)
                }.getOrNull() ?: continue
                if (!sendJson(baris) && gagalTulis.get() >= 2) {
                    close()
                    break
                }
            }
        }.apply {
            isDaemon = true
            name = "remote-kirim"
            start()
        }

        /** Titipkan siaran keadaan tanpa menahan pemanggil. */
        fun kirimCepat(line: String) {
            if (!alive) return
            if (!antreanSiaran.offer(line)) {
                // Antrean penuh: buang yang tertua (keadaan basi), masukkan terbaru.
                antreanSiaran.poll()
                antreanSiaran.offer(line)
            }
        }

        fun close() {
            alive = false
            antreanSiaran.clear()
            runCatching { socket.close() }
        }
    }

    private val clients = CopyOnWriteArrayList<Client>()

    /** Keadaan terakhir yang disiarkan (untuk membuang siaran kembar). */
    private var terakhirSiaran: RemoteState? = null
    private val siaranKunci = Any()

    private companion object {
        /** Server yang sedang memegang port. */
        @Volatile
        var pemilik: RemoteServer? = null
        val PEMILIK = Any()
    }
    private var serverSocket: ServerSocket? = null

    @Volatile
    private var running = false

    var onCommand: ((RemoteCommand) -> Unit)? = null

    /**
     * Jejak peristiwa sambungan (bahasa awam) untuk diagnosa: "sambung",
     * "terima <perintah>", "pair-ok"/"pair-salah", "kirim kondisi".
     * Dipakai uji perangkat & berguna saat menelusuri keluhan remote.
     */
    var onEvent: ((String) -> Unit)? = null
    var onPair: ((operatorName: String) -> Unit)? = null
    var stateProvider: (() -> RemoteState)? = null

    /** Dipanggil saat ada perintah dengan kode pairing salah (untuk pesan di layar). */
    var onTolakPair: ((alasan: String) -> Unit)? = null

    fun start() {
        if (running) return
        // Satu port hanya boleh dimiliki satu server (Iterasi 84).
        //
        // Tanpa ini, aplikasi layar yang dibuka ulang (atau dua layar untuk acara
        // berbeda) bisa meninggalkan server lama yang masih memegang port 57823.
        // Operator lalu tersambung ke server lama yang tidak tampil di layar —
        // sambungan hidup, data mengalir, tetapi tidak ada tombol yang berefek.
        synchronized(PEMILIK) {
            val sebelumnya = pemilik
            if (sebelumnya != null && sebelumnya !== this && sebelumnya.running) {
                sebelumnya.onEvent?.invoke("digantikan layar baru")
                sebelumnya.stop()
            }
            pemilik = this
        }
        running = true
        thread(isDaemon = true, name = "remote-server") { acceptLoop() }
        thread(isDaemon = true, name = "remote-denyut") { denyutLoop() }
    }

    /**
     * Denyut keadaan layar tiap 3 detik (Iterasi 83).
     *
     * Sebelumnya keadaan hanya dikirim saat ada perubahan. HP operator yang
     * sedang menganggur tidak menerima apa pun, lalu menyimpulkan "layar diam"
     * dan **menyambung ulang sendiri** — itulah keluhan "sering menyambungkan
     * ulang" saat mengendalikan tiga HP. Dengan denyut ini sambungan tenang,
     * dan data di remote tidak pernah basi.
     */
    private fun denyutLoop() {
        while (running) {
            runCatching { Thread.sleep(3_000) }
            if (!running) break
            val state = runCatching { stateProvider?.invoke() }.getOrNull() ?: continue
            // Denyut tetap dikirim walau isinya belum berubah: inilah bukti
            // "layar masih hidup" bagi HP operator.
            broadcast(state, paksa = true)
        }
    }

    private fun acceptLoop() {
        while (running) {
            runCatching {
                val socket = ServerSocket(port).also { serverSocket = it }
                onEvent?.invoke("dengar di port $port")
                while (running) {
                    val terima = socket.accept()
                    // Iterasi 83: sambungan mati (HP operator masuk lift, Wi-Fi
                    // tidur) harus diketahui cepat. Tanpa ini soket "hantu" tetap
                    // dianggap hidup, operator menyambung ulang, dan layar
                    // menumpuk sambungan yang tidak dipakai.
                    runCatching { terima.keepAlive = true }
                    runCatching { terima.tcpNoDelay = true }
                    runCatching { terima.soTimeout = 30_000 }
                    val client = Client(terima)
                    clients.add(client)
                    onEvent?.invoke("sambung")
                    if (pairCode.isBlank()) {
                        // Mode tanpa kode: langsung berwenang & kirim kondisi awal.
                        client.paired = true
                        kirimKondisi(client)
                    }
                    thread(isDaemon = true, name = "remote-client") { listen(client) }
                }
            }.onFailure {
                onEvent?.invoke("gagal menyiapkan soket: ${it.message}")
                runCatching { serverSocket?.close() }
                serverSocket = null
                if (running) runCatching { Thread.sleep(2000) }
            }
        }
    }

    /**
     * Mengirim kondisi terkini ke semua operator berwenang yang terhubung.
     *
     * @param paksa true untuk denyut berkala (harus tetap dikirim walau isinya
     *   sama). Tanpa paksa, keadaan yang **sama persis** tidak dikirim ulang:
     * dulu layar bisa membanjiri HP operator dengan keadaan kembar (jejak penuh,
     * kuota Wi-Fi terpakai, dan perintah operator jadi sulit dilacak).
     */
    fun broadcast(state: RemoteState, paksa: Boolean = false) {
        if (!running) return
        synchronized(siaranKunci) {
            val kembar = !paksa && state == terakhirSiaran
            terakhirSiaran = state
            if (kembar) return
        }
        val line = RemoteJson.encodeToString(state)
        clients.forEach { client ->
            if (client.paired) {
                // Siaran dititipkan ke antrean per klien (Iterasi 86), sehingga
                // HP operator yang lambat tidak pernah menahan pembacaan perintah.
                client.kirimCepat(line)
            }
        }
    }

    fun stop() {
        running = false
        synchronized(PEMILIK) { if (pemilik === this) pemilik = null }
        synchronized(siaranKunci) { terakhirSiaran = null }
        runCatching { serverSocket?.close() }
        serverSocket = null
        clients.forEach { it.close() }
        clients.clear()
    }

    /**
     * Kirim kondisi tayangan terbaru ke satu operator.
     *
     * PENTING: `stateProvider` adalah **lambda**, jadi harus DIPANGGIL.
     * Bug lama (`stateProvider?.let { encodeToString(it) }`) menyerialisasi
     * lambdanya sendiri, bukan hasilnya: `SerializationException: Serializer for
     * subclass '...$$ExternalSyntheticLambda' is not found in the polymorphic
     * scope of 'Function0'`. Akibatnya sambungan ditutup tepat setelah kode
     * pairing cocok — operator tampak "tersambung" tetapi tidak pernah menerima
     * data, dan aplikasi operator sempat ikut tertutup (isu #4/#5).
     */
    private fun kirimKondisi(client: Client) {
        val provider = stateProvider ?: return
        val teks = runCatching { RemoteJson.encodeToString(provider()) }
            .getOrElse { galat ->
                onEvent?.invoke("galat encode: ${galat::class.simpleName}: ${galat.message}")
                return
            }
        if (client.sendJson(teks)) {
            onEvent?.invoke("kirim kondisi")
        } else {
            onEvent?.invoke("gagal kirim kondisi")
        }
    }

    private fun listen(client: Client) {
        runCatching {
            // Iterasi 85: `BufferedReader.readLine()` di atas soket ber-`soTimeout`
            // MEMBUANG potongan baris saat batas waktu habis. Gambar kamera
            // (base64 besar) paling mudah terkena: barisnya terpotong, JSON-nya
            // rusak, dan perintah di belakangnya ikut hilang. PembacaBaris
            // menyimpan potongan sampai barisnya benar-benar selesai.
            val reader = PembacaBaris(client.socket.getInputStream())
            while (running && client.alive) {
                // 30 detik: operator mengirim denyut tiap 4 detik, jadi tidak ada
                // data selama itu berarti sambungannya sudah mati — kecuali ada
                // potongan baris yang masih menunggu sisa kiriman.
                val line = try {
                    reader.baris()
                } catch (diam: java.net.SocketTimeoutException) {
                    if (reader.adaPotongan) continue
                    onEvent?.invoke("operator diam 30 dtk — lepas")
                    break
                } catch (habis: java.io.EOFException) {
                    break
                }
                onEvent?.invoke("baris: ${line.take(80)}")
                if (line.isBlank()) continue
                val command = runCatching {
                    RemoteJson.decodeFromString<RemoteCommand>(line)
                }.getOrNull() ?: run {
                    onEvent?.invoke("baris tak dikenali")
                    continue
                }

                onEvent?.invoke("terima ${command.cmd}")
                if (command.cmd == RemoteCommands.PAIR) {
                    if (command.text == pairCode) {
                        client.paired = true
                        client.operator = command.who.trim()
                        onEvent?.invoke("pair-ok")
                        kirimKondisi(client)
                        onPair?.invoke(command.who.trim())
                    }
                    // Kode salah: beri tahu operator supaya tidak mengira sudah
                    // tersambung (sebelumnya perintah diabaikan tanpa penjelasan).
                    else {
                        onEvent?.invoke("pair-salah")
                        onTolakPair?.invoke("Kode pairing salah")
                        client.sendJson(
                            RemoteJson.encodeToString(RemoteState(auth = "rejected"))
                        )
                    }
                    continue
                }
                if (!client.paired) {
                    // Dulu perintah dari klien tanpa pairing dibuang tanpa jawaban:
                    // remote terlihat "siap" (menerima data lama) tetapi tombolnya
                    // tidak pernah berpengaruh. Sekarang layar menjawab dengan
                    // penolakan, sehingga banner remote langsung merah + alasannya.
                    onEvent?.invoke("perintah tanpa pairing")
                    onTolakPair?.invoke("Belum dipasangkan")
                    client.sendJson(
                        RemoteJson.encodeToString(RemoteState(auth = "rejected"))
                    )
                    continue
                }
                // Setiap perintah membawa identitas operator agar bisa dicatat di rekap.
                onCommand?.invoke(
                    if (client.operator.isBlank()) command else command.copy(who = client.operator)
                )
                // Jawaban langsung ke pengirim (Iterasi 84): bukti terima tidak
                // boleh bergantung pada siaran umum yang mungkin diringkas.
                // Gambar kamera dikecualikan agar tidak menggandakan lalu lintas.
                if (command.cmd !in RemoteCommands.tanpaJawaban) kirimKondisi(client)
            }
        }.onFailure { galat ->
            // Dulu ditelan diam-diam: klien melihat "tersambung" tetapi tidak pernah
            // menerima data. Sekarang alasannya tercatat.
            onEvent?.invoke("galat layar: ${galat::class.simpleName}: ${galat.message}")
        }
        client.close()
        clients.remove(client)
        onEvent?.invoke("lepas")
    }
}
