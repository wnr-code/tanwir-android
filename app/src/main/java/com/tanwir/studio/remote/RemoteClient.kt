package com.tanwir.studio.remote

import java.io.BufferedWriter
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/**
 * Klien kendali jarak jauh di HP operator (Iterasi 83 — "remote tahan putus").
 *
 * Perbaikan penting dibanding versi lama:
 *  - **Satu sambungan hidup saja.** Dulu setiap `connect()` memulai thread baru
 *    sementara thread lama bisa bangun lagi karena bendera `running` dipakai
 *    bersama. Akibatnya dua thread berebut satu `writer`: perintah hilang tanpa
 *    pesan, sambungan tampak "kadang jalan kadang tidak", dan layar menerima
 *    pairing berulang ("sering menyambungkan ulang"). Sekarang setiap sambungan
 *    punya **nomor generasi**; thread generasi lama berhenti sendiri dan tidak
 *    boleh menulis apa pun.
 *  - **Baris dibaca utuh.** `BufferedReader.readLine()` di atas soket ber-timeout
 *    membuang potongan baris saat timeout — JSON keadaan layar jadi rusak dan
 *    data berikutnya ikut kacau. Sekarang byte dikumpulkan sendiri, potongan
 *    baris disimpan sampai baris benar-benar lengkap.
 *  - **Kirim tidak pernah diam.** [send] mengembalikan true/false, sehingga
 *    lapisan UI bisa memberi tahu operator ("belum tersambung") alih-alih
 *    tombol terasa palsu.
 */
class RemoteClient {

    /** Nomor generasi sambungan; naik setiap `connect()`/`stop()`. */
    private val generasi = AtomicInteger(0)

    @Volatile
    private var running = false

    @Volatile
    private var socket: Socket? = null

    @Volatile
    private var writer: BufferedWriter? = null

    private var pairCode: String = ""
    private var operatorName: String = ""
    private val sendLock = Any()

    var onState: ((RemoteState) -> Unit)? = null

    /** Dipanggil bila layar menolak sambungan (kode pairing salah). */
    var onAuth: ((String) -> Unit)? = null

    /** "disconnected" | "connecting" | "connected" */
    var onStatus: ((String) -> Unit)? = null

    /** Alasan gagal sambungan terakhir (bahasa awam, untuk ditampilkan di HP). */
    var onError: ((String) -> Unit)? = null

    /** Jejak peristiwa sambungan untuk diagnosa (uji perangkat & penelusuran). */
    var onEvent: ((String) -> Unit)? = null

    /**
     * Dipanggil setiap baris **berhasil ditulis** ke layar (Iterasi 84).
     *
     * `denyut = true` untuk permintaan keadaan berkala. Pemisahan ini membuat
     * jejak diagnosa bisa menunjukkan arah data yang sebenarnya: perintah
     * operator (→) terpisah dari denyut, dan tidak lagi tenggelam oleh banjir
     * data keadaan dari layar.
     */
    var onKirim: ((cmd: String, denyut: Boolean) -> Unit)? = null

    /** Dipanggil bila penulisan gagal (sambungan menulis sudah mati). */
    var onGagalKirim: ((cmd: String, denyut: Boolean, alasan: String) -> Unit)? = null

    /** True bila soket siap menerima perintah. */
    val siapKirim: Boolean get() = running && writer != null

    fun connect(host: String, port: Int, code: String, operator: String = "") {
        stop()
        running = true
        pairCode = code
        operatorName = operator
        val gen = generasi.incrementAndGet()
        thread(isDaemon = true, name = "remote-client") { loop(host, port, gen) }
        // Denyut: minta keadaan terkini tiap 4 detik. Selain menyegarkan data,
        // ini membuat sambungan mati sendiri bila layar berhenti menjawab.
        thread(isDaemon = true, name = "remote-denyut") { denyut(gen) }
    }

