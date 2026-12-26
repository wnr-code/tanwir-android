package com.tanwir.majelisdisplay.ui.guide

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tanwir.majelisdisplay.ui.common.BrandColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Jenis ilustrasi panduan. Semuanya **vektor** yang digambar aplikasi sendiri
 * (Canvas), jadi tajam di layar mana pun dan berukuran kecil di APK.
 */
enum class JenisIlustrasi {
    ACARA, AGENDA, SLIDE, MEDIA, REMOTE, TIMER, UNDIAN, SKOR, LAPORAN, KAMERA, RUNNING, CADANGAN
}

/**
 * Ilustrasi bergerak untuk halaman panduan & langkah awal.
 *
 * Gerakannya halus dan berulang (bukan animasi berat): cukup untuk menjelaskan
 * alur tanpa mengganggu bacaan, dan tetap hemat baterai karena hanya menggambar
 * bentuk sederhana.
 */
@Composable
fun IlustrasiPanduan(
    jenis: JenisIlustrasi,
    modifier: Modifier = Modifier,
    tinggi: Dp = 132.dp
) {
    val gerak = rememberInfiniteTransition(label = "ilustrasi-$jenis")
    val fasa by gerak.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fasa"
    )
    val denyut by gerak.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "denyut"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tinggi)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        BrandColors.HitamLembut,
                        BrandColors.Hitam
                    )
                )
            )
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Canvas(Modifier.fillMaxWidth().height(tinggi - 16.dp)) {
            when (jenis) {
                JenisIlustrasi.ACARA -> gambarAcara(fasa, denyut)
                JenisIlustrasi.AGENDA -> gambarAgenda(fasa, denyut)
                JenisIlustrasi.SLIDE -> gambarSlide(fasa, denyut)
                JenisIlustrasi.MEDIA -> gambarMedia(fasa, denyut)
                JenisIlustrasi.REMOTE -> gambarRemote(fasa, denyut)
                JenisIlustrasi.TIMER -> gambarTimer(fasa, denyut)
                JenisIlustrasi.UNDIAN -> gambarUndian(fasa, denyut)
                JenisIlustrasi.SKOR -> gambarSkor(fasa, denyut)
                JenisIlustrasi.LAPORAN -> gambarLaporan(fasa, denyut)
                JenisIlustrasi.KAMERA -> gambarKamera(fasa, denyut)
                JenisIlustrasi.RUNNING -> gambarRunning(fasa, denyut)
                JenisIlustrasi.CADANGAN -> gambarCadangan(fasa, denyut)
            }
        }
    }
}

// ------------------------------------------------------------------ pembantu

private fun DrawScope.kartu(
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
    isi: Color,
    garis: Color = isi,
    radius: Float = 10f,
    tebalGaris: Float = 2f
) {
    drawRoundRect(
        color = isi,
        topLeft = Offset(x0, y0),
        size = Size(x1 - x0, y1 - y0),
        cornerRadius = CornerRadius(radius, radius)
    )
    if (garis != isi) {
        drawRoundRect(
            color = garis,
            topLeft = Offset(x0, y0),
            size = Size(x1 - x0, y1 - y0),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = tebalGaris)
        )
    }
}

private fun DrawScope.garis(x0: Float, y0: Float, x1: Float, y1: Float, warna: Color, tebal: Float = 3f) {
    drawLine(
        color = warna,
        start = Offset(x0, y0),
        end = Offset(x1, y1),
        strokeWidth = tebal,
        cap = StrokeCap.Round
    )
}

// ------------------------------------------------------------------- adegan

