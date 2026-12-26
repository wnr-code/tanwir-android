package com.tanwir.majelisdisplay.ui.settings

import com.tanwir.majelisdisplay.util.AutoBackup
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.data.repository.FullBackup
import com.tanwir.majelisdisplay.data.report.BugReportRelay
import com.tanwir.majelisdisplay.data.report.PendingReports
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.util.ArchiveBackup
import com.tanwir.majelisdisplay.util.CrashLogger
import com.tanwir.majelisdisplay.util.NetworkUtils
import com.tanwir.majelisdisplay.util.MediaStorage
import com.tanwir.majelisdisplay.util.StoragePolicy
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

data class StorageStats(
    val events: Int = 0,
    val slides: Int = 0,
    val agenda: Int = 0,
    val contentCount: Int = 0,
    val templateCount: Int = 0,
    val mediaCount: Int = 0,
    val mediaBytes: Long = 0,
    // Indikator penyimpanan adaptif
    val totalBytes: Long = 0,
    val freeBytes: Long = 0,
    val usableBytes: Long = 0,
    val reserveBytes: Long = 0,
    val perFileLimit: Long = 0,
    val lowSpace: Boolean = false
)

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val _stats = MutableStateFlow(StorageStats())
    val stats: StateFlow<StorageStats> = _stats

    val settings: StateFlow<SettingsEntity?> = container.settingsRepo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var busy by mutableStateOf(false)
        private set

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch(Dispatchers.IO) {
        val media = MediaStorage.mediaDir(container.appContext).listFiles()
            ?.filter { it.isFile }
        val settings = container.settingsRepo.getSnapshot()
        lastCrash = CrashLogger.lastReport(container.appContext)
        pendingReports = PendingReports.count(container.appContext)
        val policy = StoragePolicy.fromSettings(
            settings?.mediaMode ?: StoragePolicy.MODE_AUTO,
            settings?.mediaReserveMb ?: StoragePolicy.DEFAULT_RESERVE_MB,
            settings?.mediaHardMaxMb ?: StoragePolicy.DEFAULT_HARD_MAX_MB,
            settings?.mediaManualMaxMb ?: StoragePolicy.DEFAULT_MANUAL_MAX_MB
        )
        val auto = AutoBackup.latest(container.appContext)
        latestAutoBackup = auto?.let {
            java.text.SimpleDateFormat("d MMM yyyy HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date(it.lastModified()))
        }
        _stats.value = StorageStats(
            events = container.eventRepo.count(),
            slides = container.slideRepo.count(),
            agenda = container.agendaRepo.count(),
            contentCount = container.contentRepo.count(),
            templateCount = container.templateRepo.observeAllSnapshot().size,
            mediaCount = media?.size ?: 0,
            mediaBytes = media?.sumOf { it.length() } ?: 0L,
            totalBytes = StoragePolicy.totalBytes(container.appContext),
            freeBytes = StoragePolicy.freeBytes(container.appContext),
            usableBytes = StoragePolicy.usableBytes(container.appContext, policy),
            reserveBytes = StoragePolicy.reserveBytes(policy),
            perFileLimit = StoragePolicy.perFileLimitBytes(container.appContext, policy),
            lowSpace = StoragePolicy.isSpaceLow(container.appContext, policy)
        )
    }

    fun setDarkMode(mode: String) = viewModelScope.launch {
        container.settingsRepo.setDarkMode(mode)
    }

    /** Menyimpan identitas visual organisasi (Brand Kit). */
    fun saveBrand(
        name: String,
        tagline: String,
        logoPath: String,
        colorHex: String
    ) = viewModelScope.launch {
        container.settingsRepo.update {
            it.copy(
                brandName = name.trim(),
                brandTagline = tagline.trim(),
                brandLogoPath = logoPath,
                brandColor = colorHex
            )
        }
    }

    // ---------------------------------------------- batas media adaptif

    fun setMediaMode(mode: String) = viewModelScope.launch {
        container.settingsRepo.setMediaMode(mode)
        refresh()
    }

    fun setMediaReserveMb(value: Int) = viewModelScope.launch {
        container.settingsRepo.setMediaReserveMb(value)
        refresh()
    }

    fun setMediaHardMaxMb(value: Int) = viewModelScope.launch {
        container.settingsRepo.setMediaHardMaxMb(value)
        refresh()
    }

    fun setMediaManualMaxMb(value: Int) = viewModelScope.launch {
        container.settingsRepo.setMediaManualMaxMb(value)
        refresh()
    }

    fun setAutoBackup(enabled: Boolean) = viewModelScope.launch {
        container.settingsRepo.setAutoBackup(enabled)
        refresh()
    }

    // Halaman voting penonton (Wi-Fi lokal)
    fun setVoteServerEnabled(enabled: Boolean) = viewModelScope.launch {
        container.settingsRepo.setVoteServerEnabled(enabled)
    }

    fun setVotePort(port: Int) = viewModelScope.launch {
        container.settingsRepo.setVotePort(port)
    }

    /** Alamat halaman voting pada jaringan lokal saat ini (null bila tanpa Wi-Fi). */
    fun voteUrl(port: Int): String? =
        NetworkUtils.localIpv4()?.let { ip -> "http://$ip:$port" }

    /** Tanggal cadangan otomatis terakhir (null bila belum ada). */
    var latestAutoBackup by mutableStateOf<String?>(null)
        private set

    /** Pulihkan dari cadangan otomatis terakhir; mengembalikan jumlah acara. */
    fun restoreAutoBackup(onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        val count = runCatching {
            val file = AutoBackup.latest(container.appContext)
                ?: error("belum ada cadangan otomatis")
            val text = withContext(Dispatchers.IO) { file.readText() }
            container.backupManager.importAll(
                container.json.decodeFromString<FullBackup>(text)
            )
        }.getOrNull()
        busy = false
        refresh()
        onResult(count)
    }

    fun resetTheme() = viewModelScope.launch {
        container.settingsRepo.setTheme("emerald")
        container.settingsRepo.setRadiusOverride(0)
        container.settingsRepo.setDepthOverride(0)
    }

    /** Ekspor seluruh data aplikasi ke berkas JSON (SAF). */
    fun exportAll(uri: Uri, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        busy = true
        val ok = runCatching {
            val backup = container.backupManager.exportAll()
            container.appContext.contentResolver.openOutputStream(uri)
                ?.bufferedWriter()?.use { writer ->
                    writer.write(container.json.encodeToString(backup))
                } ?: error("gagal membuka berkas keluaran")
            true
        }.getOrDefault(false)
        busy = false
        onResult(ok)
    }

    /** Pulihkan seluruh data dari berkas; mengembalikan jumlah acara (null = gagal). */
    fun importAll(uri: Uri, onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        val count = runCatching {
            val text = withContext(Dispatchers.IO) {
                container.appContext.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
            } ?: error("berkas kosong")
            val backup = container.json.decodeFromString<FullBackup>(text)
            container.backupManager.importAll(backup)
        }.getOrNull()
        busy = false
        refresh()
        onResult(count)
    }

    // ------------------------------------------------ backup ZIP + media

    /**
     * Ekspor cadangan lengkap ZIP: JSON basis data + seluruh berkas media.
     * Mengembalikan jumlah berkas media yang disertakan (null = gagal).
     */
    fun exportAllZip(uri: Uri, onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        val count = runCatching {
            val backup = container.backupManager.exportAll()
            val json = container.json.encodeToString(backup)
            withContext(Dispatchers.IO) {
                container.appContext.contentResolver.openOutputStream(uri)?.use { out ->
                    ArchiveBackup.exportToZip(
                        json,
                        MediaStorage.mediaDir(container.appContext),
                        out
                    )
                } ?: error("gagal membuka berkas keluaran")
            }
        }.getOrNull()
        busy = false
        onResult(count)
    }

    /**
     * Pulihkan cadangan ZIP: ruang diperiksa dulu (batas adaptif), basis data
     * dipulihkan atomik, lalu berkas media dipindahkan ke folder media.
     * Mengembalikan jumlah acara (null = gagal).
     */
    fun importZip(uri: Uri, onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        val count = runCatching {
            withContext(Dispatchers.IO) {
                val staging = File(
                    container.appContext.cacheDir,
                    "zip_restore_${System.currentTimeMillis()}"
                )
                try {
                    val restore = container.appContext.contentResolver.openInputStream(uri)
                        ?.use { input -> ArchiveBackup.importFromZip(input, staging) }
                        ?: error("gagal membuka berkas ZIP")

                    // Pemeriksaan ruang adaptif SEBELUM diterapkan.
                    val settings = container.settingsRepo.getSnapshot()
                    val policy = StoragePolicy.fromSettings(
                        settings?.mediaMode ?: StoragePolicy.MODE_AUTO,
                        settings?.mediaReserveMb ?: StoragePolicy.DEFAULT_RESERVE_MB,
                        settings?.mediaHardMaxMb ?: StoragePolicy.DEFAULT_HARD_MAX_MB,
                        settings?.mediaManualMaxMb ?: StoragePolicy.DEFAULT_MANUAL_MAX_MB
                    )
                    val usable = StoragePolicy.usableBytes(container.appContext, policy)
                    if (restore.totalBytes > usable) {
                        error(
                            "Ruang tidak cukup untuk berkas media " +
                                "(${StoragePolicy.formatSize(restore.totalBytes)} > " +
                                StoragePolicy.formatSize(usable) + " bisa dipakai)"
                        )
                    }

                    // Pulihkan basis data secara atomik, baru pindahkan media.
                    val events = container.backupManager.importAll(
                        container.json.decodeFromString<FullBackup>(restore.json)
                    )
                    ArchiveBackup.restoreStaged(
                        restore.stagedFiles,
                        MediaStorage.mediaDir(container.appContext)
                    )
                    events
                } finally {
                    ArchiveBackup.deleteRecursive(staging)
                }
            }
        }.getOrNull()
        busy = false
        refresh()
        onResult(count)
    }

    // ------------------------------------------------ laporan kerusakan

    var lastCrash by mutableStateOf<String?>(null)
        private set

    fun clearCrashReport() {
        CrashLogger.clear(container.appContext)
        refresh()
    }

    /** Putar ulang panduan memulai saat aplikasi dibuka lagi. */
    fun replayOnboarding() {
        com.tanwir.majelisdisplay.ui.onboarding.FirstRunGuide.reset(container.appContext)
        // Kartu progres di Beranda ditampilkan lagi juga.
        com.tanwir.majelisdisplay.ui.onboarding.SetupProgress.resetDismissed(container.appContext)
    }

    // ------------------------------------------------ relay laporan bug

    var reportStatus by mutableStateOf<String?>(null)
        private set

    /** Jumlah laporan yang menunggu dikirim ulang. */
    var pendingReports by mutableStateOf(0)
        private set

    var reportBusy by mutableStateOf(false)
        private set

    fun setReportEnabled(enabled: Boolean) = viewModelScope.launch {
        container.settingsRepo.setReportEnabled(enabled)
        reportStatus = null
    }

    fun setReportAutoSend(enabled: Boolean) = viewModelScope.launch {
        container.settingsRepo.setReportAutoSend(enabled)
    }

    fun setReportEndpoint(url: String) = viewModelScope.launch {
        container.settingsRepo.setReportEndpoint(url)
    }

    fun setReportCredentials(appId: String, appKey: String) = viewModelScope.launch {
        container.settingsRepo.setReportCredentials(appId, appKey)
        reportStatus = if (appId.isBlank() || appKey.isBlank()) {
            "App ID dan App Key harus diisi agar laporan bisa dikirim."
        } else {
            "Kredensial relay tersimpan di perangkat ini."
        }
    }

    /** Kirim laporan kerusakan terakhir ke relay (butuh internet). */
    fun sendCrashReportNow() {
        if (reportBusy) return
        viewModelScope.launch {
            val report = CrashLogger.lastReport(container.appContext)
            if (report == null) {
                reportStatus = "Belum ada laporan kerusakan untuk dikirim."
                return@launch
            }
            reportBusy = true
            reportStatus = "Mengirim…"
            val (ok, message) = BugReportRelay.sendOrQueue(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot(),
                title = "Laporan kerusakan aplikasi",
                description = report,
                metadata = mapOf("source" to "manual-crash")
            )
            reportBusy = false
            if (ok) CrashLogger.markSent(container.appContext)
            reportStatus = message
            pendingReports = PendingReports.count(container.appContext)
        }
    }

    /**
     * Mengirim satu laporan uji kecil untuk memastikan App ID/App Key benar.
     * Catatan: relay akan membuat satu entri laporan uji.
     */
    fun testRelayCredentials() {
        if (reportBusy) return
        viewModelScope.launch {
            reportBusy = true
            reportStatus = "Menguji kredensial relay…"
            val (ok, message) = BugReportRelay.sendOrQueue(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot(),
                title = "Uji kredensial relay",
                description = "Pesan uji dari aplikasi " +
                    com.tanwir.majelisdisplay.domain.Brand.NAME + ". Boleh diabaikan/ditutup.",
                metadata = mapOf("source" to "credential-test")
            )
            reportBusy = false
            pendingReports = PendingReports.count(container.appContext)
            reportStatus = if (ok) "Kredensial benar — $message"
            else "Kredensial gagal: $message"
        }
    }

    /** Kirim ulang semua laporan yang tertunda (butuh internet). */
    fun flushPendingReports() {
        if (reportBusy) return
        viewModelScope.launch {
            reportBusy = true
            reportStatus = "Mengirim ulang laporan tertunda…"
            val sent = BugReportRelay.flushPending(
                container.appContext,
                container.settingsRepo.getSnapshot()
            )
            reportBusy = false
            pendingReports = PendingReports.count(container.appContext)
            reportStatus = if (sent > 0) "$sent laporan tertunda terkirim."
            else "Belum ada laporan yang berhasil dikirim ulang."
        }
    }

    /** Kirim laporan bug manual (tanpa lampiran crash). */
    fun sendManualReport(title: String, description: String) {
        if (reportBusy) return
        viewModelScope.launch {
            reportBusy = true
            reportStatus = "Mengirim…"
            val (ok, message) = BugReportRelay.sendOrQueue(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot(),
                title = title.ifBlank { "Laporan bug" },
                description = description,
                metadata = mapOf("source" to "manual-bug")
            )
            reportBusy = false
            reportStatus = message
            pendingReports = PendingReports.count(container.appContext)
        }
    }
}