    private fun denyut(gen: Int) {
        while (running && gen == generasi.get()) {
            runCatching { Thread.sleep(4_000) }
            if (!running || gen != generasi.get()) break
            sendInternal(RemoteCommand(cmd = RemoteCommands.GET_STATE), gen, denyut = true)
            // Iterasi 87: perintah yang tadi gagal ditulis dicoba lagi setiap
            // denyut, tidak hanya saat sambungan dibuat ulang. Dulu antrean baru
            // dikuras di dalam `loop()` setelah menyambung ulang, sehingga bila
            // sambungan tetap hidup tetapi penulisan sempat gagal, perintahnya
            // menganggur sampai 20 detik — operator melihat tombol "tidak jalan"
            // (laporan #22–#25: "gagal kirim N" sebesar jumlah perintah).
            if (siapKirim) {
                tertunda.ambil(System.currentTimeMillis()).forEach { ditunda ->
                    sendInternal(ditunda, gen)
                }
            }
        }
    }

    /**
     * Perulangan sambungan. Seluruh isi dibungkus try/catch: kesalahan soket di
     * thread latar **tidak boleh** lolos, karena exception yang tidak tertangkap
     * di thread latar membuat Android menutup seluruh aplikasi.
     */
    private fun loop(host: String, port: Int, gen: Int) {
        while (running && gen == generasi.get()) {
            onStatus?.invoke("connecting")
            var sock: Socket? = null
            try {
                sock = Socket().apply {
                    connect(InetSocketAddress(host, port), 3000)
                    tcpNoDelay = true
                    // 6 detik: cukup untuk mendeteksi jaringan mati, dan layar
                    // mengirim denyut keadaan tiap 3 detik (lihat RemoteServer).
                    soTimeout = 6_000
                }
                synchronized(sendLock) {
                    if (gen != generasi.get()) return
                    socket = sock
                    writer = BufferedWriter(OutputStreamWriter(sock.getOutputStream()))
                }
                onEvent?.invoke("siap kirim")
                // Kirim kode pairing (beserta nama operator) sebelum apapun lainnya.
                sendInternal(
                    RemoteCommand(
                        cmd = RemoteCommands.PAIR,
                        text = pairCode,
                        who = operatorName
                    ),
                    gen
                )
                onStatus?.invoke("connected")
                // Kirim ulang perintah yang tadinya gagal (Iterasi 85). Hanya
                // yang masih segar (< 20 detik) supaya operator tidak melihat
                // aksi lama berjalan sendiri setelah sambungan pulih.
                val ulang = tertunda.ambil(System.currentTimeMillis())
                if (ulang.isNotEmpty()) {
                    onEvent?.invoke("kirim ulang ${ulang.size} perintah tertunda")
                    ulang.forEach { sendInternal(it, gen) }
                }
                val pembaca = PembacaBaris(sock.getInputStream())
                val batasDiam = 15_000L
                var terakhirTerima = System.currentTimeMillis()
                while (running && gen == generasi.get()) {
                    val line: String? = try {
                        pembaca.baris()
                    } catch (diam: SocketTimeoutException) {
                        // Bukan putus: hanya belum ada data. Diputuskan di bawah.
                        null
                    } catch (habis: EOFException) {
                        onEvent?.invoke("layar menutup sambungan")
                        break
                    } catch (terputus: Throwable) {
                        // Soket ditutup (aplikasi berhenti/menyambung ulang) = normal.
                        break
                    }
                    if (line == null) {
                        val diamMs = System.currentTimeMillis() - terakhirTerima
                        if (diamMs >= batasDiam) {
                            onEvent?.invoke("layar diam ${diamMs / 1000} dtk — sambung ulang")
                            break
                        }
                        continue
                    }
                    terakhirTerima = System.currentTimeMillis()
                    if (line.isBlank()) continue
                    runCatching { RemoteJson.decodeFromString<RemoteState>(line) }
                        .onFailure { galat ->
                            onEvent?.invoke("baris tak dikenali: ${galat::class.simpleName}")
                        }
                        .onSuccess { state ->
                            if (gen != generasi.get()) return@onSuccess
                            if (state.auth.isNotBlank()) {
                                // Pesan izin (mis. kode pairing salah) tidak boleh
                                // menimpa data tayangan yang sudah tampil.
                                onAuth?.invoke(state.auth)
                                // Berhenti mencoba: mengulang pairing dengan kode
                                // yang sama hanya membuat layar dibanjiri
                                // penolakan (dan operator melihat "menyambung
                                // ulang" terus tanpa tahu sebabnya). Operator
                                // harus memperbaiki kode lalu menekan Sambung.
                                running = false
                                onEvent?.invoke("layar menolak: ${state.auth}")
                                break
                            } else {
                                onState?.invoke(state)
                            }
                        }
                }
            } catch (gagal: Throwable) {
                if (running && gen == generasi.get()) onStatus?.invoke("disconnected")
                onError?.invoke(pesanGagal(gagal))
                runCatching { Thread.sleep(250) }
            } finally {
                synchronized(sendLock) {
                    if (gen == generasi.get()) {
                        writer = null
                        socket = null
                    }
                }
                runCatching { sock?.close() }
            }
            if (running && gen == generasi.get()) {
                onStatus?.invoke("disconnected")
                runCatching { Thread.sleep(3000) }
            }
        }
        if (gen == generasi.get()) onStatus?.invoke("disconnected")
    }

