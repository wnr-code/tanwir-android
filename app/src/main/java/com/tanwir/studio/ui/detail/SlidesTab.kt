package com.tanwir.studio.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.data.local.entity.IslamicContentEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.ui.common.ConfirmDialog
import com.tanwir.studio.ui.common.EmptyState
import com.tanwir.studio.ui.common.InfoHint
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.ReorderableList
import com.tanwir.studio.ui.common.SecondaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlidesTab(
    vm: EventDetailViewModel,
    slides: List<SlideEntity>,
    onOpenSlideEditor: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val islamicContent by vm.islamicContent.collectAsStateWithLifecycle()
    var showLayoutPicker by remember { mutableStateOf(false) }
    var showContentPicker by remember { mutableStateOf(false) }
    var deleteSlide by remember { mutableStateOf<SlideEntity?>(null) }

    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(
                "Slide presentasi (${slides.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Tekan lama & geser untuk mengubah urutan",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (slides.isEmpty()) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Rounded.PhotoLibrary,
                    title = "Belum ada slide",
                    subtitle = "Buat slide baru atau sisipkan dari Pustaka Islami."
                )
            }
        } else {
            ReorderableList(
                items = slides,
                keyOf = { it.id },
                onMove = { from, to -> vm.moveSlide(from, to) },
                modifier = Modifier.weight(1f)
            ) { index, slide ->
                SlideRow(
                    slide = slide,
                    index = index,
                    total = slides.size,
                    onEdit = { onOpenSlideEditor(slide.id, slide.layout) },
                    onDuplicate = { vm.duplicateSlide(slide) },
                    onDelete = { deleteSlide = slide },
                    onMoveUp = { vm.moveSlide(index, index - 1) },
                    onMoveDown = { vm.moveSlide(index, index + 1) }
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
        ) {
            PrimaryButton(
                text = "Slide Baru",
                onClick = { showLayoutPicker = true },
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = "Pustaka Islami",
                onClick = { showContentPicker = true },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showLayoutPicker) {
        ModalBottomSheet(
            onDismissRequest = { showLayoutPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(
                    "Tambah Slide",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                InfoHint(
                    "Setiap tata letak punya mesin render sendiri. Slide baru langsung " +
                        "mengikuti warna & font acara, lalu bisa diubah di editor."
                )
                Spacer(Modifier.height(12.dp))
                val options = listOf(
                    Triple(Icons.Filled.Title, "Judul / Opening", "Sampul acara, terima kasih"),
                    Triple(Icons.AutoMirrored.Filled.Notes, "Teks", "Pengumuman, materi, poin acara"),
                    Triple(Icons.Filled.Translate, "Arab + Latin", "Ayat, doa, shalawat, terjemahan"),
                    Triple(Icons.Filled.FormatQuote, "Kutipan", "Hadis, kutipan ulama"),
                    Triple(Icons.Rounded.Image, "Gambar", "Foto, poster, logo dengan keterangan"),
                    Triple(Icons.Filled.Slideshow, "Siaran (Lower Third)", "Topik & pembicara ala berita TV"),
                    Triple(Icons.Filled.Dashboard, "Objek Bebas", "Teks & gambar bebas: geser, rotasi, lapisan"),
                    Triple(Icons.Filled.QrCode2, "QR Siaran", "QR menuju YouTube, Zoom, atau grup"),
                    Triple(Icons.Filled.Timer, "Hitung Mundur", "Hitung mundur acara atau babak lomba"),
                    Triple(Icons.Filled.Scoreboard, "Papan Skor", "Skor dua tim untuk game show"),
                    Triple(Icons.Filled.Quiz, "Kuis", "Pertanyaan + 4 pilihan jawaban")
                )
                val layouts = listOf(
                    SlideLayout.TITLE, SlideLayout.TEXT, SlideLayout.ARABIC, SlideLayout.QUOTE,
                    SlideLayout.IMAGE, SlideLayout.BROADCAST, SlideLayout.OBJECT,
                    SlideLayout.QR, SlideLayout.COUNTDOWN, SlideLayout.SCOREBOARD, SlideLayout.QUIZ
                )
                options.chunked(2).forEachIndexed { rowIndex, rowItems ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEachIndexed { colIndex, (icon, title, subtitle) ->
                            val index = rowIndex * 2 + colIndex
                            LayoutCard(
                                icon = icon,
                                title = title,
                                subtitle = subtitle,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showLayoutPicker = false
                                    val layout = layouts[index]
                                    vm.addSlide(layout) { id -> onOpenSlideEditor(id, layout) }
                                }
                            )
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { showLayoutPicker = false },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Tutup") }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showContentPicker) {
        var contentQuery by remember { mutableStateOf("") }
        val filteredContent = if (contentQuery.isBlank()) islamicContent else islamicContent.filter {
            it.title.contains(contentQuery, ignoreCase = true) ||
                it.translation.contains(contentQuery, ignoreCase = true) ||
                it.latin.contains(contentQuery, ignoreCase = true) ||
                it.category.contains(contentQuery, ignoreCase = true)
        }
        AlertDialog(
            onDismissRequest = { showContentPicker = false },
            title = { Text("Pustaka Konten Islami") },
            text = {
                Column {
                    OutlinedTextField(
                        value = contentQuery,
                        onValueChange = { contentQuery = it },
                        placeholder = {
                            Text(
                                "Cari judul, kategori, atau terjemah…",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(Modifier.heightIn(max = 380.dp)) {
                        items(filteredContent, key = { it.id }) { content ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showContentPicker = false
                                    vm.insertFromContent(content) { id -> onOpenSlideEditor(id, SlideLayout.ARABIC) }
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusCategoryChip(content.category)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    content.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (content.source.isNotBlank()) {
                                Text(
                                    content.source,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        }
                    }
                    if (filteredContent.isEmpty()) {
                        Text(
                            "Tidak ada konten yang cocok.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContentPicker = false }) { Text("Tutup") }
            }
        )
    }

    deleteSlide?.let { slide ->
        ConfirmDialog(
            title = "Hapus slide?",
            message = "Slide \"${slide.title.ifBlank { "tanpa judul" }}\" akan dihapus.",
            onConfirm = { vm.deleteSlide(slide) },
            onDismiss = { deleteSlide = null }
        )
    }
}

@Composable
private fun StatusCategoryChip(category: String) {
    val label = when (category) {
        "AYAT" -> "Ayat"
        "HADIS" -> "Hadis"
        "DOA" -> "Doa"
        "SHALAWAT" -> "Shalawat"
        "ASMAUL_HUSNA" -> "Asmaul Husna"
        else -> category
    }
    androidx.compose.material3.AssistChip(
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
    )
}

@Composable
private fun LayoutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SlideRow(
    slide: SlideEntity,
    index: Int,
    total: Int,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val layoutLabel = when (slide.layout) {
        SlideLayout.TITLE -> "Judul"
        SlideLayout.TEXT -> "Teks"
        SlideLayout.ARABIC -> "Arab"
        SlideLayout.QUOTE -> "Kutipan"
        SlideLayout.IMAGE -> "Gambar"
        SlideLayout.OBJECT -> "Objek bebas"
        SlideLayout.BROADCAST -> "Siaran"
        SlideLayout.QR -> "QR"
        SlideLayout.COUNTDOWN -> "Hitung mundur"
        SlideLayout.SCOREBOARD -> "Papan skor"
        SlideLayout.QUIZ -> "Kuis"
        SlideLayout.WHEEL -> "Roda undian"
        SlideLayout.VOTE -> "Voting"
        else -> slide.layout
    }
    val preview = when (slide.layout) {
        SlideLayout.ARABIC -> slide.arabic.ifBlank { "(kosong)" }
        SlideLayout.QUOTE -> slide.body.ifBlank { "(kosong)" }
        SlideLayout.IMAGE -> slide.title.ifBlank { "(gambar)" }
        else -> slide.title.ifBlank { slide.body.ifBlank { "(kosong)" } }
    }

    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${index + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(32.dp)
            )
            Column(
                Modifier
                    .weight(1f)
                    .clickable(onClick = onEdit)
            ) {
                Text(
                    preview,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    layoutLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (slide.sceneLabel.isNotBlank()) {
                    Text(
                        "Scene: ${slide.sceneLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clickable(enabled = index > 0, onClick = onMoveUp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowUp,
                            contentDescription = "Naik",
                            tint = if (index > 0) MaterialTheme.colorScheme.onSurfaceVariant
                            else androidx.compose.ui.graphics.Color.Transparent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        Modifier
                            .size(32.dp)
                            .clickable(enabled = index < total - 1, onClick = onMoveDown),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Turun",
                            tint = if (index < total - 1) MaterialTheme.colorScheme.onSurfaceVariant
                            else androidx.compose.ui.graphics.Color.Transparent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Row {
                    Text(
                        "Duplikat",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onDuplicate)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    Text(
                        "Hapus",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .clickable(onClick = onDelete)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
