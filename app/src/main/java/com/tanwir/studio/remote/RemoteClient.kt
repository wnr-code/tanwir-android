package com.tanwir.studio.remote

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/**
 * Klien kendali jarak jauh di HP operator.
 * Reconnect otomatis bila koneksi terputus, dan mengirim ulang kode
 * pairing setiap kali tersambung kembali.
 */
class RemoteClient {

    @Volatile
    private var running = false

    private var socket: Socket? = null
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

    fun connect(host: String, port: Int, code: String, operator: String = "") {
        stop()
        running = true
        pairCode = code
        operatorName = operator
        thread(isDaemon = true, name = "remote-client") { loop(host, port) }
        // Denyut: minta keadaan terkini tiap 8 detik. Fungsinya bukan cuma
        // menyegarkan data — kalau layar berhenti menjawab, sambungan mati sendiri
        // (lihat batasDiam di loop) alih-alih menggantung "tersambung" selamanya.
        thread(isDaemon = true, name = "remote-denyut") {
            while (running) {
                runCatching { Thread.sleep(8_000) }
                if (!running) break
                if (writer != null) {
                    sendInternal(RemoteCommand(cmd = RemoteCommands.GET_STATE))
                }
            }
        }
    }

    /**
     * Perulangan sambungan. Seluruh isi dibungkus try/catch: kesalahan soket di
     * thread latar **tidak boleh** lolos, karena exception yang tidak tertangkap
     * di thread latar membuat Android menutup seluruh aplikasi (itu yang terjadi
     * pada laporan isu #4/#5: `SocketException: Socket closed` dari baris ini).
     */
    private fun loop(host: String, port: Int) {
        while (running) {
            onStatus?.invoke("connecting")
            var sock: Socket? = null
            try {
                sock = Socket().apply {
                    connect(InetSocketAddress(host, port), 3000)
                    tcpNoDelay = true
                    // Jangan menunggu selamanya: soket yang "nyangkut" (mis. layar
                    // berhenti sebelum sambungan diterima) dulu membuat HP operator
                    // bertahan di status "tersambung" tanpa data selamanya.
                    soTimeout = 5_000
                }
                socket = sock
                val w = BufferedWriter(OutputStreamWriter(sock.getOutputStream()))
                writer = w
                onEvent?.invoke("siap kirim")
                // Kirim kode pairing (beserta nama operator) sebelum apapun lainnya.
                sendInternal(
                    RemoteCommand(
                        cmd = RemoteCommands.PAIR,
                        text = pairCode,
                        who = operatorName
                    )
                )
                onStatus?.invoke("connected")
                val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                // Layar mengirim denyut (keadaan tayangan) tiap beberapa detik. Bila
                // tidak ada kabar sama sekali selama ini, sambungan dianggap putus.
                val batasDiam = 15_000L
                var terakhirTerima = System.currentTimeMillis()
                while (running) {
                    val line = try {
                        reader.readLine()
                    } catch (diam: java.net.SocketTimeoutException) {
                        // Bukan putus: hanya belum ada data. Diputuskan di bawah.
                        null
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
                    onEvent?.invoke("terima: ${line.take(80)}")
                    if (line.isBlank()) continue
                    runCatching { RemoteJson.decodeFromString<RemoteState>(line) }
                        .onFailure { galat ->
                            onEvent?.invoke("baris tak dikenali: ${galat::class.simpleName}")
                        }
                        .onSuccess { state ->
                            if (state.auth.isNotBlank()) {
                                // Pesan izin (mis. kode pairing salah) tidak boleh
                                // menimpa data tayangan yang sudah tampil.
                                onAuth?.invoke(state.auth)
                            } else {
                                onState?.invoke(state)
                            }
                        }
                }
            } catch (gagal: Throwable) {
                if (running) onStatus?.invoke("disconnected")
                onError?.invoke(pesanGagal(gagal))
                runCatching { Thread.sleep(250) }
            } finally {
                writer = null
                socket = null
                runCatching { sock?.close() }
            }
            if (running) {
                onStatus?.invoke("disconnected")
                runCatching { Thread.sleep(3000) }
            }
        }
        onStatus?.invoke("disconnected")
    }

    /** Alasan gagal sambungan dalam bahasa awam (tanpa istilah teknis). */
    private fun pesanGagal(gagal: Throwable): String = when (gagal) {
        is java.net.SocketTimeoutException -> "Layar tidak menjawab dalam 3 detik"
        is java.net.ConnectException -> "Alamat layar menolak sambungan"
        is java.net.NoRouteToHostException -> "Alamat layar tidak terjangkau di jaringan ini"
        is java.net.UnknownHostException -> "Alamat layar tidak dikenali"
        else -> "Sambungan ke layar gagal"
    }

    private fun sendInternal(command: RemoteCommand) {
        synchronized(sendLock) {
            val w = writer ?: return
            runCatching {
                w.write(RemoteJson.encodeToString(command))
                w.write("\n")
                w.flush()
                onEvent?.invoke("kirim ${command.cmd}")
            }.onFailure { gagal ->
                onEvent?.invoke("gagal kirim ${command.cmd}: ${gagal.message}")
                runCatching { socket?.close() }
            }
        }
    }

    fun send(command: RemoteCommand) {
        sendInternal(command)
    }

    fun stop() {
        running = false
        runCatching { socket?.close() }
        socket = null
        writer = null
    }
}
