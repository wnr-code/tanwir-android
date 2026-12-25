package com.tanwir.majelisdisplay.ui.media

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.MediaCategory
import com.tanwir.majelisdisplay.data.local.entity.MediaItemEntity
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.domain.ObjectCodec
import com.tanwir.majelisdisplay.util.MediaImport
import com.tanwir.majelisdisplay.util.MediaStorage
import com.tanwir.majelisdisplay.util.StoragePolicy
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

    /** Mendaftarkan berkas media lama (sebelum ada tabel metadata) ke basis data. */
    private fun backfill() = viewModelScope.launch(Dispatchers.IO) {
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

    /** Memeriksa setiap berkas: kapasitas, ukuran, ruang cadangan, perkiraan sisa. */
    fun precheck(uris: List<Uri>, selectedCategory: String) {
        val policy = currentPolicy()
        val limit = StoragePolicy.perFileLimitBytes(container.appContext, policy)
        val usable = StoragePolicy.usableBytes(container.appContext, policy)
        val checked = uris.map { uri ->
            val name = MediaStorage.queryName(container.appContext, uri) ?: uri.lastPathSegment ?: "berkas"
            val mime = container.appContext.contentResolver.getType(uri)
            val kind = MediaStorage.kindOf(mime, name)
            val size = MediaStorage.querySize(container.appContext, uri)
            // Font punya batas sendiri: tidak ikut batas media besar yang bisa 0.
            val fileLimit = if (kind == "font") {
                StoragePolicy.fontLimitBytes(container.appContext)
            } else {
                limit
            }
            val reason = when {
                kind == null -> "Jenis tidak didukung (${mime ?: "?"})"
                fileLimit <= 0 -> "Ruang tidak cukup — cadangan sistem dijaga"
                size != null && size > fileLimit ->
                    "${StoragePolicy.formatSize(size)} > batas ${StoragePolicy.formatSize(fileLimit)}"
                else -> ""
            }
            PrecheckItem(uri, name, kind, size, reason.isBlank(), reason)
        }
        if (checked.all { it.ok }) {
            // Semua lolos — langsung impor.
            precheck = null
            importApproved(checked.map { it.uri }, selectedCategory) { _, _ -> }
        } else {
            precheck = checked
        }
    }

    /** Lanjutkan impor hanya untuk berkas yang lolos pemeriksaan. */
    fun confirmImport(selectedCategory: String) {
        val okUris = precheck?.filter { it.ok }?.map { it.uri } ?: emptyList()
        precheck = null
        if (okUris.isEmpty()) return
        importApproved(okUris, selectedCategory) { _, _ -> }
    }

    fun dismissPrecheck() {
        precheck = null
    }

    private fun importApproved(
        uris: List<Uri>,
        selectedCategory: String,
        onDone: (Int, List<String>) -> Unit
    ) = viewModelScope.launch(Dispatchers.IO) {
        busy = true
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
                    container.mediaRepo.upsert(
                        MediaItemEntity(
                            path = result.path,
                            name = MediaStorage.queryName(container.appContext, uri) ?: file.name,
                            category = selectedCategory,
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
                File(item.path).delete()
                container.mediaRepo.delete(item)
                withContext(Dispatchers.Main) { onResult(true) }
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
            val list = all.filter { it.path !in used }
            var bytes = 0L
            list.forEach { item ->
                val file = File(item.path)
                bytes += file.length()
                file.delete()
                container.mediaRepo.delete(item)
            }
            busy = false
            refreshStorage()
            withContext(Dispatchers.Main) {
                cleanupMessage = "${list.size} berkas dihapus (${StoragePolicy.formatSize(bytes)} dibebaskan)."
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
        container.mediaRepo.upsert(item.copy(name = clean))
    }

    /** Duplikat berkas media (salinan berkas + metadata baru) dengan batas adaptif. */
    fun duplicate(item: MediaItemEntity) = viewModelScope.launch(Dispatchers.IO) {
        val policy = currentPolicy()
        val usable = StoragePolicy.usableBytes(container.appContext, policy)
        if (item.sizeBytes > usable) return@launch
        val src = File(item.path)
        if (!src.exists()) return@launch
        val dst = File(
            MediaStorage.mediaDir(container.appContext),
            "salinan_${System.currentTimeMillis()}.${src.extension}"
        )
        src.copyTo(dst, overwrite = true)
        container.mediaRepo.upsert(
            MediaItemEntity(
                path = dst.absolutePath,
                name = dst.name,
                category = item.category,
                sizeBytes = dst.length(),
                addedAt = System.currentTimeMillis()
            )
        )
    }
}
