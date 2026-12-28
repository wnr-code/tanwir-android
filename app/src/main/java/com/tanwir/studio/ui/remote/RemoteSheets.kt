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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Info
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
import com.tanwir.studio.domain.SaklarLayar
import com.tanwir.studio.domain.WarnaHex
import com.tanwir.studio.domain.JenisStream
import com.tanwir.studio.domain.ModeStream
import com.tanwir.studio.domain.SumberStream
import com.tanwir.studio.domain.KatalogBingkai
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.domain.VoteCodec
import com.tanwir.studio.remote.QrCodeImage
import com.tanwir.studio.domain.ContohTeksSponsor
import com.tanwir.studio.domain.ContohWarnaMerek
import com.tanwir.studio.remote.RemoteCommand
import com.tanwir.studio.remote.RemoteCommands
import com.tanwir.studio.remote.RemoteState
import com.tanwir.studio.ui.common.IsiDialogGulir

/** Lembar (sheet) neumorphism yang muncul dari bawah untuk fungsi sekunder. */
@Composable
fun LembarRemote(
    judul: String,
    accent: Color,
    onTutup: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onTutup() }
    ) {
        // Iterasi 96 — "lembar mengikuti isinya".
        //
        // Dulu tinggi lembar dipatok `fillMaxHeight(0.9f)`. Akibatnya lembar
        // pendek menyisakan ruang kosong setinggi setengah layar (judul bagian
        // terpaut jauh dari isinya), sedangkan lembar panjang terasa melompat.
        // Sekarang: tinggi mengikuti isi, dengan batas atas 92% layar supaya
        // lembar tidak pernah menutupi seluruh layar.
        val tinggiMaks = maxHeight * 0.92f
        NeoSurface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = tinggiMaks)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            accent = accent
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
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
                // `weight(1f, fill = false)`: badan lembar mengambil sisa tinggi
                // hanya bila isinya panjang (lalu digulir); bila isinya pendek,
                // badan mengecil dan lembar ikut mengecil — tidak ada ruang
                // kosong menggantung di antara bagian.
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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

/**
 * Keterangan tersembunyi di dalam lembar (Iterasi 96).
 *
 * Permintaan lapangan: "keterangan dibuat tersembunyi" — bukan dihapus, bukan
 * pula selalu tampil penuh sampai membanjiri layar. Bentuknya kini **satu baris
 * ringkas** (ikon ⓘ + judul + tombol Buka). Penjelasan panjang dan contoh
 * pemakaian baru muncul setelah tombol ditekan, dan ikut tertutup lagi dengan
 * tombol Tutup.
 */
@Composable
fun BarisKeterangan(judul: String, penjelasan: String, contoh: List<String>) {
    KeteranganTersembunyi(judul = judul, isi = penjelasan, contoh = contoh)
}

