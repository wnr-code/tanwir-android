package com.tanwir.studio.ui.media

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.studio.data.local.entity.MediaCategory
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.domain.MediaUsage
import com.tanwir.studio.domain.ObjectCodec
import com.tanwir.studio.util.MediaDetector
import com.tanwir.studio.util.MediaImport
import com.tanwir.studio.util.MediaStorage
import com.tanwir.studio.util.StoragePolicy
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Hasil pemeriksaan pra-impor satu berkas (batas adaptif). */
data class PrecheckItem(
    val uri: Uri,
    val name: String,
    val kind: String?,
    val sizeBytes: Long?,
    val ok: Boolean,
    val reason: String
)

/**
 * Media Library: metadata di basis data, berkas di penyimpanan internal.
 * Mendukung gambar, video, audio, font + kategori + pencarian +
 * **batas media adaptif** (mengikuti ruang HP, menjaga cadangan sistem).
 */
class MediaLibraryViewModel(private val container: AppContainer) : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<String?>(null) // null = semua kategori

    val searchQuery: StateFlow<String> = query
    val categoryFilter: StateFlow<String?> = category

    val items: StateFlow<List<MediaItemEntity>> =
        combine(container.mediaRepo.observeAll(), query, category) { list, q, c ->
            list.filter { item ->
                (c == null || item.category == c) &&
                    (q.isBlank() || item.name.contains(q, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Semua media tanpa filter — sumber chip kategori kustom. */
    val allItems: StateFlow<List<MediaItemEntity>> =
        container.mediaRepo.observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Hasil pemeriksaan pra-impor; ditampilkan bila ada berkas yang ditolak. */
    var precheck by mutableStateOf<List<PrecheckItem>?>(null)
        private set

    /** Impor berikutnya menentukan kategori otomatis dari isi berkas. */
    private var importAutoKategori = false

    /** Pesan hasil merapikan jenis berkas media lama. */
    var repairMessage by mutableStateOf<String?>(null)
        private set

    /** Info blokir hapus: berkas masih dipakai slide/acara. */
    var blockedDeleteMessage by mutableStateOf<String?>(null)
        private set

    /** Konfirmasi pembersihan media tak terpakai: jumlah & ukuran. */
    var cleanupConfirm by mutableStateOf<Pair<Int, Long>?>(null)
        private set

    /** Pesan hasil pembersihan. */
    var cleanupMessage by mutableStateOf<String?>(null)
        private set

    var busy by mutableStateOf(false)
        private set

    /** Snapshot indikator penyimpanan (diperbarui berkala & setelah operasi media). */
    data class StorageSnapshot(
        val totalBytes: Long,
        val freeBytes: Long,
        val usableBytes: Long,
        val reserveBytes: Long,
        val mediaBytes: Long,
        val perFileLimit: Long,
        val modeAuto: Boolean,
        val lowSpace: Boolean
    )

    private val _storage = MutableStateFlow<StorageSnapshot?>(null)
    val storage: StateFlow<StorageSnapshot?> = _storage

    init {
        backfill()
        refreshStorage()
    }

    /** Segarkan indikator penyimpanan (dipanggil setelah dialog picker ditutup). */
    fun refresh() = refreshStorage()

    fun showCleanupMessage(value: String) {
        cleanupMessage = value
    }

    fun refreshStorage() = viewModelScope.launch(Dispatchers.IO) {
        val settings = container.settingsRepo.getSnapshot()
        val policy = StoragePolicy.fromSettings(
            settings?.mediaMode ?: StoragePolicy.MODE_AUTO,
            settings?.mediaReserveMb ?: StoragePolicy.DEFAULT_RESERVE_MB,
            settings?.mediaHardMaxMb ?: StoragePolicy.DEFAULT_HARD_MAX_MB,
            settings?.mediaManualMaxMb ?: StoragePolicy.DEFAULT_MANUAL_MAX_MB
        )
        _storage.value = StorageSnapshot(
            totalBytes = StoragePolicy.totalBytes(container.appContext),
            freeBytes = StoragePolicy.freeBytes(container.appContext),
            usableBytes = StoragePolicy.usableBytes(container.appContext, policy),
            reserveBytes = StoragePolicy.reserveBytes(policy),
            mediaBytes = container.mediaRepo.observeAllSnapshot().sumOf { it.sizeBytes },
            perFileLimit = StoragePolicy.perFileLimitBytes(container.appContext, policy),
            modeAuto = policy.mode == StoragePolicy.MODE_AUTO,
            lowSpace = StoragePolicy.isSpaceLow(container.appContext, policy)
        )
    }

    private fun currentPolicy(): StoragePolicy.Policy {
        val s = container.settingsRepo
        return runCatching {
            kotlinx.coroutines.runBlocking {
                val settings = s.getSnapshot() ?: return@runBlocking StoragePolicy.Policy()
                StoragePolicy.fromSettings(
                    settings.mediaMode,
                    settings.mediaReserveMb,
                    settings.mediaHardMaxMb,
                    settings.mediaManualMaxMb
                )
            }
        }.getOrDefault(StoragePolicy.Policy())
    }

    /**
     * Mendaftarkan berkas media lama (sebelum ada tabel metadata) ke basis data
     * dan membuang entri **yatim** — baris basis data yang berkasnya sudah tidak
     * ada (mis. dibersihkan sistem) — supaya galeri tidak menampilkan item rusak.
     */
    private fun backfill() = viewModelScope.launch(Dispatchers.IO) {
        val semua = container.mediaRepo.observeAllSnapshot()
        semua.filter { !File(it.path).exists() }.forEach { container.mediaRepo.delete(it) }
        val known = container.mediaRepo.allPaths()
        MediaStorage.mediaDir(container.appContext)
            .listFiles()
            ?.filter { it.isFile && it.absolutePath !in known }
            ?.forEach { file ->
                container.mediaRepo.upsert(
                    MediaItemEntity(
                        path = file.absolutePath,
                        name = file.name,
                        category = detectCategory(file.name),
                        sizeBytes = file.length(),
                        addedAt = file.lastModified()
                    )
                )
            }
    }

    /** Tebak kategori dari nama berkas (backfill media lama). */
    private fun detectCategory(name: String): String {
        val n = name.lowercase()
        return when {
            MediaStorage.isVideo(n) -> MediaCategory.VIDEO
            MediaStorage.isAudio(n) -> MediaCategory.AUDIO
            n.contains("logo") -> MediaCategory.LOGO
            n.contains("background") || n.contains("latar") -> MediaCategory.BACKGROUND
            n.contains("ornamen") || n.contains("dekor") -> MediaCategory.ORNAMEN
            else -> MediaCategory.FOTO
        }
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: String?) {
        category.value = value
    }

    // ------------------------------------------------ pemeriksaan pra-impor

    /** Memeriksa setiap berkas: jenis (isi berkas), kapasitas, ukuran, ruang cadangan. */
    fun precheck(uris: List<Uri>, selectedCategory: String, autoKategori: Boolean = false) {
        importAutoKategori = autoKategori
        // Deteksi membuka aliran berkas & membaca pengaturan basis data — harus
        // di luar thread UI supaya pemilih berkas tidak terasa membeku (dulu
        // seluruh pemeriksaan berjalan di thread utama).
        busy = true
        viewModelScope.launch(Dispatchers.IO) {
            val policy = currentPolicy()
            val limit = StoragePolicy.perFileLimitBytes(container.appContext, policy)
            val usable = StoragePolicy.usableBytes(container.appContext, policy)
            val checked = uris.map { uri ->
                val name = MediaStorage.queryName(container.appContext, uri)
                    ?: uri.lastPathSegment
                    ?: "berkas"
                // Deteksi memakai isi berkas (magic bytes), MIME, lalu nama —
                // supaya berkas dari WhatsApp/Drive yang MIME-nya kosong tetap
                // dikenali dan tidak lagi tersimpan sebagai `.bin`.
                val deteksi = MediaStorage.deteksiCepat(container.appContext, uri)
                val kind = deteksi?.kind
                val size = MediaStorage.querySize(container.appContext, uri)
                // Font punya batas sendiri: tidak ikut batas media besar yang bisa 0.
                val fileLimit = if (kind == MediaDetector.KIND_FONT) {
                    StoragePolicy.fontLimitBytes(container.appContext)
                } else {
                    limit
                }
                val reason = when {
                    deteksi == null ->
                        "Jenis tidak dikenali — bukan foto, video, audio, atau font"
                    fileLimit <= 0 -> "Ruang tidak cukup — cadangan sistem dijaga"
                    size != null && size > fileLimit ->
                        "${StoragePolicy.formatSize(size)} > batas " +
                            StoragePolicy.formatSize(fileLimit)
                    else -> ""
                }
                PrecheckItem(uri, name, kind, size, reason.isBlank(), reason)
            }
            withContext(Dispatchers.Main) {
                busy = false
                if (checked.all { it.ok }) {
                    // Semua lolos — langsung impor.
                    precheck = null
                    importApproved(checked.map { it.uri }, selectedCategory, autoKategori) { _, _ -> }
                } else {
                    precheck = checked
                }
            }
        }
    }

    /** Lanjutkan impor hanya untuk berkas yang lolos pemeriksaan. */
    fun confirmImport(selectedCategory: String) {
        val okUris = precheck?.filter { it.ok }?.map { it.uri } ?: emptyList()
        precheck = null
        if (okUris.isEmpty()) return
        importApproved(okUris, selectedCategory, importAutoKategori) { _, _ -> }
    }

    fun dismissPrecheck() {
        precheck = null
    }

    private fun importApproved(
        uris: List<Uri>,
        selectedCategory: String,
        autoKategori: Boolean,
        onDone: (Int, List<String>) -> Unit
    ) = viewModelScope.launch(Dispatchers.IO) {
        busy = true
        val auto = autoKategori
        val policy = currentPolicy()
        val limit = StoragePolicy.perFileLimitBytes(container.appContext, policy)
        val usable = StoragePolicy.usableBytes(container.appContext, policy)
        var count = 0
        val rejected = mutableListOf<String>()
        uris.forEach { uri ->
            when (val result = MediaStorage.importUriChecked(
                container.appContext, uri, null, limit, usable
            )) {
                is MediaImport.Success -> {
                    val file = File(result.path)
                    val namaAsli = result.namaAsli.ifBlank {
                        MediaStorage.queryName(container.appContext, uri) ?: file.name
                    }
                    container.mediaRepo.upsert(
                        MediaItemEntity(
                            path = result.path,
                            name = namaTampil(namaAsli, result.ekstensi),
                            category = if (auto) {
                                MediaDetector.kategoriUntuk(result.kind)
                            } else {
                                selectedCategory
                            },
                            sizeBytes = result.bytes,
                            addedAt = System.currentTimeMillis()
                        )
                    )
                    count++
                }
                is MediaImport.Rejected -> rejected += result.reason
            }
        }
        busy = false
        refreshStorage()
        withContext(Dispatchers.Main) { onDone(count, rejected) }
    }

    /** Nama tampil: ekstensi disesuaikan dengan jenis yang benar-benar terdeteksi. */
    private fun namaTampil(namaAsli: String, ekstensi: String): String {
        val bersih = namaAsli.trim().ifBlank { "berkas" }
        if (ekstensi.isBlank()) return bersih
        val ext = MediaDetector.ekstensiDari(bersih)
        return if (ext.equals(ekstensi, ignoreCase = true)) {
            bersih
        } else {
            bersih.substringBeforeLast('.', bersih) + "." + ekstensi
        }
    }

    /**
     * Merapikan media lama yang tersimpan dengan ekstensi salah (mis. `.bin`
     * karena MIME pemilih berkas tidak dikenal). Isi berkas dibaca, lalu berkas
     * diganti nama sesuai ekstensi yang benar agar bisa dipratinjau/diputar.
     */
    fun repairExtensions() = viewModelScope.launch(Dispatchers.IO) {
        busy = true
        val daftar = container.mediaRepo.observeAllSnapshot()
        var diperbaiki = 0
        var tidakDikenal = 0
        var gagal = 0
        daftar.forEach { item ->
            val file = File(item.path)
            if (!file.exists() || MediaDetector.ekstensiDikenal(item.path)) return@forEach
            val deteksi = MediaStorage.deteksiBerkas(file)
            if (deteksi == null) {
                tidakDikenal++
                return@forEach
            }
            val baru = File(file.parentFile, MediaStorage.namaSimpan(deteksi.kind, deteksi.ekstensi))
            if (file.renameTo(baru)) {
                container.mediaRepo.upsert(
                    item.copy(path = baru.absolutePath, name = namaTampil(item.name, deteksi.ekstensi))
                )
                diperbaiki++
            } else {
                gagal++
            }
        }
        busy = false
        refreshStorage()
        val pesan = buildString {
            append("Perapian jenis berkas selesai: $diperbaiki diperbaiki")
            if (tidakDikenal > 0) append(", $tidakDikenal tidak dikenali")
            if (gagal > 0) append(", $gagal gagal diganti nama")
            append(".")
            if (diperbaiki == 0 && tidakDikenal == 0 && gagal == 0) {
                append(" Semua media sudah memiliki ekstensi yang benar.")
            }
        }
        withContext(Dispatchers.Main) { repairMessage = pesan }
    }

    fun dismissRepairMessage() {
        repairMessage = null
    }

    // ---------------------------------------------------- proteksi & pembersihan

    /** Seluruh path media yang masih dipakai slide/objek/logo acara/brand. */
    suspend fun usedPaths(): Set<String> {
        val used = mutableSetOf<String>()
        container.eventRepo.getAllSnapshot().forEach { event ->
            if (event.logoPath.isNotBlank()) used += event.logoPath
            container.slideRepo.getByEvent(event.id).forEach { slide ->
                if (slide.imagePath.isNotBlank()) used += slide.imagePath
                if (slide.mediaPath.isNotBlank()) used += slide.mediaPath
                if (slide.fontPath.isNotBlank()) used += slide.fontPath
                ObjectCodec.decode(slide.objectsJson).forEach { obj ->
                    if (obj.imagePath.isNotBlank()) used += obj.imagePath
                }
            }
        }
        container.settingsRepo.getSnapshot()?.let { settings ->
            if (settings.brandLogoPath.isNotBlank()) used += settings.brandLogoPath
        }
        return used
    }

    fun delete(item: MediaItemEntity, onResult: (Boolean) -> Unit) =
        viewModelScope.launch(Dispatchers.IO) {
            val used = usedPaths()
            if (item.path in used) {
                withContext(Dispatchers.Main) {
                    blockedDeleteMessage = "Media \"${item.name}\" masih dipakai slide/acara/brand " +
                        "— hapus atau ganti pemakaiannya terlebih dahulu."
                }
                onResult(false)
            } else {
                val file = File(item.path)
                // Baris basis data hanya dihapus bila berkas benar-benar hilang;
                // kalau gagal (masih dipakai aplikasi lain), jangan tinggalkan
                // entri tanpa berkas yang akan muncul lagi sebagai item rusak.
                val hilang = !file.exists() || file.delete()
                if (hilang) {
                    container.mediaRepo.delete(item)
                    withContext(Dispatchers.Main) { onResult(true) }
                } else {
                    withContext(Dispatchers.Main) {
                        blockedDeleteMessage = "Berkas \"${item.name}\" gagal dihapus — " +
                            "mungkin masih dipakai aplikasi lain. Coba lagi sebentar lagi."
                        onResult(false)
                    }
                }
            }
        }

    fun dismissBlockedDelete() {
        blockedDeleteMessage = null
    }

    // ------------------------------------------------ pembersihan tak terpakai

    /** Menghitung media yang tidak dipakai (jumlah & ukuran) untuk konfirmasi. */
    fun computeUnused(onResult: (Int, Long) -> Unit) = viewModelScope.launch(Dispatchers.IO) {
        val used = usedPaths()
        val all = container.mediaRepo.observeAllSnapshot()
        val target = all.filter { it.path !in used }
        withContext(Dispatchers.Main) { onResult(target.size, target.sumOf { it.sizeBytes }) }
    }

    fun requestCleanup(count: Int, bytes: Long) {
        cleanupConfirm = count to bytes
        cleanupMessage = null
    }

    fun confirmCleanup() {
        val target = cleanupConfirm
        cleanupConfirm = null
        if (target == null || target.first == 0) return
        viewModelScope.launch(Dispatchers.IO) {
            busy = true
            val used = usedPaths()
            val all = container.mediaRepo.observeAllSnapshot()
            // Iterasi 77: keputusan "tidak terpakai" dipindah ke domain/MediaUsage
            // agar bisa diuji unit tanpa basis data maupun coroutine.
            val kandidat = MediaUsage.tidakTerpakai(used, all.map { it.path }).toSet()
            val list = all.filter { it.path in kandidat }
            var bytes = 0L
            var gagal = 0
            list.forEach { item ->
                val file = File(item.path)
                if (!file.exists() || file.delete()) {
                    bytes += item.sizeBytes
                    container.mediaRepo.delete(item)
                } else {
                    gagal++
                }
            }
            busy = false
            refreshStorage()
            val sukses = list.size - gagal
            withContext(Dispatchers.Main) {
                cleanupMessage = "$sukses berkas dihapus " +
                    "(${StoragePolicy.formatSize(bytes)} dibebaskan)" +
                    (if (gagal > 0) ", $gagal gagal dihapus (masih dipakai)." else ".")
            }
        }
    }

    fun dismissCleanup() {
        cleanupConfirm = null
    }

    // ------------------------------------------------------------ manajemen berkas

    /** Ganti nama tampilan berkas media (metadata). */
    fun rename(item: MediaItemEntity, newName: String) = viewModelScope.launch(Dispatchers.IO) {
        val clean = newName.trim()
        if (clean.isBlank()) return@launch
        // Jaga ekstensi agar nama tampil tetap menunjukkan jenis berkas yang benar.
        val ext = MediaDetector.ekstensiDari(item.path) ?: MediaDetector.ekstensiDari(item.name)
        val nama = if (MediaDetector.ekstensiDari(clean) != null || ext == null) {
            clean
        } else {
            "$clean.$ext"
        }
        container.mediaRepo.upsert(item.copy(name = nama))
    }

    /** Duplikat berkas media (salinan berkas + metadata baru) dengan batas adaptif. */
    fun duplicate(item: MediaItemEntity) = viewModelScope.launch(Dispatchers.IO) {
        val policy = currentPolicy()
        val usable = StoragePolicy.usableBytes(container.appContext, policy)
        if (item.sizeBytes > usable) return@launch
        val src = File(item.path)
        if (!src.exists()) {
            withContext(Dispatchers.Main) {
                blockedDeleteMessage = "Berkas \"${item.name}\" sudah tidak ada di penyimpanan."
            }
            return@launch
        }
        // Salinan memakai ekstensi hasil deteksi: nama asli bisa saja tanpa
        // ekstensi atau berekstensi salah (mis. .bin dari versi lama).
        val ext = MediaDetector.ekstensiDari(item.path)
            ?: MediaStorage.deteksiBerkas(src)?.ekstensi
            ?: "bin"
        val dasar = item.name.substringBeforeLast('.', item.name).ifBlank { "media" }
        val dst = File(
            MediaStorage.mediaDir(container.appContext),
            MediaStorage.namaSimpan("salinan", ext)
        )
        src.copyTo(dst, overwrite = true)
        container.mediaRepo.upsert(
            MediaItemEntity(
                path = dst.absolutePath,
                name = "$dasar (salinan).$ext",
                category = item.category,
                sizeBytes = dst.length(),
                addedAt = System.currentTimeMillis()
            )
        )
    }
}
