package com.tanwir.majelisdisplay.ui.editor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.domain.TemplatePreview
import com.tanwir.majelisdisplay.domain.toColor
import com.tanwir.majelisdisplay.ui.common.InfoHint
import com.tanwir.majelisdisplay.ui.common.PrimaryButton
import com.tanwir.majelisdisplay.ui.common.SlidePreviewBox
import kotlinx.coroutines.delay

/**
 * Galeri template berbentuk bottom sheet: kategori di atas, kartu template dengan
 * **pratinjau hidup** (slide berganti otomatis & tombol putar), lalu aksi
 * "Gunakan template". Semua pratinjau memakai mesin render yang sama dengan
 * layar presentasi, jadi tampilannya identik saat acara berjalan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateGallerySheet(
    templates: List<EventTemplateEntity>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = remember(templates) {
        listOf("Semua") + templates.map { it.category }.distinct().sorted()
    }
    var category by remember { mutableStateOf("Semua") }
    var previewId by remember {
        mutableStateOf(
            selectedId.ifBlank { templates.firstOrNull()?.id.orEmpty() }
        )
    }
    var slideIndex by remember(previewId) { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(true) }

    val visible = remember(templates, category) {
        if (category == "Semua") templates else templates.filter { it.category == category }
    }
    val previewTemplate = templates.firstOrNull { it.id == previewId } ?: visible.firstOrNull()
    val previewSlides = remember(previewTemplate?.id) {
        previewTemplate?.let { TemplatePreview.previewSlides(it) }.orEmpty()
    }

    // Pratinjau hidup: slide berganti otomatis seperti saat presentasi.
    LaunchedEffect(previewTemplate?.id, autoPlay, previewSlides.size) {
        if (!autoPlay || previewSlides.size <= 1) return@LaunchedEffect
        while (true) {
            delay(2600)
            slideIndex = (slideIndex + 1) % previewSlides.size
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(
                "Galeri Template Acara",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            InfoHint(
                "Pilih template untuk mengisi agenda & slide awal secara otomatis. " +
                    "Pratinjau di bawah memakai tampilan asli layar presentasi."
            )
            Spacer(Modifier.height(10.dp))

            // Pratinjau besar + kontrol putar.
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            ) {
                if (previewSlides.isNotEmpty()) {
                    AnimatedContent(
                        targetState = (previewTemplate?.id ?: "") + "#" + slideIndex,
                        transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(180)) },
                        label = "templatePreview"
                    ) { key ->
                        val index = key.substringAfterLast('#').toIntOrNull() ?: 0
                        val slide = previewSlides[index.coerceIn(0, previewSlides.lastIndex)]
                        SlidePreviewBox(slide = slide, modifier = Modifier.fillMaxWidth())
                    }
                    Row(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
                            .clickable { autoPlay = !autoPlay }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.PlayCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (autoPlay) "Pratinjau hidup" else "Pratinjau berhenti",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    if (previewSlides.size > 1) {
                        Text(
                            "${(slideIndex % previewSlides.size) + 1}/${previewSlides.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        Text("Template ini tidak punya slide contoh.")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Kategori.
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it }) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(visible, key = { it.id }) { template ->
                    TemplateRowCard(
                        template = template,
                        selected = template.id == selectedId,
                        previewing = template.id == previewTemplate?.id,
                        onPreview = { previewId = template.id; slideIndex = 0 },
                        onSelect = { onSelect(template.id); previewId = template.id }
                    )
                }
            }

            PrimaryButton(
                text = if (selectedId.isBlank()) "Gunakan template" else
                    "Gunakan ${templates.firstOrNull { it.id == selectedId }?.name ?: "template"}",
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedId.isNotBlank(),
                onClick = onDismiss
            )
            TextButton(
                onClick = { onSelect(""); onDismiss() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tanpa template (mulai kosong)") }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TemplateRowCard(
    template: EventTemplateEntity,
    selected: Boolean,
    previewing: Boolean,
    onPreview: () -> Unit,
    onSelect: () -> Unit
) {
    val palette = remember(template.id) { TemplatePreview.paletteOf(template) }
    val slides = remember(template.id) { TemplatePreview.previewSlides(template) }
    val agendaCount = remember(template.id) { TemplatePreview.agendaOf(template).size }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
        colors = CardDefaults.cardColors(
            containerColor = if (previewing) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(138.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.bg1.toColor())
            ) {
                slides.firstOrNull()?.let { slide ->
                    SlideCanvasInline(slide)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    template.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    template.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ColorDot(palette.bg1)
                    ColorDot(palette.bg2)
                    ColorDot(palette.accent)
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "${slides.size} slide • ${agendaCount} agenda",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            if (template.id == selectedId) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Terpilih",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                TextButton(onClick = onSelect) { Text("Pakai") }
            }
        }
    }
}

@Composable
private fun SlideCanvasInline(slide: com.tanwir.majelisdisplay.data.local.entity.SlideEntity) {
    SlidePreviewBox(slide = slide, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun ColorDot(hex: String) {
    Box(
        Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(50))
            .background(hex.toColor())
    )
}
