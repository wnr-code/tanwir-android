package com.tanwir.studio.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.tanwir.studio.ui.common.IsiDialogGulir
import com.tanwir.studio.ui.common.StatusVisual
import com.tanwir.studio.ui.common.warnaStatusAman
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.AgendaStatus
import com.tanwir.studio.ui.common.ConfirmDialog
import com.tanwir.studio.ui.common.EmptyState
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.ReorderableList
import com.tanwir.studio.ui.common.StatusBadge
import com.tanwir.studio.ui.common.DurasiCepat
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.JamField
import com.tanwir.studio.util.parseHhMm

@Composable
fun AgendaTab(
    vm: EventDetailViewModel,
    agenda: List<AgendaItemEntity>,
    modifier: Modifier = Modifier,
    slideTitles: List<String> = emptyList()
) {
    var editingItem by remember { mutableStateOf<AgendaItemEntity?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var deleteItem by remember { mutableStateOf<AgendaItemEntity?>(null) }
    val nextItem = agenda.firstOrNull { it.status == AgendaStatus.PENDING }
    // Iterasi 62: di lanskap lebar, daftar di kiri & rincian di kanan.
    val duaPanel = duaPanelAktif()
    var dipilihId by remember { mutableStateOf<Long?>(null) }
    val dipilih = agenda.firstOrNull { it.id == dipilihId }
    val indeksDipilih = agenda.indexOfFirst { it.id == dipilihId }

    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(
                "Susunan acara (${agenda.size})",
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
                    if (agenda.isEmpty()) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            EmptyState(
                                icon = Icons.AutoMirrored.Rounded.List,
                                title = "Belum ada agenda",
                                subtitle = "Tambahkan agenda dari pembukaan sampai penutupan."
                            )
                        }
                    } else {
                        DaftarAgenda(
                            agenda = agenda,
                            nextId = nextItem?.id,
                            terpilihId = dipilihId,
                            onPilih = { dipilihId = it.id },
                            onDelete = { deleteItem = it },
                            onMove = { from, to -> vm.moveAgenda(from, to) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    PrimaryButton(
                        text = "+ Tambah Agenda",
                        onClick = { showAdd = true },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    )
                }
                PanelRincianAgenda(
                    item = dipilih,
                    index = indeksDipilih,
                    total = agenda.size,
                    slideTitles = slideTitles,
                    onEdit = { dipilih?.let { editingItem = it } },
                    onMulai = { dipilih?.let { vm.startAgenda(it) } },
                    onSelesai = { dipilih?.let { vm.setAgendaStatus(it.id, AgendaStatus.DONE) } },
                    onLewati = { dipilih?.let { vm.setAgendaStatus(it.id, AgendaStatus.SKIPPED) } },
                    onHapus = { dipilih?.let { deleteItem = it } },
                    modifier = Modifier.weight(0.54f).fillMaxHeight()
                )
            }
        } else {
            if (agenda.isEmpty()) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.AutoMirrored.Rounded.List,
                        title = "Belum ada agenda",
                        subtitle = "Tambahkan agenda dari pembukaan sampai penutupan."
                    )
                }
            } else {
                DaftarAgenda(
                    agenda = agenda,
                    nextId = nextItem?.id,
                    terpilihId = null,
                    onPilih = { editingItem = it },
                    onDelete = { deleteItem = it },
                    onMove = { from, to -> vm.moveAgenda(from, to) },
                    modifier = Modifier.weight(1f)
                )
            }

            PrimaryButton(
                text = "+ Tambah Agenda",
                onClick = { showAdd = true },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            )
        }
    }

    if (showAdd) {
        AgendaDialog(
            initial = null,
            slideTitles = slideTitles,
            onSave = { item ->
                vm.addAgenda(item.title, item.officer, item.durationMinutes, item.startText)
            },
            onStart = {},
            onFinish = {},
            onSkip = {},
            onDelete = {},
            onDismiss = { showAdd = false }
        )
    }

    editingItem?.let { item ->
        AgendaDialog(
            initial = item,
            slideTitles = slideTitles,
            onSave = { updated ->
                vm.saveAgenda(updated.copy(slideLinkIndex = updated.slideLinkIndex))
            },
            onStart = { vm.startAgenda(item) },
            onFinish = { vm.setAgendaStatus(item.id, AgendaStatus.DONE) },
            onSkip = { vm.setAgendaStatus(item.id, AgendaStatus.SKIPPED) },
            onDelete = { deleteItem = item },
            onDismiss = { editingItem = null }
        )
    }

    deleteItem?.let { item ->
        ConfirmDialog(
            title = "Hapus agenda?",
            message = "\"${item.title}\" akan dihapus dari susunan acara.",
            onConfirm = { vm.deleteAgenda(item) },
            onDismiss = { deleteItem = null }
        )
    }
}

