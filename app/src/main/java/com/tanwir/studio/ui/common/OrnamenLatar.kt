package com.tanwir.studio.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tanwir.studio.domain.NuansaOrnamen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ornamen latar yang **beranimasi**, satu nuansa per kategori acara (Iterasi 94).
 *
 * Permintaan pengguna: "Kategori islami ada ornamen islami, Ramadhan ada lampu
 * dan ketupat, Maulid ada kaligrafi Muhammad dan ornamen islami, begitu juga Isra
 * Miraj, kategori pesantren ornamen pesantren. Semua ornamen beranimasi."
 *
 * Aturan yang dijaga di sini:
 *  - **Digambar, bukan diunduh.** Semua bentuk adalah vektor Compose, jadi tidak
 *    ada berkas gambar, tidak ada internet, dan tidak ada jeda saat live.
 *  - **Tidak menutupi tulisan.** Semua ornamen memakai alfa rendah (±0,06–0,22)
 *    dan diletakkan di tepi layar; bagian tengah dibiarkan bersih.
 *  - **Satu denyut untuk semua.** Animasinya satu `rememberInfiniteTransition`
 *    linier 12 detik; tiap bentuk memakai fasenya sendiri. Tidak ada animasi per
 *    ornamen (dulu itu membuat banyak layar berat).
 *  - [hidup] = false dipakai untuk pratinjau kecil (daftar slide, galeri
 *    template) supaya daftar tetap ringan; di pemutar & editor tetap beranimasi.
 */
@Composable
fun OrnamenLatar(
    nuansa: String,
    warna: Color,
    latar: Color,
    modifier: Modifier = Modifier,
    variasi: Int = 0,
    hidup: Boolean = true
) {
    val nuansaSah = NuansaOrnamen.sahAtauBawaan(nuansa)
    val pengukur = rememberTextMeasurer()
    val fase: Float = if (hidup) {
        val denyut = rememberInfiniteTransition(label = "ornamen")
        val nilai by denyut.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "fase"
        )
        nilai
    } else {
        remember { mutableFloatStateOf(0.37f) }.value
    }

    Canvas(modifier.fillMaxSize()) {
        when (nuansaSah) {
            NuansaOrnamen.ARABESQUE -> arabesque(warna, latar, fase, variasi)
            NuansaOrnamen.LANTERNA -> lanterna(warna, latar, fase, variasi)
            NuansaOrnamen.KALIGRAFI -> kaligrafi(warna, latar, fase, variasi, pengukur)
            NuansaOrnamen.MIRAJ -> miraj(warna, fase, variasi)
            NuansaOrnamen.PESANTREN -> pesantren(warna, latar, fase, variasi)
            NuansaOrnamen.BUNGA -> bunga(warna, fase, variasi)
            NuansaOrnamen.GEOMETRI -> geometri(warna, fase, variasi)
            else -> bokeh(warna, fase, variasi)
        }
    }
}

/**
 * Tanda ornamen kecil untuk **teks berjalan** (Iterasi 94).
 *
 * Pengguna meminta ornamen juga berlaku untuk running text. Di banner, ornamen
 * tidak boleh mengganggu keterbacaan, jadi yang digambar hanya satu lambang
 * kecil di ujung kanan yang berdenyut pelan (bulan sabit, lentera, ketupat,
 * kubah, bintang, bunga, atau kotak geometri).
 */
