package com.tanwir.studio.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Scoreboard
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.domain.KameraJendela
import com.tanwir.studio.domain.ModeStream
import com.tanwir.studio.domain.SumberStream
import com.tanwir.studio.domain.KatalogBingkai
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.domain.VoteCodec
import com.tanwir.studio.remote.QrCodeImage
import com.tanwir.studio.domain.ContohTeksSponsor
import com.tanwir.studio.remote.RemoteCommand
import com.tanwir.studio.remote.RemoteCommands

/** Lembar (sheet) neumorphism yang muncul dari bawah untuk fungsi sekunder. */
@Composable
fun LembarRemote(
    judul: String,
    accent: Color,
    onTutup: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onTutup() }
    ) {
        NeoSurface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            accent = accent
        ) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeoSheetTitle(judul, accent)
                    Spacer(Modifier.weight(1f))
                    NeoButton(
                        onClick = onTutup,
                        modifier = Modifier.size(30.dp),
                        icon = Icons.Rounded.Close,
                        bulat = true,
                        accent = Neo.Red
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    content()
                }
            }
        }
    }
}

/** Kolom isian bergaya gelap agar menyatu dengan remote. */
@Composable
fun NeoField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = singleLine,
        minLines = minLines,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Neo.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Neo.Cyan,
            unfocusedBorderColor = Neo.Dim,
            focusedLabelColor = Neo.Cyan,
            unfocusedLabelColor = Neo.Dim,
            cursorColor = Neo.Cyan,
            focusedTextColor = Neo.Text,
            unfocusedTextColor = Neo.Text
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Keterangan tersembunyi berbentuk baris teks + ikon ⓘ di dalam lembar. */
@Composable
fun BarisKeterangan(judul: String, penjelasan: String, contoh: List<String>) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        NeoInfoButton(judul, penjelasan, contoh, Neo.Cyan)
        Spacer(Modifier.width(6.dp))
        Text(
            "Keterangan & contoh pemakaian",
            fontSize = 10.sp,
            color = Neo.Dim,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

/** Lembar menambah / menyunting perangkat layar. */
@Composable
fun LembarTambahLayar(
    vm: RemoteViewModel,
    onTutup: () -> Unit,
    onPindai: () -> Unit
) {
    val devices by vm.devices.collectAsStateWithLifecycle()
    var nama by remember { mutableStateOf("") }

    LembarRemote("Tambah layar", Neo.Purple, onTutup) {
        BarisKeterangan(
            judul = "Menambah layar",
            penjelasan = "Satu HP dapat mengendalikan beberapa perangkat layar sekaligus. " +
                "Setiap layar di Wi-Fi yang sama dengan HP ini, dan sudah membuka layar " +
                "presentasi (kode pairing tampil di TV).",
            contoh = listOf(
                "Layar 1: proyektor utama ruang shalat.",
                "Layar 2: TV selasar untuk jamaah yang di luar.",
                "Layar 3: layar kecil di ruang panitia untuk memantau."
            )
        )
        NeoField(
            value = nama,
            onValueChange = { nama = it },
            label = "Nama layar (mis. Layar 2 – TV selasar)"
        )
        NeoField(
            value = vm.host,
            onValueChange = { vm.editHost(it) },
            label = "Alamat layar (mis. 192.168.43.10)"
        )
        NeoField(
            value = vm.pairCode,
            onValueChange = { vm.editPairCode(it) },
            label = "Kode pairing 6 digit (tampil di TV)"
        )
        NeoField(
            value = vm.operatorName,
            onValueChange = { vm.editOperatorName(it) },
            label = "Nama operator (opsional)"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoButton(
                onClick = { if (vm.searching) vm.stopSearch() else vm.startSearch() },
                modifier = Modifier.weight(1f).height(46.dp),
                icon = Icons.Rounded.Search,
                label = if (vm.searching) "Berhenti mencari" else "Cari otomatis",
                accent = Neo.Cyan,
                active = vm.searching
            )
            NeoButton(
                onClick = onPindai,
                modifier = Modifier.weight(1f).height(46.dp),
                icon = Icons.Rounded.QrCode2,
                label = "Pindai QR",
                accent = Neo.Cyan
            )
        }
        // Uji sambungan sekali jalan: menunjukkan langkah mana yang gagal,
        // sehingga "remote tidak jalan" tidak lagi menjadi tebak-tebakan.
        NeoButton(
            onClick = { vm.ujiSambungan() },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            icon = Icons.Rounded.NetworkCheck,
            label = if (vm.ujiJalan) "Menguji sambungan…" else "Uji sambungan",
            accent = Neo.Amber
        )
        vm.ujiHasil?.let { hasil ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                hasil.forEach { (teks, berhasil) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (berhasil) "✓" else "✗",
                            fontSize = 11.sp,
                            color = if (berhasil) Neo.Green else Neo.Red,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            teks,
                            fontSize = 10.sp,
                            color = if (berhasil) Neo.Text else Neo.Red
                        )
                    }
                }
                TextButton(onClick = { vm.bersihkanUji() }) {
                    Text("Tutup hasil uji", fontSize = 10.sp, color = Neo.Dim)
                }
            }
        }
        if (vm.searching) {
            if (devices.isEmpty()) {
                Text(
                    "Mencari layar di Wi-Fi ini… pastikan layar presentasi sudah terbuka.",
                    fontSize = 10.sp,
                    color = Neo.Dim
                )
            }
            devices.forEach { device ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Neo.Panel.copy(alpha = 0.7f))
                        .clickable { vm.applyDiscovered(device.ip, device.port) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Tv,
                        contentDescription = null,
                        tint = Neo.Cyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${device.name} • ${device.ip}",
                        fontSize = 11.sp,
                        color = Neo.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        NeoButton(
            onClick = {
                vm.tambahLayar(nama = nama, host = vm.host, port = vm.portDraf)
                val baru = vm.layarList.lastOrNull()
                if (baru != null) vm.sambung(baru.id)
                nama = ""
                onTutup()
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            icon = Icons.Rounded.Add,
            label = "Simpan & sambungkan",
            accent = Neo.Green
        )
    }
}

/**
 * Lembar kamera multi-sumber (dirapikan ulang pada Iterasi 85 / isu #15).
 *
 * Keluhan lapangan: tombol kamera hanya ikon tanpa keterangan dan berjarak
 * jauh, sehingga operator tidak tahu tombol mana mengirim kamera ke jendela
 * mana. Aturan baru:
 *  - setiap tombol punya **kata kerja + sasaran** ("Kirim ▸ Jendela 1"),
 *  - tombol yang berhubungan dikumpulkan dalam satu baris rapat (jarak 6 dp),
 *  - tiap bagian bernomor 1–4 supaya urutan kerjanya jelas,
 *  - tanda ▸ = perintah dikirim ke HP layar, ✓ = layar menjawab.
 */
@Composable
fun LembarKamera(
    vm: RemoteViewModel,
    onTutup: () -> Unit,
    onMintaKamera: (String, Int) -> Unit
) {
    var namaBaru by remember { mutableStateOf("") }
    var depanBaru by remember { mutableStateOf(false) }

    LembarRemote("Kamera multi-sumber", Neo.Green, onTutup) {
        BarisKeterangan(
            judul = "Kamera multi-sumber",
            penjelasan = "Setiap tombol di sini mengirim perintah ke HP layar (tanda ▸) dan " +
                "layar menjawab ✓. Satu layar punya dua jendela kamera: Jendela 1 dan " +
                "Jendela 2 — keduanya bisa tampil bersamaan.",
            contoh = listOf(
                "Kamera belakang menyorot penceramah; kamera depan untuk pengumuman panitia.",
                "Dua HP operator: HP pertama mengisi Jendela 1, HP kedua Jendela 2.",
                "Wi-Fi sesak: pilih Hemat Wi-Fi — gambar lebih kecil, tetap jelas di TV.",
                "Ukuran Penuh/Setengah memakai satu jendela saja."
            )
        )

        // ---------------------------------------------------------- status
        if (vm.cameraStreaming) {
            NeoDot("Mengirim ${vm.cameraFps} fps · ${teksJendelaAktif(vm)}", Neo.Green)
        } else {
            NeoDot("Belum ada kamera yang dikirim ke layar", Neo.Dim)
        }
        vm.cameraStreamError?.let { pesan ->
            Text("Kamera tidak aktif: $pesan", fontSize = 10.sp, color = Neo.Red)
        }

        // ------------------------------------------------- 1. sumber kamera
        TeksBagian("1 · Sumber kamera")
        Text(
            "Ketuk Kirim pada jendela yang diinginkan. Jendela 1 tampil di kiri-bawah, " +
                "Jendela 2 di sudut seberangnya.",
            fontSize = 9.sp,
            color = Neo.Dim
        )
        vm.kameraList.forEach { slot ->
            val jendela = vm.jendelaKamera(slot.id)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        slot.nama,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (jendela != null) Neo.Green else Neo.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    NeoTag(
                        teks = when (jendela) {
                            1, 2 -> "LIVE ▸ Jendela $jendela"
                            else -> if (slot.depan) "Depan · siaga" else "Belakang · siaga"
                        },
                        warna = if (jendela != null) Neo.Green else Neo.Dim,
                        menyala = jendela != null
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NeoPill(
                        text = "Kirim ▸ Jendela 1",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        active = jendela == 1,
                        onClick = { onMintaKamera(slot.id, 1) }
                    )
                    NeoPill(
                        text = "Kirim ▸ Jendela 2",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Green,
                        active = jendela == 2,
                        onClick = { onMintaKamera(slot.id, 2) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Tombol Stop hanya muncul bila kamera ini benar-benar
                    // mengirim — supaya tidak ada tombol yang tidak berbuat apa-apa.
                    if (jendela != null) {
                        NeoPill(
                            text = "Stop ▸ Jendela $jendela",
                            modifier = Modifier.weight(1f),
                            accent = Neo.Red,
                            active = true,
                            onClick = { vm.stopKamera(jendela) }
                        )
                    }
                    NeoPill(
                        text = if (slot.depan) "Lensa: Depan" else "Lensa: Belakang",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        active = slot.depan,
                        onClick = { vm.ubahKamera(slot.id, slot.nama, !slot.depan) }
                    )
                    NeoPill(
                        text = "Hapus",
                        accent = Neo.Red,
                        active = false,
                        onClick = { vm.hapusKamera(slot.id) }
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoField(
                value = namaBaru,
                onValueChange = { namaBaru = it },
                label = "Nama kamera baru",
                modifier = Modifier.weight(1f)
            )
            NeoPill(
                text = if (depanBaru) "Depan" else "Belakang",
                accent = Neo.Cyan,
                active = depanBaru,
                onClick = { depanBaru = !depanBaru }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoButton(
                onClick = {
                    vm.tambahKamera(namaBaru, depanBaru)
                    namaBaru = ""
                },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.Add,
                label = "Tambah kamera",
                accent = Neo.Green
            )
            if (vm.cameraStreaming) {
                NeoButton(
                    onClick = { vm.stopKamera() },
                    modifier = Modifier.weight(1f).height(42.dp),
                    icon = Icons.Rounded.Close,
                    label = "Stop semua",
                    accent = Neo.Red
                )
            }
        }

        // ---------------------------------------- 2. letak & ukuran jendela
        TeksBagian("2 · Letak jendela di layar")
        Text(
            "Tombol di bawah langsung memindahkan jendela kamera yang sedang tampil.",
            fontSize = 9.sp,
            color = Neo.Dim
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Kanan atas", "Kiri atas", "Kiri bawah", "Kanan bawah")
                .forEachIndexed { idx, label ->
                    NeoPill(
                        text = label,
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        active = vm.cameraCorner == idx,
                        onClick = { vm.aturJendelaKamera(idx, vm.cameraSize) }
                    )
                }
        }

        TeksBagian("3 · Ukuran jendela")
        // Lima pilihan ukuran (Iterasi 85 / isu #14): Kecil, Sedang, Besar,
        // Setengah layar, dan Penuh layar.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            KameraJendela.semua.take(3).forEach { pilihan ->
                NeoPill(
                    text = pilihan.label,
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    active = vm.cameraSize == pilihan.kode,
                    onClick = { vm.aturJendelaKamera(vm.cameraCorner, pilihan.kode) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            KameraJendela.semua.drop(3).forEach { pilihan ->
                NeoPill(
                    text = pilihan.label + " layar",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Green,
                    active = vm.cameraSize == pilihan.kode,
                    onClick = { vm.aturJendelaKamera(vm.cameraCorner, pilihan.kode) }
                )
            }
        }
        Text(
            KameraJendela.semua.firstOrNull { it.kode == vm.cameraSize }?.keterangan
                ?: "Ukuran jendela kamera.",
            fontSize = 9.sp,
            color = Neo.Dim
        )
        val peringatan = KameraJendela.peringatanDuaJendela(vm.cameraSize)
        if (peringatan.isNotBlank() && vm.kameraPerJendela.size > 1) {
            Text(peringatan, fontSize = 9.sp, color = Neo.Amber)
        }

        // ------------------------------------------------- 4. gambar kamera
        TeksBagian("4 · Gambar & mutu")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("HEMAT" to "Hemat Wi-Fi", "NORMAL" to "Normal", "TAJAM" to "Tajam").forEach {
                (kode, label) ->
                NeoPill(
                    text = label,
                    modifier = Modifier.weight(1f),
                    accent = Neo.Green,
                    active = vm.kualitasKamera == kode,
                    onClick = { vm.aturKualitas(kode) }
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Cermin (mode selfie)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text
                )
                Text(
                    "Gambar dibalik kiri-kanan seperti di cermin.",
                    fontSize = 9.sp,
                    color = Neo.Dim
                )
            }
            NeoPill(
                text = if (vm.cerminKamera) "Cermin" else "Normal",
                accent = Neo.Cyan,
                active = vm.cerminKamera,
                onClick = { vm.aturCermin(!vm.cerminKamera) }
            )
        }

        // ------------------------------------------- kamera milik HP layar
        TeksBagian("5 · Kamera HP layar")
        Text(
            "Kamera milik HP yang tersambung ke TV. Tombol ini mengirim perintah ke layar " +
                "(▸) untuk menyalakan atau mematikan jendela kamera penceramah di sana.",
            fontSize = 9.sp,
            color = Neo.Dim
        )
        vm.layarList.forEach { layar ->
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    layar.nama,
                    fontSize = 11.sp,
                    color = Neo.Text,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                NeoPill(
                    text = if (layar.state?.camera == true) "Mati ▸ Kamera" else "Nyala ▸ Kamera",
                    accent = if (layar.state?.camera == true) Neo.Red else Neo.Green,
                    active = layar.state?.camera == true,
                    onClick = { vm.setKameraLayar(layar.id, layar.state?.camera != true) }
                )
                NeoPill(
                    text = if (layar.state?.cameraDepan == false) "▸ Lensa depan" else "▸ Lensa belakang",
                    accent = Neo.Cyan,
                    active = false,
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.CAMERA_SWITCH)) }
                )
            }
        }
    }
}

/** Baris teks judul bagian pada lembar kamera (1 · …, 2 · …). */
@Composable
private fun TeksBagian(teks: String) {
    Text(
        teks,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Neo.Text
    )
}

/** Ringkasan "Jendela 1: Kamera A · Jendela 2: Kamera B" untuk baris status. */
private fun teksJendelaAktif(vm: RemoteViewModel): String {
    val bagian = listOf(1, 2).mapNotNull { nomor ->
        val id = vm.kameraDiJendela(nomor) ?: return@mapNotNull null
        val nama = vm.kameraList.firstOrNull { it.id == id }?.nama ?: "kamera"
        "Jendela $nomor: $nama"
    }
    return if (bagian.isEmpty()) "tidak ada jendela aktif" else bagian.joinToString(" · ")
}

/** Lembar kartu info/iklan yang tampil di atas tayangan. */
@Composable
fun LembarInfo(vm: RemoteViewModel, layar: LayarSession?, onTutup: () -> Unit) {
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var posisi by remember { mutableStateOf(0) }

    LembarRemote("Info & iklan di layar", Neo.Cyan, onTutup) {
        BarisKeterangan(
            judul = "Info & contoh",
            penjelasan = "Kartu kecil tampil di atas slide tanpa menghentikan acara — video, " +
                "timer, dan teks berjalan tetap jalan.",
            contoh = listOf(
                "Info donasi/infaq saat penceramah berbicara.",
                "Jadwal kajian berikutnya sebelum acara ditutup.",
                "Nomor konfirmasi panitia atau tautan grup."
            )
        )
        val aktif = layar?.state?.overlay.orEmpty()
        if (aktif.isNotBlank()) {
            Text("Sedang tampil: $aktif", fontSize = 11.sp, color = Neo.Cyan)
        }
        NeoField(judul, { judul = it }, "Judul kecil (opsional)")
        NeoField(
            isi,
            { isi = it.take(220) },
            "Isi info singkat",
            minLines = 3,
            singleLine = false
        )
        Text("Posisi kartu", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Neo.Text)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Bawah", "Atas", "Kiri atas", "Kanan atas").forEachIndexed { idx, label ->
                NeoPill(
                    text = label,
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    active = posisi == idx,
                    onClick = { posisi = idx }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoButton(
                onClick = {
                    vm.showOverlay(judul, isi, posisi)
                    onTutup()
                },
                modifier = Modifier.weight(1f).height(44.dp),
                icon = Icons.Rounded.PlayArrow,
                label = "Tampilkan",
                accent = Neo.Green,
                enabled = isi.isNotBlank()
            )
            NeoButton(
                onClick = {
                    isi = ""
                    vm.hideOverlay()
                },
                modifier = Modifier.weight(1f).height(44.dp),
                icon = Icons.Rounded.Close,
                label = "Sembunyikan",
                accent = Neo.Red
            )
        }
    }
}

/** Lembar pesan darurat yang menutup seluruh layar. */
@Composable
fun LembarDarurat(vm: RemoteViewModel, onTutup: () -> Unit) {
    var pesan by remember { mutableStateOf("") }
    var keSemua by remember { mutableStateOf(vm.layarList.size > 1) }
    LembarRemote("Layar darurat", Neo.Red, onTutup) {
        BarisKeterangan(
            judul = "Layar darurat",
            penjelasan = "Pesan besar menutup seluruh tayangan. Slide, timer, dan kamera tetap " +
                "berjalan di belakang; setelah pesan dihapus, tayangan kembali seperti semula.",
            contoh = listOf(
                "Ada kendala listrik/mikrofon: beri tahu jamaah tanpa mematikan aplikasi.",
                "Acara ditunda 10 menit.",
                "Mohon jamaah berbaris rapi untuk shaf pertama."
            )
        )
        NeoField(
            pesan,
            { pesan = it.take(180) },
            "Pesan darurat",
            minLines = 3,
            singleLine = false
        )
        if (vm.layarList.size > 1) {
            NeoPill(
                text = if (keSemua) "Kirim ke semua layar" else "Hanya layar ini",
                accent = Neo.Red,
                active = keSemua,
                onClick = { keSemua = !keSemua }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoButton(
                onClick = {
                    val perintah = RemoteCommand(cmd = RemoteCommands.EMERGENCY, text = pesan)
                    if (keSemua) vm.sendSemua(perintah) else vm.send(perintah)
                    onTutup()
                },
                modifier = Modifier.weight(1f).height(44.dp),
                icon = Icons.Rounded.PlayArrow,
                label = "Tampilkan",
                accent = Neo.Red,
                enabled = pesan.isNotBlank()
            )
            NeoButton(
                onClick = {
                    pesan = ""
                    val hapus = RemoteCommand(cmd = RemoteCommands.EMERGENCY, text = "")
                    if (keSemua) vm.sendSemua(hapus) else vm.send(hapus)
                },
                modifier = Modifier.weight(1f).height(44.dp),
                icon = Icons.Rounded.Close,
                label = "Hapus pesan",
                accent = Neo.Cyan
            )
        }
    }
}

/** Lembar pengaturan layar: identitas, sambungan, timer, dan sakelar tampilan. */
@Composable
fun LembarPengaturan(vm: RemoteViewModel, layar: LayarSession?, onTutup: () -> Unit) {
    if (layar == null) {
        LembarRemote("Pengaturan layar", Neo.Amber, onTutup) {
            Text(
                "Pilih satu layar dulu pada tab di atas untuk membuka pengaturannya.",
                fontSize = 11.sp,
                color = Neo.Dim
            )
        }
        return
    }

    var nama by remember(layar.id) { mutableStateOf(layar.nama) }
    var alamat by remember(layar.id) { mutableStateOf(layar.host) }
    var kode by remember(layar.id) { mutableStateOf(layar.kode) }
    val st = layar.state
    val timer = formatWaktu(st?.timerMillis ?: 0)

    LembarRemote("Pengaturan " + layar.nama, Neo.Amber, onTutup) {
        BarisKeterangan(
            judul = "Pengaturan layar",
            penjelasan = "Semua pilihan di sini berlaku untuk layar " + layar.nama +
                " saja. Layar lain tidak terpengaruh.",
            contoh = listOf(
                "Ubah nama layar agar mudah dikenali saat mengendalikan 3 layar.",
                "Putuskan sambungan layar yang tidak dipakai agar sinyal Wi-Fi tetap lapang."
            )
        )
        if (layar.kodeSalah) {
            Text(
                "Kode pairing ditolak layar. Ketik ulang kode 6 digit yang tampil di TV, " +
                    "lalu sambungkan lagi.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Neo.Red
            )
        }
        NeoField(nama, { nama = it }, "Nama layar")
        NeoField(alamat, { alamat = it }, "Alamat layar (IP)")
        NeoField(
            kode,
            { kode = it.filter { c -> c.isDigit() }.take(6) },
            "Kode pairing 6 digit (tampil di TV)"
        )
        // Iterasi 85: alasan tertulis, bukan tombol yang dihilangkan diam-diam.
        Text(
            "Kode baru hanya bisa dibuat dari HP layar (tombol QR pairing → Kode baru). " +
                "Bila dibuat dari remote, HP operator lain yang sedang dipakai akan terkunci " +
                "di tengah acara.",
            fontSize = 9.sp,
            color = Neo.Dim
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoButton(
                onClick = {
                    vm.ubahLayar(layar.id, nama, alamat, kode)
                    vm.sambung(layar.id)
                    onTutup()
                },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.Link,
                label = "Simpan & sambung",
                accent = Neo.Green
            )
            NeoButton(
                onClick = { vm.putuskan(layar.id) },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.LinkOff,
                label = "Putuskan",
                accent = Neo.Red
            )
        }

        Text("Tampilan di layar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Neo.Text)
        BarisKeterangan(
            judul = "Lapisan yang bisa diubah saat live",
            penjelasan = "Setiap lapisan bisa dinyalakan atau dimatikan tanpa menghentikan acara — " +
                "slide, video, dan suara tetap berjalan.",
            contoh = listOf(
                "Jam & tanggal Hijriah di sudut kanan atas.",
                "Daftar slide (hanya terlihat di HP penyorot).",
                "Teks berjalan dan teks sponsor di bagian bawah layar.",
                "Logo/Brand Kit — matikan bila logo sudah ada di backdrop panggung."
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = "Jam",
                modifier = Modifier.weight(1f),
                accent = Neo.Cyan,
                active = st?.clock == true,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.CLOCK)) }
            )
            NeoPill(
                text = "Daftar slide",
                modifier = Modifier.weight(1f),
                accent = Neo.Cyan,
                active = st?.filmstrip == true,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.FILMSTRIP)) }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = "Teks jalan",
                modifier = Modifier.weight(1f),
                accent = Neo.Green,
                active = st?.running == true,
                onClick = {
                    vm.sendKe(
                        layar.id,
                        RemoteCommand(
                            cmd = RemoteCommands.RUNNING,
                            value = if (st?.running == true) 0 else 1
                        )
                    )
                }
            )
            NeoPill(
                text = "Logo",
                modifier = Modifier.weight(1f),
                accent = Neo.Purple,
                active = st?.brand == true,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.BRAND)) }
            )
        }

        // ---- Teks sponsor (Iterasi 80) ----
        var sponsorBuka by remember { mutableStateOf(false) }
        var sponsorTeks by remember { mutableStateOf("") }
        val sponsorAktif = st?.sponsor.orEmpty()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Campaign,
                contentDescription = null,
                tint = if (sponsorAktif.isNotBlank()) Neo.Amber else Neo.Dim,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (sponsorAktif.isBlank()) "Teks sponsor: tidak ada"
                else "Teks sponsor: $sponsorAktif",
                fontSize = 11.sp,
                color = Neo.Text,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
            NeoPill(
                text = if (sponsorBuka) "Tutup" else "Atur",
                accent = Neo.Amber,
                active = sponsorBuka,
                onClick = { sponsorBuka = !sponsorBuka }
            )
        }
        if (sponsorBuka) {
            BarisKeterangan(
                judul = "Teks sponsor berjalan",
                penjelasan = "Tampil dengan gaya Sponsor Emas (label SPONSOR) dan menimpa pesan " +
                    "berjalan lain selama aktif. Daftar pesan acara tidak berubah, jadi setelah " +
                    "dihentikan teks berjalan kembali seperti semula.",
                contoh = listOf(
                    "Terima kasih kepada seluruh donatur acara ini.",
                    "Sponsor utama: [Nama Sponsor].",
                    "Dukung acara berikutnya — hubungi panitia."
                )
            )
            ContohTeksSponsor.daftar.take(3).forEachIndexed { index, teks ->
                NeoPill(
                    text = ContohTeksSponsor.judul[index],
                    modifier = Modifier.fillMaxWidth(),
                    accent = Neo.Amber,
                    onClick = { sponsorTeks = teks }
                )
                Spacer(Modifier.height(4.dp))
            }
            NeoField(
                sponsorTeks,
                { sponsorTeks = it.take(200) },
                "Tulis teks sponsor (boleh nama sponsor saja)",
                minLines = 2,
                singleLine = false
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeoButton(
                    onClick = {
                        vm.sendKe(
                            layar.id,
                            RemoteCommand(cmd = RemoteCommands.SPONSOR, text = sponsorTeks)
                        )
                        sponsorBuka = false
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    icon = Icons.Rounded.PlayArrow,
                    label = "Tampilkan",
                    accent = Neo.Green,
                    enabled = sponsorTeks.isNotBlank()
                )
                NeoButton(
                    onClick = {
                        vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.SPONSOR, text = ""))
                        sponsorTeks = ""
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    icon = Icons.Rounded.Close,
                    label = "Hentikan",
                    accent = Neo.Red
                )
            }
        }

        // ---- Bingkai siaran & pelat nama kamera (Iterasi 81) ----
        val bingkaiAktif = st?.frame.orEmpty().ifBlank { KatalogBingkai.BAWAAN }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.FilterFrames,
                contentDescription = null,
                tint = Neo.Amber,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Bingkai: " + KatalogBingkai.cari(bingkaiAktif).nama,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text
                )
                Text(
                    "Paket dibuat/diunggah di HP layar; di sini untuk mengganti saat live.",
                    fontSize = 9.sp,
                    color = Neo.Dim
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            KatalogBingkai.cepat.forEach { paket ->
                NeoPill(
                    text = paket.nama.split(" ").first(),
                    modifier = Modifier.weight(1f),
                    accent = Neo.Amber,
                    active = bingkaiAktif == paket.id,
                    onClick = { vm.aturBingkai(layar.id, paket.id) }
                )
            }
        }

        var pelatBuka by remember { mutableStateOf(false) }
        var pelatNama by remember { mutableStateOf(st?.plateName.orEmpty()) }
        var pelatJabatan by remember { mutableStateOf(st?.plateRole.orEmpty()) }
        val pelatKosong = st?.plateName.isNullOrBlank()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Badge,
                contentDescription = null,
                tint = if (pelatKosong) Neo.Dim else Neo.Cyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (pelatKosong) "Pelat nama: otomatis dari agenda"
                else "Pelat nama: " + st?.plateName.orEmpty(),
                fontSize = 11.sp,
                color = Neo.Text,
                modifier = Modifier.weight(1f)
            )
            NeoPill(
                text = if (pelatBuka) "Tutup" else "Atur",
                accent = Neo.Cyan,
                active = pelatBuka,
                onClick = { pelatBuka = !pelatBuka }
            )
        }
        if (pelatBuka) {
            NeoField(pelatNama, { pelatNama = it.take(40) }, "Nama penceramah")
            NeoField(pelatJabatan, { pelatJabatan = it.take(48) }, "Keterangan (mis. Penceramah)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeoButton(
                    onClick = {
                        vm.aturPelat(layar.id, pelatNama, pelatJabatan)
                        pelatBuka = false
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    icon = Icons.Rounded.Check,
                    label = "Pakai nama ini",
                    accent = Neo.Green,
                    enabled = pelatNama.isNotBlank()
                )
                NeoButton(
                    onClick = {
                        pelatNama = ""
                        pelatJabatan = ""
                        vm.aturPelat(layar.id, "", "")
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    icon = Icons.Rounded.Refresh,
                    label = "Ikuti agenda",
                    accent = Neo.Dim
                )
            }
        }

        // ---- Siaran video dari tautan / nobar (Iterasi 82) ----
        var streamBuka by remember { mutableStateOf(false) }
        var streamTeks by remember { mutableStateOf("") }
        val streamAktif = st?.stream.orEmpty()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.LiveTv,
                contentDescription = null,
                tint = if (streamAktif.isNotBlank()) Neo.Red else Neo.Dim,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (streamAktif.isBlank()) "Siaran video: tidak ada"
                    else "Siaran video: " + st?.streamJudul.orEmpty(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (streamAktif.isBlank()) "Tempel tautan m3u8/mp4 untuk nobar"
                    else "Mode " + (st?.streamMode ?: "PENUH") + " · autoplay",
                    fontSize = 9.sp,
                    color = Neo.Dim
                )
            }
            NeoPill(
                text = if (streamBuka) "Tutup" else "Atur",
                accent = Neo.Red,
                active = streamBuka,
                onClick = { streamBuka = !streamBuka }
            )
        }
        if (streamBuka) {
            NeoField(streamTeks, { streamTeks = it.take(600) }, "Tautan siaran (m3u8 / mp4)")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NeoPill(
                    text = "Contoh HLS",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    onClick = { streamTeks = SumberStream.contoh.first().url }
                )
                NeoPill(
                    text = "Contoh MP4",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    onClick = { streamTeks = SumberStream.contoh.last().url }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val modeAktif = (st?.streamMode ?: ModeStream.PENUH).uppercase()
                NeoPill(
                    text = "Penuh (nobar)",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Amber,
                    active = modeAktif == ModeStream.PENUH,
                    onClick = { vm.aturModeStream(layar.id, true) }
                )
                NeoPill(
                    text = "Jendela",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Amber,
                    active = modeAktif == ModeStream.JENDELA,
                    onClick = { vm.aturModeStream(layar.id, false) }
                )
                NeoPill(
                    text = if (st?.streamMuted == true) "Bunyikan" else "Bisukan",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Purple,
                    active = st?.streamMuted == true,
                    onClick = { vm.aturSuaraStream(layar.id, st?.streamMuted != true) }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeoButton(
                    onClick = { vm.putarStream(layar.id, streamTeks) },
                    modifier = Modifier.weight(1f).height(40.dp),
                    icon = Icons.Rounded.PlayArrow,
                    label = if (streamAktif.isBlank()) "Putar" else "Ganti",
                    accent = Neo.Green,
                    enabled = streamTeks.isNotBlank()
                )
                NeoButton(
                    onClick = {
                        streamTeks = ""
                        vm.putarStream(layar.id, "")
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    icon = Icons.Rounded.StopCircle,
                    label = "Hentikan",
                    accent = Neo.Red
                )
            }
            val galatStream = st?.streamError.orEmpty()
            if (galatStream.isNotBlank()) {
                Text(galatStream, fontSize = 10.sp, color = Neo.Red)
            }
            Text(
                "Autoplay: begitu tautan terkirim, video langsung berjalan di TV tanpa mengubah " +
                    "slide. YouTube tidak bisa diputar langsung — pakai tautan .m3u8 atau .mp4.",
                fontSize = 9.sp,
                color = Neo.Dim
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Timer,
                contentDescription = null,
                tint = if (st?.timerRunning == true) Neo.Amber else Neo.Dim,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Timer pemateri: $timer",
                fontSize = 12.sp,
                color = Neo.Text,
                modifier = Modifier.weight(1f)
            )
            NeoPill(
                text = if (st?.timerRunning == true) "Jeda" else "Mulai",
                accent = Neo.Amber,
                active = st?.timerRunning == true,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.TIMER_TOGGLE)) }
            )
            Spacer(Modifier.width(6.dp))
            NeoPill(
                text = "Reset",
                accent = Neo.Dim,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.TIMER_RESET)) }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoButton(
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.EXIT)) },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.Close,
                label = "Tutup presentasi",
                accent = Neo.Red
            )
            NeoButton(
                onClick = {
                    vm.hapusLayar(layar.id)
                    onTutup()
                },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.Delete,
                label = "Hapus layar",
                accent = Neo.Red
            )
        }
    }
}

