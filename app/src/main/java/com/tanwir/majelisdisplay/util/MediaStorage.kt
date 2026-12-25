package com.tanwir.majelisdisplay.util

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Menyalin file yang dipilih pengguna (gambar, video, audio, font) ke
 * penyimpanan internal aplikasi agar tetap bisa dipakai 100% offline.
 * Dilengkapi validasi jenis & ukuran berkas (Tahap 3 — media profesional).
 */
object MediaStorage {

    /** Batas ukuran satu berkas media: 300 MB. */
    const val MAX_BYTES: Long = 300L * 1024 * 1024

    fun mediaDir(context: Context): File =
        File(context.filesDir, "media").apply { mkdirs() }

    /** Jenis media berdasarkan MIME; null bila tidak didukung. */
    fun kindOf(mime: String?): String? = when {
        mime == null -> null
        mime.startsWith("image/") -> "image"
        mime.startsWith("video/") -> "video"
        mime.startsWith("audio/") -> "audio"
        mime in setOf("application/x-font-ttf", "application/x-truetype-font", "font/ttf", "font/otf") -> "font"
        else -> null
    }

    private fun extensionOf(mime: String): String = when (mime) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/gif" -> "gif"
        "video/mp4", "video/h264" -> "mp4"
        "video/webm" -> "webm"
        "video/3gpp" -> "3gp"
        "audio/mpeg" -> "mp3"
        "audio/mp4", "audio/m4a" -> "m4a"
        "audio/aac" -> "aac"
        "audio/ogg", "application/ogg" -> "ogg"
        "audio/wav", "audio/x-wav" -> "wav"
        "application/x-font-ttf", "font/ttf" -> "ttf"
        "font/otf" -> "otf"
        else -> "bin"
    }

    /**
     * Menyalin berkas dari content resolver ke penyimpanan internal.
     * @param kinds jenis yang diizinkan (mis. setOf("image")); null = semua jenis didukung.
     * @return path absolut berkas hasil salinan, atau null bila jenis tak didukung / terlalu besar.
     */
    fun importUri(context: Context, uri: Uri, kinds: Set<String>? = null): String? {
        return runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)
            val kind = kindOf(mime) ?: return null
            if (kinds != null && kind !in kinds) return null
            val file = File(mediaDir(context), "${kind}_${System.currentTimeMillis()}.${extensionOf(mime ?: "")}")
            val input = resolver.openInputStream(uri) ?: return null
            input.use { stream ->
                file.outputStream().use { output -> stream.copyTo(output) }
            }
            if (file.length() > MAX_BYTES) {
                file.delete()
                return null
            }
            file.absolutePath
        }.getOrNull()
    }

    fun isVideo(path: String): Boolean = path.substringAfterLast('.', "").lowercase() in
        setOf("mp4", "webm", "3gp", "mkv", "mov")

    fun isAudio(path: String): Boolean = path.substringAfterLast('.', "").lowercase() in
        setOf("mp3", "m4a", "aac", "ogg", "wav", "flac")

    fun isFont(path: String): Boolean = path.substringAfterLast('.', "").lowercase() in
        setOf("ttf", "otf")

    fun isImage(path: String): Boolean =
        !isVideo(path) && !isAudio(path) && !isFont(path)
}