private fun DrawScope.gambarAcara(fasa: Float, denyut: Float) {
    val lebar = size.width
    val tengah = lebar * 0.30f
    kartu(tengah - 70f, 8f, tengah + 70f, size.height - 8f, BrandColors.HitamLembut, BrandColors.Emas.copy(alpha = 0.75f), 14f)
    garis(tengah - 70f, 30f, tengah + 70f, 30f, BrandColors.Emas.copy(alpha = 0.9f), 4f)
    repeat(3) { i ->
        val y = 44f + i * 16f
        garis(tengah - 56f, y, tengah + (if (i == 0) 30f else 46f), y, BrandColors.AbuTerang.copy(alpha = 0.65f), 4f)
    }
    // tombol tambah yang berdenyut
    val r = 16f + 3f * denyut
    drawCircle(BrandColors.Emas.copy(alpha = 0.22f * denyut), r * 1.9f, Offset(tengah + 96f, size.height - 30f))
    drawCircle(BrandColors.Emas, r, Offset(tengah + 96f, size.height - 30f))
    garis(tengah + 96f - 8f, size.height - 30f, tengah + 96f + 8f, size.height - 30f, BrandColors.Hitam, 3.5f)
    garis(tengah + 96f, size.height - 38f, tengah + 96f, size.height - 22f, BrandColors.Hitam, 3.5f)
    // slide kecil di kanan bergerak naik-turun
    val geser = (sin(fasa * 2 * PI).toFloat()) * 5f
    kartu(lebar - 96f, 30f + geser, lebar - 14f, 78f + geser, BrandColors.Biru.copy(alpha = 0.18f), BrandColors.Biru.copy(alpha = 0.8f), 8f)
    garis(lebar - 86f, 46f + geser, lebar - 30f, 46f + geser, BrandColors.Putih.copy(alpha = 0.75f), 4f)
    garis(lebar - 86f, 58f + geser, lebar - 52f, 58f + geser, BrandColors.AbuTerang.copy(alpha = 0.6f), 3f)
}

private fun DrawScope.gambarAgenda(fasa: Float, denyut: Float) {
    val x = size.width * 0.22f
    garis(x, 12f, x, size.height - 12f, BrandColors.AbuTerang.copy(alpha = 0.35f), 4f)
    repeat(4) { i ->
        val y = 20f + i * ((size.height - 40f) / 3f)
        val aktif = (fasa * 4f).toInt() % 4 == i
        val r = if (aktif) 9f * (0.85f + 0.3f * denyut) else 7f
        drawCircle(if (aktif) BrandColors.Emas else BrandColors.Biru.copy(alpha = 0.7f), r, Offset(x, y))
        garis(x + 20f, y, size.width - 24f, y, BrandColors.AbuTerang.copy(alpha = if (aktif) 0.85f else 0.35f), if (aktif) 6f else 4f)
        if (aktif) {
            drawCircle(BrandColors.Emas.copy(alpha = 0.18f * denyut), 22f, Offset(x, y))
        }
    }
}

private fun DrawScope.gambarSlide(fasa: Float, denyut: Float) {
    val lebar = size.width
    repeat(3) { i ->
        val geser = ((fasa + i * 0.33f) % 1f - 0.5f) * 10f
        val y0 = 10f + i * 22f + geser
        val alpha = 1f - i * 0.28f
        kartu(
            40f + i * 8f, y0, 40f + i * 8f + lebar * 0.62f, y0 + 52f,
            BrandColors.Biru.copy(alpha = 0.14f * alpha),
            BrandColors.Biru.copy(alpha = 0.75f * alpha), 10f
        )
        garis(60f + i * 8f, y0 + 18f, 60f + i * 8f + lebar * 0.34f, y0 + 18f, BrandColors.Putih.copy(alpha = 0.62f * alpha), 4f)
        garis(60f + i * 8f, y0 + 32f, 60f + i * 8f + lebar * 0.22f, y0 + 32f, BrandColors.AbuTerang.copy(alpha = 0.45f * alpha), 3f)
    }
    drawCircle(BrandColors.Emas.copy(alpha = 0.25f * denyut), 20f, Offset(lebar - 34f, size.height - 26f))
    drawCircle(BrandColors.Emas, 11f, Offset(lebar - 34f, size.height - 26f))
}