    /**
     * Mengirim satu perintah. Mengembalikan false bila sambungan sedang tidak
     * siap — pemanggil wajib memberi tahu operator (bukan diam saja).
     */
    /**
     * Perintah operator yang gagal terkirim karena sambungan putus (Iterasi 85).
     * Dikirim ulang sekali setelah sambungan pulih, supaya tombol yang ditekan
     * tepat saat Wi-Fi tersedot tidak hilang tanpa penjelasan.
     */
    private val tertunda = AntreanTertunda()

    fun send(command: RemoteCommand): Boolean = sendInternal(command, generasi.get())

    private fun sendInternal(command: RemoteCommand, gen: Int, denyut: Boolean = false): Boolean {
        synchronized(sendLock) {
            if (!running || gen != generasi.get()) {
                onGagalKirim?.invoke(command.cmd, denyut, "sambungan sudah dihentikan")
                tertunda.simpan(command, System.currentTimeMillis())
                return false
            }
            val w = writer ?: run {
                onGagalKirim?.invoke(command.cmd, denyut, "belum tersambung ke layar")
                tertunda.simpan(command, System.currentTimeMillis())
                return false
            }
            // Iterasi 96 — tiga tahap DIPISAH.
            //
            // Dulu menyiapkan teks, menulis ke soket, dan memanggil UI semuanya
            // di dalam satu `runCatching`. Akibatnya galat dari tahap mana pun
            // dilaporkan sebagai "sambungan menulis gagal" (tanpa nama galat)
            // lalu soket ditutup — termasuk galat yang sama sekali bukan soal
            // soket. Itulah bentuk laporan isu #27: "gagal kirim 39" dengan
            // pesan kosong, padahal data layar tetap mengalir.
            val baris = runCatching { RemoteJson.encodeToString(command) }.getOrElse { galat ->
                val alasan = "perintah tidak bisa disiapkan (${namaGalat(galat)})"
                onGagalKirim?.invoke(command.cmd, denyut, alasan)
                tertunda.simpan(command, System.currentTimeMillis())
                return false
            }
            val masalah = runCatching {
                w.write(baris)
                w.write("\n")
                w.flush()
                null
            }.getOrElse { galat -> galat }
            if (masalah != null) {
                val alasan = "sambungan menulis gagal (${namaGalat(masalah)})"
                onGagalKirim?.invoke(command.cmd, denyut, alasan)
                tertunda.simpan(command, System.currentTimeMillis())
                runCatching { socket?.close() }
                // Jangan pura-pura siap: tanpa ini `siapKirim` tetap true
                // sehingga banner sempat berbunyi "siap dikendalikan" walau
                // tidak satu pun perintah bisa lewat (isi laporan #27).
                writer = null
                return false
            }
            // Tahap UI di luar jalur tulis: galat di sini tidak boleh memutus
            // sambungan yang sebenarnya sehat.
            runCatching { onKirim?.invoke(command.cmd, denyut) }
            return true
        }
    }

