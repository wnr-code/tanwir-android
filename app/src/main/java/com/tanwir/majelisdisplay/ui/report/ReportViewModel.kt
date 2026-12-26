package com.tanwir.majelisdisplay.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.report.BugReportRelay
import com.tanwir.majelisdisplay.data.report.HasilKirim
import com.tanwir.majelisdisplay.data.report.StatusKirim
import com.tanwir.majelisdisplay.util.CrashLogger
import com.tanwir.majelisdisplay.data.report.PendingReports
import com.tanwir.majelisdisplay.di.AppContainer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

/** Pilihan jenis laporan — bahasa pengguna, bukan istilah teknis. */
enum class ReportCategory(val label: String, val hint: String) {
    RUSAK("Aplikasi bermasalah", "Aplikasi tertutup sendiri, macet, atau tidak bisa dibuka"),
    FITUR("Fitur tidak berjalan", "Tombol/menu tidak merespons atau hasilnya salah"),
    TAMPILAN("Tampilan keliru", "Teks terpotong, warna salah, layar tidak pas di TV"),
    USULAN("Usulan perbaikan", "Ide fitur atau kemudahan yang Anda butuhkan")
}

/**
 * Halaman "Laporkan" khusus: satu tujuan yang jelas untuk pengguna melapor.
 *
 * Sengaja TIDAK menampilkan istilah teknis (alamat server, kunci aplikasi, header,
 * kode galat). Semua urusan pengiriman sudah dibangun saat aplikasi dibuat oleh
 * proses rilis otomatis, jadi pengguna cukup menulis masalahnya.
 */
class ReportViewModel(private val container: AppContainer) : ViewModel() {

    var category by mutableStateOf(ReportCategory.FITUR)
    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var contact by mutableStateOf("")

    var busy by mutableStateOf(false)
        private set

    var status by mutableStateOf<String?>(null)
        private set

    /** Status kiriman terakhir — dipakai mewarnai/ikon pesan, bukan istilah teknis. */
    var lastStatus by mutableStateOf<StatusKirim?>(null)
        private set

    /** Apakah pengiriman otomatis siap di perangkat ini. */
    var siapKirim by mutableStateOf(true)
        private set

    var autoSend by mutableStateOf(true)
        private set

    var pendingCount by mutableStateOf(0)
        private set

    init {
        viewModelScope.launch {
            val settings = container.settingsRepo.getSnapshot()
            autoSend = settings?.reportAutoSend ?: true
            siapKirim = BugReportRelay.siapKirim(settings)
            pendingCount = PendingReports.count(container.appContext)
        }
    }

    fun ubahAutoSend(enabled: Boolean) {
        autoSend = enabled
        viewModelScope.launch { container.settingsRepo.setReportAutoSend(enabled) }
    }

    fun reset() {
        title = ""
        description = ""
        contact = ""
        status = null
        lastStatus = null
    }

    /** Kirim laporan yang sedang ditulis. Bila tidak ada internet, laporan disimpan dulu. */
    fun submit() {
        if (busy) return
        val isi = description.trim()
        if (isi.isBlank()) {
            status = "Tulis dulu masalah yang Anda temui."
            return
        }
        viewModelScope.launch {
            busy = true
            status = "Mengirim laporan…"
            val judul = title.trim().ifBlank { category.label }
            val hasil = BugReportRelay.kirim(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot(),
                title = "[${category.label}] $judul",
                description = buildString {
                    appendLine(isi)
                    if (contact.isNotBlank()) appendLine("Kontak: ${contact.trim()}")
                },
                metadata = mapOf("source" to "user-report", "category" to category.name)
            )
            busy = false
            pendingCount = PendingReports.count(container.appContext)
            // Pesan apa adanya dari jalur pengiriman: terkirim / disimpan untuk
            // dikirim nanti / belum aktif (jangan mengaku "tersimpan" bila tidak).
            status = hasil.pesan
            lastStatus = hasil.status
            if (hasil.terkirim) reset()
        }
    }

    /** Kirim laporan kerusakan yang tersimpan dari insiden terakhir (bila ada). */
    fun sendSavedCrash() {
        if (busy) return
        viewModelScope.launch {
            val laporan = CrashLogger.lastReport(container.appContext)
            if (laporan == null) {
                status = "Belum ada catatan kerusakan di HP ini. Bagus!"
                return@launch
            }
            busy = true
            status = "Mengirim catatan kerusakan…"
            val hasil: HasilKirim = BugReportRelay.kirim(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot(),
                title = "Laporan kerusakan otomatis",
                description = laporan,
                metadata = mapOf("source" to "saved-crash")
            )
            busy = false
            if (hasil.terkirim) CrashLogger.arsipSetelahKirim(container.appContext)
            pendingCount = PendingReports.count(container.appContext)
            status = if (hasil.terkirim) "Catatan kerusakan terkirim." else hasil.pesan
            lastStatus = hasil.status
        }
    }

    fun flushPending() {
        if (busy) return
        viewModelScope.launch {
            busy = true
            val terkirim = BugReportRelay.flushPending(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot()
            )
            busy = false
            pendingCount = PendingReports.count(container.appContext)
            status = when {
                pendingCount == 0 -> "$terkirim laporan terkirim — antrean sudah kosong."
                terkirim == 0 -> "$pendingCount laporan masih menunggu internet."
                else -> "$terkirim laporan terkirim, $pendingCount masih menunggu."
            }
            lastStatus = if (pendingCount == 0) StatusKirim.TERKIRIM else StatusKirim.DIANTREKAN
        }
    }

    /** Ringkasan siap bagikan — dipakai tombol "Kirim lewat aplikasi lain". */
    fun buildShareText(): String = buildClipboardText()

    /** Salin laporan ke papan klip — jalan terakhir bila pengiriman tidak tersedia. */
    fun buildClipboardText(): String = buildString {
        appendLine("[${category.label}] ${title.ifBlank { "Tanpa judul" }}")
        appendLine(description)
        if (contact.isNotBlank()) appendLine("Kontak: $contact")
        appendLine("— dikirim dari aplikasi Tanwir Studio")
    }
}