/** Baris keterangan ringkas: isi hanya terlihat setelah tombol Buka ditekan. */
@Composable
private fun KeteranganTersembunyi(
    judul: String,
    isi: String,
    contoh: List<String> = emptyList()
) {
    var buka by remember(judul, isi) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Info,
                contentDescription = null,
                tint = Neo.Cyan.copy(alpha = 0.8f),
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                judul,
                fontSize = 10.sp,
                color = Neo.Dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            NeoPill(
                text = if (buka) "Tutup" else "Buka",
                accent = Neo.Cyan,
                active = buka,
                onClick = { buka = !buka }
            )
        }
        if (buka) {
            Text(isi, fontSize = 9.sp, color = Neo.Dim)
            contoh.forEach { baris ->
                Text("• $baris", fontSize = 9.sp, color = Neo.Dim)
            }
        }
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
        KeteranganTersembunyi(
            judul = "Cara mengisi jendela kamera",
            isi = "Ketuk Kirim pada jendela yang diinginkan. Jendela 1 tampil di kiri-bawah, " +
                "Jendela 2 di sudut seberangnya."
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Neo.Text
                )
                Text(
                    "Gambar dibalik kiri-kanan seperti di cermin.",
                    fontSize = 9.sp,
                    color = Neo.Dim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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
    // Iterasi 96: judul bagian diberi garis pemisah tipis di atasnya, sehingga
    // jelas bahwa isi di bawahnya milik bagian itu (dulu judul "C · Kamera HP
    // layar" terpaut jauh dari isinya karena sisa ruang lembar 90%).
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Neo.Garis))
        Text(
            teks,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Neo.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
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

/**
 * Lembar **pindah slide** (Iterasi 97).
 *
 * Fungsi yang sebelumnya belum ada di remote: operator hanya bisa maju/mundur
 * satu slide atau kembali ke pembuka. Saat acara berjalan, penceramah sering
 * meminta slide tertentu ("kembali ke jadwal", "lompat ke nomor 12"), dan
 * menekan tombol panah berkali-kali membuat tayangan TV melompat-lompat di
 * depan jamaah. Lembar ini memakai perintah `jump` yang sudah didukung layar,
 * jadi tidak ada perubahan protokol.
 */
@Composable
fun LembarSlide(vm: RemoteViewModel, layar: LayarSession?, onTutup: () -> Unit) {
    val slides = layar?.state?.slides.orEmpty()
    val sedang = layar?.state?.index ?: -1
    LembarRemote("Pindah slide", Neo.Cyan, onTutup) {
        BarisKeterangan(
            judul = "Lompat langsung ke slide",
            penjelasan = "Ketuk satu baris untuk memindahkan tayangan ke slide itu. Isi slide " +
                "tidak berubah — hanya posisi tayangan yang berpindah, jadi aman dipakai saat " +
                "acara berjalan.",
            contoh = listOf(
                "Penceramah minta kembali ke slide pembuka: tekan \"Pembuka\".",
                "Acara sudah lewat beberapa slide: ketuk nomor yang dituju.",
                "Daftar kosong? Tekan Sinkron di panel Fungsi Cepat lebih dulu."
            )
        )
        if (layar == null) {
            Text(
                "Pilih satu layar dulu pada tab di atas untuk memindahkan slide.",
                fontSize = 11.sp,
                color = Neo.Dim
            )
            return@LembarRemote
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = "Pembuka",
                modifier = Modifier.weight(1f, fill = false),
                accent = Neo.Green,
                active = sedang == 0,
                onClick = {
                    vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.JUMP, value = 0))
                    onTutup()
                }
            )
            NeoPill(
                text = "Slide terakhir",
                modifier = Modifier.weight(1f, fill = false),
                accent = Neo.Cyan,
                active = sedang == slides.lastIndex && slides.isNotEmpty(),
                onClick = {
                    if (slides.isNotEmpty()) {
                        vm.sendKe(
                            layar.id,
                            RemoteCommand(cmd = RemoteCommands.JUMP, value = slides.lastIndex)
                        )
                    }
                    onTutup()
                }
            )
        }
        if (slides.isEmpty()) {
            Text(
                "Layar belum mengirim daftar slide. Pastikan sambungan hijau, lalu tekan " +
                    "Sinkron (Fungsi Cepat).",
                fontSize = 10.sp,
                color = Neo.Dim
            )
        } else {
            Text(
                "Slide ${sedang + 1} dari ${slides.size} sedang tampil",
                fontSize = 10.sp,
                color = Neo.Dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            slides.forEach { slide ->
                val ini = slide.index == sedang
                NeoPill(
                    text = "${slide.index + 1}. " + slide.title.ifBlank { "Slide ${slide.index + 1}" },
                    modifier = Modifier.fillMaxWidth(),
                    accent = if (ini) Neo.Green else Neo.Cyan,
                    active = ini,
                    onClick = {
                        vm.sendKe(
                            layar.id,
                            RemoteCommand(cmd = RemoteCommands.JUMP, value = slide.index)
                        )
                        onTutup()
                    }
                )
            }
        }
    }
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
        LembarRemote("Setelan layar", Neo.Amber, onTutup) {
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

    LembarRemote("Setelan " + layar.nama, Neo.Amber, onTutup) {
        BarisKeterangan(
            judul = "Setelan layar lengkap",
            penjelasan = "Semua yang tampil di layar " + layar.nama + " bisa diatur dari halaman " +
                "ini, berurutan dari sambungan sampai acara. Tanda ▸ = perintah dikirim ke layar, " +
                "✓ = layar menjawab.",
            contoh = listOf(
                "Ingin jam di TV hilang? Bagian B → baris Jam & tanggal → tombol Sembunyi.",
                "Ganti nama/tagline/warna Brand Kit: bagian B → Logo / Brand Kit → Sunting.",
                "Timer pemateri: bagian F → Mulai, lalu Tampilkan agar muncul di TV.",
                "Suara terlalu keras: bagian E → 30% atau Bisu."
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

        // ================================================== A · sambungan
        TeksBagian("A · Sambungan ke layar")
        NeoField(nama, { nama = it }, "Nama layar")
        NeoField(alamat, { alamat = it }, "Alamat layar (IP)")
        NeoField(
            kode,
            { kode = it.filter { c -> c.isDigit() }.take(6) },
            "Kode pairing 6 digit (tampil di TV)"
        )
        KeteranganTersembunyi(
            judul = "Tentang kode pairing",
            isi = "Kode baru hanya bisa dibuat dari HP layar (tombol QR pairing → Kode baru). " +
                "Bila dibuat dari remote, HP operator lain yang sedang dipakai akan terkunci " +
                "di tengah acara."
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

        // ============================================== B · lapisan tayangan
        TeksBagian("B · Lapisan di layar")
        KeteranganTersembunyi(
            judul = "Cara membaca baris lapisan",
            isi = "Baris di bawah menunjukkan keadaan sekarang. Tombol kanan menyebut " +
                "akibatnya (Sembunyi/Tampil) dan langsung mengirim perintah ke layar."
        )
        SaklarBaris(
            judul = "Jam & tanggal",
            keterangan = "Jam Masehi + Hijriah di sudut layar.",
            aktif = st?.clock == true
        ) {
            vm.sendKe(layar.id, RemoteCommand(RemoteCommands.CLOCK, value = SaklarLayar.nilaiKirim(st?.clock == true)))
        }
        SaklarBaris(
            judul = "Daftar slide",
            keterangan = "Daftar slide kecil di layar penyorot.",
            aktif = st?.filmstrip == true
        ) {
            vm.sendKe(layar.id, RemoteCommand(RemoteCommands.FILMSTRIP, value = SaklarLayar.nilaiKirim(st?.filmstrip == true)))
        }
        SaklarBaris(
            judul = "Teks berjalan",
            keterangan = "Pesan berjalan di bagian bawah/atas layar.",
            aktif = st?.running == true
        ) {
            vm.sendKe(layar.id, RemoteCommand(RemoteCommands.RUNNING, value = SaklarLayar.nilaiKirim(st?.running == true)))
        }
        SaklarBaris(
            judul = "Teks sponsor",
            keterangan = "Teks sponsor berjalan (gaya Sponsor Emas).",
            aktif = st?.sponsor.orEmpty().isNotBlank()
        ) {
            vm.sendKe(
                layar.id,
                RemoteCommand(
                    cmd = RemoteCommands.SPONSOR,
                    text = if (st?.sponsor.orEmpty().isNotBlank()) "" else ContohTeksSponsor.daftar.firstOrNull().orEmpty()
                )
            )
        }
        SponsorEditor(vm = vm, layar = layar, st = st)
        BrandEditor(vm = vm, layar = layar, st = st)
        BingkaiEditor(vm = vm, layar = layar, st = st)
        PelatEditor(vm = vm, layar = layar, st = st)
        KartuInfoEditor(vm = vm, layar = layar, st = st)

        // ======================================================= C · kamera
        TeksBagian("C · Kamera HP layar")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Jendela kamera penceramah",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Kamera milik HP yang tersambung ke TV (bukan kamera HP operator).",
                    fontSize = 9.sp,
                    color = Neo.Dim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            NeoPill(
                text = if (st?.camera == true) "Matikan ▸" else "Nyalakan ▸",
                accent = if (st?.camera == true) Neo.Red else Neo.Green,
                active = st?.camera == true,
                onClick = {
                    vm.sendKe(
                        layar.id,
                        RemoteCommand(RemoteCommands.CAMERA, value = SaklarLayar.nilaiKirim(st?.camera == true))
                    )
                }
            )
        }
        // Iterasi 96: aksi kedua ditaruh di barisnya sendiri supaya keterangan
        // "Jendela kamera penceramah" tidak lagi terhimpit dua kapsul.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = "Ganti lensa kamera layar",
                modifier = Modifier.weight(1f, fill = false),
                accent = Neo.Cyan,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.CAMERA_SWITCH)) }
            )
        }
        KeteranganTersembunyi(
            judul = "Mengatur letak jendela kamera",
            isi = "Sudut, ukuran, dan cermin jendela kamera operator diatur di lembar " +
                "Kamera (tab Kamera pada halaman utama remote)."
        )

        // ================================================= D · siaran video
        TeksBagian("D · Siaran video (nobar)")
        SiaranEditor(vm = vm, layar = layar, st = st)

        // ======================================================== E · suara
        TeksBagian("E · Suara tayangan")
        KeteranganTersembunyi(
            judul = "Volume TV, bukan HP operator",
            isi = "Volume mengatur suara TV, bukan HP operator. Bisu berguna saat penceramah " +
                "berbicara tanpa media."
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(30, 50, 70, 100).forEach { persen ->
                NeoPill(
                    text = "$persen%",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    active = st?.volume == persen,
                    onClick = {
                        vm.sendKe(layar.id, RemoteCommand(RemoteCommands.VOLUME_SET, value = persen))
                    }
                )
            }
            NeoPill(
                text = if (st?.muted == true) "Bunyikan" else "Bisu",
                modifier = Modifier.weight(1f),
                accent = Neo.Amber,
                active = st?.muted == true,
                onClick = {
                    vm.sendKe(
                        layar.id,
                        RemoteCommand(RemoteCommands.AUDIO_MUTE, value = SaklarLayar.nilaiKirim(st?.muted == true))
                    )
                }
            )
        }

        // ======================================================== F · waktu
        TeksBagian("F · Timer pemateri")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                Icons.Rounded.Timer,
                contentDescription = null,
                tint = if (st?.timerRunning == true) Neo.Amber else Neo.Dim,
                modifier = Modifier.size(16.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    timer,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (st?.timerRunning == true) Neo.Amber else Neo.Text,
                    maxLines = 1
                )
                Text(
                    if (st?.timerVisible == true) "Tampil di layar" else "Belum tampil di layar",
                    fontSize = 9.sp,
                    color = Neo.Dim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        // Iterasi 96: tombol timer dipisah ke baris sendiri (dulu tiga kapsul
        // berdesakan dengan angka timer sehingga semua label terpotong).
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = if (st?.timerRunning == true) "Jeda ▸" else "Mulai ▸",
                modifier = Modifier.weight(1f, fill = false),
                accent = Neo.Amber,
                active = st?.timerRunning == true,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.TIMER_TOGGLE)) }
            )
            NeoPill(
                text = "Reset ▸",
                modifier = Modifier.weight(1f, fill = false),
                accent = Neo.Dim,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.TIMER_RESET)) }
            )
            NeoPill(
                text = if (st?.timerVisible == true) "Sembunyi ▸" else "Tampil ▸",
                modifier = Modifier.weight(1f, fill = false),
                accent = Neo.Cyan,
                active = st?.timerVisible == true,
                onClick = {
                    vm.sendKe(
                        layar.id,
                        RemoteCommand(
                            RemoteCommands.TIMER_SHOW,
                            value = SaklarLayar.nilaiKirim(st?.timerVisible == true)
                        )
                    )
                }
            )
        }

        // ======================================================= G · acara
        TeksBagian("G · Acara & sesi")
        SaklarBaris(
            judul = "Ikuti agenda",
            keterangan = "Slide berpindah sendiri mengikuti jadwal acara.",
            aktif = st?.autoFollow == true
        ) {
            vm.sendKe(
                layar.id,
                RemoteCommand(RemoteCommands.AUTO_FOLLOW, value = SaklarLayar.nilaiKirim(st?.autoFollow == true))
            )
        }
        SaklarBaris(
            judul = "Mode latihan",
            keterangan = "Berlatih tanpa menyimpan skor, voting, dan rekap.",
            aktif = st?.practice == true
        ) {
            vm.sendKe(
                layar.id,
                RemoteCommand(RemoteCommands.PRACTICE, value = SaklarLayar.nilaiKirim(st?.practice == true))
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

/** Satu baris sakelar lapisan: nama + keadaan + tombol yang menyebut akibatnya. */
@Composable
private fun SaklarBaris(
    judul: String,
    keterangan: String,
    aktif: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                judul,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (aktif) Neo.Green else Neo.Text,
                maxLines = 1
            )
            Text(keterangan, fontSize = 9.sp, color = Neo.Dim, maxLines = 2)
        }
        NeoPill(
            text = if (aktif) "Sembunyi ▸" else "Tampil ▸",
            accent = if (aktif) Neo.Green else Neo.Cyan,
            active = aktif,
            onClick = onClick
        )
    }
}

