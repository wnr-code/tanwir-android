package com.tanwir.majelisdisplay.util

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Menyalin file yang dipilih pengguna (mis. logo atau gambar slide) ke
 * penyimpanan internal aplikasi agar tetap bisa dipakai 100% offline.
 * Mengembalikan path absolut file hasil salinan.
 */
object MediaStorage {

    fun mediaDir(context: Context): File =
        File(context.filesDir, "media").apply { mkdirs() }

    fun importUri(context: Context, uri: Uri): String? {
        return runCatching {
            val resolver = context.contentResolver
            val ext = when (resolver.getType(uri)) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                "image/gif" -> "gif"
                else -> "jpg"
            }
            val file = File(mediaDir(context), "img_${System.currentTimeMillis()}.$ext")
            val input = resolver.openInputStream(uri) ?: return null
            input.use { stream ->
                file.outputStream().use { output -> stream.copyTo(output) }
            }
            file.absolutePath
        }.getOrNull()
    }
}
