package com.tanwir.studio.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Scoreboard
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.data.local.entity.IslamicContentEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.local.entity.SlideMedia
import com.tanwir.studio.ui.common.ConfirmDialog
import com.tanwir.studio.ui.common.EmptyState
import com.tanwir.studio.ui.common.InfoHint
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.ReorderableList
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.ui.common.StatusBadge
import com.tanwir.studio.domain.TataLetakSlide
import com.tanwir.studio.ui.common.IsiLembarGulir
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.domain.toColor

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
    // Iterasi 63: di lanskap lebar, daftar slide di kiri & pratinjau di kanan.
    val duaPanel = duaPanelAktif()
    var dipilihId by remember { mutableStateOf<Long?>(null) }
    val dipilih = slides.firstOrNull { it.id == dipilihId }
    val indeksDipilih = slides.indexOfFirst { it.id == dipilihId }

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

        if (duaPanel) {
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(Modifier.weight(0.46f).fillMaxHeight()) {
                    if (slides.isEmpty()) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            EmptyState(
                                icon = Icons.Rounded.PhotoLibrary,
                                title = "Belum ada slide",
                                subtitle = "Buat slide baru atau sisipkan dari Pustaka Islami."
                            )
                        }
                    } else {
                        DaftarSlide(
                            slides = slides,
                            terpilihId = dipilihId,
                            onKetuk = { dipilihId = it.id },
                            onDuplicate = { vm.duplicateSlide(it) },
                            onDelete = { deleteSlide = it },
                            onMove = { from, to -> vm.moveSlide(from, to) },
                            modifier = Modifier.weight(1f)
                        )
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
                            text = "Pustaka",
                            onClick = { showContentPicker = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                PratinjauSlidePanel(
                    slide = dipilih,
                    index = indeksDipilih,
                    total = slides.size,
                    onEdit = { dipilih?.let { onOpenSlideEditor(it.id, it.layout) } },
                    onDuplicate = { dipilih?.let { vm.duplicateSlide(it) } },
                    onDelete = { dipilih?.let { deleteSlide = it } },
                    modifier = Modifier.weight(0.54f).fillMaxHeight()
                )
            }
        } else {
            if (slides.isEmpty()) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Rounded.PhotoLibrary,
                        title = "Belum ada slide",
                        subtitle = "Buat slide baru atau sisipkan dari Pustaka Islami."
                    )
                }
            } else {
                DaftarSlide(
                    slides = slides,
                    terpilihId = null,
                    onKetuk = { onOpenSlideEditor(it.id, it.layout) },
                    onDuplicate = { vm.duplicateSlide(it) },
                    onDelete = { deleteSlide = it },
                    onMove = { from, to -> vm.moveSlide(from, to) },
                    modifier = Modifier.weight(1f)
                )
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
    }

    if (showLayoutPicker) {
        ModalBottomSheet(
            onDismissRequest = { showLayoutPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            IsiLembarGulir {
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
                // Iterasi 93: daftar mengikuti satu sumber (`TataLetakSlide`) supaya
                // tidak ada tata letak yang hilang — dulu Roda undian & Voting tidak
                // muncul di sini sehingga tidak bisa dibuat dari lembar ini.
                TataLetakSlide.kelompok.forEach { kelompok ->
                    Text(
                        kelompok.nama,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        kelompok.alasan,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    kelompok.isi.chunked(2).forEach { rowItems ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { layout ->
                                LayoutCard(
                                    icon = ikonTataLetak(layout),
                                    title = TataLetakSlide.label(layout),
                                    subtitle = TataLetakSlide.penjelasan(layout),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showLayoutPicker = false
                                        vm.addSlide(layout) { id -> onOpenSlideEditor(id, layout) }
                                    }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                TextButton(
                    onClick = { showLayoutPicker = false },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Tutup") }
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

/** Label jenis tata letak (dipakai daftar & panel pratinjau). */
private fun labelTataLetak(layout: String): String = when (layout) {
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
    else -> layout
}

/** Daftar slide yang bisa digeser (satu kolom maupun panel kiri). */
@Composable
private fun DaftarSlide(
    slides: List<SlideEntity>,
    terpilihId: Long?,
    /** Aksi saat badan baris diketuk (pilih di panel / buka editor di satu kolom). */
    onKetuk: (SlideEntity) -> Unit,
    onDuplicate: (SlideEntity) -> Unit,
    onDelete: (SlideEntity) -> Unit,
    onMove: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ReorderableList(
        items = slides,
        keyOf = { it.id },
        onMove = { from, to -> onMove(from, to) },
        modifier = modifier
    ) { index, slide ->
        SlideRow(
            slide = slide,
            index = index,
            total = slides.size,
            onEdit = { onKetuk(slide) },
            onDuplicate = { onDuplicate(slide) },
            onDelete = { onDelete(slide) },
            onMoveUp = { onMove(index, index - 1) },
            onMoveDown = { onMove(index, index + 1) },
            terpilih = slide.id == terpilihId
        )
    }
}

/**
 * Panel kanan (lanskap): pratinjau mini slide terpilih memakai warna aslinya,
 * plus tombol Edit / Duplikat / Hapus tanpa membuka daftar lagi (Iterasi 63).
 */
@Composable
private fun PratinjauSlidePanel(
    slide: SlideEntity?,
    index: Int,
    total: Int,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier.fillMaxWidth()) {
        if (slide == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Rounded.Slideshow,
                    title = "Pilih slide di sebelah kiri",
                    subtitle = "Pratinjau warna, judul, dan isi slide muncul di sini."
                )
            }
            return@Card
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            Text(
                "Slide ${index + 1} dari $total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(slide.bgColor.toColor())
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        if (slide.title.isNotBlank()) {
                            Text(
                                slide.title,
                                color = slide.textColor.toColor(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (slide.arabic.isNotBlank()) {
                            Text(
                                slide.arabic,
                                color = slide.accentColor.toColor(),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (slide.body.isNotBlank()) {
                            Text(
                                slide.body,
                                color = slide.textColor.toColor().copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        labelTataLetak(slide.layout) + " · slide ${index + 1}",
                        color = slide.textColor.toColor().copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            StatusBadge(labelTataLetak(slide.layout), MaterialTheme.colorScheme.primary)
            if (slide.objectsJson.isNotBlank() && slide.objectsJson != "[]") {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Slide ini berisi objek bebas (teks/gambar yang bisa digeser).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (slide.mediaPath.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Media: " + when (slide.mediaType) {
                        SlideMedia.VIDEO -> "video"
                        SlideMedia.STREAM -> "siaran dari tautan"
                        else -> "audio"
                    } + if (slide.mediaLoop) " (diulang)" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Edit slide",
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    text = "Duplikat",
                    onClick = onDuplicate,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Hapus",
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                )
            }
        }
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
    onMoveDown: () -> Unit,
    terpilih: Boolean = false
) {
    val layoutLabel = labelTataLetak(slide.layout)
    val preview = when (slide.layout) {
        SlideLayout.ARABIC -> slide.arabic.ifBlank { "(kosong)" }
        SlideLayout.QUOTE -> slide.body.ifBlank { "(kosong)" }
        SlideLayout.IMAGE -> slide.title.ifBlank { "(gambar)" }
        else -> slide.title.ifBlank { slide.body.ifBlank { "(kosong)" } }
    }

    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (terpilih) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            else MaterialTheme.colorScheme.surface
        )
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
                            Icons.Rounded.KeyboardArrowUp,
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
                            Icons.Rounded.KeyboardArrowDown,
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

/** Ikon per tata letak (satu sumber dengan daftar kelompok di domain). */
private fun ikonTataLetak(layout: String): ImageVector = when (layout.uppercase()) {
    SlideLayout.TITLE -> Icons.Rounded.Title
    SlideLayout.TEXT -> Icons.AutoMirrored.Rounded.Notes
    SlideLayout.ARABIC -> Icons.Rounded.Translate
    SlideLayout.QUOTE -> Icons.Rounded.FormatQuote
    SlideLayout.IMAGE -> Icons.Rounded.Image
    SlideLayout.OBJECT -> Icons.Rounded.Dashboard
    SlideLayout.BROADCAST -> Icons.Rounded.Slideshow
    SlideLayout.QR -> Icons.Rounded.QrCode2
    SlideLayout.COUNTDOWN -> Icons.Rounded.Timer
    SlideLayout.SCOREBOARD -> Icons.Rounded.Scoreboard
    SlideLayout.QUIZ -> Icons.Rounded.Quiz
    SlideLayout.WHEEL -> Icons.Rounded.Casino
    SlideLayout.VOTE -> Icons.Rounded.Poll
    else -> Icons.Rounded.Title
}
