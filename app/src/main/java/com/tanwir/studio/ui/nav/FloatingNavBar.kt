package com.tanwir.studio.ui.nav

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsRemote
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsRemote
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
 * Navigasi **rel samping** (Iterasi 64/65).
 *
 * Dipakai di lanskap: rel tegak selebar 78 dp, tinggi penuh, sehingga seluruh
 * tinggi layar menjadi milik konten (kapsul bawah sebelumnya memakan 58 dp).
 * Sejak Iterasi 65 posisinya mengikuti pilihan pengguna — kiri atau kanan —
 * dan isinya sama dengan dock tegak supaya tidak perlu belajar ulang.
 */
@Composable
fun NavRailSamping(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Bila diisi, muncul tombol ✕ untuk menyembunyikan rel (Iterasi 66). */
    onSembunyi: (() -> Unit)? = null
) {
    val haptik = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxHeight()
            // Menghindari status bar (atas) dan bilah gestur (sisi/bawah).
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .width(78.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp),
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
                .padding(horizontal = 2.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (onSembunyi != null) {
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onSembunyi),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Sembunyikan navigasi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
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
