package com.tanwir.studio.ui.remote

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
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.ui.common.IsiDialogGulir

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
/**
 * Nada remote: remote operator ikut tema aplikasi yang dipilih pengguna.
 *
 * Bila tema aplikasi gelap, remote memakai nada gelap pekat (seperti sebelumnya).
 * Bila tema terang, remote ikut terang supaya tidak "hitam paku" di HP operator.
 * Nilainya diatur sekali di [com.tanwir.studio.ui.theme.MajelisTheme].
 */
object NadaRemote {
    var terang by mutableStateOf(false)
}

/** Palet warna remote; setiap warna membaca [NadaRemote] agar ikut tema aplikasi. */
object Neo {
    private val t: Boolean get() = NadaRemote.terang
    val Bg: Color get() = if (t) Color(0xFFF1F4F9) else Color(0xFF12182A)
    val Panel: Color get() = if (t) Color(0xFFFFFFFF) else Color(0xFF1B2437)
    val PanelUp: Color get() = if (t) Color(0xFFF8FAFD) else Color(0xFF26314A)
    val PanelDown: Color get() = if (t) Color(0xFFE6ECF4) else Color(0xFF141B2B)
    val Deep: Color get() = if (t) Color(0xFFDCE4EE) else Color(0xFF0C1120)
    val Shadow: Color get() = if (t) Color(0xFFB4C0D0) else Color(0xFF05080F)
    val Light: Color get() = if (t) Color(0xFFFFFFFF) else Color(0xFF445577)
    val Garis: Color get() = if (t) Color(0x1A0B1220) else Color(0x14FFFFFF)
    val Cyan: Color get() = if (t) Color(0xFF0B7183) else Color(0xFF2FE3F5)
    val Red: Color get() = if (t) Color(0xFFC6213A) else Color(0xFFFF4457)
    val Green: Color get() = if (t) Color(0xFF11744A) else Color(0xFF3FE08B)
    val Amber: Color get() = if (t) Color(0xFF9A6300) else Color(0xFFFFC24B)
    val Purple: Color get() = if (t) Color(0xFF5B3AB8) else Color(0xFFB18CFF)
    val Text: Color get() = if (t) Color(0xFF0F1724) else Color(0xFFE9F1FB)
    val Dim: Color get() = if (t) Color(0xFF56657C) else Color(0xFF93A4BF)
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
 * Isi ruang induk **bila ukurannya sudah dipatok** (`size`, `height`, `weight`,
 * `fillMaxWidth`), atau mengecil mengikuti isinya bila tidak — lalu memusatkan
 * isi di dalam ruang itu.
 *
 * Kenapa perlu (Iterasi 97): perbaikan Iterasi 96 memakai `wrapContentSize`
 * untuk menghentikan kapsul yang melebar penuh. `wrapContentSize` juga berhenti
 * **memenuhi** ukuran yang dipatok, sehingga ikon tombol menempel di atas/pinggir
 * ("ikonnya tidak pas"). `fillMaxSize` sebaliknya selalu memenuhi — termasuk
 * memenuhi lebar baris ketika tombol tidak diberi ukuran (bug Iterasi 96).
 * Modifier ini memilih dengan tepat: patok → penuh & tengah, tidak dipatok →
 * pas & tengah.
 */
fun Modifier.penuhAtauPas(alignment: Alignment = Alignment.Center): Modifier =
    this.layout { measurable, constraints ->
        val anak = measurable.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val lebar = if (constraints.hasFixedWidth) constraints.maxWidth else anak.width
        val tinggi = if (constraints.hasFixedHeight) constraints.maxHeight else anak.height
        layout(lebar, tinggi) {
            val posisi = alignment.align(
                IntSize(anak.width, anak.height),
                IntSize(lebar, tinggi),
                layoutDirection
            )
            anak.placeRelative(posisi.x, posisi.y)
        }
    }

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
                .border(1.dp, Neo.Garis, shape)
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
        // Iterasi 97: `penuhAtauPas` — memenuhi ukuran tombol yang dipatok
        // (ikon kembali tepat di tengah) tetapi mengecil bila tidak dipatok
        // (tidak lagi menekan teks di sebelahnya sampai 0 dp).
        Box(Modifier.penuhAtauPas(Alignment.Center), contentAlignment = Alignment.Center) {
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
    // Iterasi 97: kapsul memakai interaksi sendiri tanpa ripple Material —
    // dulu `clickable` bawaan menumpuk lapisan abu-abu di atas neumorphism
    // (terlihat seperti tombol "kotor" dan tidak konsisten dengan NeoButton).
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val skala by animateFloatAsState(if (ditekan) 0.96f else 1f, label = "neo-kapsul")
    NeoSurface(
        modifier = modifier
            .scale(skala)
            .height(30.dp)
            .clickable(
                interactionSource = interaksi,
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        accent = accent,
        pressed = ditekan,
        glow = active
    ) {
        // Iterasi 96/97: kapsul mengecil mengikuti teksnya, tetapi tetap
        // memenuhi & memusatkan label bila lebarnya dipatok (`weight`).
        Box(
            Modifier.penuhAtauPas(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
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
                // Iterasi 96: judul memakai seluruh sisa lebar (bukan separuh).
                // Dulu `weight(1f, fill = false)` + `Spacer(weight(1f))` berbagi
                // rata, jadi judul panel 170 dp terpotong jadi "Daya & S…".
                Text(
                    judul,
                    fontSize = d.judul,
                    fontWeight = FontWeight.Bold,
                    color = Neo.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (penjelasan.isNotBlank()) {
                    Spacer(Modifier.width(4.dp))
                    NeoInfoButton(judul, penjelasan, contoh, accent)
                }
                if (trailing != null) {
                    Spacer(Modifier.width(4.dp))
                    trailing.invoke()
                }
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
            Icons.Rounded.Info,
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
                IsiDialogGulir {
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