/** Penyunting teks sponsor: contoh siap pakai atau tulis sendiri. */
@Composable
private fun SponsorEditor(vm: RemoteViewModel, layar: LayarSession, st: RemoteState?) {
    var buka by remember { mutableStateOf(false) }
    var teks by remember { mutableStateOf("") }
    val aktif = st?.sponsor.orEmpty()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.Rounded.Campaign,
            contentDescription = null,
            tint = if (aktif.isNotBlank()) Neo.Amber else Neo.Dim,
            modifier = Modifier.size(16.dp)
        )
        Text(
            if (aktif.isBlank()) "Sponsor: belum ada teks" else "Sponsor: $aktif",
            fontSize = 10.sp,
            color = Neo.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        NeoPill(
            text = if (buka) "Tutup" else "Tulis",
            accent = Neo.Amber,
            active = buka,
            onClick = { buka = !buka }
        )
    }
    if (buka) {
        NeoField(teks, { teks = it.take(160) }, "Teks sponsor (berjalan di bawah)")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoButton(
                onClick = {
                    vm.sendKe(layar.id, RemoteCommand(RemoteCommands.SPONSOR, text = teks))
                    buka = false
                },
                modifier = Modifier.weight(1f).height(40.dp),
                icon = Icons.Rounded.PlayArrow,
                label = "Tampilkan",
                accent = Neo.Green,
                enabled = teks.isNotBlank()
            )
            NeoButton(
                onClick = {
                    teks = ""
                    vm.sendKe(layar.id, RemoteCommand(RemoteCommands.SPONSOR, text = ""))
                },
                modifier = Modifier.weight(1f).height(40.dp),
                icon = Icons.Rounded.StopCircle,
                label = "Hentikan",
                accent = Neo.Red
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ContohTeksSponsor.daftar.take(2).forEach { contoh ->
                NeoPill(
                    text = contoh.take(14) + "…",
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    onClick = { teks = contoh }
                )
            }
        }
    }
}

