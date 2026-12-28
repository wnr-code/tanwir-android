package com.tanwir.studio.ui.common

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role

/**
 * **Soft Tactile 3D** — standar tampilan resmi Tanwir.
 *
 * Tombol/kartu terlihat timbul karena bayangan lembut + gradasi vertikal tipis
 * (highlight di atas, bayangan di bawah). Saat ditekan, permukaan turun
 * (offset + elevasi mengecil) sehingga terasa seperti tombol fisik.
 */
object SoftTactile {

    val LightTop: Color = Color(0xFFFFFFFF)
    val LightBottom: Color = Color(0xFFF1F4EE)
    val ShadowSoft: Color = Color(0x33101418)

    /** Radius sudut standar untuk kartu & tombol. */
    val Radius: Dp = 18.dp
}

/** Permukaan timbul: bayangan lembut + gradasi; turun saat [pressed]. */
@Composable
fun Modifier.softSurface(
    shape: Shape = RoundedCornerShape(SoftTactile.Radius),
    color: Color = MaterialTheme.colorScheme.surface,
    pressed: Boolean = false,
    elevation: Dp = 6.dp,
    borderColor: Color? = null
): Modifier {
    val animated by animateDpAsState(
        targetValue = if (pressed) 1.dp else elevation,
        label = "softElevation"
    )
    // Mode gelap: highlight lebih tipis agar tidak terlihat pudar/berkabut.
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.45f
    val top = lerp(color, Color.White, if (dark) 0.08f else 0.16f)
    val bottom = lerp(color, Color.Black, if (dark) 0.12f else 0.05f)
    var modifier = this
        .shadow(
            elevation = animated,
            shape = shape,
            ambientColor = SoftTactile.ShadowSoft,
            spotColor = SoftTactile.ShadowSoft
        )
        .clip(shape)
        .background(Brush.verticalGradient(listOf(top, bottom)), shape)
    if (borderColor != null) {
        modifier = modifier.border(1.dp, borderColor, shape)
    }
    return modifier
}

/**
 * Tombol timbul 3D standar Tanwir. `filled = true` untuk aksi utama (emerald),
 * `false` untuk aksi sekunder (permukaan terang dengan garis lembut).
 */
@Composable
fun SoftButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val sink by animateDpAsState(
        targetValue = if (pressed && enabled) 2.dp else 0.dp,
        label = "softSink"
    )
    val shape = MaterialTheme.shapes.large
    val base = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant
        filled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }
    val content = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        filled -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .padding(top = sink)
            .softSurface(
                shape = shape,
                color = base,
                pressed = pressed,
                elevation = if (enabled) 6.dp else 2.dp,
                borderColor = if (filled) null else MaterialTheme.colorScheme.outlineVariant
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = {
                    // Umpan balik haptic ringan: terasa seperti tombol fisik.
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
            }
            Text(text, color = content, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Kartu timbul 3D (permukaan halus, sudut membulat, bayangan lembut). */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.medium
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    var base = modifier.softSurface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        pressed = pressed,
        elevation = 5.dp
    )
    if (onClick != null) {
        val haptics = LocalHapticFeedback.current
        base = base.clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    }
    Column(base, content = content)
}

/** Tombol ikon timbul 3D (dipakai di layar player/remote). */
@Composable
fun SoftIconButton(
    icon: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    /**
     * Latar tombol. `null` = ikut tema (permukaan). Panggung tayangan (video/slide
     * yang bisa terang) **wajib** memberi latar gelap: dulu warnanya dipilih lewat
     * `tint == Color.White`, padahal pemanggil mengirim `Color.White.copy(alpha=…)`
     * sehingga perbandingan itu tidak pernah benar — tombol jadi kotak putih tanpa
     * ikon di tema terang (laporan tangkapan layar Iterasi 89).
     */
    background: Color? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val sink by animateDpAsState(
        targetValue = if (pressed) 2.dp else 0.dp,
        label = "iconSink"
    )
    val shape = RoundedCornerShape(14.dp)
    val dasarAktif = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val base = background ?: if (active) dasarAktif else MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .padding(top = sink)
            .softSurface(shape = shape, color = base, pressed = pressed, elevation = 4.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(21.dp))
    }
}

/** Label kecil bertema (badge) dengan permukaan lembut. */
@Composable
fun SoftBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier
            .softSurface(
                shape = RoundedCornerShape(50),
                color = color.copy(alpha = 0.14f),
                elevation = 2.dp
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}