private fun DrawScope.gambarMedia(fasa: Float, denyut: Float) {
    val lebar = size.width
    val kotak = (lebar - 48f) / 3f
    repeat(3) { i ->
        val x0 = 12f + i * (kotak + 12f)
        val naik = if ((fasa * 3f).toInt() % 3 == i) 4f * denyut else 0f
        kartu(x0, 24f - naik, x0 + kotak, 24f - naik + kotak * 0.9f, BrandColors.HitamLembut, BrandColors.AbuTerang.copy(alpha = 0.35f), 10f)
        when (i) {
            0 -> { // gambar
                drawCircle(BrandColors.Emas, 9f, Offset(x0 + kotak * 0.32f, 40f - naik))
                val p = Path().apply {
                    moveTo(x0 + kotak * 0.18f, 78f - naik)
                    lineTo(x0 + kotak * 0.52f, 52f - naik)
                    lineTo(x0 + kotak * 0.82f, 78f - naik)
                    close()
                }
                drawPath(p, BrandColors.Emas.copy(alpha = 0.55f))
            }
            1 -> { // video
                val p = Path().apply {
                    moveTo(x0 + kotak * 0.36f, 38f - naik)
                    lineTo(x0 + kotak * 0.36f, 74f - naik)
                    lineTo(x0 + kotak * 0.72f, 56f - naik)
                    close()
                }
                drawPath(p, BrandColors.BiruMuda)
            }
            else -> { // audio
                repeat(4) { b ->
                    val t = 18f + b * 10f
                    garis(x0 + t, 56f - naik, x0 + t, 56f - naik + (6f + 8f * sin((fasa * 3 + b * 0.4f) * 2 * PI).toFloat()), BrandColors.Emas, 4f)
                }
            }
        }
    }
}

private fun DrawScope.gambarRemote(fasa: Float, denyut: Float) {
    val lebar = size.width
    val tinggi = size.height
    // TV (kanan)
    kartu(lebar * 0.44f, 16f, lebar - 16f, tinggi - 30f, BrandColors.HitamLembut, BrandColors.Biru.copy(alpha = 0.7f), 12f)
    garis(lebar * 0.52f, tinggi * 0.42f, lebar - 40f, tinggi * 0.42f, BrandColors.Putih.copy(alpha = 0.7f), 5f)
    garis(lebar * 0.52f, tinggi * 0.60f, lebar - 70f, tinggi * 0.60f, BrandColors.AbuTerang.copy(alpha = 0.5f), 4f)
    // HP (kiri)
    kartu(16f, 26f, 92f, tinggi - 18f, BrandColors.HitamLembut, BrandColors.Emas.copy(alpha = 0.8f), 12f)
    repeat(3) { i ->
        garis(30f, 48f + i * 18f, 78f, 48f + i * 18f, BrandColors.AbuTerang.copy(alpha = 0.55f), 4f)
    }
    // gelombang penghubung
    val lebarGelombang = lebar * 0.44f - 100f
    repeat(3) { i ->
        val offset = ((fasa + i * 0.33f) % 1f)
        val cx = 100f + lebarGelombang * offset
        drawCircle(
            color = BrandColors.Emas.copy(alpha = (1f - offset) * 0.9f),
            radius = 4f + 2f * denyut,
            center = Offset(cx, tinggi * 0.5f - 10f * sin(offset * PI).toFloat())
        )
    }
    garis(98f, tinggi * 0.5f, lebar * 0.42f, tinggi * 0.5f, BrandColors.AbuTerang.copy(alpha = 0.20f), 3f)
}

private fun DrawScope.gambarTimer(fasa: Float, denyut: Float) {
    val r = minOf(size.width, size.height) * 0.36f
    val pusat = Offset(size.width * 0.5f, size.height * 0.52f)
    drawCircle(BrandColors.AbuTerang.copy(alpha = 0.18f), r, pusat, style = Stroke(width = 8f))
    drawArc(
        brush = Brush.sweepGradient(listOf(BrandColors.Emas, BrandColors.BiruMuda, BrandColors.Emas)),
        startAngle = -90f,
        sweepAngle = 360f * fasa,
        useCenter = false,
        topLeft = Offset(pusat.x - r, pusat.y - r),
        size = Size(r * 2, r * 2),
        style = Stroke(width = 8f, cap = StrokeCap.Round)
    )
    val sudut = fasa * 2 * PI
    garis(
        pusat.x, pusat.y,
        pusat.x + (r * 0.62f * cos(sudut)).toFloat(),
        pusat.y + (r * 0.62f * sin(sudut)).toFloat(),
        BrandColors.Emas, 5f
    )
    drawCircle(BrandColors.Putih, 5f + denyut * 2f, pusat)
    // angka 00:00 kecil
    repeat(2) { i ->
        garis(pusat.x - 26f + i * 40f, pusat.y + r + 14f, pusat.x - 4f + i * 40f, pusat.y + r + 14f, BrandColors.AbuTerang.copy(alpha = 0.6f), 5f)
    }
}