/**
 * Penyunting Brand Kit (Iterasi 86).
 *
 * Dulu hanya bisa dinyalakan/dimatikan dari remote, dan itu pun gagal karena
 * tombol tanpa nilai dianggap "nyalakan". Sekarang: tampil/sembunyi **dan**
 * sunting nama, tagline, serta warna — disimpan di pengaturan aplikasi layar
 * sehingga chip merek langsung berubah tanpa membuka Studio.
 */
@Composable
private fun BrandEditor(vm: RemoteViewModel, layar: LayarSession, st: RemoteState?) {
    var buka by remember { mutableStateOf(false) }
    var nama by remember(st?.brandNama) { mutableStateOf(st?.brandNama.orEmpty()) }
    var tagline by remember(st?.brandTagline) { mutableStateOf(st?.brandTagline.orEmpty()) }
    var warna by remember(st?.brandWarna) { mutableStateOf(st?.brandWarna.orEmpty()) }
    val tampil = st?.brand == true
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.weight(1f)) {
            Text(
                "Logo / Brand Kit",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (tampil) Neo.Green else Neo.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                if (tampil) {
                    (st?.brandNama.orEmpty().ifBlank { "merek acara" }) +
                        " · " + if (st?.brandTagline.isNullOrBlank()) "tanpa tagline" else st?.brandTagline.orEmpty()
                } else {
                    "Sedang disembunyikan dari layar"
                },
                fontSize = 9.sp,
                color = Neo.Dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        NeoPill(
            text = if (tampil) "Sembunyi ▸" else "Tampil ▸",
            accent = if (tampil) Neo.Green else Neo.Cyan,
            active = tampil,
            onClick = {
                vm.sendKe(
                    layar.id,
                    RemoteCommand(RemoteCommands.BRAND, value = SaklarLayar.nilaiKirim(tampil))
                )
            }
        )
        NeoPill(
            text = if (buka) "Tutup" else "Sunting",
            accent = Neo.Amber,
            active = buka,
            onClick = { buka = !buka }
        )
    }
    if (buka) {
        NeoField(nama, { nama = it.take(40) }, "Nama merek (mis. Tanwir Studio)")
        NeoField(tagline, { tagline = it.take(60) }, "Tagline (mis. Majelis Ilmu & Dakwah)")
        NeoField(warna, { warna = it.take(7) }, "Warna merek (#F2C879)")
        Text(
            if (WarnaHex.rapikan(warna).isBlank()) {
                "Warna belum sah — tulis 6 digit heksadesimal, mis. #F2C879."
            } else {
                "Warna akan dipakai: " + WarnaHex.rapikan(warna)
            },
            fontSize = 9.sp,
            color = if (WarnaHex.rapikan(warna).isBlank()) Neo.Red else Neo.Dim
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ContohWarnaMerek.semua.take(4).forEach { kode ->
                NeoPill(
                    text = kode,
                    modifier = Modifier.weight(1f),
                    accent = Neo.Cyan,
                    active = WarnaHex.rapikan(warna) == kode,
                    onClick = { warna = kode }
                )
            }
        }
        NeoButton(
            onClick = {
                vm.sendKe(
                    layar.id,
                    RemoteCommand(
                        cmd = RemoteCommands.BRAND_SET,
                        text = nama.trim() + "|" + tagline.trim() + "|" + WarnaHex.rapikan(warna)
                    )
                )
                buka = false
            },
            modifier = Modifier.fillMaxWidth().height(42.dp),
            icon = Icons.Rounded.Check,
            label = "Simpan Brand Kit ke layar",
            accent = Neo.Green,
            enabled = nama.isNotBlank()
        )
    }
}

