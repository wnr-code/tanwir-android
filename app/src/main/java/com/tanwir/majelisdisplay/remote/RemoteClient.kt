package com.tanwir.majelisdisplay.remote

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

    fun connect(host: String, port: Int, code: String, operator: String = "") {
        stop()
        running = true
        pairCode = code
        operatorName = operator
        thread(isDaemon = true, name = "remote-client") { loop(host, port) }
    }

    private fun loop(host: String, port: Int) {
        while (running) {
            onStatus?.invoke("connecting")
            runCatching {
                Socket().apply {
                    connect(InetSocketAddress(host, port), 3000)
                    tcpNoDelay = true
                }
            }.onSuccess { sock ->
                socket = sock
                val w = BufferedWriter(OutputStreamWriter(sock.getOutputStream()))
                writer = w
                // Kirim kode pairing (beserta nama operator) sebelum apapun lainnya.
                sendInternal(
                    RemoteCommand(
                        cmd = RemoteCommands.PAIR,
                        text = pairCode,
                        who = operatorName
                    )
                )
                onStatus?.invoke("connected")
                try {
                    val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                    while (running) {
                        val line = reader.readLine() ?: break
                        if (line.isBlank()) continue
                        runCatching { RemoteJson.decodeFromString<RemoteState>(line) }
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
                } finally {
                    runCatching { sock.close() }
                    writer = null
                }
            }
            if (running) runCatching { Thread.sleep(3000) }
        }
        onStatus?.invoke("disconnected")
    }

    private fun sendInternal(command: RemoteCommand) {
        synchronized(sendLock) {
            val w = writer ?: return
            runCatching {
                w.write(RemoteJson.encodeToString(command))
                w.write("\n")
                w.flush()
            }.onFailure { runCatching { socket?.close() } }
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
