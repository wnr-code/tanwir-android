@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.tanwir.studio.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.BrandingWatermark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import android.widget.Toast
import com.tanwir.studio.data.local.entity.DarkMode
import com.tanwir.studio.di.LocalAppContainer
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.data.report.BugReportRelay
import com.tanwir.studio.data.report.RelayWire
import com.tanwir.studio.domain.Brand
import com.tanwir.studio.ui.common.BrandLockupCard
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.HiddenInfo
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.ui.common.SectionCard
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.util.MediaStorage
import com.tanwir.studio.util.MediaImport
import com.tanwir.studio.util.StoragePolicy
import com.tanwir.studio.domain.KunciNav
import com.tanwir.studio.domain.RingkasanPanel
import com.tanwir.studio.ui.common.PanelPrefs
import com.tanwir.studio.ui.nav.NavDockPrefs
import com.tanwir.studio.ui.nav.PosisiNav
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.ui.common.IsiDialogGulir

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    onBack: () -> Unit,
    onOpenTheme: () -> Unit = {},
    onOpenReport: () -> Unit = {}
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val container = com.tanwir.studio.di.LocalAppContainer.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current

    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showAutoRestoreConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingRestoreIsZip by remember { mutableStateOf(false) }
    var brandColorPicker by remember { mutableStateOf(false) }

    // Form Brand Kit diinisialisasi dari pengaturan tersimpan.
    var brandName by remember(settings) { mutableStateOf(settings?.brandName ?: "") }
    var brandTagline by remember(settings) { mutableStateOf(settings?.brandTagline ?: "") }

    val scope = rememberCoroutineScope()

    val pickBrandLogo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = container.mediaImport(uri, setOf("image"))) {
                    is MediaImport.Success -> {
                        vm.saveBrand(
                            brandName,
                            brandTagline,
                            result.path,
                            settings?.brandColor ?: "#F2C879"
                        )
                        Toast.makeText(context, "Logo tersimpan", Toast.LENGTH_SHORT).show()
                    }
                    is MediaImport.Rejected ->
                        Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
                }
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
                    if (ok) "Cadangan lengkap tersimpan"
                    else "Gagal membuat cadangan: ${vm.galatEkspor ?: "penyimpanan tidak bisa ditulis"}",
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
            vm.periksaCadangan(uri)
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
                    else "Gagal membuat cadangan ZIP: ${vm.galatEkspor ?: "penyimpanan tidak bisa ditulis"}",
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
            // Iterasi 62: isi ZIP dibaca lebih dulu (tanpa mengekstrak) agar
            // pengguna tahu jumlah acara + berkas media sebelum data diganti.
            vm.periksaCadangan(uri, isZip = true)
            showRestoreConfirm = true
        }
    }

    val lanskap = lanskapSekarang()

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(judul = "Pengaturan", onBack = onBack)
            } else {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
            }
        }
    ) { padding ->
        // Iterasi 92: di lanskap pengaturan dibagi dua panel — identitas &
        // cadangan di kiri, bantuan/data/jaringan di kanan, jadi tidak perlu
        // menggulir jauh untuk berpindah urusan.
        val duaPanel = duaPanelAktif()
        val bagianAplikasi: @Composable ColumnScope.() -> Unit = {
            SettingsGroup("Navigasi")
            SectionCard("Posisi navigasi") {
                Text(
                    "Pilih tempat navigasi utama: melayang di tepi kanan, tepi kiri, " +
                        "atau kapsul di bawah. Di lanskap, navigasi selalu di samping " +
                        "agar tinggi layar tidak termakan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                val posisiSekarang = NavDockPrefs.posisi.value
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = posisiSekarang == PosisiNav.KANAN,
                        onClick = { NavDockPrefs.setPosisi(context, PosisiNav.KANAN) },
                        label = { Text("Kanan") }
                    )
                    FilterChip(
                        selected = posisiSekarang == PosisiNav.KIRI,
                        onClick = { NavDockPrefs.setPosisi(context, PosisiNav.KIRI) },
                        label = { Text("Kiri") }
                    )
                    FilterChip(
                        selected = posisiSekarang == PosisiNav.BAWAH,
                        onClick = { NavDockPrefs.setPosisi(context, PosisiNav.BAWAH) },
                        label = { Text("Bawah") }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Pilihan ini tersimpan di HP ini, ikut tersimpan dalam berkas cadangan, " +
                        "dan bisa diubah kapan saja lewat tombol panah pada dock.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Spacer(Modifier.height(2.dp))
                // Iterasi 72–73: keadaan tiap panel ditampilkan sekaligus bisa diubah
                // di sini. Inilah bagian tampilan yang ikut tercadang dan dipulihkan,
                // jadi pengguna tidak perlu mencari tombol sembunyikan di tiap layar.
                Text(
                    "Panel pendamping — ketuk untuk menampilkan/menyembunyikan:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                // Iterasi 97: dulu dipaksa dua kolom; di HP 360 dp label panjang
                // ("Kamera & jendela ✓") meluber keluar kartu. FlowRow membungkus
                // otomatis sesuai lebar yang tersedia.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    KunciNav.PANEL_DIKENAL.forEach { kunci ->
                        val terbuka = PanelPrefs.terbuka(kunci)
                        FilterChip(
                            selected = terbuka,
                            onClick = { PanelPrefs.ubah(context, kunci, !terbuka) },
                            label = {
                                Text("${RingkasanPanel.label(kunci)} ${if (terbuka) "✓" else "✕"}")
                            }
                        )
                    }
                }
                Text(
                    "Saat ini: ${PanelPrefs.ringkas()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        NavDockPrefs.setPosisi(context, PosisiNav.KANAN)
                        NavDockPrefs.setDockTerbuka(context, true)
                        PanelPrefs.kembalikanBawaan(context)
                    }
                ) { Text("Kembalikan tampilan bawaan") }
            }
            Spacer(Modifier.height(4.dp))

            SettingsGroup("Tampilan & identitas")
            SectionCard("Tampilan") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Rounded.DarkMode,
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
                        Icons.Rounded.Palette,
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
                        Icons.AutoMirrored.Rounded.BrandingWatermark,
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
                        Icons.Rounded.Backup,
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
                    onClick = { exportLauncher.launch(vm.namaBerkasCadangan(zip = false)) },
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
                    onClick = { zipExportLauncher.launch(vm.namaBerkasCadangan(zip = true)) },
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
                    "Sejak versi 0.7.0, cadangan juga menyimpan pengaturan tampilan " +
                        "(posisi navigasi Kanan/Kiri/Bawah dan panel yang disembunyikan), " +
                        "jadi HP baru langsung terasa sama seperti sebelumnya.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    "Catatan: sebelum memulihkan, aplikasi membaca isi berkas lebih dulu " +
                        "(tanpa mengubah data). Memulihkan akan MENGGANTI seluruh data acara saat ini. " +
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

        }
        val bagianData: @Composable ColumnScope.() -> Unit = {
            // Iterasi 97: dulu "Laporan Kerusakan" berdiri sendiri di atas
            // kelompok "Bantuan" sehingga tampak milik bagian sebelumnya.
            // Sekarang keduanya satu kelompok: apa yang tersimpan di HP ini dan
            // ke mana melaporkannya.
            SettingsGroup("Bantuan & laporan")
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
            SectionCard("Laporan kerusakan di HP ini") {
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
                        "Tidak ada kerusakan baru. Bila aplikasi berhenti mendadak, " +
                            "laporannya tersimpan di sini (offline) untuk dilaporkan/diperbaiki.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Catatan yang sudah terkirim disimpan terpisah supaya tidak
                    // terkirim ulang dan tidak memenuhi daftar isu.
                    if (vm.lastCrashSent != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Catatan terakhir sudah dikirim ke kanal laporan. Salin bila " +
                                "ingin menyimpan sendiri.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(vm.lastCrashSent.orEmpty()))
                            Toast.makeText(context, "Catatan terkirim disalin", Toast.LENGTH_SHORT).show()
                        }) { Text("Salin catatan terkirim") }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            SectionCard("Laporkan masalah ke pengembang") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(Modifier.padding(start = 10.dp)) {
                        Text("Ada yang tidak berjalan?", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Buka halaman khusus untuk menulis laporan. Tidak perlu mengisi " +
                                "pengaturan apa pun — cukup ceritakan masalahnya.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                // Kesiapan pengiriman otomatis — bahasa awam, tanpa alamat/kunci.
                Text(
                    RelayWire.statusRingkas(BugReportRelay.siapKirim(settings)),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (BugReportRelay.siapKirim(settings)) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                )
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = "Buka halaman laporan",
                    onClick = onOpenReport,
                    modifier = Modifier.fillMaxWidth()
                )
                HiddenInfo(
                    title = "Info & contoh",
                    explanation = "Laporan dipakai untuk memperbaiki aplikasi. Isi acara Anda tidak ikut " +
                        "dikirim, dan pengiriman berjalan sendiri di latar belakang.",
                    examples = listOf(
                        "Aplikasi tertutup saat menekan Tayangkan.",
                        "Tulisan Arab terpotong di slide ayat.",
                        "Usulan: tambah ukuran huruf teks berjalan."
                    )
                )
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
                        Icons.Rounded.RestartAlt,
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
                val buildVersion = com.tanwir.studio.BuildConfig.VERSION_NAME
                val buildCode = com.tanwir.studio.BuildConfig.VERSION_CODE
                val isDebug = com.tanwir.studio.BuildConfig.DEBUG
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
        if (duaPanel) {
            Row(Modifier.fillMaxSize().padding(padding)) {
                Column(
                    Modifier
                        .weight(0.52f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianAplikasi()
                }
                Column(
                    Modifier
                        .weight(0.48f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    bagianData()
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                bagianAplikasi()
                bagianData()
            }
        }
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
            onDismissRequest = {
                vm.batalkanPeriksaCadangan()
                showRestoreConfirm = false
                pendingRestoreUri = null
            },
            title = { Text("Pulihkan cadangan?") },
            text = {
                IsiDialogGulir {
                    Column {
                        Text(
                            "Seluruh acara, agenda, slide, teks berjalan, dan template pribadi " +
                                "yang ada saat ini akan DIGANTI dengan isi berkas cadangan. Lanjutkan?"
                        )
                        if (vm.memeriksaCadangan) {
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    vm.ringkasPulihkan.ifBlank { "Membaca isi berkas…" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { vm.batalkanPeriksaCadangan() }) {
                                    Text("Batalkan")
                                }
                            }
                        } else if (vm.ringkasPulihkan.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                // Iterasi 74: ringkasan sudah menjelaskan dirinya sendiri
                                // ("3 acara · …", "Berkas cadangan ini tidak berisi data"),
                                // jadi awalan "Isi berkas:" hanya membuat kalimat ganda.
                                vm.ringkasPulihkan,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (vm.ringkasSiapPulihkan) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                            )
                        }
                        if (pendingRestoreIsZip) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Berkas media di dalam ZIP akan disalin ke penyimpanan aplikasi " +
                                    "setelah ruang tersisa diperiksa.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.memeriksaCadangan && vm.ringkasSiapPulihkan,
                    onClick = {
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
                                        if (count != null) "$count acara dipulihkan + media"
                                        else "Pemulihan gagal: ${vm.galatPulihkan ?: "berkas ZIP tidak valid"}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } else {
                                vm.importAll(uri) { count ->
                                    Toast.makeText(
                                        context,
                                        if (count != null) "$count acara dipulihkan"
                                        else "Pemulihan gagal: ${vm.galatPulihkan ?: "berkas cadangan tidak valid"}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                ) {
                    Text("Pulihkan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.batalkanPeriksaCadangan()
                    showRestoreConfirm = false
                    pendingRestoreUri = null
                }) {
                    Text("Batal")
                }
            }
        )
    }

    if (brandColorPicker) {
        com.tanwir.studio.ui.common.ColorSwatchPickerDialog(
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
