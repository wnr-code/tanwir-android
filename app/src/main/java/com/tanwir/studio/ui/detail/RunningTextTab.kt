package com.tanwir.studio.ui.detail

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import com.tanwir.studio.data.local.entity.RunningTextPosition
import com.tanwir.studio.domain.ArahTextBerjalan
import com.tanwir.studio.domain.ContohTeksSponsor
import com.tanwir.studio.domain.KatalogTextBerjalan
import com.tanwir.studio.domain.NuansaOrnamen
import com.tanwir.studio.domain.LatarKatalog
import com.tanwir.studio.domain.KategoriAcara
import com.tanwir.studio.domain.RingkasanTextBerjalan
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.IsiDialogGulir
import com.tanwir.studio.ui.common.ColorSwatchPickerDialog
import com.tanwir.studio.ui.common.ConfirmDialog
import com.tanwir.studio.ui.common.DialogLembar
import com.tanwir.studio.ui.common.MarqueeBanner
import com.tanwir.studio.ui.common.InfoHint
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.SectionCard
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.JamField
import com.tanwir.studio.util.parseHhMm
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.debounce
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun RunningTextTab(
    vm: EventDetailViewModel,
    modifier: Modifier = Modifier
) {
    val messages by vm.messages.collectAsStateWithLifecycle()
    var draft by remember { mutableStateOf<RunningTextConfigEntity?>(null) }
    var colorField by remember { mutableStateOf<String?>(null) }
    var showAddMessage by remember { mutableStateOf(false) }
    var editMessage by remember { mutableStateOf<RunningTextMessageEntity?>(null) }
    var deleteMessage by remember { mutableStateOf<RunningTextMessageEntity?>(null) }
    val presets by vm.presets.collectAsStateWithLifecycle()
    val gayaLain by vm.gayaAcaraLain.collectAsStateWithLifecycle()
    var showSimpanFavorit by remember { mutableStateOf(false) }
    var hapusFavorit by remember { mutableStateOf<RunningTextPresetEntity?>(null) }
    var showSalinGaya by remember { mutableStateOf(false) }
    var showTeksSponsor by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Berbagi gaya lewat berkas kecil .json (Iterasi 63) — tanpa internet.
    val eksporGayaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            vm.eksporGaya(uri) { jumlah ->
                Toast.makeText(
                    context,
                    if (jumlah != null) "$jumlah gaya diekspor — kirim berkasnya ke panitia lain"
                    else "Gagal mengekspor gaya",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    val imporGayaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.imporGaya(uri) { jumlah ->
                Toast.makeText(
                    context,
                    when {
                        jumlah == null -> "Berkas gaya tidak terbaca"
                        jumlah == 0 -> "Tidak ada gaya baru — batas 12 gaya per acara sudah penuh"
                        else -> "$jumlah gaya ditambahkan ke acara ini"
                    },
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        draft = vm.loadRunningConfig()
        // Simpan otomatis 600 ms setelah perubahan terakhir; draft null dilewati
        // (tanpa '!!') agar tidak ada kemungkinan lemparan saat layar ditutup.
        snapshotFlow { draft }
            .filterNotNull()
            .debounce(600)
            .collect { value -> vm.saveRunningConfig(value) }
    }

    // Iterasi 92: di lanskap pengaturan di kiri, pratinjau + daftar pesan di
    // kanan — mengubah ukuran/arah teks tidak lagi memaksa menggulir jauh ke
    // bawah untuk melihat hasilnya.
    val duaPanel = duaPanelAktif()
    val bagianAtur: @Composable ColumnScope.() -> Unit = {
        SectionCard("Pengaturan teks berjalan") {
            val config = draft
            if (config == null) {
                Text("Memuat…", style = MaterialTheme.typography.bodyMedium)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Tampilkan di layar presentasi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Informasi berjalan di bagian bawah/atas layar TV.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.visible,
                        onCheckedChange = { value -> draft = config.copy(visible = value) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    RingkasanTextBerjalan.ringkas(
                        config.direction,
                        config.styleId,
                        config.position == RunningTextPosition.TOP
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // (Iterasi 94) Ornamen banner mengikuti kategori acara.
                run {
                    val latarBanner = LatarKatalog.cocok(config.bgColor, config.textColor)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ornamen banner: " + NuansaOrnamen.label(latarBanner.nuansa) +
                            " (" + KategoriAcara.label(latarBanner.kategori) + ")",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Semua kategori punya ornamen sendiri yang beranimasi — Ramadhan " +
                            "berlentera & ketupat, Maulid berkaligrafi, Isra Mikraj berkubah " +
                            "& bintang, pesantren berpagar bambu. Ornamen mengikuti warna " +
                            "banner ini, jadi tidak perlu disetel terpisah.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Arah jalan teks", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "Pilih arah gerak yang paling nyaman dibaca di ruangan Anda. Arah dipakai " +
                        "di layar presentasi maupun di pratinjau di bawah."
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArahTextBerjalan.pilihan.forEach { arah ->
                        val terpilih = ArahTextBerjalan.sah(config.direction) == arah
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    if (terpilih) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (terpilih) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    MaterialTheme.shapes.medium
                                )
                                .clickable { draft = config.copy(direction = arah) }
                                // Keterangan untuk pembaca layar sekaligus penanda stabil
                                // bagi uji instrumentasi (Iterasi 79).
                                .semantics {
                                    contentDescription =
                                        "Arah ${ArahTextBerjalan.label(arah)}"
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                ArahTextBerjalan.panah(arah),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ArahTextBerjalan.label(arah),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    ArahTextBerjalan.keterangan(arah),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (terpilih) {
                                Text(
                                    "Dipilih",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Spacer(Modifier.height(12.dp))
                Text("Posisi", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "Bawah = ticker ala berita TV (disarankan). Atas = pengumuman ringan " +
                        "agar tidak menutupi lower third pembicara."
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = config.position == RunningTextPosition.BOTTOM,
                        onClick = { draft = config.copy(position = RunningTextPosition.BOTTOM) },
                        label = { Text("Bawah") }
                    )
                    FilterChip(
                        selected = config.position == RunningTextPosition.TOP,
                        onClick = { draft = config.copy(position = RunningTextPosition.TOP) },
                        label = { Text("Atas") }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Gaya panggung", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "Sepuluh gaya siap pakai — warna, label, dan animasi ikut tersetel. Gaya " +
                        "\"Sponsor\" memakai label SPONSOR supaya penonton tidak tertukar " +
                        "dengan informasi acara."
                )
                for (kelompok in listOf(
                    KatalogTextBerjalan.KELOMPOK_UMUM,
                    KatalogTextBerjalan.KELOMPOK_SPONSOR
                )) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            kelompok,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        if (kelompok == KatalogTextBerjalan.KELOMPOK_SPONSOR) {
                            Text(
                                "· label SPONSOR, siap untuk pendukung acara",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(KatalogTextBerjalan.kelompok(kelompok), key = { it.id }) { gaya ->
                            FilterChip(
                                selected = KatalogTextBerjalan.cari(config.styleId).id == gaya.id,
                                onClick = {
                                    draft = config.copy(
                                        styleId = gaya.id,
                                        bgColor = gaya.latar,
                                        textColor = gaya.teks,
                                        opacityPercent = gaya.opasitas,
                                        speedLevel = gaya.kecepatan,
                                        textSizeSp = gaya.ukuran
                                    )
                                },
                                label = {
                                    Text(gaya.nama, style = MaterialTheme.typography.labelMedium)
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Kecepatan: ${config.speedLevel}", style = MaterialTheme.typography.titleSmall)
                InfoHint(
                    "1–2 = terbaca santai untuk ayat/pengumuman panjang; 4–5 = cepat untuk " +
                        "info singkat seperti nomor rekening atau jadwal."
                )
                Slider(
                    value = config.speedLevel.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(speedLevel = value.roundToInt().coerceIn(1, 5))
                    },
                    valueRange = 1f..5f,
                    steps = 3
                )
                Text("Ukuran teks: ${config.textSizeSp} sp", style = MaterialTheme.typography.titleSmall)
                InfoHint("Ukuran 20–28 sp aman terbaca dari 10–15 meter pada TV 43\"-55\".")
                Slider(
                    value = config.textSizeSp.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(textSizeSp = value.roundToInt().coerceIn(12, 40))
                    },
                    valueRange = 12f..40f
                )
                Text(
                    "Transparansi latar: ${config.opacityPercent}%",
                    style = MaterialTheme.typography.titleSmall
                )
                InfoHint(
                    "Semakin kecil nilainya, semakin tembus pandang latar ticker sehingga " +
                        "slide tetap terlihat di belakangnya."
                )
                Slider(
                    value = config.opacityPercent.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(opacityPercent = value.roundToInt().coerceIn(30, 100))
                    },
                    valueRange = 30f..100f
                )
                Text("Jeda antar pesan: ${config.gapSeconds} detik", style = MaterialTheme.typography.titleSmall)
                InfoHint("Jeda kosong sebelum pesan berikutnya masuk — beri 2–3 detik agar tidak sesak.")
                Slider(
                    value = config.gapSeconds.toFloat(),
                    onValueChange = { value ->
                        draft = config.copy(gapSeconds = value.roundToInt().coerceIn(0, 10))
                    },
                    valueRange = 0f..10f
                )
                Spacer(Modifier.height(8.dp))
                ConfigColorRow("Warna teks", config.textColor) { colorField = "text" }
                ConfigColorRow("Warna latar", config.bgColor) { colorField = "bg" }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Gaya favorit acara ini",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (presets.isEmpty()) {
                                "Simpan gaya yang sudah pas — bisa dipakai ulang untuk acara ini."
                            } else {
                                "${presets.size} gaya tersimpan · ketuk untuk memakai, × untuk menghapus"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { showSimpanFavorit = true }) {
                        Icon(
                            Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Simpan gaya")
                    }
                }
                if (presets.isNotEmpty()) {
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presets, key = { it.id }) { preset ->
                            ChipGayaFavorit(
                                preset = preset,
                                terpilih = gayaSamaDengan(config, preset),
                                onTerapkan = {
                                    draft = config.copy(
                                        bgColor = preset.bgColor,
                                        textColor = preset.textColor,
                                        opacityPercent = preset.opacityPercent,
                                        speedLevel = preset.speedLevel,
                                        textSizeSp = preset.textSizeSp,
                                        position = preset.position,
                                        gapSeconds = preset.gapSeconds,
                                        direction = preset.direction,
                                        styleId = preset.styleId
                                    )
                                },
                                onHapus = { hapusFavorit = preset }
                            )
                        }
                    }
                } else {
                    InfoHint(
                        "Contoh: atur gaya untuk kajian rutin, tekan \"Simpan gaya\", beri nama " +
                            "\"Kajian Jumat\". Acara berikutnya cukup sekali ketuk."
                    )
                }
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    TextButton(
                        onClick = { showSalinGaya = true },
                        enabled = gayaLain.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Salin dari acara lain", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = { eksporGayaLauncher.launch(vm.namaBerkasGaya()) },
                        enabled = presets.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Bagikan gaya", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = { imporGayaLauncher.launch(arrayOf("application/json")) }) {
                        Icon(
                            Icons.Rounded.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Impor gaya", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

    }
    val bagianLihat: @Composable ColumnScope.() -> Unit = {
        // Pratinjau langsung tampilan teks berjalan dengan pengaturan saat ini.
        draft?.let { config ->
            SectionCard("Pratinjau tampilan") {
                val enabledTexts = messages.filter { it.enabled }.map { it.text }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(MaterialTheme.shapes.medium)
                ) {
                    if (enabledTexts.isEmpty()) {
                        Text(
                            "Belum ada pesan aktif untuk dipratinjau.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    } else {
                        MarqueeBanner(
                            messages = enabledTexts,
                            speedLevel = config.speedLevel,
                            textSizeSp = config.textSizeSp.coerceAtMost(18),
                            textColorHex = config.textColor,
                            bgColorHex = config.bgColor,
                            opacityPercent = config.opacityPercent,
                            gapSeconds = config.gapSeconds,
                            direction = config.direction,
                            gaya = KatalogTextBerjalan.cari(config.styleId),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionCard("Daftar pesan (${messages.size})") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { vm.setAllMessagesEnabled(true) }) {
                    Text("Tampilkan semua")
                }
                TextButton(onClick = { vm.setAllMessagesEnabled(false) }) {
                    Text("Sembunyikan semua")
                }
            }
            TextButton(onClick = { showTeksSponsor = true }) {
                Text("Teks sponsor siap pakai")
            }
            Spacer(Modifier.height(4.dp))
            if (messages.isEmpty()) {
                Text(
                    "Belum ada pesan. Contoh: \"Selamat datang kepada seluruh jamaah\" atau \"Mohon menonaktifkan suara telepon\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            } else {
                messages.forEach { message ->
                    MessageRow(
                        message = message,
                        onEdit = { editMessage = message },
                        onToggle = { vm.updateMessage(message.copy(enabled = !message.enabled)) },
                        onDelete = { deleteMessage = message }
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            PrimaryButton(
                text = "+ Tambah Pesan",
                onClick = { showAddMessage = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(48.dp))
    }
    if (duaPanel) {
        Row(modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(0.55f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                bagianAtur()
            }
            Column(
                Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                bagianLihat()
            }
        }
    } else {
        Column(
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            bagianAtur()
            bagianLihat()
        }
    }

    if (showTeksSponsor) {
        DialogLembar(
            judul = "Teks sponsor siap pakai",
            onTutup = { showTeksSponsor = false }
        ) {
            Text(
                "Ketuk salah satu untuk menambahkannya sebagai pesan. Ganti bagian dalam " +
                    "kurung siku dengan nama sponsor Anda, lalu pilih gaya \"Sponsor\" pada " +
                    "bagian Gaya panggung agar labelnya berubah menjadi SPONSOR.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            ContohTeksSponsor.daftar.forEachIndexed { index, teks ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .clickable {
                            vm.addMessage(teks, true, "", "")
                            showTeksSponsor = false
                            Toast.makeText(
                                context,
                                "Teks sponsor ditambahkan ke daftar pesan",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .padding(12.dp)
                ) {
                    Text(
                        ContohTeksSponsor.judul[index],
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(teks, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    colorField?.let { field ->
        val config = draft
        if (config != null) {
            ColorSwatchPickerDialog(
                title = if (field == "text") "Warna teks berjalan" else "Warna latar teks berjalan",
                currentHex = if (field == "text") config.textColor else config.bgColor,
                onPick = { hex ->
                    draft = if (field == "text") config.copy(textColor = hex)
                    else config.copy(bgColor = hex)
                },
                onDismiss = { colorField = null }
            )
        } else {
            colorField = null
        }
    }

    if (showAddMessage) {
        MessageDialog(
            initial = null,
            onSave = { text, enabled, start, end ->
                vm.addMessage(text, enabled, start, end)
            },
            onDismiss = { showAddMessage = false }
        )
    }

    editMessage?.let { message ->
        MessageDialog(
            initial = message,
            onSave = { text, enabled, start, end ->
                vm.updateMessage(
                    message.copy(text = text, enabled = enabled, scheduleStart = start, scheduleEnd = end)
                )
            },
            onDismiss = { editMessage = null }
        )
    }

    draft?.let { config ->
        if (showSimpanFavorit) {
            SimpanGayaDialog(
                usulan = usulanNamaGaya(config, presets.size),
                ringkas = "Latar ${config.bgColor} · teks ${config.textColor} · " +
                    "${config.textSizeSp} sp · kecepatan ${config.speedLevel} · " +
                    "posisi ${if (config.position == RunningTextPosition.TOP) "atas" else "bawah"} · " +
                    RingkasanTextBerjalan.ringkas(
                        config.direction,
                        config.styleId,
                        config.position == RunningTextPosition.TOP
                    ),
                sudahAda = { nama ->
                    presets.any { it.name.equals(nama.trim(), ignoreCase = true) }
                },
                onSave = { nama -> vm.simpanGayaFavorit(nama, config) },
                onDismiss = { showSimpanFavorit = false }
            )
        }
    }

    if (showSalinGaya) {
        DialogLembar(
            judul = "Salin gaya dari acara lain",
            onTutup = { showSalinGaya = false }
        ) {
            Text(
                "Gaya di bawah berasal dari acara lain di perangkat ini. Menyalin " +
                    "menambahkan salinannya ke acara ini — pengaturan yang sedang dipakai " +
                    "tidak berubah sampai chip barunya diketuk.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            if (gayaLain.isEmpty()) {
                Text(
                    "Belum ada gaya favorit di acara lain. Simpan dulu sebuah gaya di acara " +
                        "lain, lalu kembali ke sini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gayaLain.forEach { item ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(16.dp)
                                        .background(item.preset.bgColor.toColor(), CircleShape)
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            CircleShape
                                        )
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.preset.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "${item.namaAcara} · ${item.preset.textSizeSp} sp · " +
                                            "kecepatan ${item.preset.speedLevel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = {
                                    vm.salinGayaDariAcaraLain(item.preset) { jumlah ->
                                        Toast.makeText(
                                            context,
                                            if (jumlah > 0) "\"${item.preset.name}\" disalin ke acara ini"
                                            else "Tidak tersalin — batas 12 gaya per acara sudah penuh",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    showSalinGaya = false
                                }) { Text("Salin") }
                            }
                        }
                    }
                }
            }
        }
    }

    hapusFavorit?.let { preset ->
        ConfirmDialog(
            title = "Hapus gaya favorit?",
            message = "\"${preset.name}\" akan dihapus dari daftar gaya acara ini. " +
                "Tampilan teks berjalan yang sedang dipakai tidak berubah.",
            onConfirm = { vm.hapusGayaFavorit(preset) },
            onDismiss = { hapusFavorit = null }
        )
    }

    deleteMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { deleteMessage = null },
            title = { Text("Hapus pesan?") },
            text = { Text("\"${message.text}\" akan dihapus.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteMessage(message); deleteMessage = null }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteMessage = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ConfigColorRow(label: String, hex: String, onOpen: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(hex.toColor(), CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = onOpen) { Text("Ubah") }
    }
}

@Composable
private fun MessageRow(
    message: RunningTextMessageEntity,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        message.text,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    val scheduleText =
                        if (message.scheduleStart.isNotBlank() && message.scheduleEnd.isNotBlank()) {
                            "Aktif pukul ${message.scheduleStart}–${message.scheduleEnd}"
                        } else {
                            "Selalu aktif"
                        }
                    Text(
                        scheduleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = message.enabled, onCheckedChange = { onToggle() })
            }
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun MessageDialog(
    initial: RunningTextMessageEntity?,
    onSave: (text: String, enabled: Boolean, start: String, end: String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var enabled by remember { mutableStateOf(initial?.enabled ?: true) }
    var scheduleStart by remember { mutableStateOf(initial?.scheduleStart ?: "") }
    var scheduleEnd by remember { mutableStateOf(initial?.scheduleEnd ?: "") }

    val startOk = scheduleStart.isBlank() || parseHhMm(scheduleStart) != null
    val endOk = scheduleEnd.isBlank() || parseHhMm(scheduleEnd) != null
    val canSave = text.isNotBlank() && startOk && endOk

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Pesan" else "Edit Pesan") },
        text = {
            IsiDialogGulir {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Isi pesan *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tampilkan pesan", Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JamField(
                        value = scheduleStart,
                        onChange = { scheduleStart = it },
                        label = "Aktif mulai",
                        modifier = Modifier.weight(1f)
                    )
                    JamField(
                        value = scheduleEnd,
                        onChange = { scheduleEnd = it },
                        label = "Sampai",
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    "Kosongkan keduanya agar pesan selalu tampil. Jika diisi, pesan hanya tampil pada jam tersebut (berlaku setiap hari).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(text.trim(), enabled, scheduleStart.trim(), scheduleEnd.trim())
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

/**
 * Chip satu gaya favorit: titik warna latar, nama, dan tombol × kecil.
 * Ketuk badan chip = terapkan; ketuk × = hapus (dengan konfirmasi di pemanggil).
 */
@Composable
private fun ChipGayaFavorit(
    preset: RunningTextPresetEntity,
    terpilih: Boolean,
    onTerapkan: () -> Unit,
    onHapus: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (terpilih) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .border(
                1.dp,
                if (terpilih) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onTerapkan)
            .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(14.dp)
                .background(preset.bgColor.toColor(), CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            preset.name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .clickable(onClick = onHapus),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Hapus gaya ${preset.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/** Apakah pengaturan saat ini persis sama dengan sebuah gaya favorit. */
private fun gayaSamaDengan(
    config: RunningTextConfigEntity,
    preset: RunningTextPresetEntity
): Boolean =
    config.bgColor.equals(preset.bgColor, ignoreCase = true) &&
        config.textColor.equals(preset.textColor, ignoreCase = true) &&
        config.opacityPercent == preset.opacityPercent &&
        config.speedLevel == preset.speedLevel &&
        config.textSizeSp == preset.textSizeSp &&
        config.position == preset.position &&
        config.gapSeconds == preset.gapSeconds &&
        ArahTextBerjalan.sah(config.direction) == ArahTextBerjalan.sah(preset.direction) &&
        KatalogTextBerjalan.cari(config.styleId).id == KatalogTextBerjalan.cari(preset.styleId).id

/**
 * Nama usulan saat menyimpan gaya: bila warna sudah sama dengan salah satu gaya
 * siap pakai, pakai nama itu (pengguna tinggal menambah keterangan acara).
 */
private fun usulanNamaGaya(config: RunningTextConfigEntity, jumlahTersimpan: Int): String {
    // Iterasi 79: usulan diambil dari katalog gaya (termasuk gaya sponsor),
    // bukan dari daftar lama yang hanya berisi warna.
    val katalog = KatalogTextBerjalan.cari(config.styleId)
    val cocokPersis = katalog.latar.equals(config.bgColor, ignoreCase = true) &&
        katalog.teks.equals(config.textColor, ignoreCase = true)
    return if (cocokPersis) katalog.nama else "Gaya ${jumlahTersimpan + 1}"
}

/** Dialog pemberian nama gaya favorit (maksimal 28 huruf, tidak boleh kosong). */
@Composable
private fun SimpanGayaDialog(
    usulan: String,
    ringkas: String,
    sudahAda: (String) -> Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf(usulan) }
    val namaBersih = nama.trim()
    val akanMengganti = namaBersih.isNotEmpty() && sudahAda(namaBersih)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simpan gaya favorit") },
        text = {
            IsiDialogGulir {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it.take(28) },
                    label = { Text("Nama gaya *") },
                    placeholder = { Text("mis. Kajian Jumat") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    ringkas,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (akanMengganti) {
                        "Nama ini sudah dipakai — gaya lama akan diperbarui."
                    } else {
                        "Gaya ini hanya tersimpan untuk acara ini, bukan acara lain."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (akanMengganti) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = namaBersih.isNotEmpty(),
                onClick = {
                    onSave(namaBersih)
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

/**
 * Padanan gaya running text siap pakai (Iterasi 58 — kandidat "preset tema").
 * Semua nilai dipilih agar tetap terbaca di proyektor redup maupun HP terang.
 */