/** Daftar agenda yang bisa digeser (dipakai satu kolom maupun panel kiri). */
@Composable
private fun DaftarAgenda(
    agenda: List<AgendaItemEntity>,
    nextId: Long?,
    terpilihId: Long?,
    onPilih: (AgendaItemEntity) -> Unit,
    onDelete: (AgendaItemEntity) -> Unit,
    onMove: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ReorderableList(
        items = agenda,
        keyOf = { it.id },
        onMove = { from, to -> onMove(from, to) },
        modifier = modifier
    ) { index, item ->
        AgendaRow(
            item = item,
            index = index,
            total = agenda.size,
            isNext = item.id == nextId,
            onEdit = { onPilih(item) },
            onDelete = { onDelete(item) },
            onMoveUp = { onMove(index, index - 1) },
            onMoveDown = { onMove(index, index + 1) },
            terpilih = item.id == terpilihId
        )
    }
}

/**
 * Panel kanan (lanskap): rincian satu agenda + tombol menjalankannya tanpa
 * membuka dialog. Ini yang membuat dua panel berguna — operator bisa melihat
 * susunan di kiri sambil menekan "Mulai" untuk agenda yang sedang dipilih.
 */
@Composable
private fun PanelRincianAgenda(
    item: AgendaItemEntity?,
    index: Int,
    total: Int,
    slideTitles: List<String>,
    onEdit: () -> Unit,
    onMulai: () -> Unit,
    onSelesai: () -> Unit,
    onLewati: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier.fillMaxWidth()) {
        if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.AutoMirrored.Rounded.List,
                    title = "Pilih agenda di sebelah kiri",
                    subtitle = "Rincian, jam, petugas, dan tombol Mulai/Selesai muncul di sini."
                )
            }
            return@Card
        }
        val (statusColor, statusLabel) = when (item.status) {
            // Iterasi 78: warna status dibaca ulang terhadap latar kartu tema aktif
            // supaya hijau muda tidak tenggelam pada tema terang.
            AgendaStatus.ACTIVE -> warnaStatusAman(StatusVisual.AKTIF) to "Sedang berlangsung"
            AgendaStatus.DONE -> warnaStatusAman(StatusVisual.SELESAI) to "Selesai"
            AgendaStatus.SKIPPED -> warnaStatusAman(StatusVisual.DILEWATI) to "Dilewati"
            else -> MaterialTheme.colorScheme.outline to "Belum dimulai"
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "Agenda ${index + 1} dari $total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            StatusBadge(statusLabel, statusColor)
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            RincianBaris("Petugas", item.officer.ifBlank { "—" })
            RincianBaris("Jam mulai", item.startText.ifBlank { "—" })
            RincianBaris(
                "Durasi",
                if (item.durationMinutes > 0) "${item.durationMinutes} menit" else "—"
            )
            RincianBaris(
                "Slide tertaut",
                slideTitles.getOrNull(item.slideLinkIndex)?.let { "Slide ${item.slideLinkIndex + 1} — $it" }
                    ?: "Tidak ditautkan"
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Mulai agenda ini",
                onClick = onMulai,
                enabled = item.status != AgendaStatus.ACTIVE,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    text = "Selesai",
                    onClick = onSelesai,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Lewati",
                    onClick = onLewati,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    text = "Edit rincian",
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Hapus",
                    onClick = onHapus,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Satu baris "label — nilai" pada panel rincian. */
@Composable
private fun RincianBaris(label: String, nilai: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(nilai, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AgendaRow(
    item: AgendaItemEntity,
    index: Int,
    total: Int,
    isNext: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    terpilih: Boolean = false
) {
    val (statusColor, statusLabel) = when (item.status) {
        AgendaStatus.ACTIVE -> warnaStatusAman(StatusVisual.AKTIF) to "Sedang berlangsung"
        AgendaStatus.DONE -> warnaStatusAman(StatusVisual.SELESAI) to "Selesai"
        AgendaStatus.SKIPPED -> warnaStatusAman(StatusVisual.DILEWATI) to "Dilewati"
        else -> MaterialTheme.colorScheme.outline to "Belum"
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
            Icon(
                Icons.Rounded.DragHandle,
                contentDescription = "Geser",
                tint = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.width(8.dp))
            Column(
                Modifier
                    .weight(1f)
                    .clickable(onClick = onEdit)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${index + 1}. ${item.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isNext) {
                        Spacer(Modifier.width(8.dp))
                        StatusBadge("Berikutnya", MaterialTheme.colorScheme.primary)
                    }
                }
                val meta = buildString {
                    if (item.officer.isNotBlank()) append(item.officer)
                    if (item.startText.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append("pukul ${item.startText}")
                    }
                    if (item.durationMinutes > 0) {
                        if (isNotEmpty()) append(" • ")
                        append("${item.durationMinutes} menit")
                    }
                }
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                StatusBadge(statusLabel, statusColor)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                        else Color.Transparent,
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
                        else Color.Transparent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AgendaDialog(
    initial: AgendaItemEntity?,
    slideTitles: List<String>,
    onSave: (AgendaItemEntity) -> Unit,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var officer by remember { mutableStateOf(initial?.officer ?: "") }
    var duration by remember { mutableStateOf((initial?.durationMinutes ?: 15).toString()) }
    var startText by remember { mutableStateOf(initial?.startText ?: "") }
    var linkIndex by remember { mutableStateOf(initial?.slideLinkIndex ?: -1) }

    val durationValue = duration.toIntOrNull() ?: 0
    val startTimeError = startText.isNotBlank() && parseHhMm(startText) == null
    val canSave = title.isNotBlank() && !startTimeError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Agenda" else "Edit Agenda") },
        text = {
            IsiDialogGulir {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama agenda *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = officer,
                    onValueChange = { officer = it },
                    label = { Text("Petugas / pembawa acara") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                JamField(
                    value = startText,
                    onChange = { startText = it },
                    label = "Jam mulai agenda",
                    bolehKosong = true,
                    keterangan = "Ketuk untuk memilih jam — tidak perlu mengetik."
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { c -> c.isDigit() } },
                    label = { Text("Durasi (menit)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                DurasiCepat(nilai = duration, onPilih = { duration = it })
                if (slideTitles.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Tautkan slide (tampil otomatis saat agenda dimulai):",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScrollCompat()
                    ) {
                        FilterChip(
                            selected = linkIndex == -1,
                            onClick = { linkIndex = -1 },
                            label = { Text("—") }
                        )
                        slideTitles.forEachIndexed { index, slideTitle ->
                            FilterChip(
                                selected = linkIndex == index,
                                onClick = { linkIndex = index },
                                label = { Text("Slide ${index + 1}") }
                            )
                        }
                    }
                    if (linkIndex in slideTitles.indices) {
                        Text(
                            slideTitles[linkIndex],
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (initial != null) {
                    Spacer(Modifier.height(12.dp))
                    Text("Status:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { onStart(); onDismiss() }) { Text("Mulai") }
                        TextButton(onClick = { onFinish(); onDismiss() }) { Text("Selesai") }
                        TextButton(onClick = { onSkip(); onDismiss() }) { Text("Lewati") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(
                        (initial ?: AgendaItemEntity(eventId = 0, title = "")).copy(
                            title = title.trim(),
                            officer = officer.trim(),
                            startText = startText.trim(),
                            durationMinutes = durationValue,
                            slideLinkIndex = linkIndex
                        )
                    )
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            Row {
                if (initial != null) {
                    TextButton(onClick = { onDelete(); onDismiss() }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        }
    )
}

@Composable
private fun Modifier.horizontalScrollCompat(): Modifier =
    this.then(horizontalScroll(rememberScrollState()))