private fun DrawScope.gambarUndian(fasa: Float, denyut: Float) {
    val r = minOf(size.width, size.height) * 0.38f
    val pusat = Offset(size.width * 0.46f, size.height * 0.52f)
    rotate(fasa * 360f, pusat) {
        val warna = listOf(BrandColors.Emas, BrandColors.Biru, BrandColors.EmasTua, BrandColors.BiruMuda)
        repeat(8) { i ->
            drawArc(
                color = warna[i % warna.size].copy(alpha = 0.75f),
                startAngle = i * 45f,
                sweepAngle = 45f,
                useCenter = true,
                topLeft = Offset(pusat.x - r, pusat.y - r),
                size = Size(r * 2, r * 2)
            )
        }
    }
    drawCircle(BrandColors.Hitam, r * 0.22f, pusat)
    drawCircle(BrandColors.Emas, r * 0.12f, pusat)
    // penunjuk
    val p = Path().apply {
        moveTo(pusat.x + r + 6f, pusat.y - 10f)
        lineTo(pusat.x + r + 30f, pusat.y - 22f - 3f * denyut)
        lineTo(pusat.x + r + 30f, pusat.y + 2f - 3f * denyut)
        close()
    }
    drawPath(p, BrandColors.Putih)
}

private fun DrawScope.gambarSkor(fasa: Float, denyut: Float) {
    val lebar = size.width
    kartu(16f, 22f, lebar - 16f, size.height - 22f, BrandColors.HitamLembut, BrandColors.Biru.copy(alpha = 0.55f), 14f)
    garis(lebar * 0.5f, 34f, lebar * 0.5f, size.height - 34f, BrandColors.AbuTerang.copy(alpha = 0.25f), 3f)
    repeat(2) { tim ->
        val cx = if (tim == 0) lebar * 0.26f else lebar * 0.74f
        val angka = 2 + ((fasa * 6).toInt() % 3)
        repeat(2) { d ->
            val nilai = if (d == 0) angka else (angka + tim) % 10
            val x0 = cx - 26f + d * 30f
            // digit sederhana: garis tebal
            garis(x0, 46f, x0 + 20f, 46f, BrandColors.Emas, 7f)
            garis(x0, 46f, x0, 78f, BrandColors.Emas, 7f)
            garis(x0, 78f, x0 + 20f, 78f, BrandColors.Emas, 7f)
            garis(x0 + 20f, 46f, x0 + 20f, 78f, BrandColors.Emas.copy(alpha = 0.6f), 7f)
        }
        garis(cx - 26f, size.height - 40f, cx + 24f, size.height - 40f, BrandColors.AbuTerang.copy(alpha = 0.55f * denyut), 5f)
    }
}

private fun DrawScope.gambarLaporan(fasa: Float, denyut: Float) {
    val lebar = size.width
    val tinggi = size.height
    // kertas
    kartu(20f, 26f, lebar * 0.52f, tinggi - 26f, BrandColors.HitamLembut, BrandColors.AbuTerang.copy(alpha = 0.4f), 10f)
    repeat(4) { i ->
        garis(36f, 44f + i * 16f, lebar * 0.52f - 22f - (if (i == 3) 40f else 0f), 44f + i * 16f, BrandColors.AbuTerang.copy(alpha = 0.45f), 4f)
    }
    // pesawat kertas bergerak
    val x = lebar * 0.55f + (lebar * 0.34f) * fasa
    val y = tinggi * 0.66f - (tinggi * 0.30f) * fasa
    val p = Path().apply {
        moveTo(x, y)
        lineTo(x + 30f, y - 6f)
        lineTo(x + 12f, y + 12f)
        close()
    }
    drawPath(p, BrandColors.Emas)
    garis(lebar * 0.52f, tinggi * 0.62f, x - 6f, y + 6f, BrandColors.Emas.copy(alpha = 0.45f), 3f)
    drawCircle(BrandColors.Biru.copy(alpha = 0.5f * denyut), 24f, Offset(lebar - 44f, 34f))
}

