package com.tanwir.majelisdisplay.util

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Cadangan lengkap dalam satu berkas ZIP: `backup.json` (seluruh basis data)
 * + seluruh berkas media (gambar/video/audio/font). Memungkinkan pemindahan
 * ke perangkat lain tanpa kehilangan media — tetap 100% offline.
 */
object ArchiveBackup {

    const val JSON_ENTRY = "backup.json"
    const val MEDIA_PREFIX = "media/"

    /** Hasil ekstraksi ZIP ke folder penampungan sementara. */
    data class ZipRestore(
        val json: String,
        val stagedFiles: List<File>,
        val totalBytes: Long
    )

    /**
     * Menulis cadangan ZIP: JSON + semua berkas di [mediaDir].
     * Mengembalikan jumlah berkas media yang disertakan.
     */
    fun exportToZip(json: String, mediaDir: File?, out: OutputStream): Int {
        var count = 0
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(JSON_ENTRY))
            zip.write(json.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            mediaDir?.listFiles()
                ?.filter { it.isFile }
                ?.sortedBy { it.name }
                ?.forEach { file ->
                    zip.putNextEntry(ZipEntry(MEDIA_PREFIX + file.name))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                    count++
                }
        }
        return count
    }

    /**
     * Membaca ZIP dan mengekstrak berkas media ke [stagingDir] (bukan langsung
     * ke folder media) agar pemeriksaan ruang adaptif bisa dilakukan SEBELUM
     * data diterapkan. Nama berkas berbahaya (jalur/traversal) diabaikan.
     */
    fun importFromZip(input: InputStream, stagingDir: File): ZipRestore? {
        var json: String? = null
        val staged = mutableListOf<File>()
        var bytes = 0L
        stagingDir.mkdirs()
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                when {
                    entry.name == JSON_ENTRY -> {
                        json = zip.readBytes().toString(Charsets.UTF_8)
                    }
                    entry.name.startsWith(MEDIA_PREFIX) && !entry.isDirectory -> {
                        val name = entry.name.removePrefix(MEDIA_PREFIX)
                        val safe = name.isNotBlank() &&
                            !name.contains('/') && !name.contains('\\') &&
                            !name.contains("..")
                        if (safe) {
                            val dest = File(stagingDir, name)
                            dest.outputStream().use { out -> bytes += zip.copyTo(out) }
                            staged += dest
                        }
                    }
                }
                zip.closeEntry()
            }
        }
        return json?.let { ZipRestore(it, staged, bytes) }
    }

    /** Memindahkan berkas hasil ekstraksi ke folder media; mengembalikan jumlah. */
    fun restoreStaged(staged: List<File>, mediaDir: File): Int {
        var count = 0
        staged.forEach { file ->
            val target = File(mediaDir, file.name)
            val moved = file.renameTo(target)
            if (!moved) {
                runCatching { file.copyTo(target, overwrite = true) }
                file.delete()
            }
            count++
        }
        return count
    }

    fun deleteRecursive(dir: File) {
        dir.listFiles()?.forEach { if (it.isDirectory) deleteRecursive(it) else it.delete() }
        dir.delete()
    }
}