@Composable
fun TandaOrnamen(
    nuansa: String,
    warna: Color,
    modifier: Modifier = Modifier,
    ukuran: Dp = 16.dp,
    hidup: Boolean = true
) {
    val nuansaSah = NuansaOrnamen.sahAtauBawaan(nuansa)
    val fase: Float = if (hidup) {
        val denyut = rememberInfiniteTransition(label = "tanda-ornamen")
        val nilai by denyut.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "denyut"
        )
        nilai
    } else {
        remember { mutableFloatStateOf(0.5f) }.value
    }
    Canvas(modifier.size(ukuran)) {
        val r = size.minDimension * 0.42f
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val alfa = 0.65f + 0.35f * fase
        when (nuansaSah) {
            NuansaOrnamen.LANTERNA -> lentera(cx, cy, r, warna.copy(alpha = 0.9f), 0.5f)
            NuansaOrnamen.KALIGRAFI -> bintangDelapan(cx, cy, r, warna.copy(alpha = 0.9f), 1.4f, fase * 30f)
            NuansaOrnamen.MIRAJ -> kubah(cx - r, cy + r * 0.8f, r * 2f, r * 1.5f, warna.copy(alpha = 0.9f))
            NuansaOrnamen.PESANTREN -> kitab(cx - r, cy - r * 0.6f, r * 2f, warna.copy(alpha = 0.9f))
            NuansaOrnamen.BUNGA -> kelopak(cx, cy, r, warna.copy(alpha = 0.9f), fase * 180f)
            NuansaOrnamen.GEOMETRI -> {
                drawRect(
                    warna.copy(alpha = 0.85f),
                    topLeft = Offset(cx - r * 0.7f, cy - r * 0.7f),
                    size = Size(r * 1.4f, r * 1.4f),
                    style = Stroke(width = r * 0.28f)
                )
            }
            NuansaOrnamen.BOKEH -> drawCircle(warna.copy(alpha = 0.8f), r, Offset(cx, cy))
            else -> bulanSabit(cx, cy, r, warna.copy(alpha = alfa), Color.Transparent)
        }
    }
}

// ---------------------------------------------------------------- nuansa

private fun DrawScope.arabesque(warna: Color, latar: Color, fase: Float, variasi: Int) {
    val sudut = fase * 24f - 12f
    val jari = size.minDimension * (0.030f + 0.004f * (variasi % 3))
    val tebal = jari * 0.16f
    val kolom = if (variasi % 2 == 0) 6 else 5
    val baris = 4
    rotate(sudut, Offset(size.width / 2f, size.height / 2f)) {
        for (i in 0..kolom) {
            for (j in 0..baris) {
                val cx = size.width * (i + 0.5f) / (kolom + 1f)
                val cy = size.height * (j + 0.5f) / (baris + 1f)
                // Bagian tengah dibiarkan bersih agar tulisan tetap jelas.
                val diTengah = kotakTengah(cx, cy, 0.30f, 0.34f)
                if (diTengah) continue
                bintangDelapan(cx, cy, jari, warna.copy(alpha = 0.13f), tebal, (i + j) * 11f)
            }
        }
    }
    // Sudut arabesque: busur ganda yang berdenyut pelan.
    val denyut = 0.10f + 0.05f * kotakSin(fase)
    val lengkung = size.minDimension * 0.30f
    listOf(
        Offset(0f, 0f) to 0f,
        Offset(size.width, 0f) to 90f,
        Offset(size.width, size.height) to 180f,
        Offset(0f, size.height) to 270f
    ).forEach { (titik, dasar) ->
        rotate(dasar, titik) {
            val path = Path().apply {
                moveTo(titik.x, titik.y + lengkung)
                quadraticTo(titik.x, titik.y, titik.x + lengkung, titik.y)
            }
            drawPath(path, warna.copy(alpha = denyut * 1.6f), style = Stroke(width = tebal * 2.2f))
            val path2 = Path().apply {
                moveTo(titik.x, titik.y + lengkung * 0.66f)
                quadraticTo(titik.x + lengkung * 0.34f, titik.y + lengkung * 0.34f, titik.x + lengkung * 0.66f, titik.y)
            }
            drawPath(path2, latar.copy(alpha = 0.25f), style = Stroke(width = tebal * 1.4f))
        }
    }
}

