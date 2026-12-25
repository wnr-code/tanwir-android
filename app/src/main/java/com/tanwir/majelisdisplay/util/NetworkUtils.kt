package com.tanwir.majelisdisplay.util

import java.net.Inet4Address
import java.net.NetworkInterface

/** Utilitas jaringan lokal (Wi-Fi/hotspot) untuk fitur remote control. */
object NetworkUtils {

    /** Alamat IPv4 lokal perangkat di jaringan lokal, mis. "192.168.43.10". */
    fun localIpv4(): String? = runCatching {
        NetworkInterface.getNetworkInterfaces().asSequence()
            .flatMap { it.inetAddresses.asSequence() }
            .filterIsInstance<Inet4Address>()
            .firstOrNull { !it.isLoopbackAddress && it.isSiteLocalAddress }
            ?.hostAddress
    }.getOrNull()
}