/** Lembar permainan: papan skor, roda undian, dan voting penonton. */
@Composable
fun LembarPermainan(
    vm: RemoteViewModel,
    layar: LayarSession?,
    onTutup: () -> Unit,
    onQr: () -> Unit
) {
    val slide = layar?.state?.let { st -> st.slides.getOrNull(st.index) }
    LembarRemote("Permainan di layar", Neo.Purple, onTutup) {
        BarisKeterangan(
            judul = "Permainan & voting",
            penjelasan = "Kendali muncul otomatis sesuai slide yang sedang tampil di layar: " +
                "papan skor, roda undian, atau voting penonton.",
            contoh = listOf(
                "Papan skor: +1 untuk tim yang menjawab benar.",
                "Roda undian: tekan putar, pemenang tersimpan di slide.",
                "Voting: penonton memilih lewat HP, operator dapat menambah suara manual."
            )
        )
        if (slide == null) {
            Text("Belum ada data layar.", fontSize = 11.sp, color = Neo.Dim)
            return@LembarRemote
        }
        when (slide.layout) {
            SlideLayout.SCOREBOARD -> {
                Text(slide.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Neo.Text)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkorPad(
                        nama = slide.teamA.ifBlank { "Tim A" },
                        skor = slide.scoreA,
                        modifier = Modifier.weight(1f),
                        onDelta = { delta ->
                            vm.send(
                                RemoteCommand(cmd = RemoteCommands.SCORE, value = delta, text = "A")
                            )
                        }
                    )
                    SkorPad(
                        nama = slide.teamB.ifBlank { "Tim B" },
                        skor = slide.scoreB,
                        modifier = Modifier.weight(1f),
                        onDelta = { delta ->
                            vm.send(
                                RemoteCommand(cmd = RemoteCommands.SCORE, value = delta, text = "B")
                            )
                        }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Scoreboard,
                        contentDescription = null,
                        tint = Neo.Purple,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Skor tampil langsung di TV", fontSize = 10.sp, color = Neo.Dim)
                }
            }
            SlideLayout.WHEEL -> {
                Text(
                    "Pemenang: " + slide.winner.ifBlank { "belum diundi" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Purple
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeoButton(
                        onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.WHEEL_SPIN)) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        icon = Icons.Rounded.Casino,
                        label = if (slide.wheelSpinning) "Berputar…" else "Putar roda",
                        accent = Neo.Purple,
                        enabled = !slide.wheelSpinning
                    )
                    NeoButton(
                        onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.WHEEL_RESET)) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        icon = Icons.Rounded.Refresh,
                        label = "Ulangi",
                        accent = Neo.Cyan,
                        enabled = !slide.wheelSpinning && slide.winner.isNotBlank()
                    )
                }
            }
            SlideLayout.VOTE -> {
                val opsi = slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }
                val suara = VoteCodec.parse(slide.voteCounts)
                Text(
                    VoteCodec.totalFor(slide.voteCounts, opsi.size).toString() + " suara masuk",
                    fontSize = 12.sp,
                    color = Neo.Text
                )
                opsi.forEachIndexed { index, opsiTeks ->
                    val jumlah = suara.getOrNull(index) ?: 0
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            opsiTeks,
                            fontSize = 11.sp,
                            color = Neo.Text,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("$jumlah", fontSize = 11.sp, color = Neo.Purple)
                        Spacer(Modifier.width(6.dp))
                        NeoPill(
                            text = "+1",
                            accent = Neo.Purple,
                            onClick = {
                                vm.send(
                                    RemoteCommand(cmd = RemoteCommands.VOTE, value = index + 1)
                                )
                            }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeoButton(
                        onClick = onQr,
                        modifier = Modifier.weight(1f).height(44.dp),
                        icon = Icons.Rounded.QrCode2,
                        label = "QR penonton",
                        accent = Neo.Cyan
                    )
                    NeoButton(
                        onClick = { vm.send(RemoteCommand(cmd = RemoteCommands.VOTE_RESET)) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        icon = Icons.Rounded.Poll,
                        label = "Reset suara",
                        accent = Neo.Red
                    )
                }
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Neo.Dim,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Slide ini bukan slide permainan. Kendali otomatis muncul saat " +
                            "slide papan skor, roda undian, atau voting tampil.",
                        fontSize = 11.sp,
                        color = Neo.Dim
                    )
                }
            }
        }
    }
}

