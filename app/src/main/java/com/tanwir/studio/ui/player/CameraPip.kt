package com.tanwir.studio.ui.player

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.domain.ModeStream
import com.tanwir.studio.domain.KameraJendela
import com.tanwir.studio.domain.SudutLayar
import com.tanwir.studio.domain.TataLetakLive
import com.tanwir.studio.data.local.entity.AgendaStatus
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Jendela kecil berisi gambar KAMERA (penceramah/pembicara) di atas slide,
 * sehingga jamaah tetap melihat orang yang sedang berbicara sementara slide
 * dan kartu info/iklan tetap tampil.
 *
 * Catatan penting:
 * - Hanya dirender di perangkat layar (HP 1); kamera perangkat operator tidak
 *   dikirim ke TV karena akan butuh streaming video antar-perangkat.
 * - Semua langkah kamera dibungkus `runCatching`: bila kamera tidak ada, sedang
 *   dipakai aplikasi lain, atau izin ditolak, tayangan slide TIDAK terganggu —
 *   hanya jendela kecil ini yang tidak muncul (atau menampilkan petunjuk).
 */
@Composable
fun CameraPipOverlay(vm: PlayerViewModel) {
    if (!vm.cameraVisible) return
    if (vm.blackScreen || vm.emergencyText != null) return

    val context = LocalContext.current
    val izinAda = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Ukuran mengikuti layar: jangan sampai jendela keluar bingkai pada HP
        // sempit atau menutupi seluruh slide di mode mendatar.
        val lebar = (maxWidth * 0.34f).coerceIn(150.dp, 300.dp)
        val tinggi = lebar * 0.66f
        val ruangBawah = if (vm.overlayPosition == OverlayPosition.BAWAH) {
            (maxHeight * 0.28f).coerceAtMost(200.dp)
        } else {
            0.dp
        }
        // Nama penceramah diambil dari butir agenda yang sedang berjalan, dengan
        // cadangan nama acara — inilah "pelat nama" gaya siaran (Iterasi 80).
        val agenda by vm.agenda.collectAsStateWithLifecycle()
        val acara by vm.event.collectAsStateWithLifecycle()
        val sedang = agenda.firstOrNull { it.status == AgendaStatus.ACTIVE }
        val namaPenceramah = sedang?.officer?.takeIf { it.isNotBlank() }
            ?: sedang?.title?.takeIf { it.isNotBlank() }
        val keterangan = sedang?.title?.takeIf { it.isNotBlank() && it != namaPenceramah }
            ?: acara?.name.orEmpty()

        // Iterasi 82 — "penempatan jangan tercampur aduk": sudut jendela kamera
        // HP layar dipilih otomatis dari sudut yang belum dipakai jendela lain
        // (siaran nobar / kamera HP operator).
        val dipakai = buildSet {
            if (vm.streamAktif && vm.streamMode.uppercase() == ModeStream.JENDELA) {
                add(vm.streamCorner)
            }
            if (vm.remoteCameraFrames.isNotEmpty()) {
                add(vm.remoteCameraCorner)
                if (vm.remoteCameraFrames.size >= 2) add(SudutLayar.seberang(vm.remoteCameraCorner))
            }
        }
        val sudutKamera = TataLetakLive.sudutBebas(dipakai, SudutLayar.KANAN_BAWAH)
        val susunan = when (sudutKamera) {
            SudutLayar.KANAN_ATAS -> Alignment.TopEnd
            SudutLayar.KIRI_ATAS -> Alignment.TopStart
            SudutLayar.KANAN_BAWAH -> Alignment.BottomEnd
            else -> Alignment.BottomStart
        }

        Box(
            modifier = Modifier
                .align(susunan)
                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp + ruangBawah)
                .width(lebar)
                .height(tinggi)
                .clip(RoundedCornerShape(vm.bingkai.sudutDp.dp))
                .background(Color(0xF20B1D3A))
        ) {
            if (!izinAda) {
                Text(
                    "Izinkan kamera\nuntuk menampilkan\npenceramah",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            } else {
                CameraPreview(
                    useFrontCamera = vm.cameraFront,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            // Bingkai siaran sesuai paket pilihan pengguna (Iterasi 81), termasuk
            // bingkai unggahan sendiri. Penanda LIVE ikut di dalam bingkai.
            BingkaiKamera(bingkai = vm.bingkai)

            val namaPelat = (vm.plateNama ?: namaPenceramah).orEmpty()
            val jabatanPelat = (vm.plateJabatan ?: keterangan).orEmpty()
            if (namaPelat.isNotBlank() || jabatanPelat.isNotBlank()) {
                BingkaiPelat(
                    bingkai = vm.bingkai,
                    nama = namaPelat,
                    jabatan = jabatanPelat,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
            }
        }
    }
}

/**
 * Jendela kamera yang dikirim HP 2 (operator) ke perangkat layar. Gambar datang
 * sebagai JPEG base64 lewat sambungan Remote, jadi tidak butuh internet.
 *
 * Iterasi 57 — dirapikan (keluhan "bagian kamera tidak rapih"):
 *  - ukuran jendela sekarang dihitung dari lebar layar (S/M/L = 34 %/46 %/62 %),
 *    jadi tidak pernah melewati tepi layar pada HP sempit maupun proyektor,
 *  - tinggi mengikuti rasio 16:10 agar gambar tidak gepeng,
 *  - jarak tepi seragam 14 dp dan tidak lagi memakai 250 dp di atas DAN bawah
 *    (dulu itu memampatkan jendela sampai keluar layar di mode mendatar),
 *  - setiap jendela diberi label "Kamera 1"/"Kamera 2" supaya jelas sumbernya.
 */
@Composable
fun RemoteCameraPipOverlay(vm: PlayerViewModel) {
    val frames = vm.remoteCameraFrames
    if (frames.isEmpty()) return
    if (vm.blackScreen || vm.emergencyText != null) return

    val kode = KameraJendela.normalisasi(vm.remoteCameraSize)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // (Iterasi 85 / isu #14) "Penuh layar": satu kamera memenuhi tayangan.
        if (KameraJendela.memenuhiLayar(kode)) {
            val slot = if (frames[1] != null) 1 else 2
            val bingkai = frames[slot] ?: return@BoxWithConstraints
            JendelaKamera(
                bingkai = bingkai,
                slot = slot,
                cermin = vm.remoteCameraMirror,
                sudutMembulat = 0.dp,
                modifier = Modifier.fillMaxSize()
            )
            return@BoxWithConstraints
        }
        // (Iterasi 85) "Setengah layar": separuh atas atau bawah sesuai sudut.
        if (KameraJendela.separuhLayar(kode)) {
            val slot = if (frames[1] != null) 1 else 2
            val bingkai = frames[slot] ?: return@BoxWithConstraints
            val diAtas = KameraJendela.separuhAtas(vm.remoteCameraCorner)
            JendelaKamera(
                bingkai = bingkai,
                slot = slot,
                cermin = vm.remoteCameraMirror,
                sudutMembulat = 18.dp,
                modifier = Modifier
                    .align(if (diAtas) Alignment.TopCenter else Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(maxHeight * 0.5f)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            )
            return@BoxWithConstraints
        }

        val pecahan = KameraJendela.pecahanLebar(kode)
        // Dua jendela bersebelahan harus tetap muat: batasi 48 % lebar layar
        // bila kedua slot aktif.
        val batas = if (frames.size >= 2) 0.48f else 0.68f
        val lebar = (maxWidth * pecahan.coerceAtMost(batas))
            .coerceAtLeast(120.dp)
        val tinggi = lebar * 0.625f
        // Kartu info di bawah: beri ruang, tetapi tidak lebih dari 28 % tinggi.
        val ruangBawah = if (vm.overlayPosition == OverlayPosition.BAWAH) {
            (maxHeight * 0.28f).coerceAtMost(200.dp)
        } else {
            0.dp
        }

        Box(
            Modifier
                .fillMaxSize()
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = 14.dp,
                    bottom = 14.dp + ruangBawah
                )
        ) {
            // Slot 1 memakai sudut pilihan operator, slot 2 otomatis di sudut
            // seberang supaya dua jendela kamera tidak saling menutup.
            // Sudut dasar kamera operator digeser bila jendela siaran (nobar)
            // sudah memesan sudut yang sama.
            val dasarKamera = TataLetakLive.sudutBebas(
                setOfNotNull(
                    if (vm.streamAktif && vm.streamMode.uppercase() == ModeStream.JENDELA) {
                        vm.streamCorner
                    } else {
                        null
                    }
                ),
                vm.remoteCameraCorner
            )
            listOf(1, 2).forEach { slot ->
                val bingkai = frames[slot] ?: return@forEach
                val nomorSudut = if (slot == 1) dasarKamera else SudutLayar.seberang(dasarKamera)
                val sudut = when (nomorSudut) {
                    SudutLayar.KANAN_ATAS -> Alignment.TopEnd
                    SudutLayar.KIRI_ATAS -> Alignment.TopStart
                    SudutLayar.KANAN_BAWAH -> Alignment.BottomEnd
                    else -> Alignment.BottomStart
                }
                JendelaKamera(
                    bingkai = bingkai,
                    slot = slot,
                    cermin = vm.remoteCameraMirror,
                    sudutMembulat = 18.dp,
                    modifier = Modifier
                        .align(sudut)
                        .width(lebar)
                        .height(tinggi)
                )
            }
        }
    }
}

/**
 * Satu jendela gambar kamera operator: gambar, bingkai warna, dan label
 * "Kamera 1"/"Kamera 2" (Iterasi 85). Dipakai untuk semua ukuran — kecil,
 * sedang, besar, setengah layar, dan penuh layar — supaya tampilannya seragam.
 */
@Composable
private fun JendelaKamera(
    bingkai: android.graphics.Bitmap,
    slot: Int,
    cermin: Boolean,
    sudutMembulat: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val warna = if (slot == 1) Color(0xFF2FE3F5) else Color(0xFF3FE08B)
    val bentuk = RoundedCornerShape(sudutMembulat)
    Box(
        modifier = modifier
            .clip(bentuk)
            .background(Color(0xF20B1D3A))
            .border(2.dp, warna, bentuk)
    ) {
        Image(
            bitmap = bingkai.asImageBitmap(),
            contentDescription = if (slot == 1) "Kamera operator 1" else "Kamera operator 2",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = if (cermin) -1f else 1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(warna)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                "Kamera $slot",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Petunjuk kecil saat kamera HP operator sudah dinyalakan tetapi gambarnya belum
 * tiba (Iterasi 82). Tanpa ini, layar terlihat "kamera tidak berfungsi" tanpa
 * penjelasan; sekarang penyorot tahu harus menunggu atau memeriksa Wi-Fi.
 */
@Composable
fun MenungguKameraOverlay(vm: PlayerViewModel) {
    if (!vm.remoteCameraMenunggu) return
    if (vm.blackScreen || vm.emergencyText != null) return
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val ruangBawah = maxHeight * TataLetakLive.ruangBawah(
            vm.overlayPosition == OverlayPosition.BAWAH
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 14.dp + ruangBawah + 46.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFC24B))
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    "Menunggu gambar kamera HP operator… pastikan HP kamera tetap di halaman Remote",
                    color = Color.White,
                    fontSize = 10.sp
                )
            }
        }
    }
}

/** Pratinjau kamera CameraX dengan pembersihan otomatis saat layar ditutup. */
@Composable
private fun CameraPreview(useFrontCamera: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val gagal = remember { AtomicBoolean(false) }

    DisposableEffect(useFrontCamera) {
        var provider: ProcessCameraProvider? = null
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            runCatching {
                provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                else CameraSelector.DEFAULT_BACK_CAMERA
                provider?.unbindAll()
                provider?.bindToLifecycle(lifecycleOwner, selector, preview)
            }.onFailure { gagal.set(true) }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching { provider?.unbindAll() }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
