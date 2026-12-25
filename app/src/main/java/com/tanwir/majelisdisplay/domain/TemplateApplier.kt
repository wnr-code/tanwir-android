package com.tanwir.majelisdisplay.domain

import com.tanwir.majelisdisplay.data.local.entity.AgendaItemEntity
import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import com.tanwir.majelisdisplay.data.repository.TemplateRepository

/**
 * Mengubah isi sebuah template menjadi agenda & slide milik sebuah acara.
 */
object TemplateApplier {

    fun agendaOf(
        repo: TemplateRepository,
        template: EventTemplateEntity,
        eventId: Long
    ): List<AgendaItemEntity> =
        repo.decodeAgenda(template).mapIndexed { index, item ->
            AgendaItemEntity(
                eventId = eventId,
                title = item.title,
                officer = item.officer,
                durationMinutes = item.durationMinutes,
                orderIndex = index
            )
        }

    fun slidesOf(
        repo: TemplateRepository,
        template: EventTemplateEntity,
        eventId: Long
    ): List<SlideEntity> {
        val palette = repo.decodePalette(template)
        return repo.decodeSlides(template).mapIndexed { index, slide ->
            SlideEntity(
                eventId = eventId,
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
}
