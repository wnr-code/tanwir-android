package com.tanwir.majelisdisplay.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.EventStatus
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class EventFilter(val label: String) {
    SEMUA("Semua"),
    DRAFT("Draft"),
    SIAP("Siap Tayang"),
    SELESAI("Selesai"),
    ARSIP("Arsip")
}

data class DashboardUiState(
    val events: List<EventEntity> = emptyList(),
    val lastEvent: EventEntity? = null,
    val filter: EventFilter = EventFilter.SEMUA
)

class DashboardViewModel(private val container: AppContainer) : ViewModel() {

    private val filter = MutableStateFlow(EventFilter.SEMUA)

    val settings: StateFlow<SettingsEntity?> = container.settingsRepo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val uiState: StateFlow<DashboardUiState> = combine(
        container.eventRepo.observeAll(),
        filter,
        settings
    ) { events, f, s ->
        val filtered = when (f) {
            EventFilter.SEMUA -> events.filter { !it.archived }
            EventFilter.DRAFT -> events.filter { !it.archived && it.status == EventStatus.DRAFT }
            EventFilter.SIAP -> events.filter { !it.archived && it.status == EventStatus.SIAP }
            EventFilter.SELESAI -> events.filter { !it.archived && it.status == EventStatus.SELESAI }
            EventFilter.ARSIP -> events.filter { it.archived }
        }
        val last = s?.lastEventId?.takeIf { it > 0 }
            ?.let { id -> events.firstOrNull { it.id == id && !it.archived } }
        DashboardUiState(events = filtered, lastEvent = last, filter = f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setFilter(f: EventFilter) {
        filter.value = f
    }

    fun deleteEvent(event: EventEntity) = viewModelScope.launch {
        container.eventOps.deleteCascade(event)
    }

    fun duplicateEvent(event: EventEntity) = viewModelScope.launch {
        container.eventOps.duplicate(event)
    }

    fun setArchived(event: EventEntity, archived: Boolean) = viewModelScope.launch {
        container.eventRepo.setArchived(event.id, archived)
    }

    fun markDone(event: EventEntity) = viewModelScope.launch {
        container.eventRepo.setStatus(event.id, EventStatus.SELESAI)
    }
}
