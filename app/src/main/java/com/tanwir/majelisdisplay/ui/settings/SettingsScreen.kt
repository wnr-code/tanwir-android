package com.tanwir.majelisdisplay.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import com.tanwir.majelisdisplay.data.local.entity.DarkMode
import com.tanwir.majelisdisplay.domain.toColor
import com.tanwir.majelisdisplay.ui.common.PrimaryButton
import com.tanwir.majelisdisplay.ui.common.SecondaryButton
import com.tanwir.majelisdisplay.ui.common.SectionCard
import com.tanwir.majelisdisplay.util.MediaStorage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    onBack: () -> Unit,
    onOpenTheme: () -> Unit = {}
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var brandColorPicker by remember { mutableStateOf(false) }

    // Form Brand Kit diinisialisasi dari pengaturan tersimpan.
    var brandName by remember(settings) { mutableStateOf(settings?.brandName ?: "") }
    var brandTagline by remember(settings) { mutableStateOf(settings?.brandTagline ?: "") }

    val pickBrandLogo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            MediaStorage.importUri(context, uri, setOf("image"))?.let { path ->
                vm.saveBrand(brandName, brandTagline, path, settings?.brandColor ?: "#F2C879")
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            vm.exportAll(uri) { ok ->
                Toast.makeText(
                    context,
                    if (ok) "Cadangan lengkap tersimpan" else "Gagal membuat cadangan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
            showRestoreConfirm = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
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
            SectionCard("Tampilan") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Mode terang / gelap", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = (settings?.darkMode ?: DarkMode.SYSTEM) == DarkMode.SYSTEM,
                        onClick = { vm.setDarkMode(DarkMode.SYSTEM) },
                        label = { Text("Sistem") }
                    )
                    FilterChip(
                        selected = (settings?.darkMode ?: "") == DarkMode.LIGHT,
                        onClick = { vm.setDarkMode(DarkMode.LIGHT) },
                        label = { Text("Terang") }
                    )
                    FilterChip(
                        selected = (settings?.darkMode ?: "") == DarkMode.DARK,
                        onClick = { vm.setDarkMode(DarkMode.DARK) },
                        label = { Text("Gelap") }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Preset tema, radius, dan kedalaman 3D diatur di Theme Studio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenTheme) { Text("Buka") }
                }
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("Brand Kit — Identitas Organisasi") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        Icons.Filled.BrandingWatermark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Nama organisasi, logo, dan warna ditampilkan sebagai chip di layar presentasi, dan mengisi acara baru secara otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text("Nama organisasi / majelis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = brandTagline,
                    onValueChange = { brandTagline = it },
                    label = { Text("Tagline / motto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Logo", Modifier.weight(1f))
                    TextButton(onClick = {
                        pickBrandLogo.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) { Text(if (settings?.brandLogoPath.isNullOrBlank()) "Pilih" else "Ganti") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Warna aksen brand", Modifier.weight(1f))
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background((settings?.brandColor ?: "#F2C879").toColor())
                            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, androidx.compose.foundation.shape.CircleShape)
                            .clickable { brandColorPicker = true }
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = "Simpan Brand Kit",
                    onClick = {
                        vm.saveBrand(
                            brandName,
                            brandTagline,
                            settings?.brandLogoPath ?: "",
                            settings?.brandColor ?: "#F2C879"
                        )
                        Toast.makeText(context, "Brand Kit tersimpan", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("Backup & Restore Seluruh Data") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.Backup,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Cadangan berisi semua acara (agenda, slide, teks berjalan), " +
                            "template pribadi, dan pengaturan. Berkas JSON dapat dipindah " +
                            "antar perangkat untuk restore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = if (vm.busy) "Memproses…" else "Ekspor Cadangan Lengkap",
                    enabled = !vm.busy,
                    onClick = { exportLauncher.launch("majelis-display-backup.json") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Pulihkan dari Berkas",
                    enabled = !vm.busy,
                    onClick = { importLauncher.launch(arrayOf("application/json")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Catatan: memulihkan akan MENGGANTI seluruh data acara saat ini.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("Penyimpanan") {
                StatRow("Acara", "${stats.events}")
                StatRow("Slide", "${stats.slides}")
                StatRow("Butir agenda", "${stats.agenda}")
                StatRow("Berkas media", "${stats.mediaCount}")
                StatRow("Ukuran media", formatBytes(stats.mediaBytes))
                Text(
                    "Semua data tersimpan lokal di perangkat — pengoperasian 100% offline.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("Reset") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.RestartAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Kembalikan tema ke bawaan (Islamic Emerald, radius & kedalaman mengikuti preset).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Reset Pengaturan Tema",
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("Tentang") {
                Text(
                    "Majelis Display — Offline Event Presentation Studio",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Versi 0.3.0 (build iterasi 3)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "• Remote control berjalan via Wi-Fi lokal (port 57823) tanpa internet.\n" +
                        "• Pustaka konten Islami bawaan memuat sumber masing-masing; perhatikan lisensi saat menambah materi baru.\n" +
                        "• Perangkat layar & operator dapat berjumlah lebih dari satu secara bersamaan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(48.dp))
        }
    }

    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false; pendingRestoreUri = null },
            title = { Text("Pulihkan cadangan?") },
            text = {
                Text(
                    "Seluruh acara, agenda, slide, teks berjalan, dan template pribadi " +
                        "yang ada saat ini akan DIGANTI dengan isi berkas cadangan. Lanjutkan?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showRestoreConfirm = false
                    val uri = pendingRestoreUri
                    pendingRestoreUri = null
                    if (uri != null) {
                        vm.importAll(uri) { count ->
                            Toast.makeText(
                                context,
                                if (count != null) "$count acara dipulihkan" else "Berkas cadangan tidak valid",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }) {
                    Text("Pulihkan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false; pendingRestoreUri = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (brandColorPicker) {
        com.tanwir.majelisdisplay.ui.common.ColorSwatchPickerDialog(
            title = "Warna aksen brand",
            currentHex = settings?.brandColor ?: "#F2C879",
            onPick = { hex ->
                vm.saveBrand(
                    brandName, brandTagline, settings?.brandLogoPath ?: "", hex
                )
            },
            onDismiss = { brandColorPicker = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset pengaturan tema?") },
            text = { Text("Data acara tidak terpengaruh. Hanya tema aplikasi kembali ke bawaan.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    vm.resetTheme()
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000f)
    bytes >= 1_000 -> "${bytes / 1_000} KB"
    else -> "$bytes B"
}
