package com.tanwir.majelisdisplay.data.font

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Mengunduh & menyimpan font dari Google Fonts ke penyimpanan internal aplikasi.
 * Setelah terunduh, font dipakai sepenuhnya offline (tidak ada permintaan jaringan lagi).
 */
object FontInstaller {

    private const val RAW_BASE = "https://raw.githubusercontent.com/google/fonts/main/"
    private const val MIN_BYTES = 16L * 1024
    private const val MAX_BYTES = 8L * 1024 * 1024

    fun fontsDir(context: Context): File =
        File(context.filesDir, "fonts").apply { if (!exists()) mkdirs() }

    fun fileOf(context: Context, font: DownloadableFont): File =
        File(fontsDir(context), font.localName)

    fun isInstalled(context: Context, font: DownloadableFont): Boolean = fileOf(context, font).let {
        it.exists() && it.length() > MIN_BYTES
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
        runCatching {
            val url = URL(RAW_BASE + font.repoPath + "/" + font.fileName)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "*/*")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) error("Server font menjawab $code. Periksa koneksi internet.")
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
                if (tmp.length() < MIN_BYTES) {
                    tmp.delete()
                    error("Berkas font tidak valid. Coba lagi.")
                }
                val target = fileOf(context, font)
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                onProgress(1f)
                target.absolutePath
            } finally {
                conn.disconnect()
            }
        }
    }

    /** Hapus font terunduh (menghemat ruang). Mengembalikan true bila berkas terhapus. */
    fun delete(context: Context, font: DownloadableFont): Boolean = fileOf(context, font).delete()
}
