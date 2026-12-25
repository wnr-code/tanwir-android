package com.tanwir.majelisdisplay.util

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.provider.OpenableColumns
import java.io.File
import java.io.InputStream
import java.io.OutputStream

/**
 * Batas media adaptif (bukan angka tetap): batas impor menyesuaikan ruang
 * penyimpanan perangkat dengan selalu menjaga **ruang cadangan sistem**
 * agar HP tidak pernah kehabisan penyimpanan karena impor Tanwir.
 *
 * - Mode OTOMATIS: satu berkas maksimal setengah dari "ruang bisa dipakai",
 *   dibatasi juga oleh batas maksimum keamanan yang dapat dikonfigurasi.
 * - Mode MANUAL: pengguna menetapkan batas per berkas (tetap tidak boleh
 *   melewati ruang cadangan).
 * - Font: cap khusus karena kebutuhannya jauh lebih kecil.
 */
object StoragePolicy {

    const val MODE_AUTO = "AUTO"
    const val MODE_MANUAL = "MANUAL"

    const val MB: Long = 1024L * 1024L
    const val GB: Long = 1024L * MB

    /** Nilai bawaan (dapat diubah pengguna di Pengaturan). */
    const val DEFAULT_RESERVE_MB = 2048
    const val DEFAULT_HARD_MAX_MB = 4096
    const val DEFAULT_MANUAL_MAX_MB = 1024

    /** Cap font: berkas font tidak pernah perlu berukuran besar. */
    val FONT_MAX_BYTES: Long = 100 * MB

    /** Ambang "hampir penuh": ruang bisa dipakai tersisa di bawah nilai ini. */
    val LOW_SPACE_BYTES: Long = 500 * MB

    data class Policy(
        val mode: String = MODE_AUTO,
        val manualMaxMb: Int = DEFAULT_MANUAL_MAX_MB,
        val reserveMb: Int = DEFAULT_RESERVE_MB,
        val hardMaxMb: Int = DEFAULT_HARD_MAX_MB
    )

    fun fromSettings(
        mediaMode: String,
        mediaReserveMb: Int,
        mediaHardMaxMb: Int,
        mediaManualMaxMb: Int = DEFAULT_MANUAL_MAX_MB
    ) = Policy(
        mode = mediaMode,
        manualMaxMb = mediaManualMaxMb,
        reserveMb = mediaReserveMb,
        hardMaxMb = mediaHardMaxMb
    )

    fun totalBytes(context: Context): Long = runCatching {
        StatFs(context.filesDir.absolutePath).totalBytes
    }.getOrDefault(0L)

    fun freeBytes(context: Context): Long = runCatching {
        StatFs(context.filesDir.absolutePath).availableBytes
    }.getOrDefault(0L)

    fun reserveBytes(policy: Policy): Long = policy.reserveMb * MB

    /** Ruang yang bisa dipakai aplikasi = bebas − cadangan sistem (≥ 0). */
    fun usableBytes(context: Context, policy: Policy): Long =
        (freeBytes(context) - reserveBytes(policy)).coerceAtLeast(0L)

    /**
     * Batas ukuran satu berkas impor:
     * - OTOMATIS: min(batas keamanan, setengah ruang bisa dipakai).
     * - MANUAL: min(batas manual, ruang bisa dipakai).
     */
    fun perFileLimitBytes(context: Context, policy: Policy): Long {
        val usable = usableBytes(context, policy)
        return when (policy.mode) {
            MODE_MANUAL -> minOf(policy.manualMaxMb * MB, usable).coerceAtLeast(0L)
            else -> minOf(policy.hardMaxMb * MB, (usable / 2).coerceAtLeast(0L))
        }
    }

    fun isSpaceLow(context: Context, policy: Policy): Boolean =
        usableBytes(context, policy) < LOW_SPACE_BYTES

    /** Teks ramah untuk ukuran berkas. */
    fun formatSize(bytes: Long): String = when {
        bytes >= GB -> "%.1f GB".format(bytes / GB.toFloat())
        bytes >= MB -> "%.0f MB".format(bytes / MB.toFloat())
        bytes >= 1024 -> "%.0f KB".format(bytes / 1024f)
        else -> "$bytes B"
    }
}

/**
 * Hasil impor berkas dengan validasi adaptif.
 */
sealed class MediaImport {
    data class Success(val path: String, val bytes: Long) : MediaImport()
    data class Rejected(val reason: String) : MediaImport()
}