/** Tombol −/+ besar dengan angka skor, dipakai di lembar permainan. */
@Composable
private fun SkorPad(
    nama: String,
    skor: Int,
    modifier: Modifier = Modifier,
    onDelta: (Int) -> Unit
) {
    NeoSurface(modifier = modifier, accent = Neo.Purple) {
        Column(
            Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                nama,
                fontSize = 10.sp,
                color = Neo.Dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                skor.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Neo.Text
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeoButton(
                    onClick = { onDelta(-1) },
                    modifier = Modifier.size(34.dp),
                    icon = Icons.Rounded.RemoveCircleOutline,
                    bulat = true,
                    accent = Neo.Red,
                    label = null
                )
                NeoButton(
                    onClick = { onDelta(1) },
                    modifier = Modifier.size(34.dp),
                    icon = Icons.Rounded.Add,
                    bulat = true,
                    accent = Neo.Green
                )
            }
        }
    }
}

/** Konfirmasi menutup presentasi di perangkat layar. */
@Composable
fun DialogKeluar(vm: RemoteViewModel, onTutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Tutup presentasi di layar?") },
        text = {
            Text(
                "Layar akan keluar dari mode presentasi. Slide tetap tersimpan dan dapat " +
                    "dibuka lagi kapan saja."
            )
        },
        confirmButton = {
            TextButton(onClick = {
                vm.send(RemoteCommand(cmd = RemoteCommands.EXIT))
                onTutup()
            }) { Text("Tutup layar") }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Batal") }
        }
    )
}

/** QR halaman voting penonton. */
@Composable
fun DialogQrVoting(url: String, onTutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("QR voting penonton") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (url.isBlank()) {
                    Text(
                        "Halaman voting belum aktif. Buka slide Voting di layar presentasi " +
                            "lebih dulu, lalu buka QR ini lagi.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    return@Column
                }
                QrCodeImage(payload = url, size = 200.dp)
                Spacer(Modifier.height(10.dp))
                Text(url, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Penonton memindai QR ini dengan kamera HP, lalu memilih di halaman " +
                        "yang terbuka. Tidak perlu aplikasi tambahan dan tidak memakai internet.",
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = { TextButton(onClick = onTutup) { Text("Tutup") } }
    )
}

private fun formatWaktu(millis: Long): String {
    val detik = millis / 1000
    return "%02d:%02d".format(detik / 60, detik % 60)
}
