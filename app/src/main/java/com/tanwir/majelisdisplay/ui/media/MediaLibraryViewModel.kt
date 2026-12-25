package com.tanwir.majelisdisplay.ui.media

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.util.MediaStorage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Media Library: mengelola gambar/logo yang tersimpan internal aplikasi.
 */
class MediaLibraryViewModel(private val container: AppContainer) : ViewModel() {

    private val _files = MutableStateFlow<List<File>>(emptyList())
    val files: StateFlow<List<File>> = _files

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch(Dispatchers.IO) {
        _files.value = MediaStorage.mediaDir(container.appContext)
            .listFiles()
            ?.filter { it.isFile }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun import(uris: List<Uri>, onDone: (Int) -> Unit = {}) =
        viewModelScope.launch(Dispatchers.IO) {
            var count = 0
            uris.forEach { uri ->
                if (MediaStorage.importUri(container.appContext, uri) != null) count++
            }
            withContext(Dispatchers.Main) { onDone(count) }
            refresh()
        }

    fun delete(file: File) = viewModelScope.launch(Dispatchers.IO) {
        file.delete()
        refresh()
    }
}
