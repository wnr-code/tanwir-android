package com.tanwir.majelisdisplay.ui.player

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

    val pad = if (vm.overlayPosition == OverlayPosition.BAWAH) 250.dp else 20.dp
    Box(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = pad)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(240.dp)
                .height(160.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xF20B1D3A))
                .border(2.dp, Color(0xFFFFC24B), RoundedCornerShape(18.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!izinAda) {
                Text(
                    "Izinkan kamera\nuntuk menampilkan\npenceramah",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                CameraPreview(
                    useFrontCamera = vm.cameraFront,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }
}

/**
 * Jendela kamera yang dikirim HP 2 (operator) ke perangkat layar. Gambar datang
 * sebagai JPEG base64 lewat sambungan Remote, jadi tidak butuh internet.
 */
@Composable
fun RemoteCameraPipOverlay(vm: PlayerViewModel) {
    val frames = vm.remoteCameraFrames
    if (frames.isEmpty()) return
    if (vm.blackScreen || vm.emergencyText != null) return

    // Letak & ukuran jendela diatur operator dari HP remote (sudut + S/M/L).
    val lebar = when (vm.remoteCameraSize.uppercase()) {
        "S" -> 170.dp
        "L" -> 400.dp
        else -> 260.dp
    }
    val tinggi = when (vm.remoteCameraSize.uppercase()) {
        "S" -> 106.dp
        "L" -> 250.dp
        else -> 163.dp
    }

    val pad = if (vm.overlayPosition == OverlayPosition.BAWAH) 250.dp else 20.dp
    Box(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = pad)
    ) {
        // Slot 1 memakai sudut pilihan operator, slot 2 otomatis di sudut seberang
        // supaya dua jendela kamera tidak saling menutup.
        listOf(1, 2).forEach { slot ->
            val bingkai = frames[slot] ?: return@forEach
            val sudut = when (if (slot == 1) vm.remoteCameraCorner else (vm.remoteCameraCorner + 2) % 4) {
                0 -> Alignment.TopEnd
                1 -> Alignment.TopStart
                3 -> Alignment.BottomEnd
                else -> Alignment.BottomStart
            }
            Column(
                modifier = Modifier
                    .align(sudut)
                    .width(lebar)
                    .height(tinggi)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xF20B1D3A))
                    .border(
                        2.dp,
                        if (slot == 1) Color(0xFF2FE3F5) else Color(0xFF3FE08B),
                        RoundedCornerShape(18.dp)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    bitmap = bingkai.asImageBitmap(),
                    contentDescription = if (slot == 1) {
                        "Kamera operator 1"
                    } else {
                        "Kamera operator 2"
                    },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(scaleX = if (vm.remoteCameraMirror) -1f else 1f)
                        .clip(RoundedCornerShape(16.dp))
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
