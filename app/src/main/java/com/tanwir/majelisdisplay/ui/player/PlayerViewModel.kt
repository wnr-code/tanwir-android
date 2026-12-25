package com.tanwir.majelisdisplay.ui.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.AgendaItemEntity
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextConfigEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextMessageEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import com.tanwir.majelisdisplay.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val container: AppContainer,
    val eventId: Long
) : ViewModel() {

    val event: StateFlow<EventEntity?> = container.eventRepo.observeById(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val slides: StateFlow<List<SlideEntity>> = container.slideRepo.observeByEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val agenda: StateFlow<List<AgendaItemEntity>> = container.agendaRepo.observeByEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val runningConfig: StateFlow<RunningTextConfigEntity> =
        container.runningTextRepo.observeConfig(eventId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                RunningTextConfigEntity(eventId = eventId)
            )

    val messages: StateFlow<List<RunningTextMessageEntity>> =
        container.runningTextRepo.observeMessages(eventId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var index by mutableIntStateOf(0)
        private set
    var autoMode by mutableStateOf(false)
        private set
    var blackScreen by mutableStateOf(false)
    var emergencyText by mutableStateOf<String?>(null)
    var controlsVisible by mutableStateOf(true)
    var filmstripVisible by mutableStateOf(true)
    var clockVisible by mutableStateOf(true)
    var runningVisible by mutableStateOf(true)

    init {
        viewModelScope.launch {
            runningVisible = container.runningTextRepo.getConfigOrDefault(eventId).visible
        }
    }

    fun next() {
        val last = slides.value.lastIndex
        if (last < 0) return
        if (index < last) index++ else autoMode = false
    }

    fun prev() {
        if (index > 0) index--
    }

    fun jump(target: Int) {
        val last = slides.value.lastIndex
        if (last < 0) return
        index = target.coerceIn(0, last)
    }

    fun toggleAuto() {
        autoMode = !autoMode
    }
}
