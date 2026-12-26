package com.tanwir.majelisdisplay.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.automirrored.filled.BrandingWatermark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import com.tanwir.majelisdisplay.data.local.entity.DarkMode
import com.tanwir.majelisdisplay.data.report.BugReportRelay
import com.tanwir.majelisdisplay.di.LocalAppContainer
import com.tanwir.majelisdisplay.domain.toColor
import com.tanwir.majelisdisplay.domain.Brand
import com.tanwir.majelisdisplay.ui.common.BrandLockupCard
import com.tanwir.majelisdisplay.ui.common.PrimaryButton
import com.tanwir.majelisdisplay.ui.common.HiddenInfo
import com.tanwir.majelisdisplay.ui.common.SecondaryButton
import com.tanwir.majelisdisplay.ui.common.SectionCard
import com.tanwir.majelisdisplay.util.MediaStorage
import com.tanwir.majelisdisplay.util.MediaImport
import com.tanwir.majelisdisplay.util.StoragePolicy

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
    val container = com.tanwir.majelisdisplay.di.LocalAppContainer.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current

    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showAutoRestoreConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingRestoreIsZip by remember { mutableStateOf(false) }
    var brandColorPicker by remember { mutableStateOf(false) }

    // Form Brand Kit diinisialisasi dari pengaturan tersimpan.
    var showBugDialog by remember { mutableStateOf(false) }
    // Detail teknis relay disembunyikan agar layar tetap ramah pengguna.
    var relayAdvanced by remember { mutableStateOf(false) }
    var bugTitle by remember { mutableStateOf("") }
    var bugDescription by remember { mutableStateOf("") }
    var brandName by remember(settings) { mutableStateOf(settings?.brandName ?: "") }
    var brandTagline by remember(settings) { mutableStateOf(settings?.brandTagline ?: "") }

    val pickBrandLogo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (val result = container.mediaImportSync(uri, setOf("image"))) {
                is MediaImport.Success -> {
                    vm.saveBrand(brandName, brandTagline, result.path, settings?.brandColor ?: "#F2C879")
                    Toast.makeText(context, "Logo tersimpan", Toast.LENGTH_SHORT).show()
                }
                is MediaImport.Rejected ->
                    Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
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
            pendingRestoreIsZip = false
            showRestoreConfirm = true
        }
    }

    // Cadangan ZIP: JSON basis data + seluruh berkas media.
    val zipExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            vm.exportAllZip(uri) { count ->
                Toast.makeText(
                    context,
                    if (count != null) "Cadangan ZIP tersimpan ($count berkas media)"
                    else "Gagal membuat cadangan ZIP",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val zipImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
            pendingRestoreIsZip = true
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
            SettingsGroup("Tampilan & identitas")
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
                        Icons.AutoMirrored.Filled.BrandingWatermark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Bawaan: ${Brand.NAME} (${Brand.NAME_ARABIC}) — ${Brand.TAGLINE} " +
                            "Ganti dengan nama majelis Anda; nama, logo, dan warna dipakai sebagai " +
                            "chip di layar presentasi dan mengisi acara baru otomatis.",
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
                            "antar perangkat; pilih ZIP bila berkas media (gambar, " +
                            "video, audio, font) ikut dibawa.",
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
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Ekspor Cadangan ZIP (termasuk media)",
                    enabled = !vm.busy,
                    onClick = { zipExportLauncher.launch("majelis-display-backup.zip") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Pulihkan dari ZIP (media lengkap)",
                    enabled = !vm.busy,
                    onClick = {
                        zipImportLauncher.launch(
                            arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Catatan: memulihkan akan MENGGANTI seluruh data acara saat ini. " +
                        "Restore ZIP memeriksa ruang tersisa (batas adaptif) sebelum media dipindahkan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Spacer(Modifier.height(16.dp))

            SectionCard("Cadangan Otomatis Harian") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Aktifkan cadangan otomatis", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Setiap hari salinan lengkap disimpan di penyimpanan internal " +
                                "(maks 3 terbaru). Berjalan otomatis saat aplikasi dibuka.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings?.autoBackupEnabled == true,
                        onCheckedChange = { vm.setAutoBackup(it) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (vm.latestAutoBackup != null) "Cadangan terakhir: ${vm.latestAutoBackup}"
                    else "Belum ada cadangan otomatis.",
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.height(6.dp))
                TextButton(
                    enabled = vm.latestAutoBackup != null,
                    onClick = { showAutoRestoreConfirm = true }
                ) { Text("Pulihkan Cadangan Terakhir") }
            }
            Spacer(Modifier.height(16.dp))

            
            Spacer(Modifier.height(16.dp))

            SettingsGroup("Laporan kerusakan (offline)")
            HiddenInfo(
                title = "Info & contoh laporan kerusakan",
                explanation = "Setiap kali aplikasi berhenti mendadak, catatan teknis disimpan di " +
                    "HP ini tanpa internet. Catatan ini membantu memperbaiki masalah.",
                examples = listOf(
                    "Aplikasi menutup saat membuka Layar Presentasi.",
                    "Layar hitam lalu keluar sendiri ketika memutar video.",
                    "Remote tiba-tiba memutus sambungan."
                )
            )
            // Laporan crash tersimpan lokal — terpisah dari relay bug di bawah.
            SectionCard("Laporan Kerusakan") {
                val report = vm.lastCrash
                if (report != null) {
                    Text(
                        report.takeLast(1200),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.heightIn(max = 140.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(report))
                            Toast.makeText(context, "Laporan disalin", Toast.LENGTH_SHORT).show()
                        }) { Text("Salin") }
                        TextButton(onClick = { vm.clearCrashReport() }) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    Text(
                        "Tidak ada kerusakan tercatat. Bila aplikasi berhenti mendadak, " +
                            "laporannya tersimpan di sini (offline) untuk dilaporkan/diperbaiki.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            SettingsGroup("Bantuan & laporan masalah")
            SectionCard("Melaporkan masalah") {
                HiddenInfo(
                    title = "Info & contoh laporan",
                    explanation = "Sampaikan masalah atau usulan lewat tombol di bawah. Laporan berisi " +
                        "tulisan Anda + versi aplikasi + model HP; isi acara tidak ikut dikirim.",
                    examples = listOf(
                        "Fitur tidak berfungsi: \"Tombol impor media tidak membuka galeri\".",
                        "Tampilan salah: \"Teks Arab terpotong di slide ayat\".",
                        "Usulan: \"Mohon tambah ukuran huruf teks berjalan\"."
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Kirim otomatis saat aplikasi bermasalah", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Bila aplikasi tertutup sendiri, laporan dikirim sekali saat dibuka lagi " +
                                "agar masalahnya bisa diperbaiki.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings?.reportAutoSend == true,
                        onCheckedChange = { vm.setReportAutoSend(it) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = "Laporkan masalah",
                    onClick = { showBugDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
                if (vm.pendingReports > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${vm.pendingReports} laporan menunggu terkirim (akan dikirim otomatis " +
                                "saat ada internet)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            enabled = !vm.reportBusy,
                            onClick = { vm.flushPendingReports() }
                        ) { Text("Kirim sekarang") }
                    }
                }
                vm.reportStatus?.let { status ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = !vm.reportBusy,
                        onClick = { vm.sendCrashReportNow() }
                    ) { Text(if (vm.reportBusy) "Mengirim…" else "Kirim laporan kerusakan tersimpan") }
                }
                Text(
                    "Yang dikirim: judul, uraian, versi aplikasi, model perangkat, dan versi Android. " +
                        "Data acara (nama jamaah, isi slide, media) tidak ikut dikirim.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // ---- Pengaturan lanjutan: hanya untuk pengelola relay ----
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = { relayAdvanced = !relayAdvanced }) {
                    Text(if (relayAdvanced) "▲ Sembunyikan pengaturan relay" else "⚙ Pengaturan relay (pengelola)")
                }
                if (relayAdvanced) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(
                            "Bagian ini untuk pengurus yang mengelola server laporan. Pengguna biasa " +
                                "tidak perlu mengubahnya.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Aktifkan pengiriman ke server", Modifier.weight(1f))
                            Switch(
                                checked = settings?.reportEnabled == true,
                                onCheckedChange = { vm.setReportEnabled(it) }
                            )
                        }
                        var endpointText by remember(settings?.reportEndpoint) {
                            mutableStateOf(settings?.reportEndpoint ?: BugReportRelay.DEFAULT_ENDPOINT)
                        }
                        var appIdText by remember(settings?.reportAppId) {
                            mutableStateOf(settings?.reportAppId ?: "")
                        }
                        var appKeyText by remember(settings?.reportAppKey) {
                            mutableStateOf(settings?.reportAppKey ?: "")
                        }
                        OutlinedTextField(
                            value = endpointText,
                            onValueChange = { endpointText = it.trim() },
                            label = { Text("Alamat server laporan") },
                            singleLine = true,
                            isError = !(endpointText.startsWith("https://") || endpointText.startsWith("http://")),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = appIdText,
                            onValueChange = { appIdText = it.trim() },
                            label = { Text("Kode aplikasi (App ID)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = appKeyText,
                            onValueChange = { appKeyText = it.trim() },
                            label = { Text("Kunci aplikasi (App Key)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val buildAppId = com.tanwir.majelisdisplay.BuildConfig.REPORT_APP_ID
                        Text(
                            if (buildAppId.isBlank()) "Aplikasi ini belum membawa kode aplikasi bawaan."
                            else "Aplikasi ini sudah membawa kode bawaan ($buildAppId); kosongkan isian " +
                                "di atas untuk memakainya.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        PrimaryButton(
                            text = "Simpan pengaturan relay",
                            onClick = {
                                vm.setReportEndpoint(endpointText)
                                vm.setReportCredentials(appIdText, appKeyText)
                            },
                            enabled = endpointText != settings?.reportEndpoint ||
                                appIdText != settings?.reportAppId ||
                                appKeyText != settings?.reportAppKey,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            enabled = !vm.reportBusy,
                            onClick = { vm.testRelayCredentials() }
                        ) { Text("Tes kirim laporan uji") }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            SettingsGroup("Data & penyimpanan")
            SectionCard("Penyimpanan & Batas Media Adaptif") {
                HiddenInfo(
                    title = "Info & contoh batas media",
                    explanation = "Batas dihitung dari ruang kosong HP dan selalu menyisakan ruang " +
                        "cadangan. Mode Manual dipakai bila ingin angka tetap.",
                    examples = listOf(
                        "HP 64 GB dengan 20 GB kosong: berkas besar ditolak lebih awal.",
                        "Banyak video: pilih mode Manual dan tetapkan batas per berkas.",
                        "Ruang menipis: hapus media tidak terpakai dari menu Media."
                    )
                )
                // Indikator penggunaan penyimpanan.
                androidx.compose.material3.LinearProgressIndicator(
                    progress = {
                        if (stats.totalBytes > 0) {
                            ((stats.totalBytes - stats.freeBytes).toFloat() / stats.totalBytes)
                                .coerceIn(0f, 1f)
                        } else 0f
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                StatRow("Kapasitas HP", StoragePolicy.formatSize(stats.totalBytes))
                StatRow("Ruang bebas", StoragePolicy.formatSize(stats.freeBytes))
                StatRow("Cadangan sistem dijaga", StoragePolicy.formatSize(stats.reserveBytes))
                StatRow("Ruang bisa dipakai", StoragePolicy.formatSize(stats.usableBytes))
                StatRow("Media tersimpan", "${stats.mediaCount} berkas • ${StoragePolicy.formatSize(stats.mediaBytes)}")
                StatRow("Batas per berkas sekarang", StoragePolicy.formatSize(stats.perFileLimit))
                if (stats.lowSpace) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "⚠ Penyimpanan hampir penuh — impor dibatasi ketat. Hapus media yang tidak terpakai di Media Library.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(12.dp))

                // Mode batas media
                Text("Mode batas impor", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = (settings?.mediaMode ?: StoragePolicy.MODE_AUTO) == StoragePolicy.MODE_AUTO,
                        onClick = { vm.setMediaMode(StoragePolicy.MODE_AUTO) },
                        label = { Text("Otomatis (ikuti HP)") }
                    )
                    FilterChip(
                        selected = (settings?.mediaMode ?: "") == StoragePolicy.MODE_MANUAL,
                        onClick = { vm.setMediaMode(StoragePolicy.MODE_MANUAL) },
                        label = { Text("Manual") }
                    )
                }
                Spacer(Modifier.height(10.dp))
                if ((settings?.mediaMode ?: "") == StoragePolicy.MODE_MANUAL) {
                    NumberField(
                        label = "Batas per berkas manual (MB)",
                        value = (settings?.mediaManualMaxMb ?: 1024).toString()
                    ) { vm.setMediaManualMaxMb(it.toIntOrNull() ?: 1024) }
                    Spacer(Modifier.height(6.dp))
                }
                NumberField(
                    label = "Batas maksimum keamanan (MB)",
                    value = (settings?.mediaHardMaxMb ?: 4096).toString()
                ) { vm.setMediaHardMaxMb(it.toIntOrNull() ?: 4096) }
                Spacer(Modifier.height(6.dp))
                NumberField(
                    label = "Cadangan sistem (MB)",
                    value = (settings?.mediaReserveMb ?: 2048).toString()
                ) { vm.setMediaReserveMb(it.toIntOrNull() ?: 2048) }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Video dapat berukuran GB di HP berkapasitas besar; HP kecil tetap terlindungi. " +
                        "Impor tidak akan pernah menghabiskan ruang cadangan sistem.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                StatRow("Acara", "${stats.events}")
                StatRow("Slide", "${stats.slides}")
                StatRow("Butir agenda", "${stats.agenda}")
                StatRow("Pustaka Islami", "${stats.contentCount} konten")
                StatRow("Template", "${stats.templateCount} tersimpan")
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

            SettingsGroup("Jaringan & voting")
            SectionCard("Voting penonton (Wi-Fi lokal)") {
                HiddenInfo(
                    title = "Info & contoh voting",
                    explanation = "Penonton memilih lewat halaman web di Wi-Fi yang sama — tanpa " +
                        "aplikasi tambahan dan tanpa internet. Bukan pemungutan suara resmi.",
                    examples = listOf(
                        "Memilih tema kajian berikutnya.",
                        "Menilai penampilan peserta lomba.",
                        "Kuis interaktif: penonton memilih jawaban A/B/C."
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Halaman voting untuk penonton", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Saat Layar Presentasi dibuka, HP ini menyajikan halaman pemilihan " +
                                "lewat Wi-Fi lokal. Penonton memindai QR di slide voting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings?.voteServerEnabled == true,
                        onCheckedChange = { vm.setVoteServerEnabled(it) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                var portText by remember(settings?.votePort) {
                    mutableStateOf(settings?.votePort?.toString() ?: "8081")
                }
                val portValue = portText.toIntOrNull()
                OutlinedTextField(
                    value = portText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(5)
                        portText = digits
                    },
                    label = { Text("Port halaman voting") },
                    supportingText = {
                        Text(
                            when {
                                portValue == null -> "Isi angka port 1024–65535."
                                portValue < 1024 || portValue > 65535 ->
                                    "Port harus 1024–65535 agar tidak bentrok dengan port sistem."
                                portValue == settings?.votePort ->
                                    "Dipakai saat ini. Alamat: " +
                                        (vm.voteUrl(portValue) ?: "Wi-Fi belum tersambung")
                                else -> "Alamat baru: " +
                                    (vm.voteUrl(portValue) ?: "Wi-Fi belum tersambung")
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    singleLine = true,
                    isError = portValue != null && (portValue < 1024 || portValue > 65535),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                TextButton(
                    enabled = portValue != null && portValue in 1024..65535 &&
                        portValue != settings?.votePort,
                    onClick = { portValue?.let { vm.setVotePort(it) } }
                ) { Text("Simpan port") }
                Text(
                    "Bila halaman tidak terbuka, pastikan Wi-Fi sama dan jaringan tidak mengisolasi " +
                        "antar-perangkat. Ubah port bila bentrok dengan aplikasi lain.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))

            SettingsGroup("Tentang aplikasi")
            SectionCard("Tentang") {
                BrandLockupCard()
                Spacer(Modifier.height(10.dp))
                Text(Brand.ABOUT_LINE, fontWeight = FontWeight.SemiBold)
                Text(
                    Brand.CATEGORY,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    Brand.TAGLINE,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val buildVersion = com.tanwir.majelisdisplay.BuildConfig.VERSION_NAME
                val buildCode = com.tanwir.majelisdisplay.BuildConfig.VERSION_CODE
                val isDebug = com.tanwir.majelisdisplay.BuildConfig.DEBUG
                Text(
                    "Versi $buildVersion (kode $buildCode) · ${if (isDebug) "debug" else "rilis"} · " +
                        "paket ${context.packageName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = {
                    vm.replayOnboarding()
                    Toast.makeText(
                        context,
                        "Panduan memulai akan tampil saat aplikasi dibuka lagi",
                        Toast.LENGTH_SHORT
                    ).show()
                }) { Text("Putar ulang panduan memulai") }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Bila pemasangan APK gagal: hapus versi lama lebih dulu (tanda tangan build " +
                        "debug berbeda antar-mesin), izinkan 'Instal dari sumber tidak dikenal', " +
                        "matikan sementara Play Protect, dan pastikan ruang kosong ≥ 300 MB.",
                    style = MaterialTheme.typography.labelSmall,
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

    if (showBugDialog) {
        AlertDialog(
            onDismissRequest = { showBugDialog = false },
            title = { Text("Laporkan bug / fitur tidak berfungsi") },
            text = {
                Column {
                    OutlinedTextField(
                        value = bugTitle,
                        onValueChange = { bugTitle = it.take(120) },
                        label = { Text("Judul singkat") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bugDescription,
                        onValueChange = { bugDescription = it.take(4000) },
                        label = { Text("Apa yang terjadi? (langkah, layar, pesan galat)") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.reportBusy && bugDescription.isNotBlank(),
                    onClick = {
                        vm.sendManualReport(bugTitle, bugDescription)
                        showBugDialog = false
                    }
                ) { Text("Kirim") }
            },
            dismissButton = {
                TextButton(onClick = { showBugDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showAutoRestoreConfirm) {

        AlertDialog(
            onDismissRequest = { showAutoRestoreConfirm = false },
            title = { Text("Pulihkan cadangan otomatis?") },
            text = {
                Text(
                    "Seluruh data saat ini akan DIGANTI dengan cadangan otomatis terakhir" +
                        (vm.latestAutoBackup?.let { " ($it)" } ?: "") + ". Lanjutkan?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showAutoRestoreConfirm = false
                    vm.restoreAutoBackup { count ->
                        Toast.makeText(
                            context,
                            if (count != null) "$count acara dipulihkan dari cadangan otomatis"
                            else "Cadangan tidak tersedia/tidak valid",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) { Text("Pulihkan", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showAutoRestoreConfirm = false }) { Text("Batal") }
            }
        )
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
                    val isZip = pendingRestoreIsZip
                    pendingRestoreUri = null
                    pendingRestoreIsZip = false
                    if (uri != null) {
                        if (isZip) {
                            vm.importZip(uri) { count ->
                                Toast.makeText(
                                    context,
                                    if (count != null) "$count acara dipulihkan + media" else "Berkas ZIP tidak valid / ruang tidak cukup",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } else {
                            vm.importAll(uri) { count ->
                                Toast.makeText(
                                    context,
                                    if (count != null) "$count acara dipulihkan" else "Berkas cadangan tidak valid",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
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

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = { text -> onChange(text.filter { it.isDigit() }.take(6)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

/** Label pemisah kelompok pengaturan agar halaman tidak terasa seperti daftar panjang. */
@Composable
private fun SettingsGroup(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}
