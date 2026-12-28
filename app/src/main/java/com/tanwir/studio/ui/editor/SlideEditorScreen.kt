package com.tanwir.studio.ui.editor

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.local.entity.SlideMedia
import com.tanwir.studio.data.local.entity.SlideTransition
import com.tanwir.studio.data.font.FontCatalog
import com.tanwir.studio.di.LocalAppContainer
import com.tanwir.studio.util.Format
import com.tanwir.studio.util.MediaImport
import com.tanwir.studio.domain.SumberStream
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.ColorSwatchPickerDialog
import com.tanwir.studio.ui.common.SectionHeader
import com.tanwir.studio.ui.common.rememberFontFamily
import com.tanwir.studio.ui.common.SlidePreviewBox
import com.tanwir.studio.ui.media.MediaFilePickerDialog
import com.tanwir.studio.ui.media.MediaLibraryViewModel
import com.tanwir.studio.ui.media.MediaPickerDialog
import com.tanwir.studio.util.MediaStorage
import android.widget.Toast
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SlideEditorScreen(
    vm: SlideEditorViewModel,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf<SlideEntity?>(null) }
    var colorField by remember { mutableStateOf<String?>(null) }
    var showMediaPicker by remember { mutableStateOf(false) }
    var showVideoPicker by remember { mutableStateOf(false) }
    var showAudioPicker by remember { mutableStateOf(false) }
    var previewMedia by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    var importError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // Media Library untuk memilih gambar yang sudah tersimpan internal.
    val container = LocalAppContainer.current
    val mediaVm: MediaLibraryViewModel = viewModel(
        key = "media-picker",
        initializer = { MediaLibraryViewModel(container) }
    )
    val mediaItems by mediaVm.items.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // Video: foto galeri → video; audio & font: dokumen (mime audio/font).
    val pickVideo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = container.mediaImport(uri, setOf("video"))) {
                    is MediaImport.Success ->
                        draft = draft?.copy(mediaPath = result.path, mediaType = SlideMedia.VIDEO)
                    is MediaImport.Rejected -> importError = result.reason
                }
            }
        }
    }
    val pickAudio = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = container.mediaImport(uri, setOf("audio"))) {
                    is MediaImport.Success ->
                        draft = draft?.copy(mediaPath = result.path, mediaType = SlideMedia.AUDIO)
                    is MediaImport.Rejected -> importError = result.reason
                }
            }
        }
    }
    val pickFont = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = container.mediaImport(uri, setOf("font"))) {
                    is MediaImport.Success -> draft = draft?.copy(fontPath = result.path)
                    is MediaImport.Rejected -> importError = result.reason
                }
            }
        }
    }

    // Tampilkan alasan penolakan impor (batas adaptif / jenis berkas).
    LaunchedEffect(importError) {
        importError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            importError = null
        }
    }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = container.mediaImport(uri, setOf("image"))) {
                    is MediaImport.Success -> draft = draft?.copy(imagePath = result.path)
                    is MediaImport.Rejected -> importError = result.reason
                }
            }
        }
    }

    // Muat slide sekali, lalu simpan otomatis (debounce) setiap perubahan.
    LaunchedEffect(Unit) {
        draft = vm.load()
    }
    LaunchedEffect(draft != null) {
        if (draft != null) {
            snapshotFlow { draft }
                .debounce(500)
                .collect { value -> if (value != null) vm.save(value) }
        }
    }

    fun update(transform: (SlideEntity) -> SlideEntity) {
        draft = draft?.let(transform)
    }

    BackHandler {
        vm.save(draft)
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editor Slide") },
                navigationIcon = {
                    IconButton(onClick = { vm.save(draft); onBack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    TextButton(onClick = { vm.save(draft); onBack() }) {
                        Text("Selesai", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { padding ->
        val slide = draft
        if (slide == null) {
            Box(Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Pratinjau
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Pratinjau",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { previewMedia = !previewMedia }) {
                    Text(if (previewMedia) "Hentikan media" else "Mainkan media")
                }
            }
            SlidePreviewBox(
                slide = slide,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
                playMedia = previewMedia
            )
            Spacer(Modifier.height(16.dp))

            // Pilihan tata letak — dibagi dua kelompok agar tidak membingungkan.
            Text(
                "Tata letak dasar",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = slide.layout == SlideLayout.TITLE,
                    onClick = { update { it.copy(layout = SlideLayout.TITLE) } },
                    label = { Text("Judul") }
                )
                FilterChip(
                    selected = slide.layout == SlideLayout.TEXT,
                    onClick = { update { it.copy(layout = SlideLayout.TEXT) } },
                    label = { Text("Teks") }
                )
                FilterChip(
                    selected = slide.layout == SlideLayout.ARABIC,
                    onClick = { update { it.copy(layout = SlideLayout.ARABIC) } },
                    label = { Text("Arab") }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = slide.layout == SlideLayout.QUOTE,
                    onClick = { update { it.copy(layout = SlideLayout.QUOTE) } },
                    label = { Text("Kutipan") }
                )
                FilterChip(
                    selected = slide.layout == SlideLayout.IMAGE,
                    onClick = { update { it.copy(layout = SlideLayout.IMAGE) } },
                    label = { Text("Gambar") }
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Permainan & live (bisa dijalankan dari remote)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = slide.layout == SlideLayout.WHEEL,
                    onClick = { update { it.copy(layout = SlideLayout.WHEEL) } },
                    label = { Text("Roda undian") }
                )
                FilterChip(
                    selected = slide.layout == SlideLayout.VOTE,
                    onClick = { update { it.copy(layout = SlideLayout.VOTE) } },
                    label = { Text("Voting") }
                )
            }
            Spacer(Modifier.height(16.dp))

            // Bidang sesuai tata letak
            if (slide.layout == SlideLayout.TITLE) {
                LabeledField("Judul utama", slide.title) { v -> update { it.copy(title = v) } }
                LabeledField("Sub judul / penyelenggara", slide.subtitle) { v -> update { it.copy(subtitle = v) } }
            } else if (slide.layout == SlideLayout.TEXT) {
                LabeledField("Judul", slide.title) { v -> update { it.copy(title = v) } }
                LabeledField("Isi teks", slide.body, minLines = 3) { v -> update { it.copy(body = v) } }
            } else if (slide.layout == SlideLayout.ARABIC) {
                LabeledField("Label kecil (opsional)", slide.title) { v -> update { it.copy(title = v) } }
                LabeledField("Teks Arab", slide.arabic, minLines = 2) { v -> update { it.copy(arabic = v) } }
                LabeledField("Transliterasi (Latin)", slide.latin, minLines = 2) { v -> update { it.copy(latin = v) } }
                LabeledField("Terjemahan", slide.translation, minLines = 2) { v -> update { it.copy(translation = v) } }
                LabeledField("Sumber (opsional)", slide.source) { v -> update { it.copy(source = v) } }
            } else if (slide.layout == SlideLayout.QUOTE) {
                LabeledField("Kutipan", slide.body, minLines = 3) { v -> update { it.copy(body = v) } }
                LabeledField("Sumber", slide.source) { v -> update { it.copy(source = v) } }
            } else if (slide.layout == SlideLayout.IMAGE) {
                LabeledField("Keterangan gambar", slide.title) { v -> update { it.copy(title = v) } }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        pickImage.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) { Text("Pilih gambar") }
                    TextButton(onClick = { showMediaPicker = true }) {
                        Text("Dari Media Library")
                    }
                    if (slide.imagePath.isNotBlank()) {
                        IconButton(onClick = { update { it.copy(imagePath = "") } }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus gambar")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            // Warna
            ColorField("Warna latar", slide.bgColor) { colorField = "bg" }
            ColorField("Warna teks", slide.textColor) { colorField = "text" }
            ColorField("Warna aksen", slide.accentColor) { colorField = "accent" }
            Spacer(Modifier.height(16.dp))

            // Ukuran font & durasi
            Text("Ukuran font: ${"%.1f".format(slide.fontScale)}×", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = slide.fontScale,
                onValueChange = { value ->
                    update { it.copy(fontScale = (value * 20).roundToInt() / 20f) }
                },
                valueRange = 0.7f..2f
            )
            Text("Durasi tayang (mode otomatis): ${slide.durationSeconds} detik", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = slide.durationSeconds.toFloat(),
                onValueChange = { value ->
                    update { it.copy(durationSeconds = value.roundToInt().coerceIn(5, 120)) }
                },
                valueRange = 5f..120f
            )
            Text("Transisi saat masuk slide", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = slide.transition == SlideTransition.FADE,
                    onClick = { update { it.copy(transition = SlideTransition.FADE) } },
                    label = { Text("Lebur") }
                )
                FilterChip(
                    selected = slide.transition == SlideTransition.SLIDE,
                    onClick = { update { it.copy(transition = SlideTransition.SLIDE) } },
                    label = { Text("Geser") }
                )
                FilterChip(
                    selected = slide.transition == SlideTransition.WIPE,
                    onClick = { update { it.copy(transition = SlideTransition.WIPE) } },
                    label = { Text("Zoom") }
                )
                FilterChip(
                    selected = slide.transition == SlideTransition.NONE,
                    onClick = { update { it.copy(transition = SlideTransition.NONE) } },
                    label = { Text("Tanpa") }
                )
            }
            Spacer(Modifier.height(16.dp))

            // Label scene (Tahap 7 — multi-scene / scene manager)
            Text("Label scene (multi-scene)", style = MaterialTheme.typography.titleSmall)
            Text(
                "Kelompokkan slide menjadi scene, mis. \"Opening\", \"Tausiyah\", \"Doa\".",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = slide.sceneLabel,
                onValueChange = { value -> update { it.copy(sceneLabel = value) } },
                label = { Text("Nama scene slide ini") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // Materi video / audio (Tahap 3 — media profesional)
            Text("Media video / audio", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { showVideoPicker = true }) { Text("Video") }
                TextButton(onClick = { pickAudio.launch(arrayOf("audio/*")) }) { Text("Audio") }
                if (slide.mediaPath.isNotBlank()) {
                    TextButton(onClick = { update { it.copy(mediaPath = "", mediaType = SlideMedia.NONE, mediaLoop = false) } }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            if (slide.mediaPath.isNotBlank()) {
                Text(
                    "Terpasang: " + slide.mediaPath.substringAfterLast('/') +
                        " (" + when (slide.mediaType) {
                            SlideMedia.VIDEO -> "video"
                            SlideMedia.STREAM -> "siaran dari tautan"
                            else -> "audio"
                        } + ")",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Putar berulang (loop)", Modifier.weight(1f))
                    Switch(
                        checked = slide.mediaLoop,
                        onCheckedChange = { value -> update { it.copy(mediaLoop = value) } }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            // Streaming dari tautan (Iterasi 82): slide ini memutar siaran HLS/MP4.
            var urlStream by remember(slide.id) {
                mutableStateOf(if (slide.mediaType == SlideMedia.STREAM) slide.mediaPath else "")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = urlStream,
                    onValueChange = { urlStream = it },
                    label = { Text("URL siaran (YouTube / m3u8 / mp4)") },
                    placeholder = { Text("https://www.youtube.com/watch?v=…") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                TextButton(onClick = {
                    val hasil = SumberStream.periksa(urlStream)
                    if (hasil.sah) {
                        update { it.copy(mediaPath = hasil.url, mediaType = SlideMedia.STREAM) }
                        importError = null
                    } else {
                        importError = hasil.galat
                    }
                }) { Text("Pakai") }
            }
            Text(
                "Slide ini akan memutar siaran dari tautan (autoplay). YouTube, Vidio, dan " +
                    "media sosial lain diputar lewat pemutar resmi platformnya. Untuk nobar " +
                    "penuh layar tanpa mengubah slide, pakai tombol Siaran di bar kontrol tayangan.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Font slide — bawaan, unduh dalam aplikasi, atau berkas dari HP
            SectionHeader(
                title = "Font slide",
                info = "Berlaku untuk slide ini. Pilih font bawaan, unduh font Arab/Latin " +
                    "langsung dari aplikasi (sekali unduh, lalu offline), atau pakai TTF/OTF dari HP."
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .clickable { showFontSheet = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.TextFields,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        FontCatalog.labelOf(slide.fontPath),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = rememberFontFamily(slide.fontPath),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Ketuk untuk memilih atau mengunduh font",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (slide.fontPath.isNotBlank()) {
                    TextButton(onClick = { update { it.copy(fontPath = "") } }) {
                        Text("Reset", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            // Pengaturan khusus layout live (QR, hitung mundur, papan skor, kuis)
            if (slide.layout in setOf(
                    SlideLayout.QR, SlideLayout.COUNTDOWN,
                    SlideLayout.SCOREBOARD, SlideLayout.QUIZ,
                    SlideLayout.WHEEL, SlideLayout.VOTE
                )
            ) {
                Spacer(Modifier.height(18.dp))
                SectionHeader(
                    title = "Konten layout live",
                    info = "Isian ini hanya muncul untuk layout hidup: QR siaran, hitung mundur, " +
                        "papan skor dua tim, kuis, roda undian, dan voting. " +
                        "Semua tersimpan offline di slide ini."
                )
                Spacer(Modifier.height(8.dp))

                when (slide.layout) {
                    SlideLayout.QR -> {
                        OutlinedTextField(
                            value = slide.qrPayload,
                            onValueChange = { value -> update { it.copy(qrPayload = value.trim()) } },
                            label = { Text("Tautan QR") },
                            placeholder = { Text("https://youtube.com/@majelis") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Tautan ini diubah menjadi QR di layar besar (tanpa internet).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SlideLayout.COUNTDOWN -> {
                        Text(
                            if (slide.targetEpochMillis > 0L)
                                "Target: " + Format.dateAndTime(slide.targetEpochMillis)
                            else "Belum ada target waktu",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(5, 10, 15, 30, 60).forEach { minutes ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        update {
                                            it.copy(
                                                targetEpochMillis =
                                                    System.currentTimeMillis() + minutes * 60_000L
                                            )
                                        }
                                    },
                                    label = { Text("+$minutes mnt", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Text(
                            "Ketuk untuk menetapkan hitung mundur mulai sekarang; " +
                                "bisa diubah kapan saja sebelum acara.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SlideLayout.SCOREBOARD -> {
                        OutlinedTextField(
                            value = slide.teamA,
                            onValueChange = { value -> update { it.copy(teamA = value) } },
                            label = { Text("Nama tim kiri") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = slide.teamB,
                            onValueChange = { value -> update { it.copy(teamB = value) } },
                            label = { Text("Nama tim kanan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ScoreStepper(
                                label = slide.teamA.ifBlank { "Tim A" },
                                score = slide.scoreA,
                                modifier = Modifier.weight(1f),
                                onChange = { value -> update { it.copy(scoreA = value) } }
                            )
                            ScoreStepper(
                                label = slide.teamB.ifBlank { "Tim B" },
                                score = slide.scoreB,
                                modifier = Modifier.weight(1f),
                                onChange = { value -> update { it.copy(scoreB = value) } }
                            )
                        }
                    }

                    SlideLayout.WHEEL -> {
                        OutlinedTextField(
                            value = slide.body,
                            onValueChange = { value -> update { it.copy(body = value) } },
                            label = { Text("Daftar peserta (satu nama per baris)") },
                            minLines = 5,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = slide.source,
                            onValueChange = { value -> update { it.copy(source = value) } },
                            label = { Text("Pemenang (terisi otomatis saat roda diputar)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Roda diputar dari layar presentasi atau remote operator; " +
                                "nama pemenang tersimpan di slide ini.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SlideLayout.VOTE -> {
                        OutlinedTextField(
                            value = slide.body,
                            onValueChange = { value -> update { it.copy(body = value) } },
                            label = { Text("Pilihan voting (satu per baris, maks 6)") },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Suara: " + slide.voteCounts.split(',').filter { it.isNotBlank() }
                                    .joinToString(" / ").ifBlank { "belum ada" },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { update { it.copy(voteCounts = "") } }) {
                                Text("Reset suara")
                            }
                        }
                        Text(
                            "Suara ditambah dari layar presentasi atau remote operator " +
                                "dan tersimpan offline di slide ini.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SlideLayout.QUIZ -> {
                        OutlinedTextField(
                            value = slide.body,
                            onValueChange = { value -> update { it.copy(body = value) } },
                            label = { Text("Pilihan jawaban (satu per baris)") },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Jawaban benar:",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0, 1, 2, 3).forEach { index ->
                                FilterChip(
                                    selected = slide.quizAnswer == index,
                                    onClick = { update { it.copy(quizAnswer = index) } },
                                    label = {
                                        Text(
                                            ('A' + index).toString(),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                )
                            }
                            FilterChip(
                                selected = slide.quizAnswer < 0,
                                onClick = { update { it.copy(quizAnswer = -1) } },
                                label = { Text("Tanpa kunci", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showFontSheet) {
        FontPickerSheet(
            current = draft?.fontPath.orEmpty(),
            onPick = { picked -> update { it.copy(fontPath = picked) } },
            onPickFile = {
                showFontSheet = false
                // "*/*" agar berkas .ttf/.otf selalu bisa dipilih di semua pemilih dokumen;
                // validasi isi berkas (magic bytes) dilakukan setelah pemilihan.
                pickFont.launch(arrayOf("*/*"))
            },
            onDismiss = { showFontSheet = false }
        )
    }

    colorField?.let { field ->
        val slide = draft
        if (slide != null) {
            ColorSwatchPickerDialog(
                title = when (field) {
                    "bg" -> "Warna latar"
                    "text" -> "Warna teks"
                    else -> "Warna aksen"
                },
                currentHex = when (field) {
                    "bg" -> slide.bgColor
                    "text" -> slide.textColor
                    else -> slide.accentColor
                },
                onPick = { hex ->
                    draft = when (field) {
                        "bg" -> slide.copy(bgColor = hex)
                        "text" -> slide.copy(textColor = hex)
                        else -> slide.copy(accentColor = hex)
                    }
                },
                onDismiss = { colorField = null }
            )
        } else {
            colorField = null
        }
    }

    if (showMediaPicker) {
        MediaPickerDialog(
            files = mediaItems,
            onPick = { path ->
                draft = draft?.copy(imagePath = path)
                showMediaPicker = false
            },
            onDismiss = {
                showMediaPicker = false
                mediaVm.refresh()
            }
        )
    }

    if (showVideoPicker) {
        MediaFilePickerDialog(
            files = mediaItems,
            kind = "video",
            onPick = { path ->
                draft = draft?.copy(mediaPath = path, mediaType = SlideMedia.VIDEO)
                showVideoPicker = false
            },
            onDismiss = { showVideoPicker = false }
        )
    }

    if (showAudioPicker) {
        MediaFilePickerDialog(
            files = mediaItems,
            kind = "audio",
            onPick = { path ->
                draft = draft?.copy(mediaPath = path, mediaType = SlideMedia.AUDIO)
                showAudioPicker = false
            },
            onDismiss = { showAudioPicker = false }
        )
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    minLines: Int = 1,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        minLines = minLines,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun ColorField(
    label: String,
    hex: String,
    onOpen: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(hex.toColor())
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = onOpen) {
            Text("Ubah", color = Color(0xFF54D9A0))
        }
    }
}

/** Pengatur skor tim: −, angka besar, + (untuk papan skor game show). */
@Composable
private fun ScoreStepper(
    label: String,
    score: Int,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            score.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onChange((score - 1).coerceAtLeast(0)) }) {
                Text("−")
            }
            OutlinedButton(onClick = { onChange(score + 1) }) {
                Text("+")
            }
        }
    }
}
