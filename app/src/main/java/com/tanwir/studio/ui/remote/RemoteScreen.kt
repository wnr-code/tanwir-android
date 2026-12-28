package com.tanwir.studio.ui.remote

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.BuildConfig
import com.tanwir.studio.domain.Brand
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.ui.common.duaPanelAktif
import com.tanwir.studio.ui.common.PilTampilkanPanel
import com.tanwir.studio.ui.common.ingatPanelTerbuka
import com.tanwir.studio.ui.common.TombolSembunyikanPanel
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.remote.RemoteCommand
import com.tanwir.studio.remote.RemoteCommands
import com.tanwir.studio.util.findActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Remote operator "PENGENDALI MULTI LAYAR" (Iterasi 46).
 *
 * Prinsip desain:
 * 1. Satu layar HP dipakai penuh: kepala → tab layar → panel kendali → bilah
 *    status. Tidak perlu menggulir untuk fungsi utama.
 * 2. Setiap perangkat layar punya sambungan sendiri, sehingga satu HP dapat
 *    mengendalikan beberapa TV/proyektor sekaligus (atau satu per satu).
 * 3. Neumorphism (soft 3D) + garis tepi menyala: cyan = aktif/sehat,
 *    merah = daya padam & siaran LIVE, hijau = kamera, amber = fungsi cepat,
 *    ungu = permainan/voting.
 * 4. Semua fungsi punya keterangan tersembunyi lewat ikon ⓘ.
 */
@Composable
fun RemoteScreen(
    vm: RemoteViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var lembar by remember { mutableStateOf("") }
    // Iterasi 65: panel kendali kanan dapat disembunyikan saat lanskap.
    val tampilPanelKanan = ingatPanelTerbuka("remote_kanan")
    // Permintaan kamera yang menunggu izin: id kamera + jendela tujuannya
    // (Iterasi 85: satu HP bisa mengisi dua jendela kamera sekaligus).
    var mintaKamera by remember { mutableStateOf<Pair<String, Int>?>(null) }

    val izinKamera = ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.CAMERA
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    val launcherKamera = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diberi ->
        val izin = mintaKamera
        mintaKamera = null
        if (diberi && izin != null) vm.startKamera(izin.first, lifecycleOwner, izin.second)
    }

    val scanLauncher = rememberLauncherForActivityResult(
        com.journeyapps.barcodescanner.ScanContract()
    ) { hasil ->
        val isi = hasil.contents ?: return@rememberLauncherForActivityResult
        com.tanwir.studio.remote.QrPairing.parse(isi)?.let { (ip, _, kode) ->
            vm.applyDiscovered(ip, 0)
            vm.editPairCode(kode)
        }
    }

    /**
     * (Iterasi 85 / isu #15) Selama kamera HP operator mengirim gambar, layar HP
     * ini TIDAK boleh mati sendiri. Tanpa ini, layar tidur setelah beberapa
     * menit, kamera ikut berhenti, dan jendela kamera di TV membeku — persis
     * keluhan "layar mati saat kamera live".
     */
    val tampilan = LocalView.current
    DisposableEffect(vm.cameraStreaming) {
        val jendela = tampilan.context.findActivity()?.window
        if (vm.cameraStreaming) {
            jendela?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (!vm.cameraStreaming) {
                jendela?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    // (Iterasi 88) Kamera HP operator adalah siaran pribadi. Dulu, setelah
    // sambungan remote dibuat bertahan saat pindah tab, kamera **terus merekam**
    // di latar belakang (lampu kamera menyala, kuota Wi-Fi terbakar) padahal
    // operator sudah pindah halaman. Sekarang siaran kamera dihentikan saat
    // halaman ditinggalkan — sambungan ke layar tetap hidup, sesuai permintaan.
    DisposableEffect(Unit) {
        onDispose { if (vm.cameraStreaming) vm.stopKamera() }
    }

    val layar = vm.layarAktif()

    // Layar yang sudah tersimpan disambung ulang otomatis saat halaman Remote
    // dibuka — dulu operator harus menekan tombol sambung lagi setiap kali.
    LaunchedEffect(Unit) { vm.sambungTersimpan() }

    // Pemeriksa bukti terima: bila layar tidak menjawab 2,5 detik, status bar
    // memberi tahu operator (tombol tidak pernah "diam" tanpa penjelasan).
    LaunchedEffect(Unit) {
        while (true) {
            vm.periksaSemuaAck()
            kotlinx.coroutines.delay(400)
        }
    }

    Scaffold(containerColor = Neo.Bg) { pad ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(pad)) {
            // Iterasi 97: "harus bisa menyesuaikan diri di layar kecil".
            // Sebelumnya ukuran ringkas hanya dipakai saat layar PENDEK; HP
            // 360 dp yang tinggi tetap memakai ukuran penuh sehingga tombol
            // dan labelnya berdesakan.
            val ringkas = maxHeight < 660.dp || maxWidth < 372.dp
            // Iterasi 64: lanskap = tinggi ±335 dp. Kepala remote, bilah status
            // bawah, dan jarak vertikal diringkas agar panel kendali tetap lega.
            val lanskap = lanskapSekarang()
            CompositionLocalProvider(
                LocalNeoDimens provides if (ringkas) NeoDimens.Ringkas else NeoDimens.Normal
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = if (lanskap) 2.dp else 4.dp)
                ) {
                    KepalaRemote(
                        vm = vm,
                        onBack = onBack,
                        onKamera = { lembar = "kamera" },
                        onTambah = { lembar = "tambah" },
                        ringkas = lanskap
                    )
                    TabLayar(vm = vm, onTambah = { lembar = "tambah" })
                    layar?.let { aktif ->
                        // Lanskap: spanduk "siap dikendalikan" yang hijau normal
                        // disembunyikan agar panel kendali lebih tinggi; pesan
                        // masalah (kode salah, terputus, ACK hilang) tetap tampil.
                        val sembunyiBanner = lanskap && aktif.siap && !aktif.ackHilang &&
                            !aktif.kodeSalah && aktif.status != "connecting"
                        if (!sembunyiBanner) BannerSambungan(
                            vm = vm,
                            layar = aktif,
                            onSambung = {
                                // Alamat kosong atau kode pairing salah: buka lembar
                                // pengaturan (tempat kode bisa dibetulkan), bukan
                                // menyambung ulang dengan kesalahan yang sama.
                                when {
                                    aktif.host.isBlank() -> lembar = "tambah"
                                    aktif.kodeSalah -> lembar = "pengaturan"
                                    else -> vm.sambung(aktif.id)
                                }
                            },
                            onDiagnosa = { lembar = "diagnosa" }
                        )
                    }
                    Spacer(Modifier.height(if (lanskap) 2.dp else 4.dp))
                    Box(Modifier.weight(1f)) {
                        if (vm.semuaMode || layar == null) {
                            HalamanSemua(
                                vm = vm,
                                onTambah = { lembar = "tambah" },
                                onAtur = { lembar = "pengaturan" }
                            )
                        } else {
                            HalamanLayar(
                                vm = vm,
                                layar = layar,
                                tampilPanelKanan = tampilPanelKanan.terbuka,
                                onTogglePanelKanan = { tampilPanelKanan.ubah(!tampilPanelKanan.terbuka) },
                                onKamera = { lembar = "kamera" },
                                onInfo = { lembar = "info" },
                                onDarurat = { lembar = "darurat" },
                                onPengaturan = { lembar = "pengaturan" },
                                onPermainan = { lembar = "permainan" },
                                onKeluar = { lembar = "keluar" },
                                onSlide = { lembar = "slide" }
                            )
                        }
                    }
                    // Di lanskap bilah status bawah disembunyikan: isinya (jam,
                    // jumlah layar, status kamera) sudah tampil di baris status layar.
                    if (!lanskap) BilahBawah(vm = vm)
                }
            }
        }
    }

    when (lembar) {
        "diagnosa" -> LembarDiagnosa(vm = vm, layar = layar, onTutup = { lembar = "" })
        "tambah" -> LembarTambahLayar(
            vm = vm,
            onTutup = { lembar = "" },
            onPindai = {
                scanLauncher.launch(
                    com.journeyapps.barcodescanner.ScanOptions()
                        .setDesiredBarcodeFormats(com.journeyapps.barcodescanner.ScanOptions.QR_CODE)
                        .setPrompt("Arahkan ke QR di layar presentasi")
                        .setBeepEnabled(false)
                )
            }
        )
        "kamera" -> LembarKamera(
            vm = vm,
            onTutup = { lembar = "" },
            onMintaKamera = { id, jendela ->
                if (izinKamera) {
                    vm.startKamera(id, lifecycleOwner, jendela)
                } else {
                    mintaKamera = id to jendela
                    launcherKamera.launch(android.Manifest.permission.CAMERA)
                }
            }
        )
        "info" -> LembarInfo(vm = vm, layar = layar, onTutup = { lembar = "" })
        // Iterasi 97: fungsi baru — lompat langsung ke slide mana pun.
        "slide" -> LembarSlide(vm = vm, layar = layar, onTutup = { lembar = "" })
        "darurat" -> LembarDarurat(vm = vm, onTutup = { lembar = "" })
        "pengaturan" -> LembarPengaturan(vm = vm, layar = layar, onTutup = { lembar = "" })
        "permainan" -> LembarPermainan(
            vm = vm,
            layar = layar,
            onTutup = { lembar = "" },
            onQr = { lembar = "vote" }
        )
        "keluar" -> DialogKeluar(vm = vm, onTutup = { lembar = "" })
        "vote" -> DialogQrVoting(
            url = layar?.state?.voteUrl.orEmpty(),
            onTutup = { lembar = "" }
        )
    }
}

