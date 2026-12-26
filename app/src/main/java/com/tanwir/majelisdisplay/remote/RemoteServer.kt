package com.tanwir.majelisdisplay.remote

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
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
    private val pairCode: String = ""
) {

    private class Client(val socket: Socket) {
        val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))

        @Volatile
        var alive = true

        @Volatile
        var paired = false

        /** Nama operator yang dipakai untuk jejak aksi (diisi saat pairing). */
        @Volatile
        var operator = ""

        fun sendJson(line: String): Boolean = synchronized(writer) {
            if (!alive) return false
            runCatching {
                writer.write(line)
                writer.write("\n")
                writer.flush()
                true
            }.getOrElse {
                alive = false
                false
            }
        }

        fun close() {
            alive = false
            runCatching { socket.close() }
        }
    }

    private val clients = CopyOnWriteArrayList<Client>()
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

    fun start() {
        if (running) return
        running = true
        thread(isDaemon = true, name = "remote-server") { acceptLoop() }
    }

    private fun acceptLoop() {
        while (running) {
            runCatching {
                val socket = ServerSocket(port).also { serverSocket = it }
                onEvent?.invoke("dengar di port $port")
                while (running) {
                    val client = Client(socket.accept())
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

    /** Mengirim kondisi terkini ke semua operator berwenang yang terhubung. */
    fun broadcast(state: RemoteState) {
        if (!running) return
        val line = RemoteJson.encodeToString(state)
        clients.forEach { client ->
            if (client.paired) {
                if (!client.sendJson(line)) {
                    client.close()
                    clients.remove(client)
                }
            }
        }
    }

    fun stop() {
        running = false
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
            val reader = BufferedReader(InputStreamReader(client.socket.getInputStream()))
            while (running && client.alive) {
                val line = reader.readLine() ?: break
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
                        client.sendJson(
                            RemoteJson.encodeToString(RemoteState(auth = "rejected"))
                        )
                    }
                    continue
                }
                if (!client.paired) continue
                // Setiap perintah membawa identitas operator agar bisa dicatat di rekap.
                onCommand?.invoke(
                    if (client.operator.isBlank()) command else command.copy(who = client.operator)
                )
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
