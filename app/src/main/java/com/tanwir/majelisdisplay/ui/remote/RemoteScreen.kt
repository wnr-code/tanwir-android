package com.tanwir.majelisdisplay.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import com.tanwir.majelisdisplay.ui.common.InfoHint
import com.tanwir.majelisdisplay.ui.common.HiddenInfo
import com.tanwir.majelisdisplay.ui.common.SoftCard
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.tanwir.majelisdisplay.data.local.entity.SlideLayout
import com.tanwir.majelisdisplay.domain.VoteCodec
import com.tanwir.majelisdisplay.remote.QrCodeImage
import com.tanwir.majelisdisplay.remote.RemoteCommand
import com.tanwir.majelisdisplay.remote.RemoteCommands
import com.tanwir.majelisdisplay.remote.RemoteState
import com.tanwir.majelisdisplay.ui.common.PrimaryButton
import com.tanwir.majelisdisplay.ui.common.SecondaryButton
import com.tanwir.majelisdisplay.ui.common.SectionCard
import com.tanwir.majelisdisplay.ui.common.StatusBadge

private val AccentTint = Color(0xFF54D9A0)
private val DangerTint = Color(0xFFFF7043)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(
    vm: RemoteViewModel,
    onBack: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    var showVoteQr by remember { mutableStateOf(false) }
    val devices by vm.devices.collectAsStateWithLifecycle()
    var emergencyInput by remember { mutableStateOf("") }

    // Untuk siaran kamera HP 2 → layar TV.
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val izinKamera = ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.CAMERA
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    val cameraPerm = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.startCameraFeed(lifecycleOwner)
    }

    // Pemindai QR pairing (memudahkan koneksi HP → TV tanpa mengetik).
    val scanLauncher = rememberLauncherForActivityResult(
        com.journeyapps.barcodescanner.ScanContract()
    ) { result ->
        val contents = result.contents ?: return@rememberLauncherForActivityResult
        com.tanwir.majelisdisplay.remote.QrPairing.parse(contents)?.let { (ip, port, code) ->
            vm.applyDiscovered(ip, port)
            vm.editPairCode(code)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Remote Control") },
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
            // Strip status: satu baris, selalu terlihat, supaya operator tahu
            // sedang mengendalikan apa tanpa menggulir.
            val statusState = state
            val statusLayout = statusState?.let { s -> s.slides.getOrNull(s.index)?.layout }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusBadge(
                    text = when {
                        status == "connected" -> "Terhubung"
                        status.isBlank() -> "Belum tersambung"
                        else -> status
                    },
                    color = if (status == "connected") MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
                if (statusState != null) {
                    Text(
                        "Slide " + (statusState.index + 1) + "/" + statusState.total,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("·", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        layoutLabel(statusLayout.orEmpty()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (statusState.practice) {
                        Text("· Latihan", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error)
                    }
                    if (statusState.black) {
                        Text("· Layar hitam", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            SectionCard("Koneksi") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = vm.host,
                        onValueChange = { vm.editHost(it) },
                        label = { Text("IP perangkat layar (mis. 192.168.43.10)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    IconButton(onClick = { if (status == "connected") vm.disconnect() else vm.connect() }) {
                        Icon(
                            if (status == "connected") Icons.Filled.LinkOff else Icons.Filled.Link,
                            contentDescription = if (status == "connected") "Putuskan" else "Sambungkan",
                            tint = if (status == "connected") DangerTint else MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = vm.pairCode,
                    onValueChange = { vm.editPairCode(it) },
                    label = { Text("Kode pairing (6 digit)") },
                    placeholder = { Text("Tertera di layar presentasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = vm.operatorName,
                    onValueChange = { vm.editOperatorName(it) },
                    label = { Text("Nama operator (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = "Pindai QR",
                        onClick = {
                            scanLauncher.launch(
                                com.journeyapps.barcodescanner.ScanOptions()
                                    .setDesiredBarcodeFormats(com.journeyapps.barcodescanner.ScanOptions.QR_CODE)
                                    .setPrompt("Arahkan ke QR di layar presentasi")
                                    .setBeepEnabled(false)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = if (vm.searching) "Mencari…" else "Cari Otomatis",
                        onClick = {
                            if (vm.searching) vm.stopSearch() else vm.startSearch()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (vm.searching && devices.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Perangkat ditemukan — ketuk untuk memakai:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    devices.forEach { device ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    vm.applyDiscovered(device.ip, device.port)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Filled.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "${device.name} • ${device.ip}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = when (status) {
                            "connected" -> "Terhubung"
                            "connecting" -> "Menghubungkan…"
                            else -> "Terputus"
                        },
                        color = when (status) {
                            "connected" -> Color(0xFF3AA76D)
                            "connecting" -> Color(0xFFE0A13C)
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Port ${RemoteViewModel.REMOTE_PORT} • kode pairing wajib • beberapa HP dapat terhubung • reconnect otomatis",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = if (status == "connected") "Terhubung — siap mengendalikan" else "Sambungkan ke Perangkat Layar",
                    enabled = vm.host.isNotBlank(),
                    onClick = { vm.connect() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(16.dp))

            ClusterLabel("Layar TV")
            HiddenInfo(
                title = "Info & contoh koneksi",
                explanation = "Remote dan layar presentasi harus di Wi-Fi yang sama dan jaringan " +
                    "tidak mengisolasi perangkat. Kode pairing tampil di layar presentasi.",
                examples = listOf(
                    "Masjid: HP layar & HP operator memakai Wi-Fi masjid yang sama.",
                    "Tanpa Wi-Fi: nyalakan hotspot dari HP layar, sambungkan HP operator ke situ.",
                    "QR tidak terbaca: ketik kode pairing yang tampil di layar TV."
                )
            )
            SectionCard("Pratinjau tampilan TV") {
                val current = state
                if (current == null) {
                    Text(
                        "Belum ada data. Sambungkan ke perangkat yang sedang membuka layar presentasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        current.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        layoutLabel(current.layout) +
                            (if (current.slides.getOrNull(current.index)?.scene?.isNotBlank() == true)
                                " • Scene: ${current.slides[current.index].scene}" else "") +
                            " • Slide ${current.index + 1} dari ${current.total}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    // Pratinjau mini-slide mengikuti warna & isi slide asli (Tahap 2).
                    val currentRemoteSlide = current.slides.getOrNull(current.index)
                    if (currentRemoteSlide != null) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(currentRemoteSlide.bg.toColorSafe())
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    currentRemoteSlide.title,
                                    color = currentRemoteSlide.accent.toColorSafe(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                when (currentRemoteSlide.layout) {
                                    com.tanwir.majelisdisplay.data.local.entity.SlideLayout.ARABIC -> {
                                        Text(
                                            currentRemoteSlide.arabic,
                                            color = currentRemoteSlide.text.toColorSafe(),
                                            fontSize = 16.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            currentRemoteSlide.body,
                                            color = currentRemoteSlide.text.toColorSafe().copy(alpha = 0.85f),
                                            fontSize = 10.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    com.tanwir.majelisdisplay.data.local.entity.SlideLayout.BROADCAST -> {
                                        Column(
                                            horizontalAlignment = Alignment.Start,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                currentRemoteSlide.subtitle.uppercase(),
                                                color = currentRemoteSlide.accent.toColorSafe(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                currentRemoteSlide.title,
                                                color = currentRemoteSlide.text.toColorSafe(),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                currentRemoteSlide.body,
                                                color = currentRemoteSlide.text.toColorSafe().copy(alpha = 0.85f),
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    com.tanwir.majelisdisplay.data.local.entity.SlideLayout.TITLE -> {
                                        Text(
                                            currentRemoteSlide.subtitle,
                                            color = currentRemoteSlide.text.toColorSafe().copy(alpha = 0.85f),
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    else -> {
                                        Text(
                                            currentRemoteSlide.body.ifBlank { currentRemoteSlide.subtitle },
                                            color = currentRemoteSlide.text.toColorSafe(),
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (current.emergency.isNotBlank()) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF7A1010))
                                .padding(12.dp)
                        ) {
                            Text(
                                "LAYAR DARURAT: ${current.emergency}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (current.black) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black)
                                .padding(vertical = 18.dp)
                        ) {
                            Text(
                                "Layar hitam aktif",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 13.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "◀ Sebelumnya",
                    onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.PREV)) },
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "Berikutnya ▶",
                    onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.NEXT)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))

            ClusterLabel("Pindah slide")
            SectionCard("Pilih slide") {
                val current = state
                if (current == null || current.slides.isEmpty()) {
                    Text(
                        "Daftar slide muncul setelah terhubung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.heightIn(max = 170.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(current.slides, key = { _, s -> s.index }) { _, remoteSlide ->
                            val selected = remoteSlide.index == current.index
                            Box(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = MaterialTheme.shapes.small
                                    )
                                    .clickable {
                                        vm.send(
                                            RemoteCommand(cmd = RemoteCommands.JUMP, value = remoteSlide.index)
                                        )
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${remoteSlide.index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            // Kelompok permainan: hanya muncul untuk slide skor/roda/voting.
            val gameLayoutActive = state?.let { s ->
                val l = s.slides.getOrNull(s.index)?.layout
                l == SlideLayout.SCOREBOARD || l == SlideLayout.WHEEL || l == SlideLayout.VOTE
            } == true
            if (gameLayoutActive) {
                ClusterLabel("Permainan di layar")
            }

            // Skor langsung untuk game show (terlihat di TV saat slide papan skor).
            val scoreInfo = state?.let { s ->
                val current = s.slides.getOrNull(s.index)
                if (current?.layout == SlideLayout.SCOREBOARD) current else null
            }
            if (scoreInfo != null) {
                SectionCard("Papan skor") {
                    Text(
                        "Atur skor " + (scoreInfo.title.ifBlank { "dua tim" }),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    InfoHint(
                        "Tombol ini mengubah skor slide yang sedang tampil di TV. " +
                            "Perubahan tersimpan dan langsung terlihat penonton."
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScorePad(
                            label = scoreInfo.teamA.ifBlank { "Tim A" },
                            score = scoreInfo.scoreA,
                            modifier = Modifier.weight(1f),
                            onDelta = { delta ->
                                vm.send(
                                    RemoteCommand(
                                        cmd = RemoteCommands.SCORE,
                                        value = delta,
                                        text = "A"
                                    )
                                )
                            }
                        )
                        ScorePad(
                            label = scoreInfo.teamB.ifBlank { "Tim B" },
                            score = scoreInfo.scoreB,
                            modifier = Modifier.weight(1f),
                            onDelta = { delta ->
                                vm.send(
                                    RemoteCommand(
                                        cmd = RemoteCommands.SCORE,
                                        value = delta,
                                        text = "B"
                                    )
                                )
                            }
                        )
                    }
                }
            }

            // Game: roda undian (layout WHEEL) — operator memutar dari HP.
            val wheelInfo = state?.let { s ->
                val current = s.slides.getOrNull(s.index)
                if (current?.layout == SlideLayout.WHEEL) current else null
            }
            if (wheelInfo != null) {
                SectionCard("Roda undian") {
                    Text(
                        "Pemenang: " + wheelInfo.winner.ifBlank { "belum diundi" },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    InfoHint(
                        "Ketuk putar — roda berputar di layar TV lalu nama pemenang " +
                            "otomatis tampil dan tersimpan di slide."
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton(
                            text = if (wheelInfo.wheelSpinning) "Roda berputar…" else "Putar roda",
                            modifier = Modifier.weight(1f),
                            enabled = !wheelInfo.wheelSpinning,
                            onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.WHEEL_SPIN)) }
                        )
                        SecondaryButton(
                            text = "Ulangi",
                            enabled = !wheelInfo.wheelSpinning && wheelInfo.winner.isNotBlank(),
                            onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.WHEEL_RESET)) }
                        )
                    }
                }
            }

            // Voting penonton (layout VOTE) — operator menambah suara per pilihan.
            val voteUrlText = state?.voteUrl.orEmpty()
            val voteInfo = state?.let { s ->
                val current = s.slides.getOrNull(s.index)
                if (current?.layout == SlideLayout.VOTE) current else null
            }
            if (voteInfo != null) {
                SectionCard("Voting penonton") {
                    val options = voteInfo.body.split('\n')
                        .map { it.trim() }.filter { it.isNotBlank() }
                    Text(
                        VoteCodec.totalFor(voteInfo.voteCounts, options.size).toString() + " suara masuk",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    InfoHint(
                        "Setiap ketukan menambah satu suara dan langsung tampil di TV. " +
                            "Gunakan Reset untuk memulai sesi voting baru."
                    )
                    Spacer(Modifier.height(8.dp))
                    options.forEachIndexed { index, option ->
                        val totalVotes = VoteCodec.totalFor(voteInfo.voteCounts, options.size)
                        val myVotes = VoteCodec.parse(voteInfo.voteCounts).getOrNull(index) ?: 0
                        val fraction = if (totalVotes > 0) myVotes.toFloat() / totalVotes else 0f
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                ('A' + index).toString(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(18.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(option, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(fraction.coerceIn(0f, 1f))
                                            .height(6.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            TextButton(
                                onClick = {
                                    vm.send(
                                        RemoteCommand(cmd = RemoteCommands.VOTE, value = index + 1)
                                    )
                                }
                            ) { Text("+1") }
                        }
                    }
                    if (voteUrlText.isNotBlank()) {
                        Text(
                            "Penonton memilih lewat HP:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            voteUrlText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        InfoHint(
                            "Tampilkan QR agar penonton mudah masuk. Satu perangkat satu suara, " +
                                "hanya di Wi-Fi lokal."
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = "Reset suara",
                            modifier = Modifier.weight(1f),
                            onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.VOTE_RESET)) }
                        )
                        if (voteUrlText.isNotBlank()) {
                            SecondaryButton(
                                text = "QR penonton",
                                modifier = Modifier.weight(1f),
                                onClick = { showVoteQr = true }
                            )
                        }
                    }
                }
            }

            ClusterLabel("Kendali siaran")
            SectionCard("Kendali") {
                val current = state
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = current?.auto == true,
                        onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.AUTO)) },
                        label = { Text(if (current?.auto == true) "Otomatis (jalan)" else "Otomatis") }
                    )
                    FilterChip(
                        selected = current?.black == true,
                        onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.BLACK, value = if (current?.black == true) 0 else 1)) },
                        label = { Text("Layar hitam") }
                    )
                    FilterChip(
                        selected = current?.running == true,
                        onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.RUNNING, value = if (current?.running == true) 0 else 1)) },
                        label = { Text("Teks berjalan") }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.JUMP, value = 0))
                    }) {
                        Icon(Icons.Filled.Replay, contentDescription = "Slide pembuka", tint = AccentTint)
                    }
                    IconButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.VOLUME_UP))
                    }) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = "Volume naik")
                    }
                    IconButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.VOLUME_DOWN))
                    }) {
                        Icon(Icons.Filled.VolumeDown, contentDescription = "Volume turun")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.GET_STATE))
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Sinkron ulang", tint = AccentTint)
                    }
                    IconButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.EXIT))
                    }) {
                        Icon(Icons.Filled.Close, contentDescription = "Keluar presentasi", tint = DangerTint)
                    }
                }
                Spacer(Modifier.height(8.dp))
                val timerState = state
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (timerState?.timerRunning == true) AccentTint
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Timer pemateri: " + formatTimerRemote(timerState?.timerMillis ?: 0),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.TIMER_TOGGLE))
                    }) {
                        Text(if (timerState?.timerRunning == true) "Jeda" else "Mulai")
                    }
                    TextButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.TIMER_RESET))
                    }) { Text("Reset") }
                    TextButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.TIMER_SHOW))
                    }) { Text(if (timerState?.timerRunning == true || (timerState?.timerMillis ?: 0) > 0) "Sembunyi" else "Tampil") }
                }
                Spacer(Modifier.height(8.dp))
                // Pergantian scene: lompat ke bagian acara berikutnya.
                val sceneNow = timerState?.let { it.slides.getOrNull(it.index)?.scene } ?: ""
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Slideshow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (sceneNow.isBlank()) "Scene: (tanpa label)" else "Scene: $sceneNow",
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = {
                        vm.send(RemoteCommand(cmd = RemoteCommands.SCENE_NEXT))
                    }) { Text("Scene berikutnya") }
                }
            }
            Spacer(Modifier.height(16.dp))

            ClusterLabel("Info/iklan di layar")
            SectionCard("Kartu info di atas tayangan") {
                HiddenInfo(
                    title = "Info & contoh",
                    explanation = "Kartu kecil tampil di atas slide tanpa menghentikan acara — video, " +
                        "timer, dan teks berjalan tetap jalan. Cocok untuk pengumuman mendadak.",
                    examples = listOf(
                        "Info donasi/infaq saat penceramah berbicara.",
                        "Jadwal kajian berikutnya sebelum acara ditutup.",
                        "Alamat media sosial atau nomor konfirmasi panitia."
                    )
                )
                if ((state?.overlay ?: "").isNotBlank()) {
                    Text(
                        "Sedang tampil: ${state?.overlay}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                }
                var overlayInput by remember { mutableStateOf("") }
                OutlinedTextField(
                    value = overlayInput,
                    onValueChange = { overlayInput = it.take(220) },
                    label = { Text("Tulis info singkat") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                // ---- Kirim kamera HP 2 ke layar TV ----
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Kirim kamera HP ini ke layar", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Gambar kamera HP 2 tampil sebagai jendela kecil di TV, berdampingan " +
                                "dengan slide. Kualitas disesuaikan agar Wi-Fi lokal tetap lancar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vm.cameraStreaming,
                        onCheckedChange = { aktif ->
                            if (aktif) {
                                if (izinKamera) vm.startCameraFeed(lifecycleOwner)
                                else cameraPerm.launch(android.Manifest.permission.CAMERA)
                            } else {
                                vm.stopCameraFeed()
                            }
                        }
                    )
                }
                vm.cameraStreamError?.let { pesan ->
                    Text(
                        "Kamera tidak aktif: $pesan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Jendela kamera penceramah", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Menampilkan gambar kamera HP layar di atas slide. Izin kamera diminta " +
                                "sekali di HP 1.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state?.camera == true,
                        onCheckedChange = { vm.setCamera(it) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = "Tampilkan",
                        enabled = overlayInput.isNotBlank(),
                        onClick = { vm.showOverlay("", overlayInput) },
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Sembunyikan",
                        onClick = {
                            overlayInput = ""
                            vm.hideOverlay()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            ClusterLabel("Bila perlu")
            SectionCard("Layar Darurat") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.NotificationImportant,
                        contentDescription = null,
                        tint = DangerTint
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tampilkan pesan khusus di seluruh layar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = emergencyInput,
                    onValueChange = { emergencyInput = it },
                    label = { Text("Pesan darurat") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = "Tampilkan",
                        enabled = emergencyInput.isNotBlank(),
                        onClick = {
                            vm.send(RemoteCommand(cmd = RemoteCommands.EMERGENCY, text = emergencyInput))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Hapus",
                        onClick = {
                            emergencyInput = ""
                            vm.send(RemoteCommand(cmd = RemoteCommands.EMERGENCY, text = ""))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }

    val voteUrlNow = state?.voteUrl.orEmpty()
    if (showVoteQr && voteUrlNow.isNotBlank()) {
        VoteQrDialog(url = voteUrlNow, onDismiss = { showVoteQr = false })
    }
}

private fun String.toColorSafe(): Color =
    runCatching {
        Color(android.graphics.Color.parseColor(this))
    }.getOrDefault(Color(0xFF0A1712))

private fun formatTimerRemote(millis: Long): String {
    val totalSeconds = millis / 1000
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun VoteQrDialog(url: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("QR voting penonton") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                QrCodeImage(payload = url, size = 200.dp)
                Spacer(Modifier.height(10.dp))
                Text(url, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Penonton memindai QR ini dengan kamera HP, lalu memilih di halaman yang terbuka. " +
                        "Tidak perlu aplikasi tambahan dan tidak memakai internet.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

private fun layoutLabel(layout: String): String = when (layout) {
    SlideLayout.TITLE -> "Judul"
    SlideLayout.TEXT -> "Teks"
    SlideLayout.ARABIC -> "Arab"
    SlideLayout.QUOTE -> "Kutipan"
    SlideLayout.BROADCAST -> "Siaran (lower third)"
    SlideLayout.QR -> "QR"
    SlideLayout.COUNTDOWN -> "Hitung mundur"
    SlideLayout.SCOREBOARD -> "Papan skor"
    SlideLayout.QUIZ -> "Kuis"
    SlideLayout.IMAGE -> "Gambar"
    SlideLayout.WHEEL -> "Roda undian"
    SlideLayout.VOTE -> "Voting"
    else -> "Slide"
}

/** Tombol −/+ besar untuk mengubah skor dari HP operator. */
@Composable
private fun ScorePad(
    label: String,
    score: Int,
    modifier: Modifier = Modifier,
    onDelta: (Int) -> Unit
) {
    SoftCard(modifier) {
        Column(
            Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                score.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(text = "−", onClick = { onDelta(-1) })
                PrimaryButton(text = "+", onClick = { onDelta(1) })
            }
        }
    }
}

/** Label kecil pemisah kelompok kartu di remote, agar alur kerja tidak membingungkan. */
@Composable
private fun ClusterLabel(text: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text.uppercase(),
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