/** Kepala remote: judul, status sambungan, pemilih kamera, tambah layar. */
@Composable
private fun KepalaRemote(
    vm: RemoteViewModel,
    onBack: () -> Unit,
    onKamera: () -> Unit,
    onTambah: () -> Unit,
    /** Lanskap: sembunyikan subjudul & lencana (informasinya ada di baris status). */
    ringkas: Boolean = false
) {
    val d = LocalNeoDimens.current
    val jumlah = vm.layarList.size
    val terhubung = vm.layarList.count { it.terhubung }

    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeoButton(
            onClick = onBack,
            modifier = Modifier.size(38.dp),
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            bulat = true,
            accent = Neo.Cyan
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "PENGENDALI MULTI LAYAR",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = Neo.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!ringkas) {
                Text(
                    "Remote Proyektor, Streaming & Live Android",
                    fontSize = d.mikro,
                    color = Neo.Dim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeoTag(
                        teks = if (terhubung > 0) "LIVE • TERHUBUNG $terhubung/$jumlah"
                        else "SIAGA • BELUM TERSAMBUNG",
                        warna = if (terhubung > 0) Neo.Cyan else Neo.Dim,
                        menyala = terhubung > 0
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "TV & PROYEKTOR",
                        fontSize = d.mikro,
                        color = Neo.Dim,
                        maxLines = 1
                    )
                }
            }
        }
        NeoButton(
            onClick = onKamera,
            modifier = Modifier.size(38.dp),
            icon = Icons.Rounded.Videocam,
            bulat = true,
            accent = Neo.Green,
            active = vm.cameraStreaming
        )
        Spacer(Modifier.width(6.dp))
        NeoButton(
            onClick = onTambah,
            modifier = Modifier.size(38.dp),
            icon = Icons.Rounded.Add,
            bulat = true,
            accent = Neo.Purple
        )
    }
}

/** Lencana status menyala (dipakai kepala remote & bilah bawah). */
@Composable
internal fun NeoTag(teks: String, warna: Color, menyala: Boolean) {
    NeoSurface(
        modifier = Modifier.height(18.dp),
        shape = CircleShape,
        accent = warna,
        glow = menyala
    ) {
        // Iterasi 96/97: lencana mengecil mengikuti isinya (dulu `fillMaxSize()`
        // membuat lencana "LIVE • TERHUBUNG 1/2" selebar kepala remote), tetapi
        // isinya tetap terpusat & memenuhi tinggi 18 dp (`penuhAtauPas`).
        Row(
            Modifier.penuhAtauPas(Alignment.Center).padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(warna))
            Spacer(Modifier.width(4.dp))
            Text(
                teks,
                fontSize = LocalNeoDimens.current.mikro,
                fontWeight = FontWeight.Bold,
                color = warna,
                maxLines = 1
            )
        }
    }
}

