package com.tanwir.majelisdisplay.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tanwir.majelisdisplay.R
import com.tanwir.majelisdisplay.domain.Brand

/**
 * Warna latar kartu brand. Logo resmi Tanwir Studio dibuat untuk **latar hitam**
 * (sama dengan ikon aplikasi dan latar aslinya), jadi logo selalu ditempel di
 * atas hitam ini — bukan di atas latar tema terang.
 */
private val BrandHitam = Color(0xFF000000)

/**
 * Lambang resmi Tanwir Studio (emblem "T") dengan latar transparan.
 * Dipakai di Beranda, panduan, dan langkah awal sebagai penanda visual.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    contentDescription: String? = Brand.NAME
) {
    Image(
        painter = painterResource(R.drawable.logo_mark),
        contentDescription = contentDescription,
        modifier = modifier.size(size)
    )
}

/**
 * Logo lengkap Tanwir Studio (lambang + nama + tulisan Arab + tagline)
 * di atas kartu navy. Bisa dipakai tanpa keterangan tambahan lewat
 * [showDetails] = false bila sekitarnya sudah menjelaskan brand.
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
            .background(BrandHitam, RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo_lockup),
            contentDescription = "Logo ${Brand.NAME}",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(logoHeight)
        )
        if (showDetails) {
            Text(
                "${Brand.NAME_ARABIC} · ${Brand.MEANING}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                Brand.CATEGORY,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFC24B),
                textAlign = TextAlign.Center
            )
            Text(
                Brand.TAGLINE,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFBFD4F2),
                textAlign = TextAlign.Center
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
            // Satu baris + elipsis agar kepala layar tidak bertambah tinggi
            // saat ruang sempit (banyak tombol aksi di kanan).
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
            .background(BrandHitam, RoundedCornerShape(size * 0.24f)),
        contentAlignment = Alignment.Center
    ) {
        BrandMark(size = size * 0.78f)
    }
}
