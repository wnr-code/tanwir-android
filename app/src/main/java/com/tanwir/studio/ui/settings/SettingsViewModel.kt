package com.tanwir.studio.ui.settings

import com.tanwir.studio.util.AutoBackup
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.studio.data.local.entity.SettingsEntity
import com.tanwir.studio.data.repository.FullBackup
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.util.ArchiveBackup
import com.tanwir.studio.util.CrashLogger
import com.tanwir.studio.util.NetworkUtils
import com.tanwir.studio.util.MediaStorage
import com.tanwir.studio.util.RingkasanCadangan
import com.tanwir.studio.util.StoragePolicy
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
import com.tanwir.studio.domain.NavigasiBackup
import com.tanwir.studio.domain.RingkasanTema
import com.tanwir.studio.ui.common.PanelPrefs
import com.tanwir.studio.ui.nav.NavDockPrefs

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

    /**
     * Semua state Compose WAJIB dideklarasikan SEBELUM blok [init].
     *
     * Alasan (kerusakan nyata, tertangkap uji emulator Iterasi 54):
     * `init { refresh() }` menjalankan coroutine `Dispatchers.IO` yang bisa
     * berjalan saat konstruktor belum selesai. Kalau properti delegasi
     * (`by mutableStateOf`) dideklarasikan SETELAH init, nilainya masih null →
     * `NullPointerException: MutableState.setValue on a null object reference`
     * dan aplikasi tertutup saat membuka Pengaturan. Pola ini juga penyebab
     * kerusakan roda undian pada versi 0.1.0 (PlayerViewModel).
     */
    var busy by mutableStateOf(false)

    /**
     * Iterasi 76: pesan kegagalan pemulihan terakhir (null = tidak ada).
     *
     * Dulu semua kegagalan impor ditelan `runCatching{}.getOrNull()` dan layar
     * hanya bisa berkata "berkas tidak valid" — padahal sebabnya bisa "ruang tidak
     * cukup", "gagal menyalin media", atau "ZIP rusak". Sekarang sebabnya dibawa
     * ke UI apa adanya.
     */
    var galatPulihkan by mutableStateOf<String?>(null)
        private set

    /**
     * Iterasi 77: sebab kegagalan **ekspor** terakhir (null = tidak ada).
     * Dulu `exportAll`/`exportAllZip` hanya mengembalikan `false`/`null`, sehingga
     * Toast selalu berbunyi "Gagal membuat cadangan" — padahal sebabnya bisa
     * "gagal membuka berkas keluaran" (penyimpanan penuh/izin dicabut).
     */
    var galatEkspor by mutableStateOf<String?>(null)
        private set

    /**
     * Ringkasan isi berkas cadangan JSON (ditampilkan sebelum memulihkan).
     * Diletakkan sebelum blok `init` — state Compose wajib sudah terbentuk saat
     * `init` berjalan, kalau tidak aplikasi bisa tertutup (NPE delegasi null).
     */
    var ringkasPulihkan by mutableStateOf("")
        private set

    /**
     * Penanda "isi berkas sedang dibaca" dan "ringkasan sudah sah".
     * Tombol Pulihkan dinonaktifkan selama pembacaan dan sampai isinya benar-benar
     * terbaca — supaya pengguna tidak bisa menimpa data dengan berkas yang baru
     * setengah diperiksa (Iterasi 63).
     */
    var memeriksaCadangan by mutableStateOf(false)
        private set
    var ringkasSiapPulihkan by mutableStateOf(false)
        private set

    /** Pembacaan isi ZIP berjalan di thread IO; tombol Batal menyetel bendera ini. */
    private val batalPeriksa = java.util.concurrent.atomic.AtomicBoolean(false)
    var latestAutoBackup by mutableStateOf<String?>(null)
        private set
    var lastCrash by mutableStateOf<String?>(null)
    var lastCrashSent by mutableStateOf<String?>(null)
        private set

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch(Dispatchers.IO) {
        val media = MediaStorage.mediaDir(container.appContext).listFiles()
            ?.filter { it.isFile }
        val settings = container.settingsRepo.getSnapshot()
        lastCrash = CrashLogger.lastReport(container.appContext)
        lastCrashSent = CrashLogger.laporanTerkirim(container.appContext)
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

    /** Pulihkan dari cadangan otomatis terakhir; mengembalikan jumlah acara. */
    fun restoreAutoBackup(onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        val count = runCatching {
            val file = AutoBackup.latest(container.appContext)
                ?: error("belum ada cadangan otomatis")
            val text = withContext(Dispatchers.IO) { file.readText() }
            container.backupManager.importAll(
                container.json.decodeFromString<FullBackup>(text)
            ).also { segarkanNavigasi() }
        }.getOrNull()
        busy = false
        refresh()
        onResult(count)
    }

    /**
     * Iterasi 67: setelah cadangan dipulihkan, posisi navigasi & keadaan panel
     * dibaca ulang agar langsung berlaku tanpa menutup aplikasi.
     */
    private fun segarkanNavigasi() {
        runCatching { NavDockPrefs.muatUlang(container.appContext) }
        runCatching { PanelPrefs.muatUlang(container.appContext) }
    }

    fun resetTheme() = viewModelScope.launch {
        container.settingsRepo.setTheme("emerald")
        container.settingsRepo.setRadiusOverride(0)
        container.settingsRepo.setDepthOverride(0)
    }

    /** Ekspor seluruh data aplikasi ke berkas JSON (SAF). */
    fun exportAll(uri: Uri, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        busy = true
        galatEkspor = null
        val hasil = runCatching {
            val backup = container.backupManager.exportAll()
            container.appContext.contentResolver.openOutputStream(uri)
                ?.bufferedWriter()?.use { writer ->
                    writer.write(container.json.encodeToString(backup))
                } ?: error("gagal membuka berkas keluaran")
            true
        }
        galatEkspor = hasil.exceptionOrNull()?.message
        busy = false
        onResult(hasil.getOrDefault(false))
    }

    /**
     * Membaca berkas cadangan **tanpa** memulihkannya, lalu menuliskan isinya
     * dalam bahasa awam: "3 acara · 24 slide · …". Supaya pengguna tahu apa yang
     * akan dipulihkan sebelum data saat ini diganti.
     *
     * Sejak Iterasi 62 jalur ZIP ikut diperiksa: masukannya dibaca sebagai
     * arsip (isi `backup.json` + jumlah/ukuran berkas media) TANPA mengekstrak
     * apa pun, jadi tidak ada berkas yang ditulis sebelum pengguna setuju.
     */
    fun periksaCadangan(uri: Uri, isZip: Boolean = false) = viewModelScope.launch {
        batalPeriksa.set(false)
        memeriksaCadangan = true
        ringkasSiapPulihkan = false
        ringkasPulihkan = "Membaca isi berkas…"
        try {
            ringkasPulihkan = if (isZip) {
                val pratinjau = withContext(Dispatchers.IO) {
                    container.appContext.contentResolver.openInputStream(uri)
                        ?.use { input ->
                            ArchiveBackup.previewZip(
                                input = input,
                                progres = { sudah ->
                                    // Ditulis dari thread IO: Compose snapshot aman
                                    // ditulis dari thread mana pun, dan pemanggilan
                                    // dibatasi tiap 512 KB supaya tidak membanjiri UI.
                                    ringkasPulihkan = "Membaca isi berkas… " +
                                        RingkasanCadangan.ukuran(sudah) + " terbaca"
                                },
                                dibatalkan = { batalPeriksa.get() }
                            )
                        }
                } ?: error("bukan ZIP cadangan")
                val backup = container.json.decodeFromString<FullBackup>(pratinjau.json)
                ringkasSiapPulihkan = true
                ringkas(backup, pratinjau.mediaCount, pratinjau.mediaBytes)
            } else {
                val teks = withContext(Dispatchers.IO) {
                    container.appContext.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.use { it.readText() }
                } ?: error("kosong")
                val backup = container.json.decodeFromString<FullBackup>(teks)
                ringkasSiapPulihkan = true
                ringkas(backup)
            }
        } catch (e: ArchiveBackup.PratinjauDibatalkan) {
            ringkasPulihkan = "Dibatalkan — berkas tidak dibaca"
        } catch (e: kotlinx.coroutines.CancellationException) {
            // Jangan ditelan: pembatalan coroutine harus tetap diteruskan.
            ringkasPulihkan = "Dibatalkan — berkas tidak dibaca"
            throw e
        } catch (e: Exception) {
            ringkasPulihkan =
                "Isi berkas tidak terbaca — kemungkinan bukan berkas cadangan Tanwir Studio"
        } finally {
            memeriksaCadangan = false
        }
    }

    /** Menghentikan pembacaan isi berkas (tombol "Batalkan" pada dialog). */
    fun batalkanPeriksaCadangan() {
        batalPeriksa.set(true)
    }

    private fun ringkas(backup: FullBackup, berkasZip: Int = 0, byteZip: Long = 0): String =
        RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = backup.events.size,
                slide = backup.slides.size,
                agenda = backup.agenda.size,
                media = backup.media.size,
                template = backup.customTemplates.size,
                gayaFavorit = backup.runningPresets.size,
                berkasZip = berkasZip,
                byteZip = byteZip,
                // Iterasi 68: pratinjau juga menyebut pengaturan tampilan yang
                // akan ikut dipulihkan (posisi navigasi + panel tersembunyi).
                tampilan = NavigasiBackup.ringkasAtauLama(backup.navigasi),
                // Iterasi 74: berkas juga membawa tema & mode gelap.
                tema = RingkasanTema.teks(
                    backup.settings?.appThemeId,
                    backup.settings?.darkMode
                )
            )
        )

    /** Nama berkas usulan saat mengekspor cadangan (berlabel tanggal & jam). */
    fun namaBerkasCadangan(zip: Boolean): String =
        RingkasanCadangan.namaBerkas(System.currentTimeMillis(), zip)

    /** Pulihkan seluruh data dari berkas; mengembalikan jumlah acara (null = gagal). */
    fun importAll(uri: Uri, onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        galatPulihkan = null
        val hasil = runCatching {
            val text = withContext(Dispatchers.IO) {
                container.appContext.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
            } ?: error("berkas kosong atau tidak bisa dibaca")
            val backup = container.json.decodeFromString<FullBackup>(text)
            container.backupManager.importAll(backup).also { segarkanNavigasi() }
        }
        galatPulihkan = hasil.exceptionOrNull()?.message
        busy = false
        refresh()
        onResult(hasil.getOrNull())
    }

    // ------------------------------------------------ backup ZIP + media

    /**
     * Ekspor cadangan lengkap ZIP: JSON basis data + seluruh berkas media.
     * Mengembalikan jumlah berkas media yang disertakan (null = gagal).
     */
    fun exportAllZip(uri: Uri, onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        galatEkspor = null
        val hasil = runCatching {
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
        }
        galatEkspor = hasil.exceptionOrNull()?.message
        busy = false
        onResult(hasil.getOrNull())
    }

    /**
     * Pulihkan cadangan ZIP: ruang diperiksa dulu (batas adaptif), basis data
     * dipulihkan atomik, lalu berkas media dipindahkan ke folder media.
     * Mengembalikan jumlah acara (null = gagal).
     */
    fun importZip(uri: Uri, onResult: (Int?) -> Unit) = viewModelScope.launch {
        busy = true
        galatPulihkan = null
        val hasil = runCatching {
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

                    // Iterasi 76 (perbaikan urutan): berkas media dipindahkan DULU,
                    // baru basis data diganti. Alasannya: bila penyalinan media gagal,
                    // data acara masih utuh (tidak ada slide yang menunjuk berkas
                    // hilang). Sebaliknya, bila impor basis data gagal setelah media
                    // tersalin, sisa berkasnya hanya "media tidak terpakai" yang bisa
                    // dibersihkan dari Media Library.
                    ArchiveBackup.restoreStaged(
                        restore.stagedFiles,
                        MediaStorage.mediaDir(container.appContext)
                    )
                    container.backupManager.importAll(
                        container.json.decodeFromString<FullBackup>(restore.json)
                    ).also { segarkanNavigasi() }
                } finally {
                    ArchiveBackup.deleteRecursive(staging)
                }
            }
        }
        galatPulihkan = hasil.exceptionOrNull()?.message
        busy = false
        refresh()
        onResult(hasil.getOrNull())
    }

    // ------------------------------------------------ laporan kerusakan


    fun clearCrashReport() {
        CrashLogger.clear(container.appContext)
        refresh()
    }

    /** Putar ulang panduan memulai saat aplikasi dibuka lagi. */
    fun replayOnboarding() {
        com.tanwir.studio.ui.onboarding.FirstRunGuide.reset(container.appContext)
        // Kartu progres di Beranda ditampilkan lagi juga.
        com.tanwir.studio.ui.onboarding.SetupProgress.resetDismissed(container.appContext)
    }
}
