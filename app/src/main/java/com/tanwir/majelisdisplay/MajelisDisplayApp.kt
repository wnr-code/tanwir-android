package com.tanwir.majelisdisplay

import android.app.Application
import com.tanwir.majelisdisplay.data.report.BugReportRelay
import com.tanwir.majelisdisplay.domain.Brand
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.util.AutoBackup
import com.tanwir.majelisdisplay.util.CrashLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Tanwir Studio (تنوير) — Presentation & Multimedia Studio.
 * Tagline: Satu Studio, Semua Tampilan.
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
            // Kredensial relay dari build CI (GitHub Actions secrets) dipakai hanya
            // bila pengguna belum pernah mengisinya sendiri.
            runCatching {
                val stored = container.settingsRepo.getSnapshot()
                if (stored != null && stored.reportAppId.isBlank() &&
                    BuildConfig.REPORT_APP_ID.isNotBlank() &&
                    BuildConfig.REPORT_APP_KEY.isNotBlank()
                ) {
                    container.settingsRepo.setReportCredentials(
                        BuildConfig.REPORT_APP_ID,
                        BuildConfig.REPORT_APP_KEY
                    )
                }
            }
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
