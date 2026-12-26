package com.tanwir.majelisdisplay.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.majelisdisplay.domain.Brand
import kotlin.math.abs
import kotlin.math.min

/**
 * Warna brand yang dipakai di seluruh aplikasi.
 *
 * Latar selalu **hitam** karena logo resmi Tanwir Studio dibuat untuk latar
 * hitam; teks brand ditulis sebagai TEKS (bukan gambar), jadi tidak pernah
 * pecah/blur di ukuran apa pun.
 */
object BrandColors {
    val Hitam = Color(0xFF000000)
    val HitamLembut = Color(0xFF0A0E17)
    val Emas = Color(0xFFFFC24B)
    val EmasTua = Color(0xFFF2A007)
    val Biru = Color(0xFF2E7DFF)
    val BiruMuda = Color(0xFF39D2FF)
    val Putih = Color(0xFFFFFFFF)
    val AbuTerang = Color(0xFFBFD4F2)
}

/**
 * Lambang resmi Tanwir Studio — **digambar sebagai vektor**, bukan gambar tempelan.
 *
 * Bentuknya: bingkai bidik (viewfinder) berwarna emas dengan monogram **T** di
 * tengah, dan satu titik biru yang mengisi sudut dalam huruf T (penanda rekam).
 * Empat siku bingkai melambangkan empat peran studio — layar, remote, kamera,
 * dan rekap — sedangkan huruf T adalah huruf awal Tanwir.
 *
 * Karena seluruhnya `Canvas`, ukurannya bisa berapa pun (ikon 48 dp sampai
 * splash layar besar) tanpa pecah. Penulisannya sama dengan
 * `tools/gambar_logo.py` yang membuat ikon aplikasi, jadi ikon dan lambang di
 * dalam aplikasi selalu identik.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    contentDescription: String? = Brand.NAME,
    tampilTitik: Boolean = true
) {
    Canvas(
        modifier
            .size(size)
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
            }
    ) {
        val s = this.size.minDimension
        val u = s / 1024f

        val emas = Brush.linearGradient(
            colors = listOf(Color(0xFFFFF2C4), Color(0xFFFFC24B), Color(0xFFCE7C12)),
            start = Offset(s * 0.22f, 0f),
            end = Offset(s * 0.82f, s)
        )
        val tebal = 46f * u
        val arm = 168f * u

        fun batang(x0: Float, y0: Float, x1: Float, y1: Float) {
            drawRoundRect(
                brush = emas,
                topLeft = Offset(min(x0, x1), min(y0, y1)),
                size = Size(abs(x1 - x0), abs(y1 - y0)),
                cornerRadius = CornerRadius(tebal / 2f)
            )
        }

        // Empat siku bingkai bidik.
        listOf(
            listOf(150f, 150f, 1f, 1f),
            listOf(874f, 150f, -1f, 1f),
            listOf(150f, 874f, 1f, -1f),
            listOf(874f, 874f, -1f, -1f)
        ).forEach { (cx, cy, dx, dy) ->
            batang(cx * u, (cy - 23f) * u, (cx + dx * arm) * u, (cy + 23f) * u)
            batang((cx - 23f) * u, cy * u, (cx + 23f) * u, (cy + dy * arm) * u)
            // Isi pertemuan dua batang agar sikunya mulus (tidak berlubang).
            drawCircle(brush = emas, radius = tebal / 2f, center = Offset(cx * u, cy * u))
        }

        // Monogram T: palang atas dan kaki.
        batang(318f * u, 318f * u, 706f * u, 404f * u)
        batang(472f * u, 404f * u, 552f * u, 704f * u)

        // Titik biru: penanda rekam yang mengisi sudut dalam huruf T.
        if (tampilTitik) {
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF7AF0FF), Color(0xFF1E6EF0)),
                    start = Offset(s * 0.58f, s * 0.46f),
                    end = Offset(s * 0.68f, s * 0.56f)
                ),
                radius = 46f * u,
                center = Offset(640f * u, 520f * u)
            )
        }
    }
}

/**
 * Nama brand dengan tipografi: TANWIR (putih, renggang) + STUDIO (emas, renggang)
 * + tulisan Arab + tagline. Semua teks vektor, jadi tidak pernah blur.
 */