/** Tab layar: "Semua Layar", lalu satu tab per perangkat layar. */
@Composable
private fun TabLayar(vm: RemoteViewModel, onTambah: () -> Unit) {
    val d = LocalNeoDimens.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(d.gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeoPill(
            text = "Semua Layar",
            active = vm.semuaMode,
            accent = Neo.Cyan,
            onClick = { vm.pilihLayar(null) }
        )
        vm.layarList.forEachIndexed { urutan, layar ->
            NeoPill(
                text = "${urutan + 1}. ${layar.nama}",
                active = !vm.semuaMode && vm.activeId == layar.id,
                accent = if (layar.terhubung) Neo.Cyan else Neo.Dim,
                onClick = { vm.pilihLayar(layar.id) }
            )
        }
        if (vm.cameraStreaming) {
            NeoTag(teks = "LIVE KAMERA", warna = Neo.Red, menyala = true)
        }
        NeoButton(
            onClick = onTambah,
            modifier = Modifier.size(30.dp),
            icon = Icons.Rounded.Add,
            bulat = true,
            accent = Neo.Purple
        )
    }
}

/** Halaman "Semua Layar": matriks semua perangkat layar + kendali per layar. */
@Composable
private fun HalamanSemua(vm: RemoteViewModel, onTambah: () -> Unit, onAtur: () -> Unit) {
    val d = LocalNeoDimens.current
    val terhubung = vm.layarList.count { it.terhubung }

    NeoPanel(
        judul = "Matriks Multi-Layar" + if (terhubung > 0) " (Aktif)" else "",
        accent = Neo.Cyan,
        modifier = Modifier.fillMaxSize(),
        penjelasan = "Setiap kartu adalah satu perangkat layar yang dikendalikan dari HP " +
            "ini. Ketuk kartu untuk membuka kendali khusus layar tersebut, atau pakai " +
            "tombol kecil di kartu untuk memadamkan layar dan menyalakan kameranya.",
        contoh = listOf(
            "Acara besar: Layar 1 proyektor utama, Layar 2 TV selasar, Layar 3 layar panitia.",
            "Ketuk ikon daya di kartu untuk memadamkan satu layar tanpa mengganggu layar lain.",
            "Tombol di bawah mengatur semua layar sekaligus (sambung/putus)."
        ),
        trailing = {
            NeoTag(
                teks = "$terhubung/${vm.layarList.size} SIAP",
                warna = if (terhubung > 0) Neo.Cyan else Neo.Dim,
                menyala = terhubung > 0
            )
        }
    ) {
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(d.gap)
        ) {
            val kolom = if (duaPanelAktif(minWidth = 720.dp)) 3 else 2
            vm.layarList.chunked(kolom).forEach { baris ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(d.gap)
                ) {
                    baris.forEach { layar ->
                        KartuLayar(
                            vm = vm,
                            layar = layar,
                            modifier = Modifier.weight(1f),
                            onBuka = { vm.pilihLayar(layar.id) },
                            onAtur = onAtur
                        )
                    }
                    repeat(kolom - baris.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            NeoButton(
                onClick = onTambah,
                modifier = Modifier.fillMaxWidth().height(d.kotak),
                icon = Icons.Rounded.Add,
                label = "Tambah layar baru",
                accent = Neo.Purple
            )
            Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                NeoButton(
                    onClick = { vm.sambungSemua() },
                    modifier = Modifier.weight(1f).height(d.kotak),
                    icon = Icons.Rounded.Layers,
                    label = "Sambungkan semua",
                    accent = Neo.Cyan
                )
                NeoButton(
                    onClick = { vm.putuskanSemua() },
                    modifier = Modifier.weight(1f).height(d.kotak),
                    icon = Icons.Rounded.Close,
                    label = "Putuskan semua",
                    accent = Neo.Red
                )
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

/** Kartu satu layar di dalam matriks. */
@Composable
private fun KartuLayar(
    vm: RemoteViewModel,
    layar: LayarSession,
    modifier: Modifier = Modifier,
    onBuka: () -> Unit,
    onAtur: () -> Unit
) {
    val d = LocalNeoDimens.current
    val st = layar.state
    val hitam = st?.black == true

    NeoSurface(
        modifier = modifier.height(104.dp).clickable(onClick = onBuka),
        accent = if (hitam) Neo.Red else Neo.Cyan,
        glow = layar.terhubung
    ) {
        Column(Modifier.fillMaxSize().padding(d.pad)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Tv,
                    contentDescription = null,
                    tint = if (hitam) Neo.Red else if (layar.terhubung) Neo.Cyan else Neo.Dim,
                    modifier = Modifier.size(d.ikon)
                )
                Spacer(Modifier.width(5.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        layar.nama,
                        fontSize = (d.teks.value + 1).sp,
                        fontWeight = FontWeight.Bold,
                        color = Neo.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        layar.host.ifBlank { "Alamat belum diisi" },
                        fontSize = d.mikro,
                        color = Neo.Dim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                NeoTag(
                    teks = when {
                        layar.kodeSalah -> "KODE SALAH"
                        hitam -> "PADAM"
                        layar.terhubung -> "AKTIF"
                        layar.status == "connecting" -> "…"
                        else -> "PUTUS"
                    },
                    warna = when {
                        layar.kodeSalah -> Neo.Red
                        hitam -> Neo.Red
                        layar.terhubung -> Neo.Green
                        else -> Neo.Dim
                    },
                    menyala = layar.terhubung && !hitam
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                layar.ringkas(),
                fontSize = d.mikro,
                color = Neo.Dim,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoButton(
                    onClick = {
                        vm.sendKe(
                            layar.id,
                            RemoteCommand(
                                cmd = RemoteCommands.BLACK,
                                value = if (hitam) 0 else 1
                            )
                        )
                    },
                    modifier = Modifier.size(28.dp),
                    icon = Icons.Rounded.PowerSettingsNew,
                    bulat = true,
                    accent = Neo.Red,
                    active = hitam
                )
                NeoButton(
                    onClick = { vm.setKameraLayar(layar.id, st?.camera != true) },
                    modifier = Modifier.size(28.dp),
                    icon = Icons.Rounded.Videocam,
                    bulat = true,
                    accent = Neo.Green,
                    active = st?.camera == true
                )
                Spacer(Modifier.weight(1f))
                NeoPill(
                    text = when {
                        layar.host.isBlank() -> "Isi alamat"
                        layar.kodeSalah -> "Perbaiki kode"
                        layar.terhubung -> "Buka"
                        else -> "Sambung"
                    },
                    accent = if (layar.kodeSalah) Neo.Red else Neo.Cyan,
                    active = false,
                    onClick = {
                        when {
                            // Alamat/kode belum benar: jangan diam saja, buka isiannya.
                            layar.host.isBlank() || layar.kodeSalah -> onAtur()
                            layar.terhubung -> vm.pilihLayar(layar.id)
                            else -> vm.sambung(layar.id)
                        }
                    }
                )
            }
        }
    }
}

/** Halaman satu layar: daya, navigasi, live & audio, fungsi cepat. */
@Composable
private fun HalamanLayar(
    vm: RemoteViewModel,
    layar: LayarSession,
    tampilPanelKanan: Boolean,
    onTogglePanelKanan: () -> Unit,
    onKamera: () -> Unit,
    onInfo: () -> Unit,
    onDarurat: () -> Unit,
    onPengaturan: () -> Unit,
    onPermainan: () -> Unit,
    onKeluar: () -> Unit,
    onSlide: () -> Unit = {}
) {
    val d = LocalNeoDimens.current

    // Iterasi 62: di lanskap lebar (HP dimiringkan / tablet) layar ini dipecah
    // menjadi DUA panel: panel kiri = tombol arah (paling sering ditekan, selalu
    // terlihat), panel kanan = kartu kendali lain yang bisa digeser ke samping.
    // Tujuannya menghapus gulir bolak-balik saat acara berlangsung.
    if (duaPanelAktif(minWidth = 720.dp)) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(d.gap)
        ) {
            BarisStatusLayar(vm = vm, layar = layar, onPengaturan = onPengaturan)
            LegendaArah(layar.nama)
            Box(Modifier.fillMaxWidth().weight(1f)) {
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(d.gap)
            ) {
                PanelNavigasi(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier
                        .weight(if (tampilPanelKanan) 0.42f else 1f)
                        .fillMaxHeight()
                )
                if (tampilPanelKanan) Column(
                    Modifier.weight(0.58f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Kendali lain — geser ke samping →",
                            fontSize = d.mikro,
                            color = Neo.Dim,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 2.dp).weight(1f)
                        )
                        // Iterasi 65: sembunyikan panel kanan agar panel navigasi
                        // memakai seluruh lebar (mis. saat acara berjalan).
                        TombolSembunyikanPanel(
                            onClick = onTogglePanelKanan,
                            deskripsi = "Sembunyikan kendali lain"
                        )
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(d.gap)
                    ) {
                        PanelDaya(
                            vm = vm,
                            layar = layar,
                            modifier = Modifier.width(300.dp).fillMaxHeight(),
                            onKamera = onKamera,
                            onInfo = onInfo
                        )
                        PanelLive(
                            vm = vm,
                            layar = layar,
                            modifier = Modifier.width(330.dp).fillMaxHeight(),
                            onDarurat = onDarurat,
                            onInfo = onInfo,
                            onPermainan = onPermainan,
                            onVote = { onPermainan() }
                        )
                        PanelCepat(
                            vm = vm,
                            layar = layar,
                            modifier = Modifier.width(310.dp).fillMaxHeight(),
                            onPengaturan = onPengaturan,
                            onKeluar = onKeluar,
                            onSlide = onSlide
                        )
                    }
                }
            }
            if (!tampilPanelKanan) {
                PilTampilkanPanel(
                    teks = "Kendali lain",
                    onClick = onTogglePanelKanan,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(d.gap)
                )
            }
            }
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Iterasi 97 — "harus bisa menyesuaikan diri di layar kecil".
        //
        // Di HP 360 dp, dua panel berdampingan hanya menyisakan ±150 dp per
        // panel: label terpotong ("Kamera I…"), ikon berdesakan, dan tombol
        // arah saling menimpa. Di bawah 400 dp panel ditumpuk selebar layar
        // dan halaman bisa digulir; di atasnya tetap berdampingan.
        val sempit = maxWidth < 400.dp
        if (sempit) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(d.gap)
            ) {
                BarisStatusLayar(vm = vm, layar = layar, onPengaturan = onPengaturan)
                LegendaArah(layar.nama)
                PanelDaya(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier.fillMaxWidth().height(212.dp),
                    onKamera = onKamera,
                    onInfo = onInfo
                )
                PanelNavigasi(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier.fillMaxWidth().height(252.dp)
                )
                PanelLive(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier.fillMaxWidth().height(268.dp),
                    onDarurat = onDarurat,
                    onInfo = onInfo,
                    onPermainan = onPermainan,
                    onVote = { onPermainan() }
                )
                PanelCepat(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier.fillMaxWidth().height(152.dp),
                    onPengaturan = onPengaturan,
                    onKeluar = onKeluar,
                    onSlide = onSlide
                )
                Spacer(Modifier.height(6.dp))
            }
        } else {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(d.gap)
            ) {
                BarisStatusLayar(vm = vm, layar = layar, onPengaturan = onPengaturan)
                LegendaArah(layar.nama)
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(d.gap)
                ) {
                    PanelDaya(
                        vm = vm,
                        layar = layar,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onKamera = onKamera,
                        onInfo = onInfo
                    )
                    PanelNavigasi(
                        vm = vm,
                        layar = layar,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
                PanelLive(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier.weight(1.1f).fillMaxWidth(),
                    onDarurat = onDarurat,
                    onInfo = onInfo,
                    onPermainan = onPermainan,
                    onVote = { onPermainan() }
                )
                PanelCepat(
                    vm = vm,
                    layar = layar,
                    modifier = Modifier.weight(0.75f).fillMaxWidth(),
                    onPengaturan = onPengaturan,
                    onKeluar = onKeluar,
                    onSlide = onSlide
                )
            }
        }
    }
}

