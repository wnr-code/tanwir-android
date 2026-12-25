package com.tanwir.majelisdisplay.domain

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

/**
 * Palet warna sebuah template acara. Dipakai untuk warna slide bawaan
 * dan tampilan layar presentasi.
 */
@Serializable
data class PaletteSpec(
    val bg1: String,
    val bg2: String,
    val accent: String,
    val onBg: String,
    val onAccent: String,
    val muted: String,
    val radius: Int = 16,
    val depth: Int = 4,
    val font: String = "sans"
)

/**
 * Butir agenda bawaan sebuah template.
 */
@Serializable
data class TemplateAgendaItem(
    val title: String,
    val officer: String = "",
    val durationMinutes: Int = 0
)

/**
 * Slide bawaan sebuah template.
 */
@Serializable
data class TemplateSlide(
    val layout: String = "TEXT",
    val title: String = "",
    val subtitle: String = "",
    val arabic: String = "",
    val latin: String = "",
    val translation: String = "",
    val body: String = "",
    val source: String = "",
    // Data live opsional (dipakai layout QR, COUNTDOWN, SCOREBOARD, QUIZ).
    val qrPayload: String = "",
    val teamA: String = "",
    val teamB: String = "",
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val quizAnswer: Int = -1,
    val targetEpochMillis: Long = 0L
)

fun String.toColor(): Color = try {
    Color(android.graphics.Color.parseColor(this))
} catch (e: Exception) {
    Color.White
}
