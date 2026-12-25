package com.tanwir.majelisdisplay.domain

import com.tanwir.majelisdisplay.data.local.entity.AgendaItemEntity
import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * Membaca isi template langsung dari entitas (tanpa akses basis data) agar galeri
 * template bisa menampilkan **pratinjau hidup** — persis seperti yang akan tampil
 * di layar lebar setelah template dipakai.
 */
object TemplatePreview {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun paletteOf(template: EventTemplateEntity): PaletteSpec =
        runCatching { json.decodeFromString<PaletteSpec>(template.paletteJson) }
            .getOrElse { PaletteSpec("#0A1712", "#123C2C", "#34B27B", "#F1F7F3", "#05231A", "#A3C0B2") }

    fun slidesOf(template: EventTemplateEntity): List<TemplateSlide> =
        runCatching { json.decodeFromString<List<TemplateSlide>>(template.slidesJson) }
            .getOrElse { emptyList() }

    fun agendaOf(template: EventTemplateEntity): List<TemplateAgendaItem> =
        runCatching { json.decodeFromString<List<TemplateAgendaItem>>(template.agendaJson) }
            .getOrElse { emptyList() }

    /** Slide contoh (belum tersimpan) untuk digambar di pratinjau. */
    fun previewSlides(template: EventTemplateEntity): List<SlideEntity> {
        val palette = paletteOf(template)
        return slidesOf(template).mapIndexed { index, slide ->
            SlideEntity(
                eventId = 0L,
                orderIndex = index,
                layout = slide.layout,
                title = slide.title,
                subtitle = slide.subtitle,
                arabic = slide.arabic,
                latin = slide.latin,
                translation = slide.translation,
                body = slide.body,
                source = slide.source,
                qrPayload = slide.qrPayload,
                teamA = slide.teamA,
                teamB = slide.teamB,
                scoreA = slide.scoreA,
                scoreB = slide.scoreB,
                quizAnswer = slide.quizAnswer,
                targetEpochMillis = slide.targetEpochMillis,
                bgColor = palette.bg1,
                textColor = palette.onBg,
                accentColor = palette.accent
            )
        }
    }

    fun previewAgenda(template: EventTemplateEntity): List<AgendaItemEntity> =
        agendaOf(template).mapIndexed { index, item ->
            AgendaItemEntity(
                eventId = 0L,
                title = item.title,
                officer = item.officer,
                durationMinutes = item.durationMinutes,
                orderIndex = index
            )
        }
}
