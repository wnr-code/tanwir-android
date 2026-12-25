package com.tanwir.majelisdisplay.data.font

import android.content.Context
import com.tanwir.majelisdisplay.util.FontFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Mengunduh & menyimpan font dari Google Fonts ke penyimpanan internal aplikasi.
 * Setelah terunduh, font dipakai sepenuhnya offline.
 *
 * Ketahanan unduhan (penting di jaringan Indonesia):
 * 1. **Tiga sumber** dicoba berurutan — jsDelivr (CDN cepat), GitHub raw, lalu
 *    cermin jsDelivr kedua; bila satu diblokir/lambat, sumber lain dipakai.
 * 2. Berkas diperiksa **isi** (magic bytes TTF/OTF), bukan hanya ukuran, sehingga
 *    halaman galat HTML tidak pernah tersimpan sebagai "font".
 * 3. Galat selalu berisi alasan yang bisa dibaca pengguna + bisa dicoba ulang.
 */
object FontInstaller {

    private const val MIN_BYTES = 1024L
    private const val MAX_BYTES = 8L * 1024 * 1024

    private fun sourcesOf(font: DownloadableFont): List<String> {
        val path = font.repoPath + "/" + font.fileName
        return listOf(
            "https://cdn.jsdelivr.net/gh/google/fonts@main/$path",
            "https://raw.githubusercontent.com/google/fonts/main/$path",
            "https://gcore.jsdelivr.net/gh/google/fonts@main/$path"
        )
    }

    fun fontsDir(context: Context): File =
        File(context.filesDir, "fonts").apply { if (!exists()) mkdirs() }

    fun fileOf(context: Context, font: DownloadableFont): File =
        File(fontsDir(context), font.localName)

    fun isInstalled(context: Context, font: DownloadableFont): Boolean = fileOf(context, font).let {
        it.exists() && it.length() > MIN_BYTES && FontFile.isValid(it)
    }

    /** Path absolut bila font sudah terpasang, selain itu null. */
    fun installedPathOrNull(context: Context, font: DownloadableFont): String? =
        if (isInstalled(context, font)) fileOf(context, font).absolutePath else null

    /**
     * Unduh satu font. [onProgress] dipanggil dengan nilai 0..1 (boleh dari latar belakang;
     * state Compose aman diperbarui dari thread mana pun).
     */
    suspend fun download(
        context: Context,
        font: DownloadableFont,
        onProgress: (Float) -> Unit = {}
    ): Result<String> = withContext(Dispatchers.IO) {
        var lastError: String? = null
        sourcesOf(font).forEach { source ->
            val attempt = runCatching { fetch(context, font, source, onProgress) }
            attempt.getOrNull()?.let { return@withContext Result.success(it) }
            lastError = attempt.exceptionOrNull()?.message ?: lastError
            onProgress(0f)
        }
        Result.failure(
            IllegalStateException(
                lastError ?: "Tidak dapat mengunduh font. Periksa koneksi internet lalu coba lagi."
            )
        )
    }

    /** Satu percobaan unduh dari satu sumber. Melempar galat dengan pesan ramah. */
    private fun fetch(
        context: Context,
        font: DownloadableFont,
        source: String,
        onProgress: (Float) -> Unit
    ): String {
        val conn = (URL(source).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 25_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "*/*")
            setRequestProperty("User-Agent", "TanwirMajelisDisplay/1.0 (Android; font sync)")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) error("Server font menjawab $code")
            val total = conn.contentLength.toLong()
            val tmp = File(fontsDir(context), font.localName + ".part")
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buffer = ByteArray(16 * 1024)
                    var written = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        written += read
                        if (written > MAX_BYTES) error("Berkas font terlalu besar.")
                        out.write(buffer, 0, read)
                        if (total > 0) onProgress((written.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (tmp.length() < MIN_BYTES || !FontFile.isValid(tmp)) {
                val reason = if (FontFile.isWoff(tmp)) FontFile.rejectionReason(tmp)
                else "Berkas unduhan bukan font valid"
                tmp.delete()
                error(reason)
            }
            val target = fileOf(context, font)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            onProgress(1f)
            return target.absolutePath
        } finally {
            runCatching { conn.disconnect() }
        }
    }

    /** Hapus font terunduh (menghemat ruang). Mengembalikan true bila berkas terhapus. */
    fun delete(context: Context, font: DownloadableFont): Boolean = fileOf(context, font).delete()
}