/**
 * Menyalin file yang dipilih pengguna (gambar, video, audio, font) ke
 * penyimpanan internal aplikasi agar tetap bisa dipakai 100% offline.
 * Dilengkapi validasi jenis & **batas adaptif** — tidak pernah menghabiskan
 * ruang cadangan sistem.
 */
object MediaStorage {

    /** Jenis media berdasarkan MIME; null bila tidak didukung. */
    fun kindOf(mime: String?): String? = when {
        mime == null -> null
        mime.startsWith("image/") -> "image"
        mime.startsWith("video/") -> "video"
        mime.startsWith("audio/") -> "audio"
        mime in setOf(
            "application/x-font-ttf", "application/x-truetype-font",
            "font/ttf", "font/otf", "application/octet-stream"
        ) -> "font"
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

    fun mediaDir(context: Context): File =
        File(context.filesDir, "media").apply { mkdirs() }

    /** Membaca ukuran berkas dari penyedia konten (bila tersedia). */
    fun querySize(context: Context, uri: Uri): Long? = runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                cursor.getLong(idx).takeIf { it > 0 }
            } else {
                null
            }
        }
    }.getOrNull()

    /** Nama berkas dari penyedia konten (bila tersedia). */
    fun queryName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                cursor.getString(idx)
            } else {
                null
            }
        }
    }.getOrNull()

    /**
     * Menyalin berkas dengan validasi adaptif SEBELUM dan SAAT proses berjalan.
     *
     * @param kinds jenis yang diizinkan (mis. setOf("image")); null = semua jenis didukung.
     * @param maxBytes batas ukuran berkas (dari [StoragePolicy.perFileLimitBytes]);
     *        untuk font otomatis dibatasi [StoragePolicy.FONT_MAX_BYTES].
     * @param usableBytes ruang bisa dipakai saat ini (untuk pemeriksaan cadangan sistem).
     */
    fun importUriChecked(
        context: Context,
        uri: Uri,
        kinds: Set<String>? = null,
        maxBytes: Long,
        usableBytes: Long
    ): MediaImport {
        return runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)
            val kind = kindOf(mime)
                ?: return MediaImport.Rejected("Jenis berkas tidak didukung (${mime ?: "tidak diketahui"})")
            if (kinds != null && kind !in kinds) {
                return MediaImport.Rejected("Jenis ${mime ?: "?"} tidak sesuai slot impor ini")
            }

            val limit = if (kind == "font") {
                minOf(maxBytes, StoragePolicy.FONT_MAX_BYTES)
            } else {
                maxBytes
            }
            if (limit <= 0) {
                return MediaImport.Rejected("Ruang penyimpanan tidak cukup (cadangan sistem dijaga)")
            }

            val name = queryName(context, uri) ?: uri.lastPathSegment ?: "berkas"
            val size = querySize(context, uri)
            if (size != null && size > usableBytes) {
                return MediaImport.Rejected(
                    "$name butuh ${StoragePolicy.formatSize(size)}, ruang bisa dipakai hanya " +
                        StoragePolicy.formatSize(usableBytes)
                )
            }
            if (size != null && size > limit) {
                return MediaImport.Rejected(
                    "$name (${StoragePolicy.formatSize(size)}) melebihi batas per berkas " +
                        StoragePolicy.formatSize(limit)
                )
            }

            val file = File(mediaDir(context), "${kind}_${System.currentTimeMillis()}.${extensionOf(mime ?: "")}")
            val input = resolver.openInputStream(uri)
                ?: return MediaImport.Rejected("Tidak dapat membuka $name")
            input.use { stream ->
                file.outputStream().use { output ->
                    val copied = copyLimited(stream, output, limit)
                    if (copied == CopyResult.EXCEEDED) {
                        file.delete()
                        return MediaImport.Rejected(
                            "$name melebihi batas per berkas ${StoragePolicy.formatSize(limit)} — impor dihentikan"
                        )
                    }
                }
            }
            MediaImport.Success(file.absolutePath, file.length())
        }.getOrElse { throwable ->
            MediaImport.Rejected("Gagal menyalin berkas: ${throwable.message ?: "galat tak diketahui"}")
        }
    }

    private enum class CopyResult { DONE, EXCEEDED }

    /** Menyalin maksimal [limit] byte; berhenti & menandai bila terlampaui. */
    private fun copyLimited(input: InputStream, output: OutputStream, limit: Long): CopyResult {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) return CopyResult.DONE
            total += read
            if (total > limit) return CopyResult.EXCEEDED
            output.write(buffer, 0, read)
        }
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