private fun DrawScope.lanterna(warna: Color, latar: Color, fase: Float, variasi: Int) {
    val jumlah = if (variasi == 1) 6 else 5
    val jari = size.minDimension * 0.052f
    repeat(jumlah) { i ->
        val x = size.width * (i + 1f) / (jumlah + 1f)
        val gantung = size.height * (0.06f + 0.05f * ((i + variasi) % 3))
        val ayun = kotakSin(fase + i * 0.17f) * 5f
        val titik = Offset(x + ayun, gantung)
        drawLine(
            warna.copy(alpha = 0.18f),
            Offset(titik.x, 0f),
            titik,
            strokeWidth = jari * 0.10f
        )
        lentera(titik.x, titik.y + jari * 0.9f, jari, warna.copy(alpha = 0.22f), 0.5f + 0.5f * kotakSin(fase * 2f + i))
    }
    // Ketupat di sudut bawah (penanda khas lebaran).
    val jariKetupat = size.minDimension * (if (variasi == 2) 0.075f else 0.055f)
    val ayunKetupat = kotakSin(fase * 1.4f) * 6f
    ketupat(size.width * 0.12f + ayunKetupat, size.height * 0.83f, jariKetupat, warna.copy(alpha = 0.20f))
    ketupat(size.width * 0.88f - ayunKetupat, size.height * 0.88f, jariKetupat * 0.86f, warna.copy(alpha = 0.16f))
    // Bulan sabit + bintang berkelip.
    bulanSabit(size.width * 0.86f, size.height * 0.14f, size.minDimension * 0.075f, warna.copy(alpha = 0.20f), latar)
    repeat(10) { i ->
        val tw = 0.5f + 0.5f * kotakSin(fase * 3f + i * 0.31f)
        val x = size.width * ((i * 37 % 100) / 100f)
        val y = size.height * ((i * 53 % 60) / 100f)
        if (!kotakTengah(x, y, 0.24f, 0.28f)) {
            drawCircle(warna.copy(alpha = 0.06f + 0.14f * tw), size.minDimension * 0.006f * (1f + tw), Offset(x, y))
        }
    }
}

private fun DrawScope.kaligrafi(
    warna: Color,
    latar: Color,
    fase: Float,
    variasi: Int,
    pengukur: TextMeasurer
) {
    // Cahaya di belakang kaligrafi: lingkaran lembut yang mengembang-mengempis.
    val denyut = 0.5f + 0.5f * kotakSin(fase)
    val pusat = Offset(
        size.width * if (variasi % 2 == 0) 0.80f else 0.20f,
        size.height * 0.42f
    )
    drawCircle(
        warna.copy(alpha = 0.05f + 0.05f * denyut),
        size.minDimension * (0.34f + 0.04f * denyut),
        pusat
    )
    drawCircle(warna.copy(alpha = 0.10f), size.minDimension * 0.20f, pusat, style = Stroke(width = 1.6f))

    // DrawScope sendiri adalah Density, jadi ukuran huruf bisa mengikuti kanvas.
    val ukuranHuruf = (size.minDimension * 0.19f).toSp()
    val hasil = pengukur.measure(
        text = "محمد",
        style = TextStyle(
            color = warna.copy(alpha = 0.17f + 0.05f * denyut),
            fontSize = ukuranHuruf,
            fontWeight = FontWeight.Bold
        ),
        maxLines = 1
    )
    drawText(
        textLayoutResult = hasil,
        topLeft = Offset(
            pusat.x - hasil.size.width / 2f,
            pusat.y - hasil.size.height / 2f
        )
    )

    // Ornamen islami di sudut + titik-titik cahaya yang naik.
    val jari = size.minDimension * 0.026f
    listOf(
        Offset(size.width * 0.08f, size.height * 0.12f),
        Offset(size.width * 0.92f, size.height * 0.12f),
        Offset(size.width * 0.08f, size.height * 0.88f),
        Offset(size.width * 0.92f, size.height * 0.88f),
        Offset(size.width * 0.06f, size.height * 0.50f),
        Offset(size.width * 0.94f, size.height * 0.50f)
    ).forEachIndexed { i, titik ->
        bintangDelapan(titik.x, titik.y, jari, warna.copy(alpha = 0.16f), jari * 0.18f, fase * 40f + i * 20f)
    }
    repeat(14) { i ->
        val naik = (fase + i * 0.071f) % 1f
        val x = size.width * (0.10f + 0.80f * ((i * 29 % 100) / 100f))
        val y = size.height * (1f - naik)
        val alfa = 0.12f * (1f - naik)
        drawCircle(warna.copy(alpha = alfa), size.minDimension * 0.006f, Offset(x, y))
    }
    listOf(
        Offset(0f, 0f) to 0f,
        Offset(size.width, size.height) to 180f
    ).forEach { (titik, dasar) ->
        rotate(dasar, titik) {
            val lengkung = size.minDimension * 0.22f
            val path = Path().apply {
                moveTo(titik.x, titik.y + lengkung)
                quadraticTo(titik.x, titik.y, titik.x + lengkung, titik.y)
            }
            drawPath(path, warna.copy(alpha = 0.14f), style = Stroke(width = 2.2f))
            drawPath(path, latar.copy(alpha = 0.18f), style = Stroke(width = 0.8f))
        }
    }
}

