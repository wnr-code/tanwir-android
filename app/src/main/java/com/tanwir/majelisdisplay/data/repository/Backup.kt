package com.tanwir.majelisdisplay.data.repository

import com.tanwir.majelisdisplay.data.local.entity.AgendaItemEntity
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextConfigEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextMessageEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import kotlinx.serialization.Serializable

/**
 * Format cadangan satu acara (ekspor/impor berkas .json).
 * Path media lokal sengaja dikosongkan saat ekspor agar berkas tetap
 * portabel antar perangkat.
 */
@Serializable
data class EventBackup(
    val version: Int = 1,
    val event: EventEntity,
    val agenda: List<AgendaItemEntity> = emptyList(),
    val slides: List<SlideEntity> = emptyList(),
    val runningConfig: RunningTextConfigEntity? = null,
    val messages: List<RunningTextMessageEntity> = emptyList()
)
