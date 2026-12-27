package com.tanwir.studio.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Perkakas **mode lanskap ringkas** (Iterasi 64).
 *
 * Masalah nyata di perangkat pengguna (laporan 27 Des 2026, disertai tangkapan
 * layar): saat HP dimiringkan, tinggi layar hanya ±335 dp setelah ruang kapsul
 * navigasi. Header besar (kartu acara ±210 dp, judul dua baris, spanduk status)
 * memakan hampir seluruh ruang sehingga daftar agenda/slide/media tampak
 * terpotong dan aplikasi terasa "tidak bisa diapa-apakan".
 *
 * Prinsip perbaikannya:
 * 1. Di lanskap, judul & tombol pindah ke **satu baris 44 dp** (fungsi header
 *    tetap ada, hanya bentuknya diringkas).
 * 2. Tab memakai **bilah 38 dp** dengan garis penanda, bukan `TabRow` 48 dp
 *    yang juga menambah jarak.
 * 3. Konten memakai sisa tinggi; yang tidak muat tetap bisa digulir.
 */
@Composable
fun lanskapSekarang(): Boolean =
    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

/** Tinggi bar judul ringkas — dipakai juga oleh layar yang menyusun sendiri. */
val TinggiBarRingkas = 44.dp

/** Tinggi bilah tab ringkas. */
val TinggiTabRingkas = 38.dp

/**
 * Bar judul setinggi 44 dp: tombol kembali (opsional), judul satu baris, dan
 * aksi tambahan pemanggil. Menggantikan `TopAppBar` 64 dp di lanskap.
 */
@Composable
fun TopBarRingkas(
    judul: String,
    onBack: (() -> Unit)? = null,
    aksi: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        // TopAppBar biasa mengurus inset status bar sendiri; bar ringkas ini
        // harus melakukannya agar tidak tertutup jam/notifikasi di lanskap.
        modifier = Modifier.statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(TinggiBarRingkas)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(TinggiBarRingkas)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Box(Modifier.size(6.dp))
            }
            Text(
                judul,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            aksi()
        }
    }
}

/**
 * Bilah tab ringkas 38 dp: label + garis penanda tipis. Dipakai di lanskap untuk
 * menggantikan `TabRow` yang lebih tinggi.
 */
@Composable
fun TabRingkas(
    labels: List<String>,
    terpilih: Int,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(TinggiTabRingkas),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val aktif = index == terpilih
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(
                        if (aktif) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        else Color.Transparent
                    )
                    .clickable { onPilih(index) },
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal,
                        color = if (aktif) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            if (aktif) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                )
            }
        }
    }
}
