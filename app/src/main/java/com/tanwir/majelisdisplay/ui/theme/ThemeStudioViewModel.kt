package com.tanwir.majelisdisplay.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeStudioViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<SettingsEntity?> = container.settingsRepo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setTheme(id: String) = viewModelScope.launch { container.settingsRepo.setTheme(id) }
    fun setDarkMode(mode: String) = viewModelScope.launch { container.settingsRepo.setDarkMode(mode) }
    fun setRadius(value: Int) = viewModelScope.launch { container.settingsRepo.setRadiusOverride(value) }
    fun setDepth(value: Int) = viewModelScope.launch { container.settingsRepo.setDepthOverride(value) }
}
