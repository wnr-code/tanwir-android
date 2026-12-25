package com.tanwir.majelisdisplay

import android.app.Application
import com.tanwir.majelisdisplay.data.report.BugReportRelay
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.util.AutoBackup
import com.tanwir.majelisdisplay.util.CrashLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Aplikasi Majelis Display — Offline Event Presentation Studio.
 * Seluruh data tersimpan lokal (Room); tidak ada kebutuhan internet untuk fitur inti.
 */
class MajelisDisplayApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Catat kerusakan ke berkas internal (dapat dilihat di Pengaturan).
        CrashLogger.install(this)
        container = AppContainer(this)
        // Isi data awal (template bawaan, pustaka konten Islami, pengaturan) sekali saja.
        applicationScope.launch {
            container.seedAll()
            // Cadangan otomatis harian bila diaktifkan di Pengaturan.
            AutoBackup.maybeRun(container)
            // Kirim otomatis laporan kerusakan sesi lalu (bila relay diaktifkan
            // dan kredensial tersedia). Gagal jaringan tidak mengganggu aplikasi.
            runCatching {
                val settings = container.settingsRepo.getSnapshot()
                BugReportRelay.autoSendPendingCrash(
                    context = this@MajelisDisplayApp,
                    settings = settings
                )
                // Kirim ulang laporan yang tertunda dari sesi sebelumnya.
                BugReportRelay.flushPending(this@MajelisDisplayApp, settings)
            }
        }
    }
}