@Composable
fun TanwirWordmark(
    modifier: Modifier = Modifier,
    ukuran: TextUnit = 22.sp,
    warnaUtama: Color = BrandColors.Putih,
    warnaAksen: Color = BrandColors.Emas,
    tampilkanArab: Boolean = true,
    tampilkanTagline: Boolean = true,
    tampilkanKategori: Boolean = false,
    rata: TextAlign = TextAlign.Center
) {
    Column(
        modifier = modifier,
        horizontalAlignment = when (rata) {
            TextAlign.Start -> Alignment.Start
            TextAlign.End -> Alignment.End
            else -> Alignment.CenterHorizontally
        }
    ) {
        Text(
            text = "TANWIR",
            color = warnaUtama,
            fontSize = (ukuran.value * 1.32f).sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (ukuran.value * 0.16f).sp,
            textAlign = rata,
            maxLines = 1
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = (ukuran.value * 0.04f).dp)
        ) {
            GarisAksen(lebar = (ukuran.value * 1.1f).dp)
            Text(
                text = "S T U D I O",
                color = warnaAksen,
                fontSize = (ukuran.value * 0.78f).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (ukuran.value * 0.12f).sp,
                textAlign = rata,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = (ukuran.value * 0.28f).dp)
            )
            GarisAksen(lebar = (ukuran.value * 1.1f).dp)
        }
        if (tampilkanArab) {
            Text(
                text = Brand.NAME_ARABIC,
                color = warnaAksen,
                fontSize = (ukuran.value * 1.05f).sp,
                fontWeight = FontWeight.Medium,
                textAlign = rata,
                modifier = Modifier.padding(top = (ukuran.value * 0.10f).dp)
            )
        }
        if (tampilkanTagline) {
            Text(
                text = Brand.TAGLINE,
                color = BrandColors.AbuTerang,
                fontSize = (ukuran.value * 0.62f).sp,
                fontStyle = FontStyle.Italic,
                textAlign = rata,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = (ukuran.value * 0.12f).dp)
            )
        }
        if (tampilkanKategori) {
            Text(
                text = Brand.CATEGORY.uppercase(),
                color = warnaAksen,
                fontSize = (ukuran.value * 0.42f).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (ukuran.value * 0.10f).sp,
                textAlign = rata,
                modifier = Modifier
                    .padding(top = (ukuran.value * 0.34f).dp)
                    .border(
                        width = 1.dp,
                        color = warnaAksen.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(
                        horizontal = (ukuran.value * 0.45f).dp,
                        vertical = (ukuran.value * 0.16f).dp
                    )
            )
        }
    }
}

@Composable
private fun GarisAksen(lebar: Dp) {
    Box(
        Modifier
            .width(lebar)
            .height(2.dp)
            .background(BrandColors.Emas, RoundedCornerShape(2.dp))
    )
}

/**
 * Logo lengkap Tanwir Studio: emblem + nama brand bertipografi, di atas hitam.
 * Dipakai di panduan, Tentang, dan sebagai bahan splash animasi.
 */
@Composable
fun BrandLockupCard(
    modifier: Modifier = Modifier,
    showDetails: Boolean = true,
    logoHeight: Dp = 190.dp
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BrandColors.Hitam, RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                color = BrandColors.Emas.copy(alpha = 0.28f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BrandMark(size = logoHeight * 0.52f)
        TanwirWordmark(
            ukuran = maxOf(logoHeight.value / 9f, 13f).sp,
            tampilkanKategori = true
        )
        if (showDetails) {
            Text(
                "${Brand.NAME_ARABIC} · ${Brand.MEANING}",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.AbuTerang,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Baris judul kecil: lambang + nama brand, untuk kepala layar.
 */
@Composable
fun BrandHeaderRow(
    modifier: Modifier = Modifier,
    markSize: Dp = 30.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BrandMark(size = markSize)
        Column {
            Text(
                Brand.NAME,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                Brand.TAGLINE,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Kotak lambang berbingkai untuk pratinjau di layar pengaturan/panduan. */
@Composable
fun BrandMarkBadge(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(BrandColors.Hitam)
            .border(
                width = 1.dp,
                color = BrandColors.Emas.copy(alpha = 0.30f),
                shape = RoundedCornerShape(size * 0.24f)
            ),
        contentAlignment = Alignment.Center
    ) {
        BrandMark(size = size * 0.80f)
    }
}