private fun DrawScope.miraj(warna: Color, fase: Float, variasi: Int) {
    // Bintang berkelip (langit malam perjalanan Isra).
    repeat(26) { i ->
        val tw = 0.5f + 0.5f * kotakSin(fase * 2.4f + i * 0.27f)
        val x = size.width * ((i * 41 % 100) / 100f)
        val y = size.height * ((i * 67 % 62) / 100f)
        drawCircle(warna.copy(alpha = 0.06f + 0.18f * tw), size.minDimension * 0.005f * (1f + tw), Offset(x, y))
    }
    // Bulan sabit.
    bulanSabit(size.width * 0.16f, size.height * 0.18f, size.minDimension * 0.07f, warna.copy(alpha = 0.22f), Color.Transparent)

    // Berkas cahaya naik: garis-garis vertikal tipis yang bergerak.
    val tinggi = size.height
    repeat(5) { i ->
        val x = size.width * (0.30f + 0.10f * i)
        val geser = ((fase + i * 0.2f) % 1f) * tinggi * 0.8f
        drawLine(
            warna.copy(alpha = 0.10f),
            Offset(x, tinggi * 0.85f - geser),
            Offset(x, tinggi * 0.62f - geser),
            strokeWidth = size.minDimension * 0.006f
        )
    }

    // Siluet kubah & menara di kaki layar.
    val tinggiKubah = size.height * (if (variasi == 3) 0.26f else 0.20f)
    val lebarKubah = size.width * (if (variasi == 3) 0.20f else 0.15f)
    kubah(size.width * 0.50f - lebarKubah / 2f, size.height, lebarKubah, tinggiKubah, warna.copy(alpha = 0.14f))
    if (variasi != 2) {
        menara(size.width * (0.50f - 0.13f), size.height, size.minDimension * 0.032f, tinggiKubah * 1.5f, warna.copy(alpha = 0.12f))
        menara(size.width * (0.50f + 0.13f), size.height, size.minDimension * 0.032f, tinggiKubah * 1.35f, warna.copy(alpha = 0.12f))
    }
    // Cakrawala tipis.
    drawLine(
        warna.copy(alpha = 0.12f),
        Offset(0f, size.height * 0.995f),
        Offset(size.width, size.height * 0.995f),
        strokeWidth = 1.6f
    )
}

private fun DrawScope.pesantren(warna: Color, latar: Color, fase: Float, variasi: Int) {
    // Pagar bambu di kaki layar.
    val tinggiPagar = size.height * 0.10f
    val jarak = size.width / 26f
    var x = 0f
    var i = 0
    while (x < size.width) {
        val ayun = kotakSin(fase + i * 0.13f) * 1.6f
        drawLine(
            warna.copy(alpha = 0.12f),
            Offset(x + ayun, size.height),
            Offset(x + ayun, size.height - tinggiPagar),
            strokeWidth = jarak * 0.22f
        )
        // Simpul bambu.
        drawCircle(
            warna.copy(alpha = 0.10f),
            jarak * 0.11f,
            Offset(x + ayun, size.height - tinggiPagar * 0.55f)
        )
        x += jarak
        i++
    }
    drawLine(
        warna.copy(alpha = 0.10f),
        Offset(0f, size.height - tinggiPagar * 0.9f),
        Offset(size.width, size.height - tinggiPagar * 0.9f),
        strokeWidth = 2f
    )

    // Kubah pesantren + bulan sabit di atasnya.
    val tinggiKubah = size.height * 0.18f
    val lebarKubah = size.width * 0.16f
    kubah(size.width * 0.5f - lebarKubah / 2f, size.height - tinggiPagar * 0.9f, lebarKubah, tinggiKubah, warna.copy(alpha = 0.14f))
    bulanSabit(
        size.width * 0.5f, size.height - tinggiPagar * 0.9f - tinggiKubah - size.minDimension * 0.02f,
        size.minDimension * 0.035f, warna.copy(alpha = 0.20f), latar
    )

    // Tumpukan kitab di kiri bawah.
    val dasarKitab = size.height - tinggiPagar * 1.15f
    kitab(size.minDimension * 0.04f, dasarKitab - size.height * 0.06f, size.minDimension * 0.20f, warna.copy(alpha = 0.16f))

    // Bintang kecil di langit + ornamen sudut kanan atas.
    repeat(12) { k ->
        val tw = 0.5f + 0.5f * kotakSin(fase * 2.2f + k * 0.4f)
        val sx = size.width * (0.05f + 0.90f * ((k * 37 % 100) / 100f))
        val sy = size.height * (0.05f + 0.45f * ((k * 61 % 100) / 100f))
        if (!kotakTengah(sx, sy, 0.30f, 0.30f)) {
            drawCircle(warna.copy(alpha = 0.05f + 0.12f * tw), size.minDimension * 0.004f * (1f + tw), Offset(sx, sy))
        }
    }
    bintangDelapan(
        size.width * 0.92f, size.height * 0.10f,
        size.minDimension * 0.030f, warna.copy(alpha = 0.16f), 1.2f, fase * 25f
    )
    if (variasi >= 2) {
        bintangDelapan(
            size.width * 0.08f, size.height * 0.10f,
            size.minDimension * 0.026f, warna.copy(alpha = 0.14f), 1.2f, -fase * 25f
        )
    }
}

