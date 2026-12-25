package com.tanwir.majelisdisplay.ui.editor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.domain.toColor
import com.tanwir.majelisdisplay.ui.common.PrimaryButton
import com.tanwir.majelisdisplay.ui.common.SecondaryButton
import com.tanwir.majelisdisplay.util.Format
import com.tanwir.majelisdisplay.util.MediaStorage
import com.tanwir.majelisdisplay.util.MediaImport
import com.tanwir.majelisdisplay.di.LocalAppContainer
import android.widget.Toast
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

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
    val container = com.tanwir.majelisdisplay.di.LocalAppContainer.current

    val pickLogo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (val result = container.mediaImportSync(uri, setOf("image"))) {
                is MediaImport.Success -> vm.setLogo(result.path)
                is MediaImport.Rejected ->
                    Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
            }
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDateMillis by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (form.isNew) "Acara Baru" else "Edit Acara") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = form.name,
                onValueChange = { value -> vm.update { it.copy(name = value) } },
                label = { Text("Nama acara *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            // Tanggal & jam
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
                        Icons.Filled.CalendarMonth,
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
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = form.location,
                onValueChange = { value -> vm.update { it.copy(location = value) } },
                label = { Text("Lokasi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = form.organizer,
                onValueChange = { value -> vm.update { it.copy(organizer = value) } },
                label = { Text("Penyelenggara") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // Logo
            Text("Logo organisasi / majelis", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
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
                        Icon(Icons.Filled.Close, contentDescription = "Hapus logo")
                    }
                }
            }
            Spacer(Modifier.height(20.dp))

            // Template
            Text("Pilih template tampilan", style = MaterialTheme.typography.titleSmall)
            Text(
                "Template membuat agenda & slide awal secara otomatis (diterapkan saat acara baru dibuat).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(templates, key = { it.id }) { template ->
                    TemplateMiniCard(
                        template = template,
                        palette = vm.decodePalette(template),
                        selected = form.templateId == template.id,
                        onClick = { vm.update { it.copy(templateId = template.id) } }
                    )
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
        val tpState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pilih jam mulai") },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                TextButton(onClick = {
                    val dateMillis = pendingDateMillis
                    if (dateMillis != null) {
                        val newMillis = Instant.ofEpochMilli(dateMillis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                            .atTime(tpState.hour, tpState.minute)
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli()
                        vm.update { it.copy(dateTimeMillis = newMillis) }
                    }
                    showTimePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun TemplateMiniCard(
    template: EventTemplateEntity,
    palette: com.tanwir.majelisdisplay.domain.PaletteSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .width(150.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Row {
            Box(
                Modifier.weight(1f).height(18.dp)
                    .background(palette.bg1.toColor(), RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier.weight(1f).height(18.dp)
                    .background(palette.bg2.toColor(), RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier.weight(1f).height(18.dp)
                    .background(palette.accent.toColor(), RoundedCornerShape(4.dp))
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            template.name,
            style = MaterialTheme.typography.labelLarge,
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
    }
}
