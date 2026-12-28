package com.tanwir.studio.ui.editor

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.tanwir.studio.domain.KategoriEditor
import com.tanwir.studio.domain.TemaKontras
import com.tanwir.studio.domain.NuansaOrnamen
import com.tanwir.studio.domain.LatarTemplate
import com.tanwir.studio.domain.LatarKatalog
import com.tanwir.studio.domain.KategoriAcara
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.domain.RingkasanSlide
import com.tanwir.studio.domain.SumberStream
import com.tanwir.studio.domain.TataLetakSlide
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
    // Kategori (tab) yang sedang dibuka — Iterasi 91.
    var kategori by rememberSaveable { mutableStateOf(KategoriEditor.ISI) }
    // Alasan tautan siaran ditolak, ditampilkan di tempat (bukan hanya toast).
    var galatTautan by remember { mutableStateOf("") }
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

    // Satu pintu perubahan untuk semua tab: simpan otomatis (debounce di atas)
    // berlaku sama untuk isian mana pun, termasuk yang ada di tab lain.
    val ubah: ((SlideEntity) -> SlideEntity) -> Unit = { transformasi -> update(transformasi) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Editor Slide")
                        val aktifSlide = draft
                        if (aktifSlide != null) {
                            Text(
                                TataLetakSlide.label(aktifSlide.layout) + " · " +
                                    TataLetakSlide.kelompokDari(aktifSlide.layout),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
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

        // Susunan (Iterasi 91–92): pratinjau → kategori → isian kategori.
        // Pratinjau & tab tidak ikut tergulir supaya pengguna selalu tahu
        // sedang mengedit slide apa dan di kategori mana. Di lanskap isian
        // pindah ke panel kanan (tidak lagi menumpuk ke bawah).
        val duaPanel = duaPanelAktif()
        val kepalaPanel: @Composable () -> Unit = {
            PratinjauRingkas(
                slide = slide,
                mainkanMedia = previewMedia,
                onMainkan = { previewMedia = !previewMedia }
            )
            BarisKategori(aktif = kategori, onPilih = { kategori = it })
            Text(
                KategoriEditor.penjelasan(kategori),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        val isiPanel: @Composable ColumnScope.() -> Unit = {
            when (kategori) {
                KategoriEditor.TAMPILAN -> TabTampilan(
                    slide = slide,
                    onUbah = ubah,
                    onBukaFont = { showFontSheet = true },
                    onBukaWarna = { colorField = it }
                )
                KategoriEditor.MEDIA -> TabMedia(
                    slide = slide,
                    onUbah = ubah,
                    galatTautan = galatTautan,
                    onGalatTautan = { galatTautan = it },
                    onPilihGambar = {
                        pickImage.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onPilihGaleri = { showMediaPicker = true },
                    onPilihVideo = { showVideoPicker = true },
                    onPilihAudio = { pickAudio.launch(arrayOf("audio/*")) }
                )
                KategoriEditor.TAYANG -> TabTayang(slide = slide, onUbah = ubah)
                else -> TabIsi(slide = slide, onUbah = ubah)
            }
            Text(
                "Perubahan tersimpan otomatis. Tekan Selesai (atau kembali) untuk menutup editor.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        }

        if (duaPanel) {
            // Lanskap: pratinjau & kategori di kiri (tidak menggulir), isian di kanan.
            Row(Modifier.fillMaxSize().padding(padding).imePadding()) {
                Column(
                    Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    kepalaPanel()
                    Text(
                        "Isian kategori " + KategoriEditor.label(kategori) +
                            " ada di panel kanan →",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                    Text(
                        "Perubahan tersimpan otomatis.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                androidx.compose.material3.VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Column(
                    Modifier
                        .weight(0.56f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    isiPanel()
                }
            }
        } else {
            // Tegak: satu kolom seperti sebelumnya, kategori tetap di atas.
            // (Panel kiri/kanan tidak dipaksakan dua kolom di layar sempit.)
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                kepalaPanel()
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    isiPanel()
                }
            }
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
            Text("Ubah", color = MaterialTheme.colorScheme.primary)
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

// ---------------------------------------------------------------------------
// Kerangka editor berkategori (Iterasi 91)
// ---------------------------------------------------------------------------

/** Pratinjau ringkas: selalu terlihat, tidak ikut tergulir, hemat tinggi. */
@Composable
private fun PratinjauRingkas(
    slide: SlideEntity,
    mainkanMedia: Boolean,
    onMainkan: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        SlidePreviewBox(
            slide = slide,
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
            playMedia = mainkanMedia,
            // Di editor ornamen bergerak, supaya pengguna melihat hasil akhirnya.
            ornamenHidup = true
        )
        // Tombol kecil di pojok: jelas arahnya, tidak memakan baris sendiri.
        TextButton(
            onClick = onMainkan,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
        ) {
            Text(
                if (mainkanMedia) "Hentikan media" else "Mainkan media",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

/** Empat tab kategori; bisa digeser mendatar agar aman di layar miring. */
@Composable
private fun BarisKategori(aktif: String, onPilih: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KategoriEditor.urutan.forEach { kategori ->
            FilterChip(
                selected = aktif == kategori,
                onClick = { onPilih(kategori) },
                label = { Text(KategoriEditor.label(kategori)) },
                leadingIcon = {
                    Icon(
                        ikonKategori(kategori),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

private fun ikonKategori(kategori: String) = when (kategori) {
    KategoriEditor.TAMPILAN -> Icons.Rounded.Palette
    KategoriEditor.MEDIA -> Icons.Rounded.Image
    KategoriEditor.TAYANG -> Icons.Rounded.Timer
    else -> Icons.Rounded.TextFields
}

/** Satu bagian berjudul di dalam tab: kartu rapi + alasan singkat. */
@Composable
private fun KartuBagian(
    judul: String,
    alasan: String,
    isi: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(14.dp)
    ) {
        SectionHeader(title = judul, info = alasan)
        Spacer(Modifier.height(8.dp))
        isi()
    }
}

// ---------------------------------------------------------------------------
// Tab "Isi": hanya tulisan yang tampil di layar untuk tata letak ini
// ---------------------------------------------------------------------------

@Composable
private fun TabIsi(
    slide: SlideEntity,
    onUbah: ((SlideEntity) -> SlideEntity) -> Unit
) {
    val layout = slide.layout.uppercase()

    if (TataLetakSlide.punyaIsianTeks(layout)) {
        KartuBagian(
            judul = "Teks " + TataLetakSlide.label(layout),
            alasan = TataLetakSlide.penjelasan(layout) + " Isian ini hanya untuk tata letak " +
                "tersebut, jadi layar tidak dipenuhi kolom yang tidak terpakai."
        ) {
            when (layout) {
                SlideLayout.TITLE -> {
                    LabeledField("Judul utama", slide.title) { v -> onUbah { it.copy(title = v) } }
                    LabeledField("Sub judul / penyelenggara", slide.subtitle) { v ->
                        onUbah { it.copy(subtitle = v) }
                    }
                }
                SlideLayout.TEXT -> {
                    LabeledField("Judul", slide.title) { v -> onUbah { it.copy(title = v) } }
                    LabeledField("Isi teks", slide.body, minLines = 3) { v ->
                        onUbah { it.copy(body = v) }
                    }
                }
                SlideLayout.ARABIC -> {
                    LabeledField("Label kecil (opsional)", slide.title) { v ->
                        onUbah { it.copy(title = v) }
                    }
                    LabeledField("Teks Arab", slide.arabic, minLines = 2) { v ->
                        onUbah { it.copy(arabic = v) }
                    }
                    LabeledField("Transliterasi (Latin)", slide.latin, minLines = 2) { v ->
                        onUbah { it.copy(latin = v) }
                    }
                    LabeledField("Terjemahan", slide.translation, minLines = 2) { v ->
                        onUbah { it.copy(translation = v) }
                    }
                    LabeledField("Sumber (opsional)", slide.source) { v ->
                        onUbah { it.copy(source = v) }
                    }
                }
                SlideLayout.QUOTE -> {
                    LabeledField("Kutipan", slide.body, minLines = 3) { v ->
                        onUbah { it.copy(body = v) }
                    }
                    LabeledField("Sumber", slide.source) { v -> onUbah { it.copy(source = v) } }
                }
                SlideLayout.IMAGE -> {
                    LabeledField("Keterangan gambar", slide.title) { v ->
                        onUbah { it.copy(title = v) }
                    }
                    Text(
                        "Gambarnya dipilih di tab Media — supaya berkas dan tulisan tidak " +
                            "bercampur dalam satu tab.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SlideLayout.BROADCAST -> {
                    LabeledField("Topik siaran", slide.title) { v -> onUbah { it.copy(title = v) } }
                    LabeledField("Pembicara", slide.subtitle) { v ->
                        onUbah { it.copy(subtitle = v) }
                    }
                    LabeledField("Keterangan tambahan (opsional)", slide.body) { v ->
                        onUbah { it.copy(body = v) }
                    }
                }
                else -> {
                    LabeledField("Judul", slide.title) { v -> onUbah { it.copy(title = v) } }
                    LabeledField("Isi teks", slide.body, minLines = 3) { v ->
                        onUbah { it.copy(body = v) }
                    }
                }
            }
        }
    } else {
        KartuBagian(
            judul = "Objek bebas",
            alasan = "Slide ini berisi teks & gambar bebas yang digeser, diputar, dan diatur " +
                "lapisannya sendiri — bukan teks satu kolom."
        ) {
            Text(
                "Teks dan gambar slide objek diatur di editor objek khusus. Buka dari daftar " +
                    "slide → tombol objek, lalu kembali ke sini untuk warna, huruf, dan durasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (TataLetakSlide.interaktif(layout)) {
        KartuBagian(
            judul = "Kendali " + TataLetakSlide.label(layout),
            alasan = "Isian ini hanya muncul untuk tata letak yang dijalankan saat live, dan " +
                "tersimpan offline di slide ini."
        ) {
            IsianInteraktif(slide = slide, onUbah = onUbah)
        }
    }
}

/** Isian khusus tata letak live (QR, hitung mundur, papan skor, kuis, undian, voting). */
@Composable
private fun IsianInteraktif(
    slide: SlideEntity,
    onUbah: ((SlideEntity) -> SlideEntity) -> Unit
) {
    when (slide.layout.uppercase()) {
        SlideLayout.QR -> {
            OutlinedTextField(
                value = slide.qrPayload,
                onValueChange = { value -> onUbah { it.copy(qrPayload = value.trim()) } },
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
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(5, 10, 15, 30, 60).forEach { minutes ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            onUbah {
                                it.copy(
                                    targetEpochMillis =
                                        System.currentTimeMillis() + minutes * 60_000L
                                )
                            }
                        },
                        label = {
                            Text(
                                "+$minutes mnt",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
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
                onValueChange = { value -> onUbah { it.copy(teamA = value) } },
                label = { Text("Nama tim kiri") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = slide.teamB,
                onValueChange = { value -> onUbah { it.copy(teamB = value) } },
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
                    onChange = { value -> onUbah { it.copy(scoreA = value) } }
                )
                ScoreStepper(
                    label = slide.teamB.ifBlank { "Tim B" },
                    score = slide.scoreB,
                    modifier = Modifier.weight(1f),
                    onChange = { value -> onUbah { it.copy(scoreB = value) } }
                )
            }
        }

        SlideLayout.WHEEL -> {
            OutlinedTextField(
                value = slide.body,
                onValueChange = { value -> onUbah { it.copy(body = value) } },
                label = { Text("Daftar peserta (satu nama per baris)") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = slide.source,
                onValueChange = { value -> onUbah { it.copy(source = value) } },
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
                onValueChange = { value -> onUbah { it.copy(body = value) } },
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
                TextButton(onClick = { onUbah { it.copy(voteCounts = "") } }) {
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
                onValueChange = { value -> onUbah { it.copy(body = value) } },
                label = { Text("Pilihan jawaban (satu per baris)") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Jawaban benar:", style = MaterialTheme.typography.labelMedium)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0, 1, 2, 3).forEach { index ->
                    FilterChip(
                        selected = slide.quizAnswer == index,
                        onClick = { onUbah { it.copy(quizAnswer = index) } },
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
                    onClick = { onUbah { it.copy(quizAnswer = -1) } },
                    label = { Text("Tanpa kunci", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Tab "Tampilan": tata letak, warna, huruf, animasi
// ---------------------------------------------------------------------------

/**
 * Kartu "Latar & ornamen" (Iterasi 94).
 *
 * Pengguna meminta setiap template punya latar berbeda sesuai kategori, dan semua
 * ornamennya beranimasi. Kartu ini menjelaskan latar yang sedang dipakai
 * (nama + kategori + alasan) dan memberi pilihan latar lain **dalam kategori itu**
 * (atau semua kategori bila perlu). Memilih latar ikut menyetel warna latar,
 * aksen, dan warna teks agar kontrasnya tetap aman dibaca.
 */
@Composable
private fun LatarBagian(
    slide: SlideEntity,
    onUbah: ((SlideEntity) -> SlideEntity) -> Unit
) {
    val aktif = LatarKatalog.cocok(slide.bgColor, slide.accentColor)
    var kategori by remember(aktif.id) { mutableStateOf(aktif.kategori) }
    val pilihan = LatarKatalog.untukKategori(kategori)

    KartuBagian(
        judul = "Latar & ornamen",
        alasan = "Setiap kategori acara punya latar sendiri — Ramadhan berlentera & " +
            "ketupat, Maulid berkaligrafi, Isra Mikraj berkubah & bintang, pesantren " +
            "berpagar bambu. Semua ornamennya beranimasi dan ikut teks berjalan."
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    aktif.nama,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    KategoriAcara.label(aktif.kategori) + " · " +
                        NuansaOrnamen.namaPendek(aktif.nuansa) +
                        if (aktif.variasi > 0) " #" + (aktif.variasi + 1) else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            aktif.keterangan,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Pilih kategori latar",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KategoriAcara.urutan.forEach { id ->
                if (LatarKatalog.untukKategori(id).none { it.kategori == id }) return@forEach
                FilterChip(
                    selected = kategori == id,
                    onClick = { kategori = id },
                    label = { Text(KategoriAcara.label(id)) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        pilihan.forEach { latar ->
            LatarPilihanBaris(
                latar = latar,
                dipakai = latar.id == aktif.id,
                onPilih = {
                    val warnaTeks = TemaKontras.teksTerbaca(
                        latar.bg1,
                        if (TemaKontras.luminans(latar.bg1) > 0.5f) "#16241C" else "#F6F2E7"
                    )
                    onUbah {
                        it.copy(
                            bgColor = latar.bg1,
                            accentColor = latar.accent,
                            textColor = warnaTeks
                        )
                    }
                }
            )
        }
    }
}

/** Satu baris pilihan latar: nama, kategori, alasan singkat, dan tanda dipakai. */
@Composable
private fun LatarPilihanBaris(latar: LatarTemplate, dipakai: Boolean, onPilih: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (dipakai) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
            )
            .clickable { onPilih() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Contoh warna latar & aksen (bukan gambar) supaya ringan.
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(latar.bg1.toColor())
        ) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(latar.accent.toColor())
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                latar.nama,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (dipakai) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                NuansaOrnamen.namaPendek(latar.nuansa) + " · " + latar.keterangan,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (dipakai) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = "Sedang dipakai",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TabTampilan(
    slide: SlideEntity,
    onUbah: ((SlideEntity) -> SlideEntity) -> Unit,
    onBukaFont: () -> Unit,
    onBukaWarna: (String) -> Unit
) {
    KartuBagian(
        judul = "Jenis tata letak",
        alasan = "Dikelompokkan supaya tidak jadi deretan tombol panjang: pilih kelompoknya " +
            "dulu, lalu jenis yang diinginkan. Semua 13 tata letak tersedia di sini."
    ) {
        TataLetakSlide.kelompok.forEach { kelompok ->
            Text(
                kelompok.nama,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                kelompok.alasan,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                kelompok.isi.forEach { layout ->
                    FilterChip(
                        selected = slide.layout.uppercase() == layout,
                        onClick = { onUbah { it.copy(layout = layout) } },
                        label = { Text(TataLetakSlide.label(layout)) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        val aktif = slide.layout.uppercase()
        Text(
            "Sedang dipakai: " + TataLetakSlide.label(aktif) + " — " +
                TataLetakSlide.penjelasan(aktif),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    KartuBagian(
        judul = "Warna",
        alasan = "Tiga warna dasar slide ini: latar, teks, dan aksen. Semua tema aplikasi " +
            "tetap berlaku di luar slide."
    ) {
        ColorField("Warna latar", slide.bgColor) { onBukaWarna("bg") }
        ColorField("Warna teks", slide.textColor) { onBukaWarna("text") }
        ColorField("Warna aksen", slide.accentColor) { onBukaWarna("accent") }
    }

    // (Iterasi 94) Latar & ornamen mengikuti kategori acara.
    LatarBagian(slide = slide, onUbah = onUbah)

    KartuBagian(
        judul = "Huruf",
        alasan = "Font & ukuran hanya berlaku untuk slide ini. Font bisa bawaan, diunduh dari " +
            "aplikasi (sekali unduh, lalu offline), atau TTF/OTF dari HP."
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                .clickable { onBukaFont() }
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
                TextButton(onClick = { onUbah { it.copy(fontPath = "") } }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Ukuran huruf: " + String.format(java.util.Locale.US, "%.1f×", slide.fontScale),
            style = MaterialTheme.typography.titleSmall
        )
        Slider(
            value = slide.fontScale,
            onValueChange = { value ->
                onUbah { it.copy(fontScale = (value * 20).roundToInt() / 20f) }
            },
            valueRange = 0.7f..2f
        )
    }

    KartuBagian(
        judul = "Animasi masuk",
        alasan = "Cara slide ini muncul saat operator memindahkan tayangan."
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                SlideTransition.FADE to "Lebur",
                SlideTransition.SLIDE to "Geser",
                SlideTransition.WIPE to "Zoom",
                SlideTransition.NONE to "Tanpa"
            ).forEach { (nilai, label) ->
                FilterChip(
                    selected = slide.transition == nilai,
                    onClick = { onUbah { it.copy(transition = nilai) } },
                    label = { Text(label) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Tab "Media": berkas & tautan milik slide ini
// ---------------------------------------------------------------------------

@Composable
private fun TabMedia(
    slide: SlideEntity,
    onUbah: ((SlideEntity) -> SlideEntity) -> Unit,
    galatTautan: String,
    onGalatTautan: (String) -> Unit,
    onPilihGambar: () -> Unit,
    onPilihGaleri: () -> Unit,
    onPilihVideo: () -> Unit,
    onPilihAudio: () -> Unit
) {
    val layout = slide.layout.uppercase()

    if (TataLetakSlide.memakaiGambar(layout)) {
        KartuBagian(
            judul = "Gambar slide",
            alasan = "Satu gambar utama untuk tata letak Gambar. Berkas disimpan di dalam " +
                "aplikasi, jadi tayangan tetap jalan tanpa internet."
        ) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(onClick = onPilihGambar) { Text("Pilih dari galeri") }
                TextButton(onClick = onPilihGaleri) { Text("Media Library") }
                if (slide.imagePath.isNotBlank()) {
                    TextButton(onClick = { onUbah { it.copy(imagePath = "") } }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Text(
                if (slide.imagePath.isBlank()) "Belum ada gambar terpasang."
                else "Terpasang: " + slide.imagePath.substringAfterLast('/'),
                style = MaterialTheme.typography.labelSmall,
                color = if (slide.imagePath.isBlank())
                    MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.primary
            )
        }
    } else {
        KartuBagian(
            judul = "Gambar slide",
            alasan = "Tata letak " + TataLetakSlide.label(layout) + " tidak memakai gambar utama, " +
                "jadi kolom ini sengaja tidak ditampilkan."
        ) {
            TextButton(onClick = { onUbah { it.copy(layout = SlideLayout.IMAGE) } }) {
                Text("Pakai tata letak Gambar")
            }
        }
    }

    KartuBagian(
        judul = "Video / audio",
        alasan = "Materi yang diputar otomatis saat slide ini tampil. Bisa dijeda/diputar dari " +
            "bar kontrol layar maupun remote operator."
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = onPilihVideo) { Text("Video") }
            TextButton(onClick = onPilihAudio) { Text("Audio") }
            if (slide.mediaPath.isNotBlank()) {
                TextButton(onClick = {
                    onUbah { it.copy(mediaPath = "", mediaType = SlideMedia.NONE, mediaLoop = false) }
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
        if (slide.mediaPath.isNotBlank()) {
            Text(
                "Terpasang: " + slide.mediaPath.substringAfterLast('/') + " (" +
                    RingkasanSlide.labelMedia(slide.mediaType).lowercase(java.util.Locale.US) + ")",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Putar berulang (loop)", Modifier.weight(1f))
                Switch(
                    checked = slide.mediaLoop,
                    onCheckedChange = { value -> onUbah { it.copy(mediaLoop = value) } }
                )
            }
        } else {
            Text(
                "Belum ada video/audio terpasang.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    var urlStream by remember(slide.id) {
        mutableStateOf(if (slide.mediaType == SlideMedia.STREAM) slide.mediaPath else "")
    }
    KartuBagian(
        judul = "Siaran dari tautan",
        alasan = "YouTube, Vidio, Facebook, Instagram, TikTok, Vimeo, Dailymotion, Twitch, atau " +
            "berkas .m3u8/.mpd/.mp4. Diputar otomatis di slide ini."
    ) {
        OutlinedTextField(
            value = urlStream,
            onValueChange = { value ->
                urlStream = value
                onGalatTautan("")
            },
            label = { Text("Tautan siaran") },
            placeholder = { Text("https://www.youtube.com/watch?v=…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = {
                val hasil = SumberStream.periksa(urlStream)
                if (hasil.sah) {
                    onUbah { it.copy(mediaPath = hasil.url, mediaType = SlideMedia.STREAM) }
                    onGalatTautan("")
                } else {
                    onGalatTautan(hasil.galat)
                }
            }) { Text("Pakai tautan") }
            if (slide.mediaType == SlideMedia.STREAM && slide.mediaPath.isNotBlank()) {
                TextButton(onClick = {
                    urlStream = ""
                    onUbah { it.copy(mediaPath = "", mediaType = SlideMedia.NONE) }
                }) { Text("Lepas", color = MaterialTheme.colorScheme.error) }
            }
        }
        if (galatTautan.isNotBlank()) {
            Text(
                galatTautan,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (slide.mediaType == SlideMedia.STREAM && slide.mediaPath.isNotBlank()) {
            val jenis = SumberStream.jenis(slide.mediaPath)
            Text(
                "Terpasang: " + SumberStream.namaTampil(slide.mediaPath) +
                    " — diputar lewat pemutar resmi platformnya.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            val catatan = SumberStream.catatan(jenis)
            if (catatan.isNotBlank()) {
                Text(
                    catatan,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Tab "Tayang": kelengkapan, ringkasan, durasi, scene
// ---------------------------------------------------------------------------

@Composable
private fun TabTayang(
    slide: SlideEntity,
    onUbah: ((SlideEntity) -> SlideEntity) -> Unit
) {
    val belum = RingkasanSlide.belumLengkap(slide)
    KartuBagian(
        judul = "Kelengkapan sebelum live",
        alasan = "Daftar ini mencegah kejutan saat acara berjalan: slide kosong atau hitung " +
            "mundur tanpa target ketahuan sekarang, bukan di tengah tayangan."
    ) {
        if (belum.isEmpty()) {
            Text(
                "Semua isian penting untuk slide ini sudah lengkap.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            belum.forEach { pesan ->
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", style = MaterialTheme.typography.bodySmall)
                    Text(
                        pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    KartuBagian(
        judul = "Ringkasan slide",
        alasan = "Apa yang akan tampil di layar besar, dalam satu tabel kecil."
    ) {
        RingkasanSlide.baris(slide).forEach { baris ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    baris.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(96.dp)
                )
                Text(
                    baris.nilai + if (baris.lengkap) "" else "  · perlu dilengkapi",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (baris.lengkap) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    KartuBagian(
        judul = "Durasi tayang",
        alasan = "Dipakai mode otomatis: berapa detik slide ini bertahan sebelum pindah sendiri."
    ) {
        Text(
            slide.durationSeconds.toString() + " detik",
            style = MaterialTheme.typography.titleSmall
        )
        Slider(
            value = slide.durationSeconds.toFloat(),
            onValueChange = { value ->
                onUbah { it.copy(durationSeconds = value.roundToInt().coerceIn(5, 120)) }
            },
            valueRange = 5f..120f
        )
    }

    KartuBagian(
        judul = "Scene",
        alasan = "Kelompokkan slide menjadi scene, mis. \"Opening\", \"Tausiyah\", \"Doa\" — " +
            "memudahkan lompat antar-bagian saat live."
    ) {
        OutlinedTextField(
            value = slide.sceneLabel,
            onValueChange = { value -> onUbah { it.copy(sceneLabel = value) } },
            label = { Text("Nama scene slide ini") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