/**
 * Legenda arah (Iterasi 85).
 *
 * Permintaan lapangan: "semua tombol remote harus jelas arahnya". Satu baris ini
 * menjawab tiga pertanyaan sekaligus: perintah dikirim ke layar mana (▸), apakah
 * layar menjawab (✓), dan dari mana data di panel berasal (←).
 */
@Composable
private fun LegendaArah(namaLayar: String) {
    val d = LocalNeoDimens.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "▸ tombol ke $namaLayar",
            fontSize = d.mikro,
            color = Neo.Cyan,
            maxLines = 1,
            fontWeight = FontWeight.Bold
        )
        Text("·", fontSize = d.mikro, color = Neo.Dim)
        Text("✓ jawaban layar", fontSize = d.mikro, color = Neo.Green, maxLines = 1)
        Text("·", fontSize = d.mikro, color = Neo.Dim)
        Text("← data dari layar", fontSize = d.mikro, color = Neo.Dim, maxLines = 1)
    }
}

/** Strip status layar: nama, slide saat ini, dan penanda keadaan. */
@Composable
private fun BarisStatusLayar(
    vm: RemoteViewModel,
    layar: LayarSession,
    onPengaturan: () -> Unit
) {
    val d = LocalNeoDimens.current
    val st = layar.state
    NeoSurface(
        modifier = Modifier.fillMaxWidth().height(46.dp),
        accent = if (layar.terhubung) Neo.Cyan else Neo.Dim,
        glow = layar.terhubung
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    layar.nama + " · " + (layar.host.ifBlank { "alamat belum diisi" }),
                    fontSize = (d.teks.value + 1).sp,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    layar.ringkas(),
                    fontSize = d.mikro,
                    color = Neo.Dim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (layar.kodeSalah) {
                NeoTag("KODE SALAH", Neo.Red, true)
                Spacer(Modifier.width(4.dp))
            }
            if (st?.black == true) {
                NeoTag("PADAM", Neo.Red, true)
                Spacer(Modifier.width(4.dp))
            }
            if (st?.cameraFeed == true) {
                NeoTag("KAMERA", Neo.Green, true)
                Spacer(Modifier.width(4.dp))
            }
            if (st?.practice == true) {
                NeoTag("LATIHAN", Neo.Amber, true)
                Spacer(Modifier.width(4.dp))
            }
            if (st?.emergency?.isNotBlank() == true) {
                NeoTag("DARURAT", Neo.Red, true)
                Spacer(Modifier.width(4.dp))
            }
            NeoButton(
                onClick = onPengaturan,
                modifier = Modifier.size(32.dp),
                icon = Icons.Rounded.Settings,
                bulat = true,
                accent = Neo.Amber
            )
            Spacer(Modifier.width(4.dp))
            NeoButton(
                onClick = { if (layar.terhubung) vm.putuskan(layar.id) else vm.sambung(layar.id) },
                modifier = Modifier.size(32.dp),
                icon = if (layar.terhubung) Icons.Rounded.Close else Icons.Rounded.Layers,
                bulat = true,
                accent = if (layar.terhubung) Neo.Red else Neo.Cyan
            )
        }
    }
}

