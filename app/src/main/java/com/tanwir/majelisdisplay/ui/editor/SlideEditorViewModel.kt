package com.tanwir.majelisdisplay.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import com.tanwir.majelisdisplay.di.AppContainer
import kotlinx.coroutines.launch

class SlideEditorViewModel(
    private val container: AppContainer,
    private val slideId: Long
) : ViewModel() {

    suspend fun load(): SlideEntity? = container.slideRepo.get(slideId)

    fun save(slide: SlideEntity?) {
        slide ?: return
        viewModelScope.launch { container.slideRepo.save(slide) }
    }
}
