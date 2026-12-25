package com.tanwir.majelisdisplay.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Objek bebas di atas slide (Tahap 2 — editor lanjutan).
 * Posisi & ukuran dinormalisasi 0..1 terhadap kanvas agar tampilan konsisten
 * di semua resolusi (HD, Full HD, 4K).
 */
@Serializable
data class SlideObject(
    val id: String,
    val type: String = TYPE_TEXT,
    val text: String = "",
    val imagePath: String = "",
    val x: Float = 0.2f,
    val y: Float = 0.35f,
    val width: Float = 0.6f,
    val height: Float = 0.2f,
    val rotation: Float = 0f,
    val opacity: Float = 1f,
    val fontSizeSp: Float = 24f,
    val colorHex: String = "#FFFFFF",
    val bold: Boolean = false,
    val italic: Boolean = false,
    val align: String = ALIGN_CENTER,
    val locked: Boolean = false,
    val layer: Int = 0,
    /** Pengelompokan objek (multi-layer editor): objek satu grup digeser bersama. */
    val groupId: String? = null,
    /** Timeline animasi: animasi masuk objek saat slide tampil. */
    val animIn: String = ANIM_NONE,
    val animDelayMs: Int = 0,
    val animDurationMs: Int = 600,
    /**
     * Keyframe (Tahap 4 — editor profesional): titik animasi pada garis waktu.
     * Bila terisi, keyframe menggantikan animIn (evaluasi interpolasi).
     */
    val keyframes: List<ObjKeyframe> = emptyList()
) {
    companion object {
        const val TYPE_TEXT = "TEXT"
        const val TYPE_IMAGE = "IMAGE"
        const val ALIGN_LEFT = "LEFT"
        const val ALIGN_CENTER = "CENTER"
        const val ALIGN_RIGHT = "RIGHT"

        const val ANIM_NONE = "NONE"
        const val ANIM_FADE = "FADE"
        const val ANIM_SLIDE = "SLIDE"
        const val ANIM_UP = "UP"
        const val ANIM_ZOOM = "ZOOM"

        /** Panjang garis waktu keyframe maksimum (ms) — 15 detik. */
        const val TIMELINE_MAX_MS = 15_000
    }
}

/**
 * Satu keyframe: keadaan objek pada waktu tertentu (relatif awal slide).
 */
@Serializable
data class ObjKeyframe(
    val tMs: Int,
    val x: Float,
    val y: Float,
    val rotation: Float = 0f,
    val opacity: Float = 1f
)

/** Menghitung keadaan objek pada waktu [tMs] dengan interpolasi antar keyframe. */
fun SlideObject.evaluateAt(tMs: Int): SlideObject {
    val kf = keyframes.sortedBy { it.tMs }
    if (kf.isEmpty()) return this
    val t = tMs.coerceIn(0, kf.last().tMs)
    if (t <= kf.first().tMs) {
        val first = kf.first()
        return copy(x = first.x, y = first.y, rotation = first.rotation, opacity = first.opacity)
    }
    if (t >= kf.last().tMs) {
        val last = kf.last()
        return copy(x = last.x, y = last.y, rotation = last.rotation, opacity = last.opacity)
    }
    val upper = kf.first { it.tMs >= t }
    val lowerIndex = kf.indexOfFirst { it.tMs >= t } - 1
    val lower = kf[lowerIndex.coerceAtLeast(0)]
    val span = (upper.tMs - lower.tMs).coerceAtLeast(1)
    val p = (t - lower.tMs).toFloat() / span
    fun lerp(a: Float, b: Float) = a + (b - a) * p
    return copy(
        x = lerp(lower.x, upper.x),
        y = lerp(lower.y, upper.y),
        rotation = lerp(lower.rotation, upper.rotation),
        opacity = lerp(lower.opacity, upper.opacity)
    )
}

/** Kodek objek slide ke/dari JSON yang disimpan di kolom `objectsJson`. */
object ObjectCodec {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun decode(raw: String): List<SlideObject> =
        runCatching { json.decodeFromString<List<SlideObject>>(raw) }.getOrDefault(emptyList())

    fun encode(objects: List<SlideObject>): String =
        runCatching { json.encodeToString(objects) }.getOrDefault("[]")
}