/** Panel "Daya & Sumber Input": daya layar + pilihan lapisan yang tampil. */
@Composable
private fun PanelDaya(
    vm: RemoteViewModel,
    layar: LayarSession,
    modifier: Modifier = Modifier,
    onKamera: () -> Unit,
    onInfo: () -> Unit
) {
    val d = LocalNeoDimens.current
    val st = layar.state
    val hitam = st?.black == true
    val kameraLayar = st?.camera == true
    val kameraHp = st?.cameraFeed == true
    val infoTampil = (st?.overlay ?: "").isNotBlank()
    val timerTampil = st?.timerRunning == true || (st?.timerMillis ?: 0) > 0

    NeoPanel(
        judul = "Daya & Sumber Input",
        accent = Neo.Red,
        modifier = modifier,
        penjelasan = "Tombol daya memadamkan tayangan di layar ini saja (slide tetap " +
            "tersimpan). Empat kapsul di bawah menyalakan/mematikan lapisan yang tampil " +
            "di layar: kamera HP layar, kamera HP operator, kartu info, dan timer.",
        contoh = listOf(
            "Saat penceramah naik, nyalakan kamera layar tanpa memadamkan slide.",
            "Sebelum acara dimulai, matikan daya tayangan agar layar tidak menampilkan slide pembuka.",
            "Kapsul menyala berwarna cyan = lapisan itu sedang tampil di TV."
        )
    ) {
        Column(
            Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeoButton(
                    onClick = {
                        vm.sendKe(
                            layar.id,
                            RemoteCommand(
                                cmd = RemoteCommands.BLACK,
                                value = if (hitam) 0 else 1
                            )
                        )
                    },
                    modifier = Modifier.size(d.kotak),
                    icon = Icons.Rounded.PowerSettingsNew,
                    bulat = true,
                    accent = Neo.Red,
                    active = hitam
                )
                Spacer(Modifier.width(d.gap))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (hitam) "DAYA PADAM" else "DAYA HIDUP",
                        fontSize = (d.teks.value + 1).sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hitam) Neo.Red else Neo.Green,
                        maxLines = 1
                    )
                    Text(
                        if (hitam) "Layar hitam, acara tetap aman" else "Tayangan tampil normal",
                        fontSize = d.mikro,
                        color = Neo.Dim,
                        maxLines = 2
                    )
                }
            }
            // Iterasi 96: kapsul mengecil mengikuti teksnya, sisa lebar dipakai
            // kapsul kedua bila perlu. Dulu keduanya dipatok `weight(1f)` pada
            // panel selebar 170 dp, sehingga labelnya terpotong ("Kamera I…").
            Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                NeoPill(
                    text = "Kamera layar",
                    accent = Neo.Green,
                    active = kameraLayar,
                    onClick = { vm.setKameraLayar(layar.id, !kameraLayar) }
                )
                NeoPill(
                    text = "Kamera HP ›",
                    modifier = Modifier.weight(1f, fill = false),
                    accent = Neo.Green,
                    active = kameraHp,
                    onClick = onKamera
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                NeoPill(
                    text = "Info/iklan",
                    accent = Neo.Cyan,
                    active = infoTampil,
                    onClick = {
                        // Sudah tampil → sembunyikan; belum → buka isian kartu info.
                        if (infoTampil) {
                            vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.OVERLAY_HIDE))
                        } else {
                            onInfo()
                        }
                    }
                )
                NeoPill(
                    text = "Timer",
                    modifier = Modifier.weight(1f, fill = false),
                    accent = Neo.Amber,
                    active = timerTampil,
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.TIMER_SHOW)) }
                )
            }
        }
    }
}