private fun DrawScope.bunga(warna: Color, fase: Float, variasi: Int) {
    // Lengkung pelaminan di atas.
    val lengkung = size.minDimension * 0.34f
    val path = Path().apply {
        moveTo(0f, size.height * 0.16f)
        quadraticTo(size.width * 0.5f, size.height * 0.16f - lengkung, size.width, size.height * 0.16f)
    }
    drawPath(path, warna.copy(alpha = 0.16f), style = Stroke(width = 3f))

    // Kelopak yang melayang turun.
    val jumlah = if (variasi == 3) 16 else 12
    repeat(jumlah) { i ->
        val turun = (fase + i * 0.083f) % 1f
        val x = size.width * (0.05f + 0.90f * ((i * 43 % 100) / 100f)) +
            kotakSin(fase * 2f + i) * size.width * 0.02f
        val y = size.height * (0.05f + 0.9f * turun)
        val alfa = 0.10f * (1f - turun) + 0.03f
        kelopak(x, y, size.minDimension * 0.012f, warna.copy(alpha = alfa), fase * 200f + i * 40f)
    }
    // Bunga besar redup di dua sudut.
    kelopak(size.width * 0.10f, size.height * 0.86f, size.minDimension * 0.075f, warna.copy(alpha = 0.10f), fase * 30f)
    kelopak(size.width * 0.90f, size.height * 0.12f, size.minDimension * 0.060f, warna.copy(alpha = 0.10f), -fase * 30f)
}

private fun DrawScope.geometri(warna: Color, fase: Float, variasi: Int) {
    val jarak = size.minDimension * (0.16f + 0.02f * (variasi % 2))
    val geser = fase * jarak
    var x = -size.height + geser
    while (x < size.width) {
        drawLine(
            warna.copy(alpha = 0.06f),
            Offset(x, 0f),
            Offset(x + size.height, size.height),
            strokeWidth = 1.2f
        )
        x += jarak
    }
    // Kurung sudut yang mengecil-membesar.
    val kotak = size.minDimension * (0.10f + 0.012f * kotakSin(fase))
    val tebal = 2.4f
    listOf(
        Offset(0f, 0f) to Pair(1f, 1f),
        Offset(size.width, 0f) to Pair(-1f, 1f),
        Offset(0f, size.height) to Pair(1f, -1f),
        Offset(size.width, size.height) to Pair(-1f, -1f)
    ).forEach { (titik, arah) ->
        val (sx, sy) = arah
        drawLine(warna.copy(alpha = 0.18f), titik, Offset(titik.x + kotak * sx, titik.y), strokeWidth = tebal)
        drawLine(warna.copy(alpha = 0.18f), titik, Offset(titik.x, titik.y + kotak * sy), strokeWidth = tebal)
    }
    // Satu garis aksen bergerak di tengah bawah (penanda "siaran").
    val p = (fase * 1.4f) % 1f
    drawLine(
        warna.copy(alpha = 0.22f),
        Offset(size.width * (0.1f + 0.6f * p), size.height * 0.96f),
        Offset(size.width * (0.2f + 0.6f * p), size.height * 0.96f),
        strokeWidth = 3f
    )
}

