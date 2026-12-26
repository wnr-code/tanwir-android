package com.tanwir.majelisdisplay.ui.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.majelisdisplay.domain.Brand
import kotlinx.coroutines.delay

/**
 * Splash "premium" bertema Tanwir Studio.
 *
 * Isinya seluruhnya digambar aplikasi sendiri (Canvas + teks), jadi tajam di
 * layar mana pun dan tidak bergantung pada berkas gambar besar:
 *  - pendar emas/biru di latar hitam,
 *  - dua busur orbit yang berputar (mencerminkan emblem "T" + orbit),
 *  - lambang masuk dengan pegas halus,
 *  - kilau cahaya melintas,
 *  - nama brand muncul sebagai tipografi (bukan gambar) + tagline.
 *
 * Bisa dilewati dengan sekali sentuh; selesai sendiri setelah ±1,9 detik.
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onFinish: () -> Unit
) {
    var selesai by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1900)
        if (!selesai) {
            selesai = true
            onFinish()
        }
    }

    // Nilai animasi masuk.
    var masuk by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { masuk = true }
    val skala by animateFloatAsState(
        targetValue = if (masuk) 1f else 0.72f,
        animationSpec = tween(720, easing = FastOutSlowInEasing),
        label = "splash-skala"
    )
    val putaran by animateFloatAsState(
        targetValue = if (masuk) 0f else -16f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "splash-putar"
    )
    val teksAlpha by animateFloatAsState(
        targetValue = if (masuk) 1f else 0f,
        animationSpec = tween(620, delayMillis = 420),
        label = "splash-teks"
    )

    // Orbit berputar terus, kilau melintas berkala.
    val takTerbatas = rememberInfiniteTransition(label = "splash-orbit")
    val orbit by takTerbatas.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "orbit"
    )
    val kilau by takTerbatas.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "kilau"
    )
    val denyut by takTerbatas.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "denyut"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrandColors.Hitam)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!selesai) {
                    selesai = true
                    onFinish()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Pendar latar.
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandColors.Emas.copy(alpha = 0.22f * denyut),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.minDimension * 0.62f
                ),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.5f, size.height * 0.42f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandColors.Biru.copy(alpha = 0.20f * denyut),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.62f, size.height * 0.58f),
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.62f, size.height * 0.58f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                // Busur orbit.
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = size.minDimension * 0.045f
                    rotate(orbit) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    BrandColors.Biru.copy(alpha = 0.9f),
                                    BrandColors.BiruMuda.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            ),
                            startAngle = 0f,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = Offset(stroke, stroke),
                            size = Size(
                                size.width - stroke * 2,
                                size.height - stroke * 2
                            ),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    rotate(-orbit * 0.7f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    BrandColors.Emas.copy(alpha = 0.85f),
                                    BrandColors.EmasTua.copy(alpha = 0.30f),
                                    Color.Transparent
                                )
                            ),
                            startAngle = 90f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(stroke * 2.6f, stroke * 2.6f),
                            size = Size(
                                size.width - stroke * 5.2f,
                                size.height - stroke * 5.2f
                            ),
                            style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round)
                        )
                    }
                }

                // Lambang + kilau.
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .graphicsLayer {
                            scaleX = skala
                            scaleY = skala
                            rotationZ = putaran
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BrandMark(size = 148.dp, contentDescription = null)
                    Canvas(Modifier.fillMaxSize()) {
                        val lebar = size.width * 0.42f
                        val x = -lebar + (size.width + lebar * 2) * kilau
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.42f),
                                    Color.Transparent
                                ),
                                start = Offset(x, 0f),
                                end = Offset(x + lebar, size.height)
                            ),
                            topLeft = Offset.Zero,
                            size = size
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = teksAlpha }
            ) {
                TanwirWordmark(
                    ukuran = 20.sp,
                    tampilkanKategori = true
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.graphicsLayer { alpha = teksAlpha * 0.85f }
            ) {
                Text(
                    "Menyiapkan studio",
                    color = BrandColors.AbuTerang,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
                TitikMemuat()
            }
        }

        Text(
            text = "${Brand.NAME} · ${Brand.NAME_ARABIC} · v${com.tanwir.majelisdisplay.BuildConfig.VERSION_NAME}",
            color = BrandColors.AbuTerang.copy(alpha = 0.55f * teksAlpha),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
        )
    }
}

/** Tiga titik yang menyala bergantian. */
@Composable
private fun TitikMemuat() {
    val takTerbatas = rememberInfiniteTransition(label = "titik")
    val fasa by takTerbatas.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1050, easing = LinearEasing)),
        label = "fasa"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            val nyala = (1f - ((fasa - i + 3f) % 3f)).coerceIn(0f, 1f)
            Box(
                Modifier
                    .size(6.dp)
                    .background(
                        BrandColors.Emas.copy(alpha = 0.25f + 0.75f * nyala),
                        androidx.compose.foundation.shape.CircleShape
                    )
            )
        }
    }
}
