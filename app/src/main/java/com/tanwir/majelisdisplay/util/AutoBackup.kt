package com.tanwir.majelisdisplay.util

import android.content.Context
import com.tanwir.majelisdisplay.di.AppContainer
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.serialization.encodeToString

/**
 * Cadangan otomatis harian ke penyimpanan internal (opsional, diaktifkan di
 * Pengaturan): menyimpan cadangan lengkap (FullBackup JSON) maksimal 3 berkas
 * terbaru. Berjalan saat aplikasi dibuka bila cadangan terakhir sudah lebih
 * dari 24 jam — keselamatan data tanpa layanan cloud, 100% offline.
 */
object AutoBackup {

    private const val INTERVAL_MS = 24 * 60 * 60 * 1000L
    private const val KEEP = 3

    fun backupDir(context: Context): File = File(context.filesDir, "backups")

    fun latest(context: Context): File? =
        backupDir(context).listFiles()
            ?.filter { it.isFile }
            ?.maxByOrNull { it.lastModified() }

    /** Menjalankan cadangan bila diaktifkan dan sudah lewat 24 jam sejak terakhir. */
    suspend fun maybeRun(container: AppContainer) {
        val context = container.appContext
        val settings = container.settingsRepo.getSnapshot()
        if (settings?.autoBackupEnabled != true) return
        val dir = backupDir(context).apply { mkdirs() }
        val last = latest(context)
        if (last != null && System.currentTimeMillis() - last.lastModified() < INTERVAL_MS) return
        runCatching {
            val backup = container.backupManager.exportAll()
            val json = container.json.encodeToString(backup)
            val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
            File(dir, "auto-$stamp.json").writeText(json)
            // Simpan hanya beberapa berkas terbaru.
            dir.listFiles()
                ?.filter { it.isFile }
                ?.sortedByDescending { it.lastModified() }
                ?.drop(KEEP)
                ?.forEach { it.delete() }
        }
    }
}