private fun DrawScope.bokeh(warna: Color, fase: Float, variasi: Int) {
    val jumlah = 9 + variasi * 2
    repeat(jumlah) { i ->
        val naik = (fase + i * 0.11f) % 1f
        val x = size.width * (0.04f + 0.92f * ((i * 53 % 100) / 100f))
        val y = size.height * (1.05f - naik * 1.1f)
        val jari = size.minDimension * (0.03f + 0.045f * ((i * 31 % 100) / 100f))
        val alfa = 0.05f + 0.05f * kotakSin(fase * 2f + i)
        drawCircle(warna.copy(alpha = alfa), jari, Offset(x, y))
    }
}

// ---------------------------------------------------------------- bentuk

private fun DrawScope.bintangDelapan(
    cx: Float,
    cy: Float,
    jari: Float,
    warna: Color,
    tebal: Float,
    rotasi: Float
) {
    val path = Path()
    val langkah = PI / 8.0
    for (i in 0 until 16) {
        val r = if (i % 2 == 0) jari else jari * 0.55f
        val sudut = Math.toRadians(rotasi.toDouble()) + i * langkah
        val x = cx + cos(sudut).toFloat() * r
        val y = cy + sin(sudut).toFloat() * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, warna, style = Stroke(width = tebal.coerceAtLeast(0.8f)))
}

/**
 * Bulan sabit digambar sebagai **selisih dua lingkaran** (bukan menimpa dengan
 * warna latar), supaya tetap benar di atas gradasi dan di banner teks berjalan
 * yang latarnya transparan.
 */
private fun DrawScope.bulanSabit(cx: Float, cy: Float, jari: Float, warna: Color, latar: Color) {
    val luar = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                offset = Offset(cx - jari, cy - jari),
                size = Size(jari * 2f, jari * 2f)
            )
        )
    }
    val dalam = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                offset = Offset(cx - jari + jari * 0.62f, cy - jari - jari * 0.16f),
                size = Size(jari * 1.68f, jari * 1.68f)
            )
        )
    }
    val sabit = Path().apply {
        op(luar, dalam, androidx.compose.ui.graphics.PathOperation.Difference)
    }
    drawPath(sabit, warna)
    // Bintang kecil di dekat bulan (khas ornamen islami).
    drawCircle(
        warna.copy(alpha = warna.alpha * 0.9f),
        jari * 0.16f,
        Offset(cx + jari * 0.95f, cy + jari * 0.55f)
    )
}

private fun DrawScope.lentera(cx: Float, cy: Float, jari: Float, warna: Color, nyala: Float) {
    // Badan lentera: trapesium membulat.
    val path = Path().apply {
        moveTo(cx - jari * 0.55f, cy - jari * 0.75f)
        lineTo(cx + jari * 0.55f, cy - jari * 0.75f)
        lineTo(cx + jari * 0.78f, cy + jari * 0.55f)
        lineTo(cx - jari * 0.78f, cy + jari * 0.55f)
        close()
    }
    drawPath(path, warna.copy(alpha = warna.alpha * (0.55f + 0.45f * nyala)))
    // Atap & dasar.
    drawLine(warna, Offset(cx - jari * 0.55f, cy - jari * 0.75f), Offset(cx + jari * 0.55f, cy - jari * 0.75f), strokeWidth = jari * 0.20f)
    drawLine(warna, Offset(cx - jari * 0.78f, cy + jari * 0.55f), Offset(cx + jari * 0.78f, cy + jari * 0.55f), strokeWidth = jari * 0.16f)
    // Nyala di dalam.
    drawCircle(Color(0xFFFFE7A3).copy(alpha = 0.10f + 0.14f * nyala), jari * 0.26f, Offset(cx, cy))
    // Rumbai bawah.
    drawLine(warna, Offset(cx, cy + jari * 0.55f), Offset(cx, cy + jari * 0.85f), strokeWidth = jari * 0.10f)
}

