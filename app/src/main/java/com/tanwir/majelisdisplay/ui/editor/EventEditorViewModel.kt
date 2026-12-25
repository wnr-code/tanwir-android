package com.tanwir.majelisdisplay.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.EventStatus
import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.domain.TemplateApplier
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class EventFormState(
    val id: Long = 0,
    val name: String = "",
    val dateTimeMillis: Long = defaultDateTime(),
    val location: String = "",
    val organizer: String = "",
    val logoPath: String = "",
    val templateId: String = "islamic-emerald",
    val isNew: Boolean = true
) {
    companion object {
        fun defaultDateTime(): Long = LocalDate.now()
            .plusDays(1)
            .atTime(19, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}

class EventEditorViewModel(
    private val container: AppContainer,
    private val eventId: Long,
    private val presetTemplateId: String = ""
) : ViewModel() {

    var form by mutableStateOf(EventFormState())
        private set

    val templates: StateFlow<List<EventTemplateEntity>> = container.templateRepo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var saving by mutableStateOf(false)
        private set

    init {
        if (eventId > 0) {
            viewModelScope.launch {
                container.eventRepo.get(eventId)?.let { e ->
                    form = EventFormState(
                        id = e.id,
                        name = e.name,
                        dateTimeMillis = e.dateTimeEpochMillis,
                        location = e.location,
                        organizer = e.organizer,
                        logoPath = e.logoPath,
                        templateId = e.templateId,
                        isNew = false
                    )
                }
            }
        } else {
            // Acara baru dari Live Studio: template sudah dipilih otomatis.
            if (presetTemplateId.isNotBlank()) {
                form = form.copy(templateId = presetTemplateId)
            }
            // Isi otomatis dari Brand Kit bila tersedia.
            viewModelScope.launch {
                val brand = container.settingsRepo.getSnapshot() ?: return@launch
                if (brand.brandName.isNotBlank() && form.organizer.isBlank()) {
                    form = form.copy(organizer = brand.brandName)
                }
                if (brand.brandLogoPath.isNotBlank() && form.logoPath.isBlank()) {
                    form = form.copy(logoPath = brand.brandLogoPath)
                }
            }
        }
    }

    fun update(transform: (EventFormState) -> EventFormState) {
        form = transform(form)
    }

    fun setLogo(path: String?) {
        form = form.copy(logoPath = path ?: "")
    }

    fun decodePalette(template: EventTemplateEntity) =
        container.templateRepo.decodePalette(template)

    fun save(asDraft: Boolean, onSaved: (Long) -> Unit) {
        if (form.name.isBlank() || saving) return
        viewModelScope.launch {
            saving = true
            val now = System.currentTimeMillis()
            val status = if (asDraft) EventStatus.DRAFT else EventStatus.SIAP
            val entity = EventEntity(
                id = form.id,
                name = form.name.trim(),
                dateTimeEpochMillis = form.dateTimeMillis,
                location = form.location.trim(),
                organizer = form.organizer.trim(),
                logoPath = form.logoPath,
                templateId = form.templateId,
                status = status,
                archived = false,
                createdAt = now,
                updatedAt = now
            )
            val savedId = container.eventRepo.save(entity)
            if (form.id == 0L) {
                // Terapkan template: buat agenda & slide bawaan.
                val template = container.templateRepo.get(form.templateId)
                if (template != null) {
                    TemplateApplier.agendaOf(container.templateRepo, template, savedId)
                        .forEach { container.agendaRepo.upsert(it) }
                    TemplateApplier.slidesOf(container.templateRepo, template, savedId)
                        .forEach { container.slideRepo.save(it) }
                }
                container.runningTextRepo.ensureConfig(savedId)
            }
            saving = false
            onSaved(savedId)
        }
    }
}