/** Panel "Navigasi & Menu": tombol arah, tombol OK, dan tiga tombol samping. */
@Composable
private fun PanelNavigasi(
    vm: RemoteViewModel,
    layar: LayarSession,
    modifier: Modifier = Modifier
) {
    val d = LocalNeoDimens.current
    val st = layar.state
    val auto = st?.auto == true
    val ukuran = d.kotak * 0.66f

    NeoPanel(
        judul = "Navigasi & Menu",
        accent = Neo.Cyan,
        modifier = modifier,
        penjelasan = "Tombol arah memindahkan slide di layar: atas = slide pembuka, " +
            "kiri/kanan = slide sebelum/berikutnya, bawah = scene berikutnya. Tombol " +
            "tengah (OK) memutar atau menjeda slide otomatis.",
        contoh = listOf(
            "Penceramah minta kembali ke slide judul: tekan tombol atas.",
            "Acara jeda: tekan OK supaya slide otomatis berhenti, tekan lagi untuk lanjut.",
            "Bergerak ke sesi berikutnya: tekan tombol bawah (scene berikutnya)."
        )
    ) {
        Column(
            Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NeoButton(
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.JUMP, value = 0)) },
                modifier = Modifier.size(ukuran),
                icon = Icons.Rounded.KeyboardArrowUp,
                bulat = true,
                accent = Neo.Cyan,
                label = "Pembuka"
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoButton(
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.PREV)) },
                    modifier = Modifier.size(ukuran),
                    icon = Icons.Rounded.KeyboardArrowLeft,
                    bulat = true,
                    accent = Neo.Cyan
                )
                NeoButton(
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.AUTO)) },
                    modifier = Modifier.size(ukuran),
                    icon = if (auto) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    bulat = true,
                    accent = Neo.Amber,
                    active = auto,
                    label = "OK"
                )
                NeoButton(
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.NEXT)) },
                    modifier = Modifier.size(ukuran),
                    icon = Icons.Rounded.KeyboardArrowRight,
                    bulat = true,
                    accent = Neo.Cyan
                )
            }
            NeoButton(
                onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.SCENE_NEXT)) },
                modifier = Modifier.size(ukuran),
                icon = Icons.Rounded.KeyboardArrowDown,
                bulat = true,
                accent = Neo.Cyan,
                label = "Scene"
            )
            // Iterasi 97: tiga kapsul memakai sisa lebar secara wajar
            // (`fill = false`) supaya "Daftar" tidak terpotong di layar sempit.
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NeoPill(
                    text = "Beranda",
                    modifier = Modifier.weight(1f, fill = false),
                    accent = Neo.Cyan,
                    onClick = {
                        vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.JUMP, value = 0))
                    }
                )
                NeoPill(
                    text = "Jam",
                    modifier = Modifier.weight(1f, fill = false),
                    accent = Neo.Cyan,
                    active = st?.clock == true,
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.CLOCK)) }
                )
                NeoPill(
                    text = "Daftar",
                    modifier = Modifier.weight(1f, fill = false),
                    accent = Neo.Cyan,
                    active = st?.filmstrip == true,
                    onClick = {
                        vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.FILMSTRIP))
                    }
                )
            }
        }
    }
}

/** Panel "Kontrol Live & Audio": sakelar lapisan langsung + volume + darurat. */
@Composable
private fun PanelLive(
    vm: RemoteViewModel,
    layar: LayarSession,
    modifier: Modifier = Modifier,
    onDarurat: () -> Unit,
    onInfo: () -> Unit,
    onPermainan: () -> Unit,
    onVote: () -> Unit
) {
    val d = LocalNeoDimens.current
    val st = layar.state
    val auto = st?.auto == true
    val teks = st?.running == true
    val jam = st?.clock == true
    val daftar = st?.filmstrip == true
    val layoutNow = st?.slides?.getOrNull(st.index)?.layout ?: ""
    val adaPermainan = layoutNow == SlideLayout.SCOREBOARD ||
        layoutNow == SlideLayout.WHEEL || layoutNow == SlideLayout.VOTE
    val darurat = st?.emergency?.isNotBlank() == true
    val volume = st?.volume ?: -1
    val bisu = st?.muted == true
    var geser by remember(layar.id) { mutableStateOf<Float?>(null) }

    NeoPanel(
        judul = "Kontrol Live & Audio",
        accent = Neo.Red,
        modifier = modifier,
        penjelasan = "Setiap tombol mengirim perintah ke layar ini (▸) dan layar menjawab ✓. " +
            "Sakelar di sini berlaku saat acara berjalan: teks berjalan, jam, daftar slide, " +
            "putar otomatis, ikuti agenda, putar/jeda video, dan mode latihan. Tombol merah " +
            "besar membuka pesan darurat yang menutup seluruh layar.",
        contoh = listOf(
            "Pengumuman mendadak: tekan tombol merah, tulis pesan, tampilkan.",
            "Suara terlalu keras di masjid: geser volume ke 40% atau tekan tombol bisu.",
            "Agenda: menyalakan/mematikan pindah slide otomatis mengikuti jadwal.",
            "Video: sama dengan mengetuk gambar video di HP layar (jeda/putar lagi).",
            "Latihan: layar berlatih tanpa menyimpan data acara — aman untuk gladi bersih.",
            "Saat slide papan skor/undian/voting aktif, tombol Main menyala ungu."
        )
    ) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(d.gap)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.SpaceEvenly) {
                Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                    NeoPill(
                        text = "Auto",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Amber,
                        active = auto,
                        onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.AUTO)) }
                    )
                    NeoPill(
                        text = "Teks",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Green,
                        active = teks,
                        onClick = {
                            vm.sendKe(
                                layar.id,
                                RemoteCommand(
                                    cmd = RemoteCommands.RUNNING,
                                    value = if (teks) 0 else 1
                                )
                            )
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                    NeoPill(
                        text = "Jam",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        active = jam,
                        onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.CLOCK)) }
                    )
                    NeoPill(
                        text = "Daftar",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        active = daftar,
                        onClick = {
                            vm.sendKe(
                                layar.id,
                                RemoteCommand(
                                    cmd = RemoteCommands.FILMSTRIP,
                                    value = if (daftar) 0 else 1
                                )
                            )
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                    NeoPill(
                        text = "Info",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        onClick = onInfo
                    )
                    NeoPill(
                        text = if (layoutNow == SlideLayout.VOTE) "Voting" else "Main",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Purple,
                        active = adaPermainan,
                        onClick = {
                            if (layoutNow == SlideLayout.VOTE) {
                                onVote()
                            } else {
                                onPermainan()
                            }
                        }
                    )
                }
                // Iterasi 85 — tombol yang dulu hanya ada di HP layar:
                // ikuti agenda, putar/jeda video slide, dan mode latihan.
                Row(horizontalArrangement = Arrangement.spacedBy(d.gap)) {
                    NeoPill(
                        text = "Agenda",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Green,
                        active = st?.autoFollow == true,
                        onClick = {
                            vm.sendKe(
                                layar.id,
                                RemoteCommand(
                                    cmd = RemoteCommands.AUTO_FOLLOW,
                                    value = if (st?.autoFollow == true) 0 else 1
                                )
                            )
                        }
                    )
                    NeoPill(
                        text = "Video",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Cyan,
                        onClick = {
                            vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.MEDIA_TOGGLE))
                        }
                    )
                    NeoPill(
                        text = "Latihan",
                        modifier = Modifier.weight(1f),
                        accent = Neo.Amber,
                        active = st?.practice == true,
                        onClick = {
                            vm.sendKe(
                                layar.id,
                                RemoteCommand(
                                    cmd = RemoteCommands.PRACTICE,
                                    value = if (st?.practice == true) 0 else 1
                                )
                            )
                        }
                    )
                }
            }
            NeoButton(
                onClick = onDarurat,
                modifier = Modifier.width(d.kotak + 6.dp).fillMaxHeight(),
                icon = Icons.Rounded.Campaign,
                label = "Darurat",
                accent = Neo.Red,
                active = darurat
            )
        }
        Spacer(Modifier.height(d.gap))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(d.gap)
        ) {
            NeoButton(
                onClick = {
                    vm.sendKe(
                        layar.id,
                        RemoteCommand(
                            cmd = RemoteCommands.AUDIO_MUTE,
                            value = if (bisu) 0 else 1
                        )
                    )
                },
                modifier = Modifier.size(28.dp),
                icon = if (bisu) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                bulat = true,
                accent = Neo.Amber,
                active = bisu
            )
            Slider(
                value = geser ?: if (volume in 0..100) volume / 100f else 0.5f,
                onValueChange = { geser = it },
                onValueChangeFinished = {
                    val target = ((geser ?: 0.5f) * 100).toInt()
                    vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.VOLUME_SET, value = target))
                    geser = null
                },
                modifier = Modifier.weight(1f)
            )
            Text(
                if (volume in 0..100) "$volume%" else "—",
                fontSize = d.mikro,
                color = Neo.Dim,
                maxLines = 1
            )
        }
    }
}