private fun DrawScope.gambarKamera(fasa: Float, denyut: Float) {
    val lebar = size.width
    val tinggi = size.height
    kartu(lebar * 0.10f, tinggi * 0.26f, lebar * 0.56f, tinggi * 0.78f, BrandColors.HitamLembut, BrandColors.Emas.copy(alpha = 0.7f), 12f)
    drawCircle(BrandColors.Biru.copy(alpha = 0.35f), 18f, Offset(lebar * 0.33f, tinggi * 0.52f))
    drawCircle(BrandColors.BiruMuda, 11f + denyut * 2f, Offset(lebar * 0.33f, tinggi * 0.52f))
    drawCircle(BrandColors.Putih.copy(alpha = 0.8f), 4f, Offset(lebar * 0.30f, tinggi * 0.48f))
    // layar tujuan
    kartu(lebar * 0.62f, tinggi * 0.22f, lebar - 14f, tinggi * 0.66f, BrandColors.HitamLembut, BrandColors.Biru.copy(alpha = 0.6f), 10f)
    // sinar kamera→layar
    repeat(3) { i ->
        val t = ((fasa + i * 0.33f) % 1f)
        drawCircle(
            color = BrandColors.Emas.copy(alpha = (1f - t) * 0.85f),
            radius = 3f,
            center = Offset(lebar * 0.56f + (lebar * 0.06f) * t, tinggi * 0.52f - 8f * t)
        )
    }
}

private fun DrawScope.gambarRunning(fasa: Float, denyut: Float) {
    val lebar = size.width
    val tinggi = size.height
    // panggung
    kartu(16f, 16f, lebar - 16f, tinggi * 0.60f, BrandColors.HitamLembut, BrandColors.Biru.copy(alpha = 0.45f), 12f)
    garis(lebar * 0.22f, tinggi * 0.33f, lebar * 0.72f, tinggi * 0.33f, BrandColors.Putih.copy(alpha = 0.55f), 6f)
    // bar teks berjalan
    val y0 = tinggi * 0.70f
    kartu(16f, y0, lebar - 16f, y0 + 34f, BrandColors.Emas.copy(alpha = 0.16f), BrandColors.Emas.copy(alpha = 0.65f), 10f)
    val geser = lebar * fasa
    repeat(5) { i ->
        val x = ((i * 96f - geser) % (lebar + 120f)) - 40f
        if (x > 8f && x < lebar - 90f) {
            garis(x, y0 + 17f, x + 64f, y0 + 17f, BrandColors.Emas.copy(alpha = 0.85f), 6f)
        }
    }
    drawCircle(BrandColors.Biru.copy(alpha = 0.6f * denyut), 5f, Offset(lebar - 30f, tinggi * 0.26f))
}

private fun DrawScope.gambarCadangan(fasa: Float, denyut: Float) {
    val lebar = size.width
    val tinggi = size.height
    // kotak arsip
    kartu(lebar * 0.14f, tinggi * 0.46f, lebar * 0.50f, tinggi * 0.84f, BrandColors.HitamLembut, BrandColors.AbuTerang.copy(alpha = 0.45f), 10f)
    garis(lebar * 0.20f, tinggi * 0.60f, lebar * 0.44f, tinggi * 0.60f, BrandColors.AbuTerang.copy(alpha = 0.5f), 4f)
    // awan di kanan
    val cx = lebar * 0.72f
    val cy = tinggi * 0.40f
    drawCircle(BrandColors.Biru.copy(alpha = 0.25f), 22f, Offset(cx - 18f, cy))
    drawCircle(BrandColors.Biru.copy(alpha = 0.25f), 26f, Offset(cx + 8f, cy - 6f))
    drawCircle(BrandColors.Biru.copy(alpha = 0.25f), 18f, Offset(cx + 30f, cy + 4f))
    kartu(cx - 40f, cy - 4f, cx + 48f, cy + 22f, BrandColors.Biru.copy(alpha = 0.25f), BrandColors.Biru.copy(alpha = 0.25f), 12f)
    // panah naik-turun bergantian
    val naik = sin(fasa * 2 * PI).toFloat()
    val ax = lebar * 0.56f
    val ay = tinggi * 0.62f - naik * 10f
    garis(ax, ay, ax, ay + 26f, BrandColors.Emas.copy(alpha = 0.9f * denyut), 4f)
    val p = Path().apply {
        moveTo(ax - 8f, ay + 6f)
        lineTo(ax, ay - 4f)
        lineTo(ax + 8f, ay + 6f)
        close()
    }
    drawPath(p, BrandColors.Emas.copy(alpha = 0.9f * denyut))
}