    /**
     * Nama galat beserta pesannya untuk laporan.
     *
     * Jenis galat WAJIB ikut: pesan bawaan Android sering kosong (mis. galat
     * tanpa pesan), sehingga tanpa nama kelas tidak ada cara membedakan
     * "soket ditutup", "soket penuh", atau pembatalan.
     */
    private fun namaGalat(galat: Throwable): String {
        val kelas = galat::class.simpleName ?: galat.javaClass.simpleName
        val pesan = galat.message?.trim().orEmpty()
        return if (pesan.isEmpty()) kelas else "$kelas: $pesan"
    }

    /** Alasan gagal sambungan dalam bahasa awam (tanpa istilah teknis). */
    private fun pesanGagal(gagal: Throwable): String = when (gagal) {
        is SocketTimeoutException -> "Layar tidak menjawab dalam 3 detik"
        is java.net.ConnectException -> "Alamat layar menolak sambungan"
        is java.net.NoRouteToHostException -> "Alamat layar tidak terjangkau di jaringan ini"
        is java.net.UnknownHostException -> "Alamat layar tidak dikenali"
        else -> "Sambungan ke layar gagal"
    }

    fun stop() {
        running = false
        // Beri tahu UI bahwa sambungan memang dihentikan (bukan "masih siap"):
        // dulu status terakhir bertahan sehingga banner tetap hijau beberapa saat.
        onStatus?.invoke("disconnected")
        // Naikkan generasi: thread lama tidak boleh bangun lagi lalu membuat
        // sambungan kedua (penyebab "sering menyambung ulang" sebelum Iterasi 83).
        generasi.incrementAndGet()
        synchronized(sendLock) {
            writer = null
            runCatching { socket?.close() }
            socket = null
        }
    }
}

/**
 * Pembaca baris yang **tidak membuang data** saat soket ber-timeout.
 *
 * `BufferedReader.readLine()` menyimpan potongan baris di variabel lokal; bila
 * `read()` melempar `SocketTimeoutException` di tengah baris, potongan itu ikut
 * hilang dan sisa barisnya terbaca sebagai JSON rusak — sehingga data layar
 * berikutnya juga tampak rusak. Di sini potongan disimpan di [potongan].
 */
internal class PembacaBaris(private val input: InputStream) {

    private val buf = ByteArray(16 * 1024)

    /** Posisi baca berikutnya & akhir data yang sah di [buf]. */
    private var mulai = 0
    private var akhir = 0

    private val potongan = StringBuilder()

    /**
     * Satu baris penuh (tanpa `\n`).
     *
     * Sisa data di dalam [buf] **tidak dibuang** saat satu bacaan memuat beberapa
     * baris: posisi [mulai] dipertahankan sampai benar-benar terpakai. Kesalahan
     * sebaliknya (membaca ulang seluruh buffer) membuat baris kedua hilang —
     * sudah ditangkap oleh `PembacaBarisTest`.
     */
    /** True bila ada potongan baris yang belum selesai (mis. frame kamera besar). */
    val adaPotongan: Boolean
        get() = potongan.isNotEmpty()

    fun baris(): String {
        while (true) {
            if (mulai >= akhir) {
                val n = input.read(buf)
                if (n < 0) {
                    // Potongan tanpa penutup tidak boleh dipakai: JSON-nya rusak.
                    akhir = 0
                    throw EOFException()
                }
                mulai = 0
                akhir = n
            }
            while (mulai < akhir) {
                val c = buf[mulai].toInt().toChar()
                mulai++
                if (c == '\n') {
                    val hasil = potongan.toString()
                    potongan.setLength(0)
                    return hasil
                }
                if (c != '\r') potongan.append(c)
            }
            // Pengaman memori: baris wajar < 100 KB (frame kamera base64 pun jauh
            // di bawah ini). Bila melebihi, buang agar tidak menumpuk selamanya.
            if (potongan.length > 2_000_000) potongan.setLength(0)
        }
    }
}
