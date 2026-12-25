package com.tanwir.majelisdisplay.ui.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Satu tujuan pada navigasi melayang.
 */
data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Tujuan tingkat atas yang muncul pada navigasi melayang. Urutannya mengikuti
 * alur kerja operator: siapkan acara → pilih tampilan → ambil media → kendalikan
 * dari HP → atur.
 */
val topLevelDestinations: List<NavDestination> = listOf(
    NavDestination(Routes.DASHBOARD, "Acara", Icons.Filled.Event),
    NavDestination(Routes.STUDIO, "Studio", Icons.Filled.AutoAwesome),
    NavDestination(Routes.MEDIA, "Media", Icons.Filled.PhotoLibrary),
    NavDestination(Routes.REMOTE, "Remote", Icons.Filled.SettingsRemote),
    NavDestination(Routes.SETTINGS, "Atur", Icons.Filled.Settings)
)

/**
 * Navigasi bawah bergaya "floating": kapsul melayang dengan sudut membulat,
 * bayangan lembut, dan pil penanda tujuan aktif yang melebar halus.
 */
@Composable
fun FloatingNavBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .navigationBarsPadding()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 3.dp,
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            topLevelDestinations.forEach { destination ->
                val selected = currentRoute == destination.route
                NavPill(
                    destination = destination,
                    selected = selected,
                    onClick = { if (!selected) onSelect(destination.route) }
                )
            }
        }
    }
}

@Composable
private fun NavPill(
    destination: NavDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant
    val pillColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
        else Color.Transparent,
        animationSpec = tween(220),
        label = "pillColor"
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(pillColor)
            .clickable(onClick = onClick)
            .padding(horizontal = if (selected) 12.dp else 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = destination.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
            exit = fadeOut(tween(90)) + shrinkHorizontally(tween(140))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tint
                )
            }
        }
    }
}
