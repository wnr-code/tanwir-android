package com.tanwir.majelisdisplay.ui.detail

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanwir.majelisdisplay.data.local.entity.RunningTextConfigEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextMessageEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextPosition
import com.tanwir.majelisdisplay.domain.toColor
import com.tanwir.majelisdisplay.ui.common.ColorSwatchPickerDialog
import com.tanwir.majelisdisplay.ui.common.MarqueeBanner
import com.tanwir.majelisdisplay.ui.common.InfoHint
import com.tanwir.majelisdisplay.ui.common.PrimaryButton
import com.tanwir.majelisdisplay.ui.common.SectionCard
import com.tanwir.majelisdisplay.ui.common.JamField
import com.tanwir.majelisdisplay.util.parseHhMm
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.debounce
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun RunningTextTab(
    vm: EventDetailViewModel,
    modifier: Modifier = Modifier
) {
    val messages by vm.messages.collectAsStateWithLifecycle()
    var draft by remember { mutableStateOf<RunningTextConfigEntity?>(null) }
    var colorField by remember { mutableStateOf<String?>(null) }
    var showAddMessage by remember { mutableStateOf(false) }
    var editMessage by remember { mutableStateOf<RunningTextMessageEntity?>(null) }
    var deleteMessage by remember { mutableStateOf<RunningTextMessageEntity?>(null) }

    LaunchedEffect(Unit) {
        draft = vm.loadRunningConfig()
        // Simpan otomatis 600 ms setelah perubahan terakhir; draft null dilewati
        // (tanpa '!!') agar tidak ada kemungkinan lemparan saat layar ditutup.
        snapshotFlow { draft }
            .filterNotNull()
            .debounce(600)
            .collect { value -> vm.saveRunningConfig(value) }
    }

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        SectionCard("Pengaturan teks berjalan") {
            val config = draft
            if (config == null) {
                Text("Memuat…", style = MaterialTheme.typography.bodyMedium)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Tampilkan di layar presentasi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Informasi berjalan di bagian bawah/atas layar TV.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.visible,
                        onCheckedChange = { value -> draft = config.copy(visible = value) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Gaya cepat", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "Satu ketukan langsung menyetel padanan warna, kecepatan, dan ukuran huruf " +
                        "yang sudah dicoba enak dibaca di proyektor maupun HP. Sesudah itu semua " +
                        "pengaturan masih bisa disesuaikan sendiri."
                )
                Spacer(Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(GayaRunningText.daftar) { gaya ->
                        FilterChip(
                            selected = config.bgColor.equals(gaya.latar, ignoreCase = true) &&
                                config.textColor.equals(gaya.teks, ignoreCase = true),
                            onClick = {
                                draft = config.copy(
                                    bgColor = gaya.latar,
                                    textColor = gaya.teks,
                                    opacityPercent = gaya.opasitas,
                                    speedLevel = gaya.kecepatan,
                                    textSizeSp = gaya.ukuran
                                )
                            },
                            label = { Text(gaya.nama, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Posisi", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "Bawah = ticker ala berita TV (disarankan). Atas = pengumuman ringan " +
                        "agar tidak menutupi lower third pembicara."
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = config.position == RunningTextPosition.BOTTOM,
                        onClick = { draft = config.copy(position = RunningTextPosition.BOTTOM) },
                        label = { Text("Bawah") }
                    )
                    FilterChip(
                        selected = config.position == RunningTextPosition.TOP,
                        onClick = { draft = config.copy(position = RunningTextPosition.TOP) },
                        label = { Text("Atas") }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Kecepatan: ${config.speedLevel}", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "1–2 = terbaca santai untuk ayat/pengumuman panjang; 4–5 = cepat untuk " +
                        "info singkat seperti nomor rekening atau jadwal."
                )
                Slider(
                    value = config.speedLevel.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(speedLevel = value.roundToInt().coerceIn(1, 5))
                    },
                    valueRange = 1f..5f,
                    steps = 3
                )
                Text("Ukuran teks: ${config.textSizeSp} sp", style = MaterialTheme.typography.titleSmall)
                InfoHint("Ukuran 20–28 sp aman terbaca dari 10–15 meter pada TV 43\"-55\".")
                Slider(
                    value = config.textSizeSp.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(textSizeSp = value.roundToInt().coerceIn(12, 40))
                    },
                    valueRange = 12f..40f
                )
                Text(
                    "Transparansi latar: ${config.opacityPercent}%",
                    style = MaterialTheme.typography.titleSmall
                )
                InfoHint(
                    "Semakin kecil nilainya, semakin tembus pandang latar ticker sehingga " +
                        "slide tetap terlihat di belakangnya."
                )
                Slider(
                    value = config.opacityPercent.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(opacityPercent = value.roundToInt().coerceIn(30, 100))
                    },
                    valueRange = 30f..100f
                )
                Text("Jeda antar pesan: ${config.gapSeconds} detik", style = MaterialTheme.typography.titleSmall)
                InfoHint("Jeda kosong sebelum pesan berikutnya masuk — beri 2–3 detik agar tidak sesak.")
                Slider(
                    value = config.gapSeconds.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(gapSeconds = value.roundToInt().coerceIn(0, 10))
                    },
                    valueRange = 0f..10f
                )
                Spacer(Modifier.height(8.dp))
                ConfigColorRow("Warna teks", config.textColor) { colorField = "text" }
                ConfigColorRow("Warna latar", config.bgColor) { colorField = "bg" }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Pratinjau langsung tampilan teks berjalan dengan pengaturan saat ini.
        draft?.let { config ->
            SectionCard("Pratinjau tampilan") {
                val enabledTexts = messages.filter { it.enabled }.map { it.text }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(MaterialTheme.shapes.medium)
                ) {
                    if (enabledTexts.isEmpty()) {
                        Text(
                            "Belum ada pesan aktif untuk dipratinjau.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    } else {
                        MarqueeBanner(
                            messages = enabledTexts,
                            speedLevel = config.speedLevel,
                            textSizeSp = config.textSizeSp.coerceAtMost(18),
                            textColorHex = config.textColor,
                            bgColorHex = config.bgColor,
                            opacityPercent = config.opacityPercent,
                            gapSeconds = config.gapSeconds,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionCard("Daftar pesan (${messages.size})") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { vm.setAllMessagesEnabled(true) }) {
                    Text("Tampilkan semua")
                }
                TextButton(onClick = { vm.setAllMessagesEnabled(false) }) {
                    Text("Sembunyikan semua")
                }
            }
            Spacer(Modifier.height(4.dp))
            if (messages.isEmpty()) {
                Text(
                    "Belum ada pesan. Contoh: \"Selamat datang kepada seluruh jamaah\" atau \"Mohon menonaktifkan suara telepon\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            } else {
                messages.forEach { message ->
                    MessageRow(
                        message = message,
                        onEdit = { editMessage = message },
                        onToggle = { vm.updateMessage(message.copy(enabled = !message.enabled)) },
                        onDelete = { deleteMessage = message }
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            PrimaryButton(
                text = "+ Tambah Pesan",
                onClick = { showAddMessage = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(48.dp))
    }

    colorField?.let { field ->
        val config = draft
        if (config != null) {
            ColorSwatchPickerDialog(
                title = if (field == "text") "Warna teks berjalan" else "Warna latar teks berjalan",
                currentHex = if (field == "text") config.textColor else config.bgColor,
                onPick = { hex ->
                    draft = if (field == "text") config.copy(textColor = hex)
                    else config.copy(bgColor = hex)
                },
                onDismiss = { colorField = null }
            )
        } else {
            colorField = null
        }
    }

    if (showAddMessage) {
        MessageDialog(
            initial = null,
            onSave = { text, enabled, start, end ->
                vm.addMessage(text, enabled, start, end)
            },
            onDismiss = { showAddMessage = false }
        )
    }

    editMessage?.let { message ->
        MessageDialog(
            initial = message,
            onSave = { text, enabled, start, end ->
                vm.updateMessage(
                    message.copy(text = text, enabled = enabled, scheduleStart = start, scheduleEnd = end)
                )
            },
            onDismiss = { editMessage = null }
        )
    }

    deleteMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { deleteMessage = null },
            title = { Text("Hapus pesan?") },
            text = { Text("\"${message.text}\" akan dihapus.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteMessage(message); deleteMessage = null }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteMessage = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ConfigColorRow(label: String, hex: String, onOpen: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(hex.toColor(), CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = onOpen) { Text("Ubah") }
    }
}

@Composable
private fun MessageRow(
    message: RunningTextMessageEntity,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        message.text,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    val scheduleText =
                        if (message.scheduleStart.isNotBlank() && message.scheduleEnd.isNotBlank()) {
                            "Aktif pukul ${message.scheduleStart}–${message.scheduleEnd}"
                        } else {
                            "Selalu aktif"
                        }
                    Text(
                        scheduleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = message.enabled, onCheckedChange = { onToggle() })
            }
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun MessageDialog(
    initial: RunningTextMessageEntity?,
    onSave: (text: String, enabled: Boolean, start: String, end: String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var enabled by remember { mutableStateOf(initial?.enabled ?: true) }
    var scheduleStart by remember { mutableStateOf(initial?.scheduleStart ?: "") }
    var scheduleEnd by remember { mutableStateOf(initial?.scheduleEnd ?: "") }

    val startOk = scheduleStart.isBlank() || parseHhMm(scheduleStart) != null
    val endOk = scheduleEnd.isBlank() || parseHhMm(scheduleEnd) != null
    val canSave = text.isNotBlank() && startOk && endOk

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Pesan" else "Edit Pesan") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Isi pesan *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tampilkan pesan", Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JamField(
                        value = scheduleStart,
                        onChange = { scheduleStart = it },
                        label = "Aktif mulai",
                        modifier = Modifier.weight(1f)
                    )
                    JamField(
                        value = scheduleEnd,
                        onChange = { scheduleEnd = it },
                        label = "Sampai",
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    "Kosongkan keduanya agar pesan selalu tampil. Jika diisi, pesan hanya tampil pada jam tersebut (berlaku setiap hari).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(text.trim(), enabled, scheduleStart.trim(), scheduleEnd.trim())
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

/**
 * Padanan gaya running text siap pakai (Iterasi 58 — kandidat "preset tema").
 * Semua nilai dipilih agar tetap terbaca di proyektor redup maupun HP terang.
 */
object GayaRunningText {

    data class Gaya(
        val nama: String,
        val latar: String,
        val teks: String,
        val opasitas: Int,
        val kecepatan: Int,
        val ukuran: Int
    )

    val daftar = listOf(
        Gaya("Emas–Hitam", "#000000", "#FFC24B", 92, 2, 22),
        Gaya("Kajian (biru)", "#0B1D3A", "#FFFFFF", 86, 3, 20),
        Gaya("Darurat (merah)", "#7A1010", "#FFFFFF", 96, 4, 24),
        Gaya("Info (hijau)", "#0E3B2E", "#E9FFF5", 86, 3, 20),
        Gaya("Bersih (putih)", "#FFFFFF", "#101820", 100, 3, 20)
    )
}