/** Pemilih bingkai siaran kamera (10 paket + paket buatan pengguna). */
@Composable
private fun BingkaiEditor(vm: RemoteViewModel, layar: LayarSession, st: RemoteState?) {
    var buka by remember { mutableStateOf(false) }
    val aktif = st?.frame.orEmpty()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.Rounded.FilterFrames,
            contentDescription = null,
            tint = if (aktif.isNotBlank()) Neo.Purple else Neo.Dim,
            modifier = Modifier.size(16.dp)
        )
        Text(
            "Bingkai siaran: " + if (aktif.isBlank()) "tanpa bingkai" else KatalogBingkai.cari(aktif).nama,
            fontSize = 10.sp,
            color = Neo.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        NeoPill(
            text = if (buka) "Tutup" else "Pilih",
            accent = Neo.Purple,
            active = buka,
            onClick = { buka = !buka }
        )
    }
    if (buka) {
        KatalogBingkai.semua.take(5).forEach { bingkai ->
            NeoPill(
                text = bingkai.nama,
                modifier = Modifier.fillMaxWidth(),
                accent = Neo.Purple,
                active = aktif == bingkai.id,
                onClick = {
                    vm.sendKe(layar.id, RemoteCommand(RemoteCommands.FRAME, text = bingkai.id))
                    buka = false
                }
            )
        }
        NeoPill(
            text = "Tanpa bingkai",
            modifier = Modifier.fillMaxWidth(),
            accent = Neo.Dim,
            active = aktif.isBlank(),
            onClick = {
                vm.sendKe(layar.id, RemoteCommand(RemoteCommands.FRAME, text = ""))
                buka = false
            }
        )
    }
}

