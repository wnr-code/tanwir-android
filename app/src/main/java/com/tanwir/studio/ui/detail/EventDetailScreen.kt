package com.tanwir.studio.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Scoreboard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventStatus
import com.tanwir.studio.domain.RecapFilter
import com.tanwir.studio.domain.RecapRange
import com.tanwir.studio.domain.GameRecap
import com.tanwir.studio.ui.common.DialogLembar
import com.tanwir.studio.ui.common.SparklineBars
import com.tanwir.studio.ui.common.ConfirmDialog
import com.tanwir.studio.ui.common.CountdownText
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.TabRingkas
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.ui.common.StatusBadge
import com.tanwir.studio.ui.common.SoftCard
import com.tanwir.studio.ui.common.StatusVisual
import com.tanwir.studio.ui.common.warnaStatusAman
import com.tanwir.studio.util.Format
import java.io.File
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.tanwir.studio.ui.common.IsiDialogGulir

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: Long,
    vm: EventDetailViewModel,
    onBack: () -> Unit,
    onOpenPlayer: (Long) -> Unit,
    onEditEvent: (Long) -> Unit,
    onOpenSlideEditor: (Long, String) -> Unit
) {
    val event by vm.event.collectAsStateWithLifecycle()
    val agenda by vm.agenda.collectAsStateWithLifecycle()
    val slides by vm.slides.collectAsStateWithLifecycle()
    val templates by vm.templates.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var showApplyTemplate by remember { mutableStateOf(false) }
    var showSaveTemplate by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showRecap by remember { mutableStateOf(false) }
    var recapFilter by remember { mutableStateOf(RecapFilter.SEMUA) }
    var recapRange by remember { mutableStateOf(RecapRange.SEMUA) }
    var sparkMinutes by remember { mutableStateOf(30) }
    val context = LocalContext.current

    // Ekspor rekap hasil permainan (undian, voting, papan skor) sebagai CSV.
    val recapLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            vm.exportRecap(uri) { ok ->
                Toast.makeText(
                    context,
                    if (ok) "Rekap hasil diekspor ke CSV" else "Gagal mengekspor rekap",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            vm.exportTo(uri) { ok ->
                Toast.makeText(
                    context,
                    if (ok) "Acara diekspor — berkas siap dibagikan" else "Gagal mengekspor acara",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Iterasi 64: di lanskap tinggi layar hanya ±335 dp setelah ruang kapsul
    // navigasi. Header besar (kartu acara ±210 dp) membuat daftar agenda/slide
    // tak bisa dipakai, jadi header & tab memakai bentuk ringkas.
    val lanskap = lanskapSekarang()

    // Aksi menu dipakai bersama oleh bar judul tegak (TopAppBar) dan bar ringkas
    // di lanskap — fungsinya tetap ada walau bentuk headernya berbeda.
    val aksiMenu: @Composable () -> Unit = {
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Menu")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Edit acara") },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                    onClick = { menuOpen = false; event?.let { onEditEvent(it.id) } }
                )
                DropdownMenuItem(
                    text = { Text("Terapkan template…") },
                    leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                    onClick = { menuOpen = false; showApplyTemplate = true }
                )
                DropdownMenuItem(
                    text = { Text("Simpan sebagai template") },
                    leadingIcon = { Icon(Icons.Rounded.Save, contentDescription = null) },
                    onClick = { menuOpen = false; showSaveTemplate = true }
                )
                DropdownMenuItem(
                    text = { Text("Rekap hasil permainan…") },
                    leadingIcon = { Icon(Icons.Rounded.Scoreboard, contentDescription = null) },
                    onClick = { menuOpen = false; showRecap = true }
                )
                DropdownMenuItem(
                    text = { Text("Ekspor acara (.json)") },
                    leadingIcon = { Icon(Icons.Rounded.Upload, contentDescription = null) },
                    onClick = {
                        menuOpen = false
                        exportLauncher.launch(
                            "majelis-display-" +
                                (event?.name ?: "acara").lowercase()
                                    .replace(Regex("[^a-z0-9]+"), "-")
                                    .trim('-') + ".json"
                        )
                    }
                )
                if (event?.archived == true) {
                    DropdownMenuItem(
                        text = { Text("Pulihkan dari arsip") },
                        leadingIcon = { Icon(Icons.Rounded.Restore, contentDescription = null) },
                        onClick = { menuOpen = false; vm.setArchived(false) }
                    )
                } else {
                    DropdownMenuItem(
                        text = { Text("Arsipkan") },
                        leadingIcon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                        onClick = { menuOpen = false; vm.setArchived(true) }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Tandai selesai") },
                    leadingIcon = { Icon(Icons.Rounded.Done, contentDescription = null) },
                    onClick = { menuOpen = false; vm.setStatus(EventStatus.SELESAI) }
                )
                DropdownMenuItem(
                    text = { Text("Hapus acara", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; showDelete = true }
                )
            }
        }
    }
    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(
                    judul = event?.name ?: "Detail Acara",
                    onBack = onBack
                ) { aksiMenu() }
            } else {
            TopAppBar(
                title = {
                    Text(
                        event?.name ?: "Detail Acara",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = { aksiMenu() }
            )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            event?.let { current ->
                if (lanskap) {
                    EventHeaderRingkas(
                        event = current,
                        onOpenPlayer = { onOpenPlayer(current.id) }
                    )
                } else {
                    EventHeader(
                        event = current,
                        onOpenPlayer = { onOpenPlayer(current.id) }
                    )
                }
            }

            if (lanskap) {
                TabRingkas(
                    labels = listOf("Agenda", "Slide", "Teks Berjalan"),
                    terpilih = tab,
                    onPilih = { tab = it }
                )
            } else {
            TabRow(selectedTabIndex = tab) {
                listOf("Agenda", "Slide", "Teks Berjalan").forEachIndexed { index, label ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
                }
            }
            }

            // Perpindahan tab dengan transisi halus (tidak berlebihan).
            AnimatedContent(
                targetState = tab,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith
                        fadeOut(tween(120))
                },
                label = "tabContent"
            ) { selectedTab ->
                when (selectedTab) {
                    0 -> AgendaTab(
                        vm = vm,
                        agenda = agenda,
                        slideTitles = slides.mapIndexed { index, slideEntity ->
                            slideEntity.title.ifBlank { "Slide ${index + 1}" }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    1 -> SlidesTab(
                        vm = vm,
                        slides = slides,
                        onOpenSlideEditor = onOpenSlideEditor,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> RunningTextTab(
                        vm = vm,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    if (showRecap) {
        val allRows = vm.recapRows()
        val inRange = GameRecap.filterRange(allRows, recapRange)
        val rows = GameRecap.filter(inRange, recapFilter)
        val stats = vm.stats()
        AlertDialog(
            onDismissRequest = { showRecap = false },
            title = { Text("Rekap hasil permainan") },
            text = {
                if (allRows.isEmpty()) {
                    Text(
                        "Belum ada slide undian, voting, atau papan skor di acara ini. " +
                            "Tambahkan slide tersebut untuk melihat hasilnya di sini.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Column(
                        Modifier
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            "Ringkasan hasil & jejak aksi yang tersimpan offline di acara ini:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (stats.totalVotes > 0 || stats.spins > 0) {
                            Text(
                                "Suara: ${stats.totalVotes} (web ${stats.votesWeb} · panggung " +
                                    "${stats.votesStage} · remote ${stats.votesRemote}) · " +
                                    "roda ${stats.spins}× · skor ${stats.scoreChanges}×",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val perMinute = vm.votesPerMinute(sparkMinutes)
                            if (perMinute.any { it > 0 }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "Suara per menit ($sparkMinutes menit terakhir)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    listOf(15, 30, 60).forEach { minutes ->
                                        FilterChip(
                                            selected = sparkMinutes == minutes,
                                            onClick = { sparkMinutes = minutes },
                                            label = { Text("$minutes m", fontSize = 10.sp) },
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                }
                                SparklineBars(values = perMinute)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RecapFilter.entries.forEach { option ->
                                FilterChip(
                                    selected = recapFilter == option,
                                    onClick = { recapFilter = option },
                                    label = {
                                        Text(option.label, style = MaterialTheme.typography.labelSmall)
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RecapRange.entries.forEach { option ->
                                FilterChip(
                                    selected = recapRange == option,
                                    onClick = { recapRange = option },
                                    label = {
                                        Text(option.label, style = MaterialTheme.typography.labelSmall)
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (rows.isEmpty()) {
                            Text(
                                "Tidak ada baris untuk penyaring ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        rows.forEach { row ->
                            Text(
                                GameRecap.describe(row),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = allRows.isNotEmpty(),
                    onClick = {
                        showRecap = false
                        val safeName = (event?.name ?: "acara")
                            .replace(Regex("[^A-Za-z0-9]+"), "-")
                            .trim('-')
                            .ifBlank { "acara" }
                            .lowercase()
                        recapLauncher.launch("rekap-$safeName.csv")
                    }
                ) { Text("Ekspor CSV") }
            },
            dismissButton = {
                TextButton(onClick = { showRecap = false }) { Text("Tutup") }
            }
        )
    }

    if (showApplyTemplate) {
        // DialogLembar: daftar template memakai weight sehingga tetap bisa digulir
        // saat HP diputar mendatar (dulu batas 360 dp membuat daftar terpotong).
        DialogLembar("Terapkan template", onTutup = { showApplyTemplate = false }) {
                    Text(
                        "Agenda & slide saat ini akan DIGANTI dengan isi template yang dipilih:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        templates.forEach { template ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable {
                                        showApplyTemplate = false
                                        vm.applyTemplate(template.id)
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(template.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        template.category,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { showApplyTemplate = false }) { Text("Tutup") }
        }
    }

    if (showSaveTemplate) {
        var templateName by remember { mutableStateOf(event?.name ?: "") }
        AlertDialog(
            onDismissRequest = { showSaveTemplate = false },
            title = { Text("Simpan sebagai template") },
            text = {
                IsiDialogGulir {
                    Column {
                        Text(
                            "Agenda & slide acara ini akan disimpan sebagai template pribadi di perangkat ini.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = templateName,
                            onValueChange = { templateName = it },
                            label = { Text("Nama template") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSaveTemplate = false
                    vm.saveAsTemplate(templateName)
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTemplate = false }) { Text("Batal") }
            }
        )
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Hapus acara?",
            message = "\"${event?.name ?: ""}\" beserta agenda, slide, dan teks berjalan miliknya akan dihapus permanen.",
            onConfirm = { vm.deleteEvent { onBack() } },
            onDismiss = { showDelete = false }
        )
    }
}

/**
 * Header acara versi **lanskap** (Iterasi 64): satu baris ±56 dp berisi logo
 * kecil, nama, tanggal/pukul/lokasi, status, dan tombol tayang. Fungsi header
 * penuh tetap ada — hanya bentuknya diringkas agar daftar di bawahnya dapat
 * dipakai pada layar 335 dp.
 */
@Composable
private fun EventHeaderRingkas(
    event: EventEntity,
    onOpenPlayer: () -> Unit
) {
    val statusColor = when (event.status) {
        EventStatus.SIAP -> MaterialTheme.colorScheme.primary
        EventStatus.SELESAI -> warnaStatusAman(StatusVisual.SELESAI)
        else -> MaterialTheme.colorScheme.outline
    }
    val statusLabel = when (event.status) {
        EventStatus.DRAFT -> "Draft"
        EventStatus.SIAP -> "Siap tayang"
        EventStatus.SELESAI -> "Selesai"
        else -> event.status
    }
    val meta = listOf(
        Format.dateShort(event.dateTimeEpochMillis),
        Format.timeShort(event.dateTimeEpochMillis),
        event.location
    ).filter { it.isNotBlank() }.joinToString(" • ")

    SoftCard(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (event.logoPath.isNotBlank()) {
                    AsyncImage(
                        model = File(event.logoPath),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Rounded.Event,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    event.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusBadge(statusLabel, statusColor)
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = onOpenPlayer,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = "Mulai presentasi",
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun EventHeader(
    event: EventEntity,
    onOpenPlayer: () -> Unit
) {
    val statusColor = when (event.status) {
        EventStatus.SIAP -> MaterialTheme.colorScheme.primary
        EventStatus.SELESAI -> warnaStatusAman(StatusVisual.SELESAI)
        else -> MaterialTheme.colorScheme.outline
    }
    val statusLabel = when (event.status) {
        EventStatus.DRAFT -> "Draft"
        EventStatus.SIAP -> "Siap tayang"
        EventStatus.SELESAI -> "Selesai"
        else -> event.status
    }

    SoftCard(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (event.logoPath.isNotBlank()) {
                        AsyncImage(
                            model = File(event.logoPath),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Rounded.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        event.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        Format.dateLong(event.dateTimeEpochMillis) +
                            " • " + Format.timeShort(event.dateTimeEpochMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val meta = listOf(event.location, event.organizer)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    if (meta.isNotBlank()) {
                        Text(
                            meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(statusLabel, statusColor)
                Spacer(Modifier.width(12.dp))
                CountdownText(targetMillis = event.dateTimeEpochMillis, prefix = "")
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Mulai Presentasi",
                onClick = onOpenPlayer,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
