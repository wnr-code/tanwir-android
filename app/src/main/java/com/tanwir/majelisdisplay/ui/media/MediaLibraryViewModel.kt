package com.tanwir.majelisdisplay.ui.media

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.MediaCategory
import com.tanwir.majelisdisplay.data.local.entity.MediaItemEntity
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.util.MediaStorage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Media Library: metadata di basis data, berkas di penyimpanan internal.
 * Mendukung gambar, video, dan audio (Tahap 3) + kategori + pencarian.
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

    init {
        backfill()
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

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: String?) {
        category.value = value
    }

    fun import(uris: List<Uri>, selectedCategory: String, onDone: (Int) -> Unit = {}) =
        viewModelScope.launch(Dispatchers.IO) {
            var count = 0
            uris.forEach { uri ->
                val path = MediaStorage.importUri(container.appContext, uri) ?: return@forEach
                val file = File(path)
                container.mediaRepo.upsert(
                    MediaItemEntity(
                        path = path,
                        name = file.name,
                        category = selectedCategory,
                        sizeBytes = file.length(),
                        addedAt = System.currentTimeMillis()
                    )
                )
                count++
            }
            withContext(Dispatchers.Main) { onDone(count) }
        }

    fun delete(item: MediaItemEntity) = viewModelScope.launch(Dispatchers.IO) {
        File(item.path).delete()
        container.mediaRepo.delete(item)
    }

    /** Ganti nama tampilan berkas media (metadata). */
    fun rename(item: MediaItemEntity, newName: String) = viewModelScope.launch(Dispatchers.IO) {
        val clean = newName.trim()
        if (clean.isBlank()) return@launch
        container.mediaRepo.upsert(item.copy(name = clean))
    }

    /** Duplikat berkas media (salinan berkas + metadata baru). */
    fun duplicate(item: MediaItemEntity) = viewModelScope.launch(Dispatchers.IO) {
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

/** Kategori awal ditebak dari nama berkas; pengguna dapat mengubahnya saat impor. */
fun detectCategory(fileName: String): String {
    val lower = fileName.lowercase()
    return when {
        MediaStorage.isVideo(lower) -> MediaCategory.VIDEO
        MediaStorage.isAudio(lower) -> MediaCategory.AUDIO
        "logo" in lower -> MediaCategory.LOGO
        "latar" in lower || "background" in lower || "bg" in lower -> MediaCategory.BACKGROUND
        "ornamen" in lower || "ornament" in lower -> MediaCategory.ORNAMEN
        else -> MediaCategory.FOTO
    }
}
