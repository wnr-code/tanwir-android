package com.tanwir.majelisdisplay.ui.remote

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Palet "Neumorphism (Soft 3D) + Neon Glow" untuk remote operator.
 *
 * Aturan warna indikator (masing-masing beda, supaya operator tidak salah baca):
 * - Cyan   : layar/kendali AKTIF & sambungan sehat.
 * - Merah  : daya layar (padam) & siaran langsung/`LIVE`.
 * - Hijau  : kamera sedang mengirim gambar.
 * - Amber  : timer / pengingat acara.
 * - Ungu   : voting & permainan penonton.
 * - Abu    : fungsi non-aktif.
 */
object Neo {
    val Bg = Color(0xFF12182A)
    val Panel = Color(0xFF1B2437)
    val PanelUp = Color(0xFF26314A)
    val PanelDown = Color(0xFF141B2B)
    val Deep = Color(0xFF0C1120)
    val Shadow = Color(0xFF05080F)
    val Light = Color(0xFF445577)
    val Cyan = Color(0xFF2FE3F5)
    val Red = Color(0xFFFF4457)
    val Green = Color(0xFF3FE08B)
    val Amber = Color(0xFFFFC24B)
    val Purple = Color(0xFFB18CFF)
    val Text = Color(0xFFE9F1FB)
    val Dim = Color(0xFF93A4BF)
}

/** Ukuran yang dipakai seluruh remote; versi ringkas untuk layar pendek. */
data class NeoDimens(
    val pad: Dp = 8.dp,
    val gap: Dp = 6.dp,
    val kotak: Dp = 52.dp,
    val ikon: Dp = 19.dp,
    val teks: TextUnit = 9.sp,
    val mikro: TextUnit = 7.5.sp,
    val judul: TextUnit = 10.sp
) {
    companion object {
        val Normal = NeoDimens()
        val Ringkas = NeoDimens(
            pad = 6.dp,
            gap = 4.dp,
            kotak = 44.dp,
            ikon = 16.dp,
            teks = 8.sp,
            mikro = 7.sp,
            judul = 9.sp
        )
    }
}

val LocalNeoDimens = staticCompositionLocalOf { NeoDimens.Normal }

/**
 * Permukaan neumorphism: bayangan gelap lembut di kanan-bawah, pantulan
 * cahaya tipis di kiri-atas, dan permukaan bergradasi. Bila [glow] aktif,
 * permukaan diberi garis tepi menyala sesuai [accent].
 */
@Composable
fun NeoSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    accent: Color = Neo.Cyan,
    pressed: Boolean = false,
    glow: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier) {
        if (glow) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(accent.copy(alpha = 0.14f))
            )
        }
        // Bayangan lembut (dua lapis agar terasa empuk).
        Box(
            Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 4.dp)
                .clip(shape)
                .background(Neo.Shadow.copy(alpha = 0.55f))
        )
        Box(
            Modifier
                .matchParentSize()
                .offset(x = 1.dp, y = 2.dp)
                .clip(shape)
                .background(Neo.Shadow.copy(alpha = 0.40f))
        )
        // Pantulan cahaya tepi atas-kiri.
        Box(
            Modifier
                .matchParentSize()
                .offset(x = (-2).dp, y = (-2).dp)
                .clip(shape)
                .background(Neo.Light.copy(alpha = if (pressed) 0.12f else 0.26f))
        )
        // Permukaan utama.
        Box(
            Modifier
                .matchParentSize()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (pressed) Neo.PanelDown else Neo.PanelUp,
                            if (pressed) Neo.Deep else Neo.Panel
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.05f), shape)
        )
        if (glow) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(shape)
                    .border(1.dp, accent.copy(alpha = 0.85f), shape)
            )
        }
        content()
    }
}

/**
 * Tombol neumorphism: tampak timbul, dan "tenggelam" (mengecil + gradasi
 * terbalik) saat ditekan. Permukaan menyala sesuai [accent] bila [active].
 */