/** Penyunting pelat nama penceramah. */
@Composable
private fun PelatEditor(vm: RemoteViewModel, layar: LayarSession, st: RemoteState?) {
    var buka by remember { mutableStateOf(false) }
    var nama by remember(st?.plateName) { mutableStateOf(st?.plateName.orEmpty()) }
    var jabatan by remember(st?.plateRole) { mutableStateOf(st?.plateRole.orEmpty()) }
    val kosong = st?.plateName.isNullOrBlank()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.Rounded.Badge,
            contentDescription = null,
            tint = if (kosong) Neo.Dim else Neo.Cyan,
            modifier = Modifier.size(16.dp)
        )
        Text(
            if (kosong) "Pelat nama: otomatis dari agenda"
            else "Pelat nama: " + st?.plateName.orEmpty(),
            fontSize = 10.sp,
            color = Neo.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        NeoPill(
            text = if (buka) "Tutup" else "Atur",
            accent = Neo.Cyan,
            active = buka,
            onClick = { buka = !buka }
        )
    }
    if (buka) {
        NeoField(nama, { nama = it.take(40) }, "Nama penceramah")
        NeoField(jabatan, { jabatan = it.take(48) }, "Keterangan (mis. Penceramah)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoButton(
                onClick = {
                    vm.aturPelat(layar.id, nama, jabatan)
                    buka = false
                },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.Check,
                label = "Pakai nama ini",
                accent = Neo.Green,
                enabled = nama.isNotBlank()
            )
            NeoButton(
                onClick = {
                    nama = ""
                    jabatan = ""
                    vm.aturPelat(layar.id, "", "")
                },
                modifier = Modifier.weight(1f).height(42.dp),
                icon = Icons.Rounded.Refresh,
                label = "Ikuti agenda",
                accent = Neo.Dim
            )
        }
    }
}

