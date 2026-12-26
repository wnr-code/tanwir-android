package com.tanwir.majelisdisplay.ui.dashboard

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.EventStatus
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.data.repository.EventBackup
import com.tanwir.majelisdisplay.ui.onboarding.SetupProgress
import com.tanwir.majelisdisplay.ui.onboarding.SetupStep
import com.tanwir.majelisdisplay.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString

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
    private val query = MutableStateFlow("")

    val searchQuery: StateFlow<String> = query

    // ---- progres panduan memulai (dihitung dari data nyata) ----
    var setupSteps by mutableStateOf<List<SetupStep>>(emptyList())
        private set
    var setupExpanded by mutableStateOf(false)
        private set
    var setupDismissed by mutableStateOf(SetupProgress.isDismissed(container.appContext))
        private set

    init {
        refreshSetup()
    }

    fun refreshSetup() = viewModelScope.launch(Dispatchers.IO) {
        setupSteps = SetupProgress.compute(container)
        setupDismissed = SetupProgress.isDismissed(container.appContext)
    }

    fun toggleSetupExpanded() {
        setupExpanded = !setupExpanded
    }

    fun dismissSetup() {
        SetupProgress.markDismissed(container.appContext)
        setupDismissed = true
    }

    val settings: StateFlow<SettingsEntity?> = container.settingsRepo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val uiState: StateFlow<DashboardUiState> = combine(
        container.eventRepo.observeAll(),
        filter,
        settings,
        query
    ) { events, f, s, q ->
        val filtered = when (f) {
            EventFilter.SEMUA -> events.filter { !it.archived }
            EventFilter.DRAFT -> events.filter { !it.archived && it.status == EventStatus.DRAFT }
            EventFilter.SIAP -> events.filter { !it.archived && it.status == EventStatus.SIAP }
            EventFilter.SELESAI -> events.filter { !it.archived && it.status == EventStatus.SELESAI }
            EventFilter.ARSIP -> events.filter { it.archived }
        }
        val searched = if (q.isBlank()) filtered else filtered.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.location.contains(q, ignoreCase = true) ||
                it.organizer.contains(q, ignoreCase = true)
        }
        val last = s?.lastEventId?.takeIf { it > 0 }
            ?.let { id -> events.firstOrNull { it.id == id && !it.archived } }
        DashboardUiState(events = searched, lastEvent = last, filter = f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setSearch(value: String) {
        query.value = value
    }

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

    /**
     * Impor acara dari berkas JSON hasil ekspor (backup & restore lokal).
     */
    fun importFromUri(uri: Uri, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val ok = runCatching {
            val text = withContext(Dispatchers.IO) {
                container.appContext.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
            } ?: error("berkas kosong")
            val backup = container.json.decodeFromString<EventBackup>(text)
            container.eventOps.import(backup)
            true
        }.getOrDefault(false)
        onResult(ok)
    }
}