@Composable
fun NeoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Neo.Cyan,
    active: Boolean = false,
    enabled: Boolean = true,
    label: String? = null,
    icon: ImageVector? = null,
    bulat: Boolean = false,
    warnaTeks: Color? = null
) {
    val d = LocalNeoDimens.current
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val skala by animateFloatAsState(if (ditekan) 0.955f else 1f, label = "neo-tekan")
    val bentuk = if (bulat) CircleShape else RoundedCornerShape(14.dp)

    NeoSurface(
        modifier = modifier
            .scale(skala)
            .clickable(
                interactionSource = interaksi,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        shape = bentuk,
        accent = accent,
        pressed = ditekan,
        glow = active
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = when {
                            !enabled -> Neo.Dim.copy(alpha = 0.45f)
                            active -> accent
                            else -> warnaTeks ?: Neo.Text
                        },
                        modifier = Modifier.size(d.ikon)
                    )
                }
                if (label != null) {
                    if (icon != null) Spacer(Modifier.height(2.dp))
                    Text(
                        label,
                        fontSize = d.mikro,
                        lineHeight = d.mikro,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        color = when {
                            !enabled -> Neo.Dim.copy(alpha = 0.45f)
                            active -> accent
                            else -> warnaTeks ?: Neo.Dim
                        }
                    )
                }
            }
        }
    }
}

/** Kapsul (chip) kecil untuk pilihan sumber, tab, dan sakelar lapisan. */
@Composable
fun NeoPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = Neo.Cyan,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val d = LocalNeoDimens.current
    NeoSurface(
        modifier = modifier
            .height(30.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        accent = accent,
        glow = active
    ) {
        Box(Modifier.fillMaxSize().padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                text,
                fontSize = d.teks,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) accent else Neo.Dim
            )
        }
    }
}

/** Titik indikator warna + tulisan kecil. */
@Composable
fun NeoDot(text: String, color: Color, modifier: Modifier = Modifier) {
    val d = LocalNeoDimens.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = d.mikro, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Panel neumorphism dengan judul berwarna + tombol keterangan tersembunyi.
 * Keterangan dibuka lewat ikon ⓘ (tidak memakan ruang layar).
 */
@Composable
fun NeoPanel(
    judul: String,
    accent: Color,
    modifier: Modifier = Modifier,
    penjelasan: String = "",
    contoh: List<String> = emptyList(),
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val d = LocalNeoDimens.current
    NeoSurface(modifier = modifier, shape = RoundedCornerShape(18.dp), accent = accent) {
        Column(Modifier.fillMaxSize().padding(d.pad)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    judul,
                    fontSize = d.judul,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (penjelasan.isNotBlank()) {
                    Spacer(Modifier.width(4.dp))
                    NeoInfoButton(judul, penjelasan, contoh, accent)
                }
                Spacer(Modifier.weight(1f))
                trailing?.invoke()
            }
            Spacer(Modifier.height(d.gap / 2))
            content()
        }
    }
}

/** Keterangan tersembunyi (dibuka lewat ikon ⓘ) untuk setiap fungsi remote. */
@Composable
fun NeoInfoButton(
    judul: String,
    penjelasan: String,
    contoh: List<String> = emptyList(),
    accent: Color = Neo.Cyan
) {
    var buka by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(20.dp)
            .clip(CircleShape)
            .clickable { buka = true },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.Info,
            contentDescription = "Keterangan $judul",
            tint = accent.copy(alpha = 0.75f),
            modifier = Modifier.size(13.dp)
        )
    }
    if (buka) {
        AlertDialog(
            onDismissRequest = { buka = false },
            title = { Text(judul, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(penjelasan, style = MaterialTheme.typography.bodySmall)
                    if (contoh.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        contoh.forEach { baris ->
                            Text(
                                "• $baris",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(3.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { buka = false }) { Text("Mengerti") }
            }
        )
    }
}

/** Judul kecil di dalam lembar (sheet) remote. */
@Composable
fun NeoSheetTitle(text: String, accent: Color = Neo.Cyan) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
        Spacer(Modifier.width(6.dp))
        Text(text.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Neo.Text)
    }
}