private fun DrawScope.ketupat(cx: Float, cy: Float, jari: Float, warna: Color) {
    fun wajik(ukuran: Float) {
        val path = Path().apply {
            moveTo(cx, cy - ukuran)
            lineTo(cx + ukuran, cy)
            lineTo(cx, cy + ukuran)
            lineTo(cx - ukuran, cy)
            close()
        }
        drawPath(path, warna, style = Stroke(width = ukuran * 0.16f))
    }
    wajik(jari)
    rotate(45f, Offset(cx, cy)) {
        val path = Path().apply {
            moveTo(cx, cy - jari * 0.72f)
            lineTo(cx + jari * 0.72f, cy)
            lineTo(cx, cy + jari * 0.72f)
            lineTo(cx - jari * 0.72f, cy)
            close()
        }
        drawPath(path, warna.copy(alpha = warna.alpha * 0.6f), style = Stroke(width = jari * 0.10f))
    }
    // Tali gantung.
    drawLine(warna.copy(alpha = warna.alpha * 0.7f), Offset(cx, cy - jari), Offset(cx, cy - jari * 1.8f), strokeWidth = jari * 0.08f)
}

private fun DrawScope.kubah(kiri: Float, dasar: Float, lebar: Float, tinggi: Float, warna: Color) {
    val path = Path().apply {
        moveTo(kiri, dasar)
        lineTo(kiri, dasar - tinggi * 0.45f)
        cubicTo(
            kiri, dasar - tinggi * 0.80f,
            kiri + lebar * 0.5f, dasar - tinggi,
            kiri + lebar, dasar - tinggi * 0.45f
        )
        lineTo(kiri + lebar, dasar)
        close()
    }
    drawPath(path, warna)
    // Ujung kubah.
    drawLine(
        warna,
        Offset(kiri + lebar * 0.5f, dasar - tinggi),
        Offset(kiri + lebar * 0.5f, dasar - tinggi * 1.18f),
        strokeWidth = lebar * 0.05f
    )
}

private fun DrawScope.menara(x: Float, dasar: Float, lebar: Float, tinggi: Float, warna: Color) {
    drawRect(warna, topLeft = Offset(x, dasar - tinggi), size = Size(lebar, tinggi))
    val puncak = Path().apply {
        moveTo(x - lebar * 0.35f, dasar - tinggi)
        lineTo(x + lebar * 0.5f, dasar - tinggi - lebar * 1.1f)
        lineTo(x + lebar * 1.35f, dasar - tinggi)
        close()
    }
    drawPath(puncak, warna)
}

private fun DrawScope.kitab(x: Float, y: Float, lebar: Float, warna: Color) {
    val tinggi = lebar * 0.16f
    for (i in 0 until 3) {
        val naik = i * tinggi * 1.1f
        val path = Path().apply {
            moveTo(x, y - naik)
            lineTo(x + lebar, y - naik - tinggi * 0.35f)
            lineTo(x + lebar, y - naik - tinggi)
            lineTo(x, y - naik - tinggi * 0.65f)
            close()
        }
        drawPath(path, warna.copy(alpha = warna.alpha * (0.9f - i * 0.15f)))
    }
    drawLine(warna, Offset(x, y), Offset(x + lebar, y - tinggi * 0.35f), strokeWidth = tinggi * 0.14f)
}

private fun DrawScope.kelopak(cx: Float, cy: Float, jari: Float, warna: Color, rotasi: Float) {
    repeat(5) { i ->
        rotate(rotasi + i * 72f, Offset(cx, cy)) {
            drawOval(
                warna,
                topLeft = Offset(cx - jari * 0.30f, cy - jari),
                size = Size(jari * 0.60f, jari * 1.05f)
            )
        }
    }
    drawCircle(warna.copy(alpha = warna.alpha * 1.2f), jari * 0.22f, Offset(cx, cy))
}

// ---------------------------------------------------------------- bantu

private fun kotakSin(nilai: Float): Float = sin(nilai * 2.0 * PI).toFloat()

private fun DrawScope.kotakTengah(x: Float, y: Float, bagianX: Float, bagianY: Float): Boolean {
    val dx = kotakAbs(x / size.width - 0.5f)
    val dy = kotakAbs(y / size.height - 0.5f)
    return dx < bagianX / 2f && dy < bagianY / 2f
}

private fun kotakAbs(nilai: Float): Float = if (nilai < 0f) -nilai else nilai
