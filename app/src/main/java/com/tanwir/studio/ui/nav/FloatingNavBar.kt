package com.tanwir.studio.ui.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsRemote
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Satu tujuan pada navigasi melayang: punya ikon **garis** (belum dipilih) dan
 * ikon **isi** (sedang dipilih) supaya keadaannya terbaca tanpa membaca label.
 */
data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val iconAktif: ImageVector = icon
)

/**
 * Tujuan tingkat atas. Urutannya mengikuti alur kerja operator: siapkan acara →
 * pilih tampilan → ambil media → kendalikan dari HP → atur.
 */
val topLevelDestinations: List<NavDestination> = listOf(
    NavDestination(Routes.DASHBOARD, "Acara", Icons.Outlined.Event, Icons.Rounded.Event),
    NavDestination(Routes.STUDIO, "Studio", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    NavDestination(Routes.MEDIA, "Media", Icons.Outlined.PhotoLibrary, Icons.Rounded.PhotoLibrary),
    NavDestination(
        Routes.REMOTE,
        "Remote",
        Icons.Outlined.SettingsRemote,
        Icons.Rounded.SettingsRemote
    ),
    NavDestination(Routes.SETTINGS, "Atur", Icons.Outlined.Settings, Icons.Rounded.Settings)
)

/**
 * Navigasi bawah melayang (gaya 2026): kapsul gelap dengan garis tepi tipis,
 * pil aktif bergradasi emas→biru muda, ikon berganti isi saat dipilih, label
 * melebar halus, dan getar ringan saat berpindah.
 */
@Composable
fun FloatingNavBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptik = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .navigationBarsPadding()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 18.dp,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            topLevelDestinations.forEach { destination ->
                val selected = currentRoute == destination.route
                NavItem(
                    destination = destination,
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelect(destination.route)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    destination: NavDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "navTint"
    )
    val skala by animateFloatAsState(
        targetValue = if (selected) 1f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "navSkala"
    )
    val pilAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(220),
        label = "navPil"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(1.dp)
    ) {
        // Latar pil aktif (gradasi emas → biru muda), memudar saat tidak dipilih.
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { alpha = pilAlpha }
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (selected) 14.dp else 11.dp,
                vertical = 9.dp
            )
        ) {
            Icon(
                imageVector = if (selected) destination.iconAktif else destination.icon,
                contentDescription = destination.label,
                tint = tint,
                modifier = Modifier
                    .size(23.dp)
                    .graphicsLayer {
                        scaleX = skala
                        scaleY = skala
                    }
            )
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(160)) + expandHorizontally(tween(220)),
                exit = fadeOut(tween(80)) + shrinkHorizontally(tween(120))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Navigasi **rel kiri** untuk mode lanskap (Iterasi 64).
 *
 * Keluhan pengguna: saat HP dimiringkan, kapsul navigasi bawah tetap memakan
 * 58 dp tinggi yang sudah sangat sedikit. Di lanskap rel dipindah ke kiri
 * (lebar 78 dp, tinggi penuh), sehingga tinggi layar sepenuhnya bisa dipakai
 * konten. Isi & urutan tujuan sama dengan kapsul bawah supaya pengguna tidak
 * perlu belajar ulang.
 */
@Composable
fun NavRailLanskap(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptik = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxHeight()
            // Menghindari status bar (atas) dan bilah gestur (sisi/bawah).
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .width(78.dp)
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 14.dp,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.26f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 5.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            topLevelDestinations.forEach { destination ->
                val selected = currentRoute == destination.route
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !selected) {
                            haptik.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelect(destination.route)
                        }
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .padding(vertical = 5.dp, horizontal = 2.dp),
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
        }
    }
}
