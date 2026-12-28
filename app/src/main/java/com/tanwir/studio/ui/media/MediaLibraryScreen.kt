package com.tanwir.studio.ui.media

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.tanwir.studio.data.local.entity.MediaCategory
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.ui.common.PilTampilkanPanel
import com.tanwir.studio.ui.common.ingatPanelTerbuka
import com.tanwir.studio.ui.common.TombolSembunyikanPanel
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.ConfirmDialog
import com.tanwir.studio.ui.common.EmptyState
import com.tanwir.studio.util.Format
import com.tanwir.studio.util.MediaStorage
import com.tanwir.studio.ui.common.HiddenInfo
import com.tanwir.studio.util.StoragePolicy
import java.io.File
import com.tanwir.studio.ui.common.IsiDialogGulir

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaLibraryScreen(
    vm: MediaLibraryViewModel,
    onBack: () -> Unit
) {
    val items by vm.items.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by vm.categoryFilter.collectAsStateWithLifecycle()
    var previewItem by remember { mutableStateOf<MediaItemEntity?>(null) }
    var importCategory by remember { mutableStateOf(MediaCategory.FOTO) }
    var showCustomCategoryDialog by remember { mutableStateOf(false) }
    var customCategoryName by remember { mutableStateOf("") }
    var fabMenuOpen by remember { mutableStateOf(false) }
    var hapusItem by remember { mutableStateOf<MediaItemEntity?>(null) }
    // Iterasi 63: di lanskap lebar, kisi di kiri & detail berkas di kanan.
    // Iterasi 64: teks penjelasan & kartu penyimpanan diringkas di lanskap agar
    // kisi tetap punya ruang (tinggi layar lanskap hanya ±335 dp).
    val lanskap = lanskapSekarang()
    val duaPanel = duaPanelAktif()
    // Panel detail berkas dapat disembunyikan (Iterasi 65).
    val tampilDetail = ingatPanelTerbuka("media_detail")
    var dipilih by remember { mutableStateOf<MediaItemEntity?>(null) }
    val konteks = androidx.compose.ui.platform.LocalContext.current

    // Pilihan awal: berkas pertama, supaya panel kanan tidak kosong saat dibuka.
    LaunchedEffect(items, duaPanel) {
        if (duaPanel && (dipilih == null || items.none { it.id == dipilih?.id })) {
            dipilih = items.firstOrNull()
        }
    }

    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) vm.precheck(uris, importCategory)
    }

    // Video & audio dipilih lewat dokumen (mime video/* dan audio/*).
    val pickVideoAudio = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) vm.precheck(uris, importCategory)
    }

    // Semua berkas: jenis ditentukan dari isi berkas (magic bytes), MIME, lalu
    // nama. Menyelamatkan berkas dari WhatsApp/Drive yang MIME-nya kosong.
    val pickAnyFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) vm.precheck(uris, importCategory, autoKategori = true)
    }

    val isLebar = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(
                    judul = "Media Library",
                    onBack = onBack,
                    aksi = {
                        IconButton(onClick = { fabMenuOpen = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Impor media")
                        }
                    }
                )
            } else {
                androidx.compose.material3.TopAppBar(
                    title = { Text("Media Library") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            // Di lanskap tombol impor pindah ke bar judul: FAB sebelumnya menutupi
            // kolom pencarian pada layar 335 dp (laporan pengguna).
            if (!lanskap) {
                // Tanpa pengangkatan tambahan: NavHost sudah menyisakan ruang untuk
                // kapsul navigasi. Menu dropdown diganti dialog agar tidak terpotong
                // atau muncul di luar layar pada layar kecil.
                ExtendedFloatingActionButton(
                    onClick = { fabMenuOpen = true },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Impor Media") }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            if (!lanskap) {
                Text(
                    "Kategori dapat dipilih sebelum impor; pencarian menyaring nama berkas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
            if (!lanskap) HiddenInfo(
                title = "Info & contoh media",
                explanation = "Semua berkas disalin ke dalam HP agar presentasi tetap jalan tanpa " +
                    "internet. Jenis berkas dikenali otomatis dari isinya (bukan hanya dari " +
                    "nama), jadi berkas dari WhatsApp/Drive yang ekstensinya hilang tetap masuk. " +
                    "Batas ukuran mengikuti ruang kosong yang tersedia.",
                examples = listOf(
                    "Gambar latar slide: JPG/PNG, idealnya 1920×1080.",
                    "Video pembuka 1–2 menit: MP4 (H.264) paling aman untuk semua TV.",
                    "Audio murottal: MP3, pilih slide yang menautkan berkas audio."
                )
            )

            // Progres singkat: pemeriksaan jenis berkas & penyalinan berjalan di
            // latar belakang, jadi pengguna tetap melihat kegiatan aplikasi.
            if (vm.busy) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Memeriksa & menyalin berkas…",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Indikator penyimpanan adaptif + peringatan hampir penuh.
            val storageSnap by vm.storage.collectAsStateWithLifecycle()
            var showStorageInfo by remember { mutableStateOf(false) }
            storageSnap?.let { snap ->
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Media: ${StoragePolicy.formatSize(snap.mediaBytes)} • Ruang bisa dipakai: " +
                                StoragePolicy.formatSize(snap.usableBytes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showStorageInfo = !showStorageInfo }) {
                            Text(
                                if (snap.lowSpace) "⚠ Hampir penuh" else "Batas: " +
                                    StoragePolicy.formatSize(snap.perFileLimit)
                            )
                        }
                    }
                    if (!lanskap) {
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = {
                                if (snap.totalBytes > 0) {
                                    ((snap.totalBytes - snap.freeBytes).toFloat() / snap.totalBytes)
                                        .coerceIn(0f, 1f)
                                } else 0f
                            },
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                        )
                    }
                    if (showStorageInfo) {
                        Text(
                            "Mode ${if (snap.modeAuto) "Otomatis (mengikuti kapasitas HP)" else "Manual"} • " +
                                "Cadangan sistem ${StoragePolicy.formatSize(snap.reserveBytes)} dijaga. " +
                                "Atur di Pengaturan → Penyimpanan & Batas Media.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (snap.lowSpace) {
                        Text(
                            "⚠ Ruang bisa dipakai tinggal ${StoragePolicy.formatSize(snap.usableBytes)}. " +
                                "Pertimbangkan menghapus media yang tidak terpakai.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (!lanskap) {
                    Spacer(Modifier.height(4.dp))
                    Row {
                        TextButton(onClick = {
                            vm.computeUnused { count, bytes ->
                                if (count == 0) {
                                    vm.showCleanupMessage("Tidak ada media yang tidak terpakai.")
                                } else {
                                    vm.requestCleanup(count, bytes)
                                }
                            }
                        }) { Text("Hapus Media Tidak Terpakai") }
                        TextButton(onClick = { vm.repairExtensions() }) {
                            Text("Rapikan Jenis Berkas")
                        }
                    }
                    }
                    vm.cleanupMessage?.let { message ->
                        Text(
                            message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { vm.setQuery(it) },
                placeholder = {
                    Text(
                        "Cari berkas media…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
                    .then(if (lanskap) Modifier.height(50.dp) else Modifier)
            )
            Spacer(Modifier.height(if (lanskap) 4.dp else 8.dp))

            // Pilih kategori untuk impor berikutnya + filter tampilan
            // (kategori bawaan + kategori kustom dari media yang sudah ada).
            val knownCategories = listOf(
                MediaCategory.FOTO, MediaCategory.LOGO, MediaCategory.BACKGROUND,
                MediaCategory.ORNAMEN, MediaCategory.VIDEO, MediaCategory.AUDIO
            )
            val allMedia by vm.allItems.collectAsStateWithLifecycle()
            val customCategories = allMedia
                .map { it.category }
                .filter { it.isNotBlank() && it !in knownCategories }
                .distinct()
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf<String?>(null) + knownCategories + customCategories) { cat ->
                    FilterChip(
                        selected = categoryFilter == cat && (cat == null || importCategory == cat) ||
                            (cat != null && importCategory == cat),
                        onClick = {
                            vm.setCategory(cat)
                            if (cat != null) importCategory = cat
                        },
                        label = { Text(categoryLabel(cat)) }
                    )
                }
                item {
                    FilterChip(
                        selected = importCategory !in knownCategories &&
                            importCategory !in customCategories,
                        onClick = { showCustomCategoryDialog = true },
                        label = { Text("Lainnya…") }
                    )
                }
            }
            if (importCategory.isNotBlank()) {
                Text(
                    "Impor berikutnya masuk kategori: ${categoryLabel(importCategory)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))

            if (duaPanel) {
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    Row(
                        Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DaftarMedia(
                            items = items,
                            isLebar = false,
                            terpilihId = dipilih?.id,
                            onKlik = { dipilih = it },
                            modifier = Modifier
                                .weight(if (tampilDetail.terbuka) 0.6f else 1f)
                                .fillMaxHeight()
                        )
                        if (tampilDetail.terbuka) {
                            Box(Modifier.weight(0.4f).fillMaxHeight()) {
                                PanelDetailMedia(
                                    item = dipilih ?: items.firstOrNull(),
                                    onPratinjau = { previewItem = it },
                                    onHapus = { hapusItem = it },
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Iterasi 65: panel detail bisa disembunyikan
                                // agar kisi berkas memakai seluruh lebar.
                                TombolSembunyikanPanel(
                                    onClick = { tampilDetail.ubah(false) },
                                    deskripsi = "Sembunyikan detail berkas",
                                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                )
                            }
                        }
                    }
                    if (!tampilDetail.terbuka) {
                        PilTampilkanPanel(
                            teks = "Detail berkas",
                            onClick = { tampilDetail.ubah(true) },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        )
                    }
                }
            } else {
                DaftarMedia(
                    items = items,
                    isLebar = isLebar,
                    terpilihId = null,
                    onKlik = { previewItem = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    hapusItem?.let { item ->
        ConfirmDialog(
            title = "Hapus berkas media?",
            // (Iterasi 88) Teks lama menjanjikan "slide akan kosong", padahal
            // penghapusan justru DITOLAK bila berkas masih dipakai — pesan itu
            // menyesatkan operator. Sekarang dijelaskan apa yang sebenarnya terjadi.
            message = "\"${item.name}\" akan dihapus dari Media Library. Berkas yang " +
                "masih dipakai slide, agenda, atau Brand Kit tidak akan dihapus dan " +
                "alasannya ditampilkan.",
            onConfirm = {
                vm.delete(item) { berhasil ->
                    Toast.makeText(
                        konteks,
                        if (berhasil) "Berkas dihapus" else "Berkas tidak bisa dihapus",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (dipilih?.id == item.id) dipilih = null
                }
            },
            onDismiss = { hapusItem = null }
        )
    }

    previewItem?.let { item ->
        PratinjauMedia(
            item = item,
            onTutup = { previewItem = null },
            kelola = {
                // Manajemen media (Tahap 3): ganti nama, duplikat, hapus.
                var renameValue by remember(item.id) { mutableStateOf(item.name) }
                OutlinedTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it },
                    label = { Text("Nama berkas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        vm.rename(item, renameValue)
                        previewItem = null
                    }) { Text("Ganti Nama") }
                    TextButton(onClick = {
                        vm.duplicate(item)
                        previewItem = null
                    }) { Text("Duplikat") }
                    TextButton(onClick = {
                        // Lewat dialog konfirmasi yang sama — dulu tombol ini
                        // menghapus langsung tanpa konfirmasi.
                        hapusItem = item
                        previewItem = null
                    }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
                }
            }
        )
    }

    // Dialog pilihan jenis berkas (pengganti dropdown FAB agar tidak terpotong).
    if (fabMenuOpen) {
        AlertDialog(
            onDismissRequest = { fabMenuOpen = false },
            title = { Text("Impor media") },
            text = {
                IsiDialogGulir {
                    Column {
                        Text(
                            "Pilih jenis berkas yang akan diimpor ke perangkat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.ListItem(
                            headlineContent = { Text("Gambar / foto") },
                            supportingContent = { Text("JPG, PNG, WEBP, HEIC") },
                            modifier = Modifier.clickable {
                                fabMenuOpen = false
                                pickMedia.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        androidx.compose.material3.ListItem(
                            headlineContent = { Text("Video & audio") },
                            supportingContent = { Text("MP4, MKV, MP3, dan lainnya") },
                            modifier = Modifier.clickable {
                                fabMenuOpen = false
                                pickVideoAudio.launch(arrayOf("video/*", "audio/*"))
                            }
                        )
                        androidx.compose.material3.ListItem(
                            headlineContent = { Text("Semua berkas (otomatis)") },
                            supportingContent = {
                                Text("Jenis dikenali dari isi berkas: JPG, PNG, MP4, MP3, TTF…")
                            },
                            modifier = Modifier.clickable {
                                fabMenuOpen = false
                                pickAnyFile.launch(arrayOf("*/*"))
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { fabMenuOpen = false }) { Text("Batal") }
            }
        )
    }

    // Dialog kategori kustom untuk impor berikutnya.
    if (showCustomCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCustomCategoryDialog = false },
            title = { Text("Kategori Kustom") },
            text = {
                IsiDialogGulir {
                    Column {
                        Text(
                            "Buat kategori sendiri, mis. \"Alat Panggung\" atau \"Sertifikat\".",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customCategoryName,
                            onValueChange = { customCategoryName = it.take(24) },
                            label = { Text("Nama kategori") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = customCategoryName.isNotBlank(),
                    onClick = {
                        importCategory = customCategoryName.trim()
                        vm.setCategory(importCategory)
                        showCustomCategoryDialog = false
                    }
                ) { Text("Pakai") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCategoryDialog = false }) { Text("Batal") }
            }
        )
    }

    // Dialog hasil pemeriksaan pra-impor (batas adaptif).
    vm.precheck?.let { checkItems ->
        val rejected = checkItems.filter { !it.ok }
        AlertDialog(
            onDismissRequest = { vm.dismissPrecheck() },
            title = { Text("Pemeriksaan Batas Media") },
            text = {
                IsiDialogGulir {
                    Column {
                        Text(
                            "Batas dihitung dari ruang HP tersisa; cadangan sistem selalu dijaga.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        rejected.forEach { item ->
                            Text(
                                "• ${item.name}: ${item.reason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Berkas lolos: ${checkItems.size - rejected.size}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = checkItems.any { it.ok },
                    onClick = { vm.confirmImport(importCategory) }
                ) { Text("Impor yang Lolos") }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissPrecheck() }) { Text("Batal") }
            }
        )
    }

    // Konfirmasi pembersihan media tak terpakai.
    vm.cleanupConfirm?.let { (count, bytes) ->
        AlertDialog(
            onDismissRequest = { vm.dismissCleanup() },
            title = { Text("Hapus media tidak terpakai?") },
            text = {
                Text(
                    "$count berkas tidak dipakai slide/acara/brand " +
                        "(${StoragePolicy.formatSize(bytes)}) akan dihapus permanen."
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.confirmCleanup() }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissCleanup() }) { Text("Batal") }
            }
        )
    }

    vm.repairMessage?.let { pesan ->
        AlertDialog(
            onDismissRequest = { vm.dismissRepairMessage() },
            title = { Text("Perapian jenis berkas") },
            text = { Text(pesan) },
            confirmButton = {
                TextButton(onClick = { vm.dismissRepairMessage() }) { Text("Mengerti") }
            }
        )
    }

    vm.blockedDeleteMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { vm.dismissBlockedDelete() },
            title = { Text("Media masih dipakai") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { vm.dismissBlockedDelete() }) { Text("Mengerti") }
            }
        )
    }
}

/**
 * Daftar media (kisi adaptif). Dipakai satu kolom di HP tegak maupun sebagai
 * panel kiri saat HP dimiringkan (Iterasi 63).
 */
@Composable
private fun DaftarMedia(
    items: List<MediaItemEntity>,
    isLebar: Boolean,
    terpilihId: Long?,
    onKlik: (MediaItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        androidx.compose.foundation.layout.Box(
            modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            EmptyState(
                icon = Icons.Rounded.Image,
                title = "Belum ada media",
                subtitle = "Impor foto, logo, atau ornamen dari penyimpanan HP."
            )
        }
    } else {
        LazyVerticalGrid(
            // Adaptif: HP kecil 2 kolom, HP besar/tablet/lanskap lebih banyak.
            columns = GridCells.Adaptive(if (isLebar) 150.dp else 116.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp),
            modifier = modifier
        ) {
            items(items, key = { it.id }) { item ->
                Column(
                    Modifier
                        .clickable { onKlik(item) }
                        .background(
                            if (item.id == terpilihId) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else Color.Transparent,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(4.dp)
                ) {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.surface
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (MediaStorage.isVideo(item.path)) {
                            Icon(
                                Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.height(44.dp)
                            )
                        } else if (MediaStorage.isAudio(item.path)) {
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.height(44.dp)
                            )
                        } else {
                            AsyncImage(
                                model = File(item.path),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        // Lencana jenis berkas: jelas mana yang bisa diputar.
                        Surface(
                            color = Color.Black.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                jenisMedia(item).uppercase(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        item.name,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${categoryLabel(item.category)} • ${item.sizeBytes / 1024} KB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Panel kanan (lanskap): pratinjau besar satu berkas + tombol Pratinjau & Hapus,
 * sehingga tidak perlu membuka dialog hanya untuk memeriksa nama/ukuran berkas.
 */
@Composable
private fun PanelDetailMedia(
    item: MediaItemEntity?,
    onPratinjau: (MediaItemEntity) -> Unit,
    onHapus: (MediaItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier.fillMaxWidth()) {
        if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Rounded.Image,
                    title = "Pilih berkas di kiri",
                    subtitle = "Pratinjau besar dan keterangan berkas muncul di sini."
                )
            }
            return@Card
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    MediaStorage.isVideo(item.path) -> Icon(
                        Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    MediaStorage.isAudio(item.path) -> Icon(
                        Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    else -> AsyncImage(
                        model = File(item.path),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                item.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${categoryLabel(item.category)} · ${item.sizeBytes / 1024} KB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Diimpor ${Format.dateShort(item.addedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "Pratinjau & kelola",
                onClick = { onPratinjau(item) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Hapus berkas",
                onClick = { onHapus(item) },
                modifier = Modifier.fillMaxWidth()
            )
            // Ruang bawah: tombol Impor Media (FAB) mengambang di kanan bawah
            // supaya tidak menutupi tombol hapus.
            Spacer(Modifier.height(88.dp))
        }
    }
}

@Composable
fun categoryLabel(category: String?): String = when (category) {
    null -> "Semua"
    MediaCategory.FOTO -> "Foto"
    MediaCategory.LOGO -> "Logo"
    MediaCategory.BACKGROUND -> "Background"
    MediaCategory.ORNAMEN -> "Ornamen"
    MediaCategory.VIDEO -> "Video"
    MediaCategory.AUDIO -> "Audio"
    else -> category
}