/** Kartu info/iklan: isi, posisi, tampil/sembunyi. */
@Composable
private fun KartuInfoEditor(vm: RemoteViewModel, layar: LayarSession, st: RemoteState?) {
    var buka by remember { mutableStateOf(false) }
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var posisi by remember { mutableStateOf(0) }
    val aktif = st?.overlay.orEmpty()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.Rounded.Tv,
            contentDescription = null,
            tint = if (aktif.isNotBlank()) Neo.Cyan else Neo.Dim,
            modifier = Modifier.size(16.dp)
        )
        Text(
            if (aktif.isBlank()) "Kartu info: tidak ada" else "Kartu info: " + aktif.lineSequence().last(),
            fontSize = 10.sp,
            color = Neo.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        NeoPill(
            text = if (buka) "Tutup" else "Tulis",
            accent = Neo.Cyan,
            active = buka,
            onClick = { buka = !buka }
        )
        if (aktif.isNotBlank()) {
            NeoPill(
                text = "Sembunyi ▸",
                accent = Neo.Red,
                active = true,
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.OVERLAY_HIDE)) }
            )
        }
    }
    if (buka) {
        NeoField(judul, { judul = it.take(40) }, "Judul kartu (boleh kosong)")
        NeoField(isi, { isi = it.take(200) }, "Isi kartu (info donasi, jadwal, …)")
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
        NeoButton(
            onClick = {
                val teks = if (judul.isBlank()) isi.trim() else judul.trim() + "\n" + isi.trim()
                vm.sendKe(
                    layar.id,
                    RemoteCommand(RemoteCommands.OVERLAY, value = posisi, text = teks)
                )
                buka = false
            },
            modifier = Modifier.fillMaxWidth().height(42.dp),
            icon = Icons.Rounded.Campaign,
            label = "Tampilkan kartu di layar",
            accent = Neo.Green,
            enabled = isi.isNotBlank()
        )
    }
}

