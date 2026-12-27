package com.tanwir.studio.ui.nav

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sisi tempat navigasi melayang berada (Iterasi 65).
 *
 * Pengguna meminta navigasi tegak **melayang di tepi kanan** seperti panel tepi
 * Android terbaru, bisa disembunyikan, dan bisa dipindah ke kiri. Pilihannya
 * diingat antar sesi memakai `SharedPreferences` (tidak perlu migrasi Room).
 */
enum class SisiNav { KIRI, KANAN }

object NavDockPrefs {
    private const val BERKAS = "tanwir_nav_dock"
    private const val KUNCI_SISI = "sisi"
    private const val KUNCI_TERBUKA = "terbuka"

    private fun prefs(context: Context) =
        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)

    fun sisi(context: Context): SisiNav {
        val nilai = prefs(context).getString(KUNCI_SISI, SisiNav.KANAN.name)
        return runCatching { SisiNav.valueOf(nilai ?: SisiNav.KANAN.name) }
            .getOrDefault(SisiNav.KANAN)
    }

    fun simpanSisi(context: Context, sisi: SisiNav) {
        prefs(context).edit().putString(KUNCI_SISI, sisi.name).apply()
    }

    /** Apakah dock terakhir ditinggalkan dalam keadaan terbuka. */
    fun terbuka(context: Context): Boolean = prefs(context).getBoolean(KUNCI_TERBUKA, true)

    fun simpanTerbuka(context: Context, terbuka: Boolean) {
        prefs(context).edit().putBoolean(KUNCI_TERBUKA, terbuka).apply()
    }
}

/**
 * Navigasi **dock tegak melayang** untuk posisi tegak (Iterasi 65).
 *
 * Bentuknya: kapsul tegak 56 dp di tepi layar, berisi lima tujuan (ikon + label
 * kecil), tombol pindah sisi, dan tombol sembunyikan. Setelah disembunyikan,
 * yang tersisa hanya pegangan tipis 14×64 dp di tepi — sekali ketuk, dock
 * terbuka lagi. Isi konten tidak bergeser karena dock mengapung di atasnya.
 */
@Composable
fun NavDockTegak(
    currentRoute: String?,
    sisi: SisiNav,
    terbuka: Boolean,
    onTerbuka: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    onPindahSisi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptik = LocalHapticFeedback.current

    Box(
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = terbuka,
            enter = fadeIn(tween(160)) + expandHorizontally(tween(200)),
            exit = fadeOut(tween(120)) + shrinkHorizontally(tween(160))
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 16.dp,
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.26f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    topLevelDestinations.forEach { destination ->
                        val selected = currentRoute == destination.route
                        Column(
                            modifier = Modifier
                                .width(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !selected) {
                                    haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelect(destination.route)
                                }
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (selected) destination.iconAktif else destination.icon,
                                contentDescription = destination.label,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                destination.label,
                                fontSize = 9.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        Modifier
                            .width(34.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    )
                    Row(
                        Modifier.width(54.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockAksi(
                            ikon = if (sisi == SisiNav.KANAN) Icons.Rounded.KeyboardArrowLeft
                            else Icons.Rounded.KeyboardArrowRight,
                            deskripsi = if (sisi == SisiNav.KANAN) "Pindah navigasi ke kiri"
                            else "Pindah navigasi ke kanan",
                            onClick = {
                                haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPindahSisi()
                            }
                        )
                        DockAksi(
                            ikon = Icons.Rounded.Close,
                            deskripsi = "Sembunyikan navigasi",
                            onClick = {
                                haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTerbuka(false)
                            }
                        )
                    }
                }
            }
        }

        if (!terbuka) {
            // Pegangan sempit: menandakan navigasi masih ada tanpa menutupi isi.
            Surface(
                modifier = Modifier
                    .height(64.dp)
                    .width(16.dp)
                    .clickable {
                        haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTerbuka(true)
                    },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 10.dp,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.DragHandle,
                        contentDescription = "Buka navigasi",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockAksi(
    ikon: androidx.compose.ui.graphics.vector.ImageVector,
    deskripsi: String,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            ikon,
            contentDescription = deskripsi,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.size(16.dp)
        )
    }
}