/** Panel "Fungsi Cepat": aksi satu ketuk yang sering dipakai saat acara. */
@Composable
private fun PanelCepat(
    vm: RemoteViewModel,
    layar: LayarSession,
    modifier: Modifier = Modifier,
    onPengaturan: () -> Unit,
    onKeluar: () -> Unit,
    onSlide: () -> Unit = {}
) {
    val d = LocalNeoDimens.current
    val st = layar.state
    val hitam = st?.black == true
    NeoPanel(
        judul = "Fungsi Cepat",
        accent = Neo.Amber,
        modifier = modifier,
        penjelasan = "Enam tombol yang paling sering ditekan operator. Semuanya hanya " +
            "berlaku pada layar yang sedang dibuka.",
        contoh = listOf(
            "Layar Hitam: menutup tayangan sekejap saat ada gangguan teknis.",
            "Sinkron: meminta data terbaru dari layar bila angka di remote tertinggal.",
            "Keluar: menutup layar presentasi di perangkat TV (dengan konfirmasi)."
        )
    ) {
        // Iterasi 97: enam tombol dalam satu baris menyisakan ±46 dp per tombol
        // di layar 360 dp — label terpotong dan ikon berdesakan. Sekarang 3 × 2
        // dengan lebar sama, sehingga ikon & label pas di tengah.
        Column(
            Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(d.gap)
        ) {
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(d.gap)
            ) {
                NeoButton(
                    onClick = {
                        vm.sendKe(
                            layar.id,
                            RemoteCommand(cmd = RemoteCommands.BLACK, value = if (hitam) 0 else 1)
                        )
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Rounded.DarkMode,
                    label = "Hitam",
                    accent = Neo.Red,
                    active = hitam
                )
                NeoButton(
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.OVERLAY_HIDE)) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Rounded.Campaign,
                    label = "Tutup info",
                    accent = Neo.Cyan
                )
                NeoButton(
                    onClick = { vm.sendKe(layar.id, RemoteCommand(cmd = RemoteCommands.GET_STATE)) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Rounded.Refresh,
                    label = "Sinkron",
                    accent = Neo.Cyan
                )
            }
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(d.gap)
            ) {
                // Iterasi 97: dulu tombol ini hanya "kembali ke slide 1".
                // Sekarang membuka daftar slide untuk lompat langsung ke mana pun
                // (fungsi yang belum ada di remote sebelumnya).
                NeoButton(
                    onClick = onSlide,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Rounded.Layers,
                    label = "Slide",
                    accent = Neo.Cyan
                )
                NeoButton(
                    onClick = { onPengaturan() },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Rounded.Settings,
                    label = "Atur",
                    accent = Neo.Amber
                )
                NeoButton(
                    onClick = onKeluar,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = Icons.Rounded.Close,
                    label = "Keluar",
                    accent = Neo.Red
                )
            }
        }
    }
}

/** Bilah bawah: jam, jumlah layar terhubung, dan status kamera/LIVE. */
@Composable
private fun BilahBawah(vm: RemoteViewModel) {
    val d = LocalNeoDimens.current
    var jam by remember { mutableStateOf(jamSekarang()) }
    LaunchedEffect(Unit) {
        while (true) {
            jam = jamSekarang()
            delay(20000)
        }
    }
    val terhubung = vm.layarList.count { it.terhubung }
    val total = vm.layarList.size

    Row(
        Modifier.fillMaxWidth().height(26.dp).padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.Rounded.Schedule,
            contentDescription = null,
            tint = Neo.Dim,
            modifier = Modifier.size(12.dp)
        )
        Text(jam, fontSize = (d.mikro.value + 1).sp, color = Neo.Text, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        // Iterasi 96: tiap keterangan memakai sisa lebar secara wajar
        // (`fill = false`), jadi tidak ada lagi tulisan yang tertimpa lencana.
        NeoDot(
            "$terhubung/$total layar",
            if (terhubung > 0) Neo.Cyan else Neo.Dim,
            Modifier.weight(1f, fill = false)
        )
        NeoDot(
            if (vm.cameraStreaming) "Kamera ${vm.cameraFps} fps" else "Kamera mati",
            if (vm.cameraStreaming) Neo.Green else Neo.Dim,
            Modifier.weight(1f, fill = false)
        )
        NeoTag(
            teks = if (vm.cameraStreaming) "LIVE" else "SIAGA",
            warna = if (vm.cameraStreaming) Neo.Red else Neo.Dim,
            menyala = vm.cameraStreaming
        )
    }
}

