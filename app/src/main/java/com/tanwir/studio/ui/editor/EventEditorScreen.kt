package com.tanwir.studio.ui.editor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.domain.KategoriAcara
import com.tanwir.studio.domain.LatarKatalog
import com.tanwir.studio.domain.NuansaOrnamen
import com.tanwir.studio.domain.TemplatePreview
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.SectionHeader
import com.tanwir.studio.ui.common.FormGroup
import com.tanwir.studio.ui.common.SlidePreviewBox
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.util.Format
import com.tanwir.studio.util.MediaStorage
import com.tanwir.studio.util.MediaImport
import com.tanwir.studio.di.LocalAppContainer
import android.widget.Toast
import java.io.File
import com.tanwir.studio.ui.common.JamPickerDialog
import com.tanwir.studio.util.uraiHhMm
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.launch
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorScreen(
    vm: EventEditorViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val form = vm.form
    val templates by vm.templates.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val container = com.tanwir.studio.di.LocalAppContainer.current

    val scope = rememberCoroutineScope()

    val pickLogo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = container.mediaImport(uri, setOf("image"))) {
                    is MediaImport.Success -> vm.setLogo(result.path)
                    is MediaImport.Rejected ->
                        Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDateMillis by remember { mutableStateOf<Long?>(null) }
    var showTemplateGallery by remember { mutableStateOf(false) }

    val lanskap = lanskapSekarang()

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(
                    judul = if (form.isNew) "Acara Baru" else "Edit Acara",
                    onBack = onBack
                )
            } else {
            TopAppBar(
                title = { Text(if (form.isNew) "Acara Baru" else "Edit Acara") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
            }
        }
    ) { padding ->
        // Iterasi 92: di lanskap isian acara di kiri, template + tombol simpan
        // di kanan — tombol simpan selalu terlihat, tidak perlu menggulir.
        val duaPanel = duaPanelAktif()
        val bagianIsian: @Composable ColumnScope.() -> Unit = {
            Spacer(Modifier.height(12.dp))
            FormGroup(
                title = "Informasi acara",
                info = "Nama ini tampil di dashboard dan menjadi judul berkas cadangan. " +
                    "Tanda * wajib diisi."
            ) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = { value -> vm.update { it.copy(name = value) } },
                    label = { Text("Nama acara *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(18.dp))

            // Tanggal & jam
            FormGroup(
                title = "Waktu & lokasi",
                info = "Waktu dipakai untuk hitung mundur & pengingat jadwal. " +
                    "Lokasi tampil di layar pembuka acara."
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            Format.dateAndTime(form.dateTimeMillis),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                OutlinedTextField(
                    value = form.location,
                    onValueChange = { value -> vm.update { it.copy(location = value) } },
                    label = { Text("Lokasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = form.organizer,
                    onValueChange = { value -> vm.update { it.copy(organizer = value) } },
                    label = { Text("Penyelenggara") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(18.dp))

            // Logo
            FormGroup(
                title = "Logo organisasi / majelis",
                info = "Logo tampil kecil di layar presentasi (Brand Kit) dan pada berkas cadangan."
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (form.logoPath.isNotBlank()) {
                        AsyncImage(
                            model = File(form.logoPath),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.width(12.dp))
                SecondaryButton(
                    text = if (form.logoPath.isBlank()) "Pilih Logo" else "Ganti Logo",
                    onClick = {
                        pickLogo.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
                    if (form.logoPath.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { vm.setLogo(null) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus logo")
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))

        }
        val bagianSimpan: @Composable ColumnScope.() -> Unit = {
            // Template acara — galeri bottom sheet dengan pratinjau hidup
            SectionHeader(
                title = "Template acara",
                info = "Template mengisi agenda & slide awal secara otomatis saat acara dibuat. " +
                    "Ketuk untuk melihat pratinjau hidup semua template."
            )
            Spacer(Modifier.height(8.dp))
            val selectedTemplate = templates.firstOrNull { it.id == form.templateId }
            val previewSlide = remember(selectedTemplate?.id) {
                selectedTemplate?.let { TemplatePreview.previewSlides(it) }?.firstOrNull()
            }
            val palette = remember(selectedTemplate?.id) {
                selectedTemplate?.let { TemplatePreview.paletteOf(it) }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .clickable { showTemplateGallery = true }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette?.bg1?.toColor() ?: MaterialTheme.colorScheme.surface)
                ) {
                    if (previewSlide != null) {
                        SlidePreviewBox(slide = previewSlide, modifier = Modifier.fillMaxWidth())
                    } else {
                        Box(
                            Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tanpa template", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        selectedTemplate?.name ?: "Belum pilih template",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        selectedTemplate?.category ?: "Mulai dari kosong",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    // (Iterasi 94) Kategori & latar yang otomatis dipakai template ini.
                    if (selectedTemplate != null) {
                        val latar = remember(selectedTemplate.id) {
                            val p = TemplatePreview.paletteOf(selectedTemplate)
                            LatarKatalog.untukTema(selectedTemplate.id)
                                ?: LatarKatalog.cocok(p.bg1, p.accent)
                        }
                        Text(
                            "Latar: " + latar.nama + " · " +
                                KategoriAcara.label(latar.kategori) + " · " +
                                NuansaOrnamen.namaPendek(latar.nuansa),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = { showTemplateGallery = true },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                    ) { Text("Buka galeri template") }
                }
            }
            Spacer(Modifier.height(24.dp))

            PrimaryButton(
                text = if (vm.saving) "Menyimpan…" else "Simpan Acara",
                enabled = form.name.isNotBlank() && !vm.saving,
                onClick = { vm.save(false) { id -> onSaved(id) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Simpan sebagai Draft",
                enabled = form.name.isNotBlank() && !vm.saving,
                onClick = { vm.save(true) { id -> onSaved(id) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(32.dp))
        }
        if (duaPanel) {
            Row(Modifier.fillMaxSize().padding(padding).imePadding()) {
                Column(
                    Modifier
                        .weight(0.56f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianIsian()
                }
                Column(
                    Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianSimpan()
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                bagianIsian()
                bagianSimpan()
            }
        }
    }

    if (showTemplateGallery) {
        TemplateGallerySheet(
            templates = templates,
            selectedId = form.templateId,
            onSelect = { id -> vm.update { it.copy(templateId = id) } },
            onDismiss = { showTemplateGallery = false }
        )
    }

    if (showDatePicker) {
        val dpState = rememberDatePickerState(
            initialSelectedDateMillis = form.dateTimeMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { pendingDateMillis = it }
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Lanjut") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTimePicker) {
        // Pemilih jam Tanwir: cukup ketuk angka jam & menit (tanpa mengetik),
        // sama seperti form agenda dan teks berjalan.
        val acuanMillis = pendingDateMillis ?: form.dateTimeMillis
        val waktuAwal = Instant.ofEpochMilli(acuanMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
        JamPickerDialog(
            nilai = "%02d:%02d".format(waktuAwal.hour, waktuAwal.minute),
            bolehKosong = false,
            onDismiss = { showTimePicker = false },
            onPilih = { teks ->
                val (jam, menit) = uraiHhMm(teks) ?: (waktuAwal.hour to waktuAwal.minute)
                val newMillis = Instant.ofEpochMilli(acuanMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()
                    .atTime(jam, menit)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                vm.update { it.copy(dateTimeMillis = newMillis) }
                showTimePicker = false
            }
        )
    }
}

