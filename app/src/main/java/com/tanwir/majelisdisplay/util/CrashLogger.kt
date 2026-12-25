package com.tanwir.majelisdisplay.util

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pencatat kerusakan (crash log) offline: setiap uncaught exception dicatat ke
 * berkas internal, bisa dilihat/dikosongkan di Pengaturan → Laporan Kerusakan.
 * Berguna untuk pelaporan masalah pengguna tanpa layanan cloud.
 */
object CrashLogger {

    private const val FILE_NAME = "crash_log.txt"

    /** Simpan maksimal ~200 KB agar tidak memakan penyimpanan. */
    private const val MAX_BYTES = 200_000

    private val lock = Any()

    fun install(context: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val trace = StringWriter().also {
                    throwable.printStackTrace(PrintWriter(it))
                }.toString()
                val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val line =
                    "\n===== $time • ${thread.name} • ${throwable.javaClass.simpleName} =====\n$trace\n"
                val file = File(context.filesDir, FILE_NAME)
                synchronized(lock) {
                    val existing = if (file.exists()) file.readText() else ""
                    file.writeText((existing + line).takeLast(MAX_BYTES))
                }
            }
            // Lanjutkan perilaku bawaan (menutup proses).
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun lastReport(context: Context): String? =
        File(context.filesDir, FILE_NAME)
            .takeIf { it.exists() && it.length() > 0 }
            ?.readText()
            ?.trim()
            ?.takeIf { it.isNotBlank() }

    fun clear(context: Context) {
        File(context.filesDir, FILE_NAME).delete()
        acknowledge(context)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences("crash_state", Context.MODE_PRIVATE)

    /**
     * True bila sesi sebelumnya berakhir karena kerusakan (ada laporan baru yang
     * belum pernah dilihat pengguna). Dipakai dashboard untuk menampilkan tawaran
     * pemulihan.
     */
    fun crashedLastRun(context: Context): Boolean {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists() || file.length() == 0L) return false
        val seen = prefs(context).getLong("ack_millis", 0L)
        return file.lastModified() > seen
    }

    /** True bila laporan terbaru sudah pernah dikirim ke relay. */
    fun reportAlreadySent(context: Context): Boolean {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return false
        return prefs(context).getLong("sent_millis", 0L) >= file.lastModified()
    }

    /** Menandai laporan saat ini sudah terkirim ke relay. */
    fun markSent(context: Context) {
        val file = File(context.filesDir, FILE_NAME)
        val stamp = if (file.exists()) file.lastModified() else System.currentTimeMillis()
        prefs(context).edit().putLong("sent_millis", stamp).apply()
    }

    /** Menandai laporan sudah dilihat agar tawaran pemulihan tidak muncul terus. */
    fun acknowledge(context: Context) {
        val file = File(context.filesDir, FILE_NAME)
        val stamp = if (file.exists()) file.lastModified() else System.currentTimeMillis()
        prefs(context).edit().putLong("ack_millis", stamp).apply()
    }
}
