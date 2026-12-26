package com.tanwir.majelisdisplay.remote

import android.content.Context
import android.graphics.Bitmap
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

/**
 * Mengirim gambar kamera HP operator (HP 2) ke perangkat layar (HP 1) lewat
 * sambungan Remote yang sudah ada — **tanpa internet** dan tanpa server tambahan.
 *
 * Cara kerja: kamera diambil sebagai gambar kecil (maks. 480 px, JPEG kualitas
 * rendah) ±5 gambar/detik, lalu dikirim sebagai perintah `camera_frame`
 * (teks = base64 JPEG). Ukurannya cukup untuk jendela kecil di layar TV dan
 * tetap ringan di Wi-Fi lokal.
 *
 * Semua kegagalan kamera ditelan (`runCatching`) supaya kendali slide tidak
 * ikut terganggu.
 */
class RemoteCameraStreamer(private val context: Context) {

    private val executor = Executors.newSingleThreadExecutor()
    private var provider: ProcessCameraProvider? = null
    @Volatile
    private var running = false
    private var lastFrameAt = 0L

    /** Dipanggil di thread latar; kirim bytes ke HP 1. */
    var onFrame: ((ByteArray) -> Unit)? = null

    /** Dipanggil bila kamera tidak bisa dibuka (izin ditolak, kamera dipakai aplikasi lain). */
    var onError: ((String) -> Unit)? = null

    fun start(lifecycleOwner: LifecycleOwner, useFrontCamera: Boolean = false) {
        if (running) return
        running = true
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            runCatching {
                val cameraProvider = future.get()
                provider = cameraProvider
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(
                        ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    Size(480, 360),
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                )
                            )
                            .build()
                    )
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                analysis.setAnalyzer(executor) { image -> kirimBilaPerlu(image) }
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                else CameraSelector.DEFAULT_BACK_CAMERA
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, analysis)
            }.onFailure { error ->
                running = false
                onError?.invoke(error.message ?: "Kamera tidak bisa dibuka")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun kirimBilaPerlu(image: ImageProxy) {
        try {
            if (!running) return
            val now = System.currentTimeMillis()
            // Batasi ±5 gambar/detik agar Wi-Fi lokal tidak sesak.
            if (now - lastFrameAt < 180) return
            lastFrameAt = now
            val bitmap = image.toBitmap()
            val scaled = if (bitmap.width > 480) {
                Bitmap.createScaledBitmap(bitmap, 480, bitmap.height * 480 / bitmap.width, true)
            } else {
                bitmap
            }
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 45, out)
            onFrame?.invoke(out.toByteArray())
        } catch (_: Throwable) {
            // jangan pernah mengganggu kendali slide
        } finally {
            runCatching { image.close() }
        }
    }

    fun stop() {
        running = false
        runCatching { provider?.unbindAll() }
        provider = null
        runCatching { executor.shutdown() }
    }
}
