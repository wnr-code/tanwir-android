package com.tanwir.majelisdisplay.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Protokol kendali jarak jauh via Wi-Fi lokal (socket TCP, JSON per baris).
 * 100% berjalan di jaringan lokal; tidak ada data keluar dari LAN.
 */
@Serializable
data class RemoteCommand(
    val cmd: String = "",
    val value: Int = -1,
    val text: String = ""
)

@Serializable
data class RemoteSlide(
    val id: Long,
    val index: Int,
    val title: String,
    val layout: String
)

@Serializable
data class RemoteState(
    val index: Int = 0,
    val total: Int = 0,
    val title: String = "",
    val layout: String = "",
    val black: Boolean = false,
    val auto: Boolean = false,
    val running: Boolean = true,
    val clock: Boolean = true,
    val emergency: String = "",
    val slides: List<RemoteSlide> = emptyList()
)

val RemoteJson: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

object RemoteCommands {
    const val NEXT = "next"
    const val PREV = "prev"
    const val JUMP = "jump"
    const val AUTO = "auto"
    const val BLACK = "black"
    const val RUNNING = "running"
    const val CLOCK = "clock"
    const val FILMSTRIP = "filmstrip"
    const val EMERGENCY = "emergency"
    const val EXIT = "exit"
    const val VOLUME_UP = "volume_up"
    const val VOLUME_DOWN = "volume_down"
    const val GET_STATE = "get_state"
}