private fun jamSekarang(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

/**
 * Banner keadaan sambungan: satu baris yang selalu memberi tahu operator apakah
 * tombol-tombol di bawahnya benar-benar akan sampai ke layar.
 *
 * Sebelumnya operator hanya melihat panel yang penuh angka bawaan walau layar
 * belum pernah menjawab — itulah kesan "data palsu" pada isu #12.
 */
@Composable
private fun BannerSambungan(
    vm: RemoteViewModel,
    layar: LayarSession,
    onSambung: () -> Unit,
    onDiagnosa: () -> Unit
) {
    val d = LocalNeoDimens.current
    // Iterasi 83: warna & kalimat dihitung di PapanSambungan (murni, teruji).
    // Banner tidak boleh lagi menulis "layar menjawab" hanya karena soket hidup:
    // data yang basi atau perintah yang gagal terkirim harus terlihat.
    val papan = layar.pesanStatus()
    val warna = when (papan.tingkat) {
        com.tanwir.studio.remote.TingkatSambungan.AMAN -> Neo.Green
        com.tanwir.studio.remote.TingkatSambungan.TUNGGU -> Neo.Amber
        else -> Neo.Red
    }
    val pesan = papan.teks
    NeoSurface(
        modifier = Modifier.fillMaxWidth().height(34.dp).padding(top = 2.dp),
        accent = warna,
        glow = papan.aman && layar.segar
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeoDot(pesan, warna, Modifier.weight(1f))
            NeoButton(
                onClick = onSambung,
                modifier = Modifier.size(26.dp),
                icon = Icons.Rounded.Refresh,
                bulat = true,
                accent = Neo.Cyan
            )
            Spacer(Modifier.width(4.dp))
            NeoButton(
                onClick = onDiagnosa,
                modifier = Modifier.size(26.dp),
                icon = Icons.Rounded.Tv,
                bulat = true,
                accent = Neo.Amber
            )
        }
    }
}

/**
 * Lembar diagnosa kendali: semua yang dibutuhkan untuk menjawab "kenapa tombol
 * saya tidak bekerja" tanpa istilah teknis berlebihan, plus tombol salin agar
 * laporan ke pengembang bisa disertakan apa adanya.
 */
@Composable
private fun LembarDiagnosa(
    vm: RemoteViewModel,
    layar: LayarSession?,
    onTutup: () -> Unit
) {
    val context = LocalContext.current
    // Iterasi 84: isi diagnosa disusun di satu tempat (DiagnosaRemote) supaya
    // tombol Salin dan tombol Kirim laporan menghasilkan teks yang sama persis.
    val isi = vm.isiDiagnosa(layar)
    val baris = listOf(
        "Operator" to isi.operator.ifBlank { "(belum diisi)" },
        "Layar" to isi.namaLayar.ifBlank { "belum dipilih" },
        "Alamat" to isi.alamat.ifBlank { "(kosong)" },
        "Port" to isi.port.toString(),
        "Keadaan" to isi.keadaan,
        "Sesi layar" to (isi.sesiLayar.ifBlank { "(belum ada)" } +
            (if (isi.sesiBerganti) " · berganti" else "")),
        "Perintah terakhir" to isi.perintahTerakhir.ifBlank { "(belum ada)" },
        "Jawaban layar" to isi.jawabanLayar,
        "Data slide" to isi.dataSlide,
        "Arah data" to isi.hitungan.ifBlank { "(belum ada kegiatan)" }
    )
    val jejak = isi.jejak
    val saran = vm.saranDiagnosa(layar)

    LembarRemote("Diagnosa kendali", Neo.Cyan, onTutup) {
        BarisKeterangan(
            judul = "Apa ini?",
            penjelasan = "Ringkasan dua arah sambungan: perintah yang dikirim HP ini ke layar (→) " +
                "dan data yang dikirim layar ke HP ini (←). Kalau ada tombol yang tidak bekerja, " +
                "jejak ini menunjukkan arah mana yang putus — bisa disalin atau dikirim langsung " +
                "sebagai laporan.",
            contoh = listOf(
                "\"→ Putar otomatis\" tanpa \"✓ dijawab\" = perintah terkirim, layar belum menjawab.",
                "\"! tidak terkirim\" = sambungan menulis sudah mati; tekan Sambung ulang.",
                "\"Kode pairing salah\" = kode 6 digit di layar berbeda; pindai QR layar lagi.",
                "Sesi layar berganti = aplikasi layar dibuka ulang; sambungan lama sudah tuli."
            )
        )
        baris.forEach { (kunci, nilai) ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(kunci, fontSize = 11.sp, color = Neo.Dim, modifier = Modifier.weight(1f))
                Text(nilai, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Neo.Text)
            }
        }
        Spacer(Modifier.height(4.dp))
        NeoDot(saran, Neo.Amber)
        Spacer(Modifier.height(6.dp))
        NeoSheetTitle("Jejak terakhir")
        if (jejak.isEmpty()) {
            NeoDot("Belum ada jejak", Neo.Dim)
        } else {
            jejak.takeLast(14).forEach { t ->
                Text("• $t", fontSize = 9.sp, color = Neo.Dim)
            }
        }
        if (vm.laporanStatus.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            NeoDot(vm.laporanStatus, if (vm.laporanBusy) Neo.Amber else Neo.Green)
        }
        Spacer(Modifier.height(6.dp))
        // Baris pertama: laporan. Baris kedua: tindakan cepat di tempat.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoPill(
                text = if (vm.laporanBusy) "Mengirim…" else "Kirim laporan",
                accent = Neo.Green,
                onClick = { if (!vm.laporanBusy) vm.laporkanDiagnosa(layar) }
            )
            NeoPill(
                text = "Salin",
                accent = Neo.Cyan,
                onClick = {
                    runCatching {
                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                        cm.setPrimaryClip(
                            android.content.ClipData.newPlainText("diagnosa", vm.teksDiagnosa(layar))
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoPill(
                text = "Uji koneksi",
                accent = Neo.Green,
                onClick = { layar?.let { vm.sendKe(it.id, RemoteCommand(cmd = RemoteCommands.GET_STATE)) } }
            )
            NeoPill(
                text = "Sambung ulang",
                accent = Neo.Amber,
                onClick = { layar?.let { vm.sambung(it.id) } }
            )
        }
    }
}
