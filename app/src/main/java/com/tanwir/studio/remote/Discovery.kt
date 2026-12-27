package com.tanwir.studio.remote

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import com.tanwir.studio.util.NetworkUtils
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/**
 * Auto device discovery (P1): perangkat layar mengumumkan dirinya via
 * broadcast UDP di jaringan lokal sehingga HP operator tidak perlu
 * mengetik IP. Kode pairing TIDAK disebarkan — tetap harus dimasukkan/
 * dipindai agar kendali tetap aman.
 */
const val DISCOVERY_PORT = 57824

class DiscoveryBroadcaster(
    private val port: Int,
    private val deviceName: String
) {

    @Volatile
    private var running = false

    private var socket: DatagramSocket? = null

    fun start(localIp: String?) {
        if (running) return
        // Alamat Wi-Fi didahulukan: alamat data seluler tidak bisa dihubungi
        // HP operator di Wi-Fi yang sama (bug Iterasi 51 dan sebelumnya).
        val ip = localIp ?: NetworkUtils.wifiIpv4() ?: NetworkUtils.localIpv4()
        running = true
        thread(isDaemon = true, name = "discovery-broadcaster") {
            val info = DiscoveryInfo(
                app = "tanwir-studio",
                name = deviceName,
                ip = ip ?: "0.0.0.0",
                port = port
            )
            val data = RemoteJson.encodeToString(info).toByteArray()
            val targets = NetworkUtils.broadcastAddresses()
                .mapNotNull { runCatching { InetAddress.getByName(it) }.getOrNull() }
            if (targets.isEmpty()) return@thread
            runCatching {
                socket = DatagramSocket().apply {
                    broadcast = true
                    reuseAddress = true
                }
            }
            val udp = socket ?: return@thread
            while (running) {
                targets.forEach { address ->
                    runCatching {
                        udp.send(DatagramPacket(data, data.size, address, DISCOVERY_PORT))
                    }
                }
                runCatching { Thread.sleep(2000) }
            }
        }
    }

    fun stop() {
        running = false
        runCatching { socket?.close() }
        socket = null
    }
}

class DiscoveryListener {

    private var socket: DatagramSocket? = null

    @Volatile
    private var running = false

    private val _devices = MutableStateFlow<List<DiscoveryInfo>>(emptyList())
    val devices: StateFlow<List<DiscoveryInfo>> = _devices

    val isRunning: Boolean get() = running

    fun start() {
        if (running) return
        running = true
        thread(isDaemon = true, name = "discovery-listener") {
            runCatching {
                val sock = DatagramSocket(null).apply {
                    reuseAddress = true
                    bind(java.net.InetSocketAddress(DISCOVERY_PORT))
                }
                socket = sock
                val buffer = ByteArray(1024)
                while (running) {
                    val packet = DatagramPacket(buffer, buffer.size)
                    sock.receive(packet)
                    val info = runCatching {
                        RemoteJson.decodeFromString<DiscoveryInfo>(
                            String(packet.data, 0, packet.length)
                        )
                    }.getOrNull() ?: continue
                    // Terima juga siaran dari APK sebelumnya (identitas lama) agar masa
                    // peralihan versi tidak membuat pencarian layar kosong.
                    if (info.app != "tanwir-studio" && info.app != "majelis-display") continue
                    val now = System.currentTimeMillis()
                    val current = _devices.value
                        .filter { it.ip != info.ip && now - it.at < 15_000 }
                    _devices.value = (current + info.copy(at = now))
                        .sortedBy { it.name }
                }
            }
        }
    }

    fun stop() {
        running = false
        runCatching { socket?.close() }
        socket = null
        _devices.value = emptyList()
    }
}