/** Siaran video dari tautan: putar/hentikan, mode, suara, jendela. */
@Composable
private fun SiaranEditor(vm: RemoteViewModel, layar: LayarSession, st: RemoteState?) {
    var buka by remember { mutableStateOf(false) }
    var tautan by remember { mutableStateOf("") }
    val aktif = st?.stream.orEmpty()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.Rounded.LiveTv,
            contentDescription = null,
            tint = if (aktif.isNotBlank()) Neo.Red else Neo.Dim,
            modifier = Modifier.size(16.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                if (aktif.isBlank()) "Siaran video: tidak ada"
                else "Siaran video: " + st?.streamJudul.orEmpty(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Neo.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                if (aktif.isBlank()) "YouTube, Vidio, m3u8/mp4 — semuanya bisa"
                else "Mode " + (st?.streamMode ?: "PENUH") + " · autoplay",
                fontSize = 9.sp,
                color = Neo.Dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        NeoPill(
            text = if (buka) "Tutup" else "Atur",
            accent = Neo.Red,
            active = buka,
            onClick = { buka = !buka }
        )
    }
    if (buka) {
        NeoField(
            tautan,
            { tautan = it.take(600) },
            "Tautan siaran (YouTube / Vidio / m3u8 / mp4)"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = "Contoh HLS",
                modifier = Modifier.weight(1f),
                accent = Neo.Cyan,
                onClick = { tautan = SumberStream.contoh.getOrNull(0)?.url.orEmpty() }
            )
            NeoPill(
                text = "Contoh MP4",
                modifier = Modifier.weight(1f),
                accent = Neo.Cyan,
                onClick = { tautan = SumberStream.contoh.getOrNull(1)?.url.orEmpty() }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NeoPill(
                text = "Contoh YouTube",
                modifier = Modifier.weight(1f),
                accent = Neo.Cyan,
                onClick = { tautan = SumberStream.contoh.getOrNull(2)?.url.orEmpty() }
            )
            NeoPill(
                text = "Contoh Facebook",
                modifier = Modifier.weight(1f),
                accent = Neo.Cyan,
                onClick = { tautan = SumberStream.contoh.getOrNull(3)?.url.orEmpty() }
            )
        }
        if (tautan.isNotBlank()) {
            val jenisTautan = SumberStream.jenis(tautan)
            Text(
                "Dikenali: " + JenisStream.label(jenisTautan),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (SumberStream.bisaDiputar(jenisTautan)) Neo.Green else Neo.Red
            )
            val catatanTautan = SumberStream.catatan(jenisTautan)
            if (catatanTautan.isNotBlank()) {
                Text(catatanTautan, fontSize = 9.sp, color = Neo.Dim)
            }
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
                onClick = { vm.putarStream(layar.id, tautan) },
                modifier = Modifier.weight(1f).height(40.dp),
                icon = Icons.Rounded.PlayArrow,
                label = if (aktif.isBlank()) "Putar" else "Ganti",
                accent = Neo.Green,
                enabled = tautan.isNotBlank()
            )
            NeoButton(
                onClick = {
                    tautan = ""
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
        KeteranganTersembunyi(
            judul = "Autoplay & pemutar video",
            isi = "Begitu tautan terkirim, video langsung berjalan di TV tanpa mengubah " +
                "slide. YouTube, Vidio, Facebook, Instagram, TikTok, Vimeo, Dailymotion, dan " +
                "Twitch diputar lewat pemutar resmi platformnya di dalam aplikasi; " +
                ".m3u8/.mp4 diputar langsung."
        )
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
            IsiDialogGulir {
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
            }
        },
        confirmButton = { TextButton(onClick = onTutup) { Text("Tutup") } }
    )
}

private fun formatWaktu(millis: Long): String {
    val detik = millis / 1000
    return "%02d:%02d".format(detik / 60, detik % 60)
}
