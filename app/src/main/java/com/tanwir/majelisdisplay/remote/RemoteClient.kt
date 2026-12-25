package com.tanwir.majelisdisplay.remote

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread
import kotlinx.serialization.encodeToString

/**
 * Klien kendali jarak jauh di HP operator.
 * Reconnect otomatis bila koneksi terputus.
 */
class RemoteClient {

    @Volatile
    private var running = false

    private var socket: Socket? = null
    private var writer: BufferedWriter? = null
    private val sendLock = Any()

    var onState: ((RemoteState) -> Unit)? = null

    /** "disconnected" | "connecting" | "connected" */
    var onStatus: ((String) -> Unit)? = null

    fun connect(host: String, port: Int) {
        stop()
        running = true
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
                onStatus?.invoke("connected")
                try {
                    val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                    while (running) {
                        val line = reader.readLine() ?: break
                        if (line.isBlank()) continue
                        runCatching { RemoteJson.decodeFromString<RemoteState>(line) }
                            .onSuccess { state -> onState?.invoke(state) }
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

    fun send(command: RemoteCommand) {
        synchronized(sendLock) {
            val w = writer ?: return
            runCatching {
                w.write(RemoteJson.encodeToString(command))
                w.write("\n")
                w.flush()
            }.onFailure { runCatching { socket?.close() } }
        }
    }

    fun stop() {
        running = false
        runCatching { socket?.close() }
        socket = null
        writer = null
    }
}
