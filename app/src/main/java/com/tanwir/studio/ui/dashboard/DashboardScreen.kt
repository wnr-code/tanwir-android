package com.tanwir.studio.ui.dashboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventStatus
import com.tanwir.studio.ui.common.ConfirmDialog
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.tanwir.studio.ui.common.PilTampilkanPanel
import com.tanwir.studio.ui.common.ingatPanelTerbuka
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.SecondaryButton
import com.tanwir.studio.ui.common.SoftCard
import com.tanwir.studio.ui.common.StatusVisual
import com.tanwir.studio.ui.common.warnaStatusAman
import com.tanwir.studio.ui.common.StatusBadge
import com.tanwir.studio.ui.common.TombolSembunyikanPanel
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.ui.common.CountdownText
import com.tanwir.studio.ui.common.EmptyState
import com.tanwir.studio.ui.onboarding.SetupProgress
import com.tanwir.studio.util.CrashLogger
import com.tanwir.studio.domain.Brand
import com.tanwir.studio.ui.common.BrandHeaderRow
import com.tanwir.studio.util.Format
import java.io.File
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    vm: DashboardViewModel,
    onOpenEvent: (Long) -> Unit,
    onNewEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
    onOpenTheme: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenRemote: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenStudio: () -> Unit = {},
    /** Iterasi 65: tombol "Tayangkan" pada panel ringkasan di lanskap. */
    onOpenPlayer: (Long) -> Unit = {}
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    var deleteCandidate by remember { mutableStateOf<EventEntity?>(null) }
    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(Unit) { vm.refreshSetup() }
    // Tawaran pemulihan hanya bila sesi sebelumnya benar-benar berhenti mendadak.
    var showRecovery by remember { mutableStateOf(CrashLogger.crashedLastRun(appContext)) }
    var menuOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.importFromUri(uri) { ok ->
                Toast.makeText(
                    context,
                    if (ok) "Acara berhasil diimpor sebagai draft" else "Gagal membaca berkas acara",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Iterasi 64: di lanskap ruang tinggi hanya ±335 dp. Header diringkas menjadi
    // satu baris 44 dp, tombol "Acara Baru" pindah ke bar judul (FAB sebelumnya
    // menutupi kotak pencarian), dan kartu panduan disembunyikan agar daftar acara
    // tetap tergulir.
    val lanskap = lanskapSekarang()
    val duaPanel = duaPanelAktif()
    // Iterasi 65: di lanskap, panel ringkasan acara dapat disembunyikan.
    val tampilRingkasan = ingatPanelTerbuka("beranda_ringkas")
    // Iterasi 66: panel ringkasan mengikuti kartu yang terakhir dibuka.
    var sorotId by rememberSaveable { mutableStateOf(-1L) }
    val aksiKepala: @Composable () -> Unit = {
        // Hanya pintasan yang belum ada di navigasi bawah, agar tidak ada tombol
        // ganda yang membingungkan.
        IconButton(onClick = onOpenGuide) {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = "Panduan")
        }
        // Hanya di lanskap: di tegak tombol Acara Baru sudah berbentuk FAB.
        if (lanskap) {
            IconButton(onClick = onNewEvent) {
                Icon(Icons.Rounded.Add, contentDescription = "Acara baru")
            }
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Menu lain")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Theme Studio") },
                    leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    onClick = { menuOpen = false; onOpenTheme() }
                )
                DropdownMenuItem(
                    text = { Text("Impor acara (.json)") },
                    leadingIcon = { Icon(Icons.Rounded.Upload, contentDescription = null) },
                    onClick = {
                        menuOpen = false
                        importLauncher.launch(arrayOf("application/json"))
                    }
                )
            }
        }
    }

    // Iterasi 65: potongan Beranda dipakai bersama oleh tata letak satu kolom
    // (tegak) dan dua panel (lanskap) — daftar di kiri, ringkasan di kanan.
    val kartuPemulihan: @Composable () -> Unit = {
        if (showRecovery) {
            androidx.compose.material3.Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "Aplikasi berhenti mendadak di sesi lalu",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Data acara tetap tersimpan. Laporan kerusakan sudah dicatat offline " +
                            "dan bisa disalin dari Pengaturan → Laporan Kerusakan.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            CrashLogger.acknowledge(appContext)
                            showRecovery = false
                            onOpenSettings()
                        }) { Text("Lihat laporan") }
                        TextButton(onClick = {
                            CrashLogger.acknowledge(appContext)
                            showRecovery = false
                        }) { Text("Tutup") }
                    }
                }
            }
        }

    }
    val panduanMemulai: @Composable () -> Unit = {
        // ---- Panduan memulai: progres nyata dari data ----
        // Di lanskap kartu ini terlalu tinggi; isinya tetap terjangkau lewat
        // ikon Panduan di bar judul.
        if (!lanskap && !vm.setupDismissed && vm.setupSteps.any { !it.done }) {
            val total = vm.setupSteps.size
            val done = vm.setupSteps.count { it.done }
            val next = SetupProgress.nextStep(vm.setupSteps)
            androidx.compose.material3.Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Panduan memulai",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { vm.dismissSetup() }) { Text("Sembunyikan") }
                    }
                    Text(
                        "$done dari $total langkah selesai",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { done.toFloat() / total.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                    if (next != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Langkah berikutnya: ${next.number}. ${next.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            next.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                when (next.number) {
                                    4 -> onOpenSettings()
                                    5 -> onOpenMedia()
                                    7 -> onOpenRemote()
                                    else -> {
                                        val target = uiState.lastEvent
                                        if (target != null) onOpenEvent(target.id) else onNewEvent()
                                    }
                                }
                            }) { Text("Buka langkah ini") }
                            TextButton(onClick = { vm.toggleSetupExpanded() }) {
                                Text(if (vm.setupExpanded) "Ringkas" else "Lihat semua")
                            }
                        }
                    }
                    if (vm.setupExpanded) {
                        vm.setupSteps.forEach { step ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (step.done) "✓" else "○",
                                    color = if (step.done) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(20.dp)
                                )
                                Text(
                                    "${step.number}. ${step.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (step.done) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

    }
    val kartuTerakhir: @Composable () -> Unit = {
        // Lanjutkan acara terakhir
        uiState.lastEvent?.let { last ->
            SoftCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                onClick = { onOpenEvent(last.id) }
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Lanjutkan acara terakhir",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            last.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

    }
    val judulBagian: @Composable () -> Unit = {
        // Judul bagian: memperjelas bahwa area bawah adalah daftar acara.
        if (!lanskap) Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Acara saya",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Text(
                uiState.events.size.toString() + " acara",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

    }
    val pencarianDanFilter: @Composable () -> Unit = {
        // Pencarian
        androidx.compose.material3.OutlinedTextField(
            value = searchQuery,
            onValueChange = { vm.setSearch(it) },
            // Placeholder pendek + satu baris: teks panjang sebelumnya membungkus
            // dua baris sehingga kotak pencarian tampak tinggi dan berantakan.
            placeholder = {
                Text(
                    "Cari acara, lokasi…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .then(if (lanskap) Modifier.height(50.dp) else Modifier)
        )

        // Filter: memakai FlowRow agar kelima chip selalu terlihat utuh.
        // Dengan LazyRow, chip terakhir ("Selesai"/"Arsip") terpotong di tepi
        // layar dan pengguna tidak tahu masih ada pilihan lain.
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EventFilter.entries.forEach { f ->
                FilterChip(
                    selected = uiState.filter == f,
                    onClick = { vm.setFilter(f) },
                    label = {
                        Text(
                            f.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }

    }
    val daftarAcara: @Composable (Modifier) -> Unit = { modifier ->
        // Daftar acara
        if (uiState.events.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Event,
                title = when {
                    searchQuery.isNotBlank() -> "Tidak ada hasil"
                    uiState.filter == EventFilter.ARSIP -> "Belum ada acara diarsipkan"
                    else -> "Belum ada acara"
                },
                subtitle = if (searchQuery.isNotBlank()) "Coba kata kunci lain."
                else "Buat acara baru untuk mulai menyusun agenda, slide, dan presentasi.",
                // Di lanskap ruang sisa bisa < tinggi EmptyState; beri sisa
                // tinggi + gulir agar tombol di bawah tidak terdorong keluar.
                modifier = modifier.verticalScroll(rememberScrollState())
            )
        } else {
            LazyColumn(
                // modifier dari pemanggil: di tegak & dua panel sama-sama sisa
                // tinggi kolom, jadi daftar selalu bisa digulir.
                modifier = modifier,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 16.dp, vertical = 4.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.events, key = { it.id }) { event ->
                    // Muncul/hilang dengan animasi halus saat difilter atau dihapus.
                    androidx.compose.foundation.layout.Box(Modifier.animateItem()) {
                    EventCard(
                        event = event,
                        tersorot = event.id == sorotId,
                        onOpen = {
                            sorotId = event.id
                            onOpenEvent(event.id)
                        },
                        onEdit = { onEditEvent(event.id) },
                        onDuplicate = { vm.duplicateEvent(event) },
                        onArchive = { vm.setArchived(event, true) },
                        onRestore = { vm.setArchived(event, false) },
                        onMarkDone = { vm.markDone(event) },
                        onDelete = { deleteCandidate = event }
                    )
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(judul = "Tanwir Studio") { aksiKepala() }
            } else {
            TopAppBar(
                title = { BrandHeaderRow(markSize = 30.dp) },
                actions = { aksiKepala() }
            )
            }
        },
        floatingActionButton = {
            // Di lanskap tombol "Acara Baru" pindah ke bar judul supaya tidak
            // menutupi kotak pencarian (laporan pengguna).
            if (!lanskap) {
                // Ruang untuk kapsul navigasi sudah disediakan NavHost (76 dp +
                // inset), jadi FAB tidak perlu diangkat lagi.
                ExtendedFloatingActionButton(
                    onClick = onNewEvent,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Acara Baru") }
                )
            }
        }
    ) { padding ->
        if (lanskap && duaPanel) {
            // Dua panel: daftar acara di kiri, ringkasan acara teratas di kanan.
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    Modifier
                        .weight(if (tampilRingkasan.terbuka) 0.6f else 1f)
                        .fillMaxHeight()
                ) {
                    kartuPemulihan()
                    pencarianDanFilter()
                    daftarAcara(Modifier.weight(1f))
                }
                if (tampilRingkasan.terbuka) {
                    Column(Modifier.weight(0.4f).fillMaxHeight()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TombolSembunyikanPanel(
                                onClick = { tampilRingkasan.ubah(false) },
                                deskripsi = "Sembunyikan ringkasan acara"
                            )
                        }
                        RingkasanAcara(
                            event = uiState.events.firstOrNull { it.id == sorotId }
                                ?: uiState.events.firstOrNull(),
                            onOpen = { id -> onOpenEvent(id) },
                            onEdit = { id -> onEditEvent(id) },
                            onPlay = { id -> onOpenPlayer(id) }
                        )
                    }
                }
            }
            if (!tampilRingkasan.terbuka) {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    PilTampilkanPanel(
                        teks = "Ringkasan acara",
                        onClick = { tampilRingkasan.ubah(true) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    )
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding)) {
                kartuPemulihan()
                panduanMemulai()
                kartuTerakhir()
                judulBagian()
                pencarianDanFilter()
                daftarAcara(Modifier.weight(1f))
            }
        }
    }

    deleteCandidate?.let { candidate ->
        ConfirmDialog(
            title = "Hapus acara?",
            message = "\"${candidate.name}\" beserta agenda, slide, dan teks berjalan miliknya " +
                "akan dihapus permanen. Bila hanya ingin menyembunyikannya, pilih Arsipkan — " +
                "data tetap tersimpan dan bisa dikembalikan kapan saja.",
            confirmLabel = "Hapus permanen",
            neutralLabel = "Arsipkan",
            onNeutral = { vm.setArchived(candidate, true) },
            onConfirm = { vm.deleteEvent(candidate) },
            onDismiss = { deleteCandidate = null }
        )
    }
}

/**
 * Panel ringkasan di lanskap (Iterasi 65): acara teratas pada daftar terfilter
 * ditampilkan lengkap dengan tombol Buka / Edit / Tayangkan, sehingga pengguna
 * tidak perlu membuka detail hanya untuk memastikan acara mana yang teratas.
 */
@Composable
private fun RingkasanAcara(
    event: EventEntity?,
    onOpen: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onPlay: (Long) -> Unit
) {
    if (event == null) {
        EmptyState(
            icon = Icons.Rounded.Event,
            title = "Belum ada acara",
            subtitle = "Buat acara baru atau ubah filter untuk melihat ringkasannya di sini.",
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        )
        return
    }
    val statusLabel = when (event.status) {
        EventStatus.DRAFT -> "Draft"
        EventStatus.SIAP -> "Siap tayang"
        EventStatus.SELESAI -> "Selesai"
        else -> event.status
    }
    val statusColor = when (event.status) {
        EventStatus.SIAP -> MaterialTheme.colorScheme.primary
        EventStatus.SELESAI -> warnaStatusAman(StatusVisual.SELESAI)
        else -> MaterialTheme.colorScheme.outline
    }

    SoftCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Ringkasan acara",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                event.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                Format.dateAndTime(event.dateTimeEpochMillis),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (event.location.isNotBlank()) {
                Text(
                    event.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            StatusBadge(statusLabel, statusColor)
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = "Buka acara",
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpen(event.id) }
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SecondaryButton(
                    text = "Edit",
                    modifier = Modifier.weight(1f),
                    onClick = { onEdit(event.id) }
                )
                SecondaryButton(
                    text = "Tayangkan",
                    modifier = Modifier.weight(1f),
                    onClick = { onPlay(event.id) }
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    event: EventEntity,
    /** Kartu yang ringkasannya sedang tampil di panel kanan (lanskap). */
    tersorot: Boolean = false,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    onMarkDone: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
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

    // Padding horizontal disediakan LazyColumn (hindari jarak ganda).
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpen
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Penanda kartu yang sedang diringkas di panel dua kolom.
            if (tersorot) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.width(9.dp))
            }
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
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        Format.dateAndTime(event.dateTimeEpochMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (event.location.isNotBlank() || event.organizer.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            listOf(event.location, event.organizer)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(statusColor.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Menu")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplikat") },
                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                        onClick = { menuOpen = false; onDuplicate() }
                    )
                    if (!event.archived) {
                        DropdownMenuItem(
                            text = { Text("Arsipkan") },
                            leadingIcon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                            onClick = { menuOpen = false; onArchive() }
                        )
                        DropdownMenuItem(
                            text = { Text("Tandai selesai") },
                            leadingIcon = { Icon(Icons.Rounded.Done, contentDescription = null) },
                            onClick = { menuOpen = false; onMarkDone() }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Pulihkan") },
                            leadingIcon = { Icon(Icons.Rounded.Restore, contentDescription = null) },
                            onClick = { menuOpen = false; onRestore() }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
fun UpcomingCountdownChip(targetMillis: Long) {
    CountdownText(targetMillis = targetMillis)
}
