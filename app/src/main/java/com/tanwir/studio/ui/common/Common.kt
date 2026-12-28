package com.tanwir.studio.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import android.graphics.Typeface
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.request.ImageRequest
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.domain.TeksBerjalanGerak
import com.tanwir.studio.domain.TemaKontras
import com.tanwir.studio.domain.VoteCodec
import com.tanwir.studio.remote.QrPairing
import com.tanwir.studio.data.local.entity.SlideMedia
import com.tanwir.studio.domain.ObjectCodec
import com.tanwir.studio.domain.evaluateAt
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.domain.SlideObject
import com.tanwir.studio.domain.AnimasiTextBerjalan
import com.tanwir.studio.domain.ArahTextBerjalan
import com.tanwir.studio.domain.GayaTextBerjalan
import com.tanwir.studio.domain.KatalogTextBerjalan
import com.tanwir.studio.domain.LatarKatalog
import com.tanwir.studio.domain.NuansaOrnamen
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.util.formatCountdown
import kotlinx.coroutines.delay
import java.io.File

// ---------------------------------------------------------------------------
// Waktu
// ---------------------------------------------------------------------------

@Composable
fun rememberNowMillis(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    return now
}

/**
 * Seperti [rememberNowMillis], tetapi hanya berubah **sekali per menit** dan
 * bangun tepat setelah menit berganti (bukan tiap detik).
 *
 * Iterasi 80 — perbaikan kelancaran siaran langsung: layar presentasi dulu membaca
 * jam tiap detik di tingkat atas komposisi, sehingga seluruh pohon layar (kanvas
 * slide, video, kamera) ikut disusun ulang 60 kali per menit. Jadwal pesan berjalan
 * hanya butuh ketelitian menit, jadi cukup satu kali per menit.
 */
@Composable
fun rememberMenitMillis(): Long {
    var menit by remember {
        mutableLongStateOf(System.currentTimeMillis() / 60_000L * 60_000L)
    }
    LaunchedEffect(Unit) {
        while (true) {
            val sisa = 60_000L - (System.currentTimeMillis() % 60_000L)
            delay(sisa + 30L)
            menit = System.currentTimeMillis() / 60_000L * 60_000L
        }
    }
    return menit
}

@Composable
fun CountdownText(targetMillis: Long, modifier: Modifier = Modifier, prefix: String = "Dimulai") {
    val now = rememberNowMillis()
    val diff = targetMillis - now
    val text = if (diff <= 0) "Acara telah dimulai" else "$prefix ${formatCountdown(diff)}"
    Text(
        text = "$prefix $text",
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
}

// ---------------------------------------------------------------------------
// Komponen dasar
// ---------------------------------------------------------------------------

/**
 * Tombol utama — Soft Tactile 3D (timbul, dan turun saat ditekan).
 * Seluruh layar memakai komponen ini agar tampilan konsisten.
 */
@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    SoftButton(
        text = text,
        modifier = modifier,
        enabled = enabled,
        filled = true,
        onClick = onClick
    )
}

/** Tombol sekunder — permukaan terang dengan garis lembut (Soft Tactile). */
@Composable
fun SecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    SoftButton(
        text = text,
        modifier = modifier,
        enabled = enabled,
        filled = false,
        onClick = onClick
    )
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    SoftCard(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatusBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp)
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Hapus",
    /** Aksi alternatif yang lebih aman (mis. "Arsipkan") — opsional. */
    neutralLabel: String? = null,
    onNeutral: (() -> Unit)? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            Row {
                if (neutralLabel != null && onNeutral != null) {
                    TextButton(onClick = { onNeutral(); onDismiss() }) { Text(neutralLabel) }
                }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        }
    )
}

// ---------------------------------------------------------------------------
// Pemilih warna sederhana
// ---------------------------------------------------------------------------

private val presetColorHexes = listOf(
    "#FFFFFF", "#F7F9F8", "#111111", "#0A1712", "#0B3B2E", "#06302E",
    "#101014", "#0A0A12", "#141034", "#050B1E", "#04240F", "#2B1D12",
    "#2A1216", "#0B2545", "#F2B234", "#D4AF37", "#34B27B", "#F72585",
    "#38B6FF", "#B76E79", "#E879F9", "#C9A227", "#EF6C6C", "#1A1A1A"
)

@Composable
fun ColorSwatchPickerDialog(
    title: String,
    currentHex: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var hexInput by remember { mutableStateOf(currentHex) }
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(20.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                presetColorHexes.chunked(6).forEach { rowColors ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowColors.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(hex.toColor())
                                    .border(
                                        width = if (hex.equals(currentHex, ignoreCase = true)) 3.dp else 1.dp,
                                        color = if (hex.equals(currentHex, ignoreCase = true)) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        hexInput = hex
                                        onPick(hex)
                                        onDismiss()
                                    }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { hexInput = it },
                        label = { Text("Kode warna (mis. #0B3B2E)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(runCatching { hexInput.toColor() }.getOrDefault(Color.Gray))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Tutup") }
                    TextButton(onClick = {
                        onPick(hexInput.trim())
                        onDismiss()
                    }) { Text("Gunakan") }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Daftar dengan drag-and-drop (tekan lama untuk menggeser) + zIndex saat drag
// ---------------------------------------------------------------------------

@Composable
fun <T> ReorderableList(
    items: List<T>,
    keyOf: (T) -> Any,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    itemContent: @Composable (index: Int, item: T) -> Unit
) {
    val listState = rememberLazyListState()
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    LazyColumn(state = listState, modifier = modifier, contentPadding = contentPadding) {
        itemsIndexed(items, key = { _, item -> keyOf(item) }) { index, item ->
            val currentIndex by rememberUpdatedState(index)
            val isDragging = draggingIndex == index
            Box(
                Modifier
                    .graphicsLayer { translationY = if (isDragging) dragOffset else 0f }
                    .zIndex(if (isDragging) 1f else 0f)
                    .pointerInput(keyOf(item)) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                dragOffset = 0f
                                draggingIndex = currentIndex
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dragging = draggingIndex
                                    ?: return@detectDragGesturesAfterLongPress
                                dragOffset += dragAmount.y
                                val visible = listState.layoutInfo.visibleItemsInfo
                                val dragged = visible.firstOrNull { it.index == dragging }
                                    ?: return@detectDragGesturesAfterLongPress
                                val center = dragged.offset + dragOffset + dragged.size / 2f
                                val target = visible.firstOrNull { info ->
                                    info.index != dragged.index &&
                                        center > info.offset &&
                                        center < info.offset + info.size
                                }
                                if (target != null) {
                                    onMove(dragging, target.index)
                                    dragOffset += dragged.offset - target.offset
                                    draggingIndex = target.index
                                }
                            },
                            onDragEnd = {
                                draggingIndex = null
                                dragOffset = 0f
                            },
                            onDragCancel = {
                                draggingIndex = null
                                dragOffset = 0f
                            }
                        )
                    }
            ) {
                itemContent(currentIndex, item)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Teks berjalan (marquee)
// ---------------------------------------------------------------------------

private fun speedSeconds(level: Int): Int =
    listOf(30, 20, 14, 9, 6)[(level - 1).coerceIn(0, 4)]

/**
 * Teks berjalan (running text) untuk layar tayang.
 *
 * Desain Iterasi 56 — bar bermerek, bukan kotak polos:
 *  - kapsul bersudut membulat dengan gradasi warna latar pilihan pengguna,
 *  - garis tepi tipis berwarna aksen agar terbaca di atas slide apa pun,
 *  - chip penanda di kiri (INFO, SPONSOR, LIVE, …) sebagai jangkar mata,
 *  - tepi kiri/kanan dibuat memudar supaya teks tidak "terpotong" kasar,
 *  - gerak linier halus + jeda antar pesan, tanpa lompatan.
 *
 * Iterasi 79 menambah dua hal yang bisa dipilih pengguna:
 *  - [direction]: teks masuk dari kanan ([ArahTextBerjalan.KANAN_KE_KIRI], bawaan)
 *    atau dari kiri ([ArahTextBerjalan.KIRI_KE_KANAN]);
 *  - [gaya]: katalog gaya panggung (label, warna, ketebalan, animasi) sehingga
 *    teks sponsor tidak lagi tampil sama persis dengan informasi acara.
 */
@Composable
fun MarqueeBanner(
    messages: List<String>,
    speedLevel: Int,
    textSizeSp: Int,
    textColorHex: String,
    bgColorHex: String,
    opacityPercent: Int,
    gapSeconds: Int,
    direction: String = ArahTextBerjalan.BAWAAN,
    gaya: GayaTextBerjalan = KatalogTextBerjalan.cari(null),
    /**
     * Nuansa ornamen untuk banner (Iterasi 94). Kosong = ditebak dari warna
     * banner, sehingga ornamen otomatis mengikuti kategori acara tanpa perlu
     * mengubah semua pemanggil.
     */
    nuansa: String = "",
    modifier: Modifier = Modifier
) {
    if (messages.isEmpty()) return
    var messageIndex by remember { mutableIntStateOf(0) }
    val safeIndex = if (messageIndex >= messages.size) 0 else messageIndex
    LaunchedEffect(messages.size) {
        if (messageIndex >= messages.size) messageIndex = 0
    }
    val text = messages[safeIndex]
    val anim = remember { Animatable(1f) }

    val textColor = textColorHex.toColor()
    val baseBg = bgColorHex.toColor()
    val kuat = opacityPercent.coerceIn(10, 100) / 100f
    val bg = baseBg.copy(alpha = baseBg.alpha.coerceAtLeast(0.35f) * kuat)
    val aksen = if (baseBg.luminance() < 0.5f) Color(0xFFFFC24B) else Color(0xFF0B1D3A)
    // Ornamen mengikuti kategori acara; bila pemanggil tidak menyebutnya, ditebak
    // dari warna banner sehingga tetap sesuai (Ramadhan ungu → lentera, dst.).
    val nuansaBanner = if (NuansaOrnamen.sah(nuansa)) {
        NuansaOrnamen.sahAtauBawaan(nuansa)
    } else {
        LatarKatalog.cocok(bgColorHex, textColorHex).nuansa
    }
    val tebal = if (gaya.tebal) FontWeight.Bold else FontWeight.Normal
    val density = androidx.compose.ui.platform.LocalDensity.current

    // (Iterasi 86) Lebar teks diukur dengan gaya yang sama, tanpa batas layar.
    // Dulu lebar dibaca dari hasil layout yang sudah dipotong selebar layar,
    // sehingga teks panjang hanya berjalan sejauh lebar layar — sisa teksnya
    // tidak pernah muncul (keluhan "teks panjang terpotong").
    val pengukur = androidx.compose.ui.text.rememberTextMeasurer()
    // Perkiraan awal (dipakai sebelum tata letak pertama). Nilai ini diganti
    // lebar sebenarnya dari `onTextLayout` di bawah — itulah sumber kebenaran.
    val lebarPerkiraan = remember(text, textSizeSp, gaya.tebal, density) {
        runCatching {
            pengukur.measure(
                text = text,
                style = androidx.compose.ui.text.TextStyle(
                    color = textColor,
                    fontSize = textSizeSp.sp,
                    letterSpacing = 0.3.sp,
                    fontWeight = tebal
                ),
                maxLines = 1,
                softWrap = false
            ).size.width.toFloat()
        }.getOrDefault((text.length * textSizeSp * density.density * 0.55f))
    }
    // (Iterasi 95) Lebar teks yang BENAR-BENAR ditata. Dulu lebar teks diukur
    // terpisah, sedangkan `Text` di dalam kotak selebar layar tetap **dipotong
    // oleh tata letaknya sendiri** — bagian akhir teks tidak pernah ada, jadi
    // berapa pun jauhnya animasi, ujung teks tetap tidak muncul. Sekarang teks
    // ditata selebar isinya (`wrapContentWidth(unbounded = true)`) dan lebarnya
    // dibaca dari hasil tata letak, sehingga seluruh teks benar-benar bergerak.
    var lebarTeksTata by remember(text, textSizeSp, gaya.tebal) {
        mutableFloatStateOf(0f)
    }
    val lebarTeksPx = if (lebarTeksTata > 0f) lebarTeksTata else lebarPerkiraan

    // Animasi gaya (Iterasi 79): hanya berjalan saat aplikasi memang menampilkan
    // banner, sehingga tidak ada beban tambahan di layar lain.
    val animasi = AnimasiTextBerjalan.sah(gaya.animasi)
    val denyut = rememberInfiniteTransition(label = "tema-banner")
    val keadaanKilau: State<Float> = if (animasi == AnimasiTextBerjalan.SHIMMER) {
        denyut.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = TeksBerjalanGerak.detikDasar(speedLevel) * 90,
                    easing = LinearEasing
                )
            ),
            label = "kilau"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val keadaanNyala: State<Float> = if (animasi == AnimasiTextBerjalan.NYALA ||
        animasi == AnimasiTextBerjalan.KEDIP
    ) {
        denyut.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "nyala"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }
    val kilau by keadaanKilau
    val nyala by keadaanNyala

    Row(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(bg, bg.copy(alpha = (bg.alpha * 1.12f).coerceAtMost(1f)), bg)
                )
            )
            .border(
                1.dp,
                aksen.copy(alpha = if (animasi == AnimasiTextBerjalan.NYALA) 0.25f + 0.45f * nyala else 0.40f),
                RoundedCornerShape(16.dp)
            )
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chip penanda: memberi kesan "papan informasi" resmi.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(start = 8.dp)
                .clip(RoundedCornerShape(50))
                .background(aksen.copy(alpha = 0.18f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(
                        if (animasi == AnimasiTextBerjalan.KEDIP ||
                            animasi == AnimasiTextBerjalan.NYALA
                        ) {
                            aksen.copy(alpha = nyala)
                        } else {
                            aksen
                        },
                        androidx.compose.foundation.shape.CircleShape
                    )
            )
            Spacer(Modifier.width(5.dp))
            Text(
                gaya.label,
                color = aksen,
                fontSize = (textSizeSp * 0.40f).coerceAtLeast(8f).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
        // clipToBounds: teks yang bergeser ke kiri dulu bisa MENIMPA chip penanda
        // (SPONSOR/INFO) di sampingnya — terlihat sebagai teks bertumpuk.
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .clipToBounds()
        ) {
            val containerWidth = maxWidth
            val containerWidthPx = with(density) { containerWidth.toPx() }

            // Teks pendek cukup diam (tidak digeser): yang perlu berjalan hanya
            // teks yang lebih lebar dari kotaknya.
            // Ruang efektif: kotak dikurangi padding kiri/kanan teks (10 dp).
            val ruangTeksPx =
                (containerWidthPx - with(density) { 20.dp.toPx() }).coerceAtLeast(1f)
            val berjalan = TeksBerjalanGerak.perluJalan(ruangTeksPx, lebarTeksPx)

            // Durasi dihitung dari lebar teks penuh + lebar kotak: kecepatan baca
            // (px/detik) tetap sama, teks panjang tidak lagi "berhenti" di tengah.
            LaunchedEffect(text, speedLevel, gapSeconds, containerWidthPx, berjalan, lebarTeksPx) {
                while (true) {
                    if (!berjalan) {
                        // Berganti pesan tetap berjalan supaya semua pesan kebaca.
                        delay((gapSeconds.coerceAtLeast(2) + 4) * 1000L)
                        if (messages.size > 1) {
                            messageIndex = (messageIndex + 1) % messages.size
                        }
                        continue
                    }
                    anim.snapTo(1f)
                    anim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = TeksBerjalanGerak.durasiMs(
                                speedLevel,
                                containerWidthPx,
                                lebarTeksPx
                            ),
                            easing = LinearEasing
                        )
                    )
                    delay(gapSeconds.coerceAtLeast(0) * 1000L)
                    messageIndex = (messageIndex + 1) % messages.size
                }
            }

            Text(
                text = text,
                color = textColor,
                fontSize = textSizeSp.sp,
                letterSpacing = 0.3.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                fontWeight = tebal,
                // Lebar teks dibaca dari tata letak yang sesungguhnya: kalau
                // berbeda dari perkiraan, animasi memakai angka yang benar.
                onTextLayout = { hasil ->
                    val lebar = hasil.size.width.toFloat()
                    if (kotlin.math.abs(lebar - lebarTeksTata) > 0.5f) {
                        lebarTeksTata = lebar
                    }
                },
                modifier = Modifier
                    // PENTING (Iterasi 95): tanpa `unbounded`, `Text` ditata
                    // selebar kotak dan **memotong** dirinya sendiri. Teks
                    // sepanjang apa pun kini ditata utuh, lalu digeser.
                    .wrapContentWidth(align = Alignment.Start, unbounded = true)
                    .padding(horizontal = 10.dp)
                    .graphicsLayer {
                        // PENTING: `size.width` di sini adalah lebar **teks**
                        // (softWrap=false → teks diukur selebar isinya), bukan lebar
                        // kotak. Dulu nilai itu dipakai sebagai "lebar layar",
                        // sehingga teks hanya bergeser sejauh dirinya sendiri dan
                        // ujungnya tidak pernah masuk layar → "teks panjang terpotong".
                        translationX = if (!berjalan) 0f else TeksBerjalanGerak.tempuh(
                            lebarLayarPx = containerWidthPx,
                            lebarTeksPx = lebarTeksPx,
                            jalan = 1f - anim.value,
                            dariKanan = ArahTextBerjalan.dariKanan(direction)
                        )
                    }
            )
            // Sapuan kilau (gaya SHIMMER): pita terang bergerak mengikuti arah baca.
            if (animasi == AnimasiTextBerjalan.SHIMMER) {
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to Color.Transparent,
                                0.5f to aksen.copy(alpha = 0.18f),
                                1f to Color.Transparent
                            )
                        )
                        .graphicsLayer {
                            translationX = (containerWidthPx + 120.dp.toPx()) *
                                if (ArahTextBerjalan.dariKanan(direction)) kilau else -kilau
                        }
                )
            }
            // Tepi memudar: teks masuk/keluar seperti papan digital, bukan dipotong.
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(18.dp)
                    .height((textSizeSp * 1.9f).dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(bg, bg.copy(alpha = 0f))
                        )
                    )
            )
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .width(18.dp)
                    .height((textSizeSp * 1.9f).dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(bg.copy(alpha = 0f), bg)
                        )
                    )
            )
        }
        // Tanda ornamen di ujung kanan: penanda kategori yang berdenyut pelan
        // (Iterasi 94 — "berlaku juga ornamen untuk running text").
        Spacer(Modifier.width(2.dp))
        TandaOrnamen(nuansa = nuansaBanner, warna = aksen, ukuran = 13.dp)
        Spacer(Modifier.width(7.dp))
    }
}

// ---------------------------------------------------------------------------
// Renderer slide (dipakai editor & layar presentasi agar tampilan konsisten)
// ---------------------------------------------------------------------------

@Composable
fun SlideCanvas(
    slide: SlideEntity,
    modifier: Modifier = Modifier,
    playMedia: Boolean = false,
    /** Sudut roda undian (layout WHEEL); diabaikan pada layout lain. */
    wheelAngle: Float = 0f,
    /** Hitungan suara terbaru di memori (layout VOTE); null = pakai data slide. */
    voteCountsOverride: String? = null,
    /** Alamat halaman voting penonton; ditampilkan kecil di slide voting. */
    publicVoteUrl: String = "",
    /** True saat roda sedang berputar: nama pemenang lama disembunyikan. */
    wheelSpinning: Boolean = false,
    /** Bertambah = operator menekan putar/jeda media dari remote (Iterasi 85). */
    mediaTick: Int = 0,
    /**
     * Ornamen latar beranimasi (Iterasi 94). Dimatikan untuk pratinjau kecil
     * (daftar slide, galeri template) supaya daftar tetap ringan.
     */
    ornamenHidup: Boolean = true
) {
    val bg = slide.bgColor.toColor()
    val accent = slide.accentColor.toColor()
    // Latar & ornamen mengikuti kategori template (Iterasi 94). Pencocokan dari
    // warna slide: setiap template bawaan punya palet unik, jadi tiap template
    // otomatis mendapat latar berbeda tanpa kolom tambahan di basis data.
    val latar = LatarKatalog.cocok(slide.bgColor, slide.accentColor)
    // Warna pilihan pengguna tidak pernah ditimpa: warna pertama tetap warna
    // slide. Warna kedua memakai pasangan latar hanya bila memang cocok; kalau
    // slide memakai warna sendiri, gradasinya dibuat dari warna itu (digelapkan).
    val latarCocokPersis = LatarKatalog.jarakWarna(latar.bg1, slide.bgColor) < 0.02f
    val latarAwal = bg
    val latarAkhir =
        if (latarCocokPersis) latar.bg2.toColor() else lerp(bg, Color.Black, 0.4f)
    val textColor = slide.textColor.toColor()
    val muted = lerp(textColor, bg, 0.5f)
    val scale = slide.fontScale.coerceAtLeast(0.5f)
    // Font pilihan slide (bawaan / terunduh / berkas HP); null = ikut tema.
    val customFont = rememberFontFamily(slide.fontPath)

    Box(modifier.background(Brush.verticalGradient(listOf(latarAwal, latarAkhir)))) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = accent.copy(alpha = 0.10f),
                radius = size.minDimension * 0.5f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.10f)
            )
            drawCircle(
                color = accent.copy(alpha = 0.08f),
                radius = size.minDimension * 0.35f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.06f, size.height * 0.92f)
            )
        }
        // Ornamen kategori (Ramadhan: lentera & ketupat, Maulid: kaligrafi, …).
        OrnamenLatar(
            nuansa = latar.nuansa,
            warna = accent,
            latar = bg,
            variasi = latar.variasi,
            hidup = ornamenHidup,
            modifier = Modifier.matchParentSize()
        )
        val freeObjects = ObjectCodec.decode(slide.objectsJson)
        if (freeObjects.isNotEmpty()) {
            // Slide dengan objek bebas (studio desain lanjutan).
            ObjectsLayer(freeObjects, animate = playMedia, slideKey = slide.id)
        } else when (slide.layout) {
            SlideLayout.TITLE -> Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    slide.title.ifBlank { "Judul Acara" },
                    color = textColor,
                    fontSize = 44.sp * scale,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 54.sp * scale,
                    fontFamily = customFont
                )
                if (slide.subtitle.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        slide.subtitle,
                        color = muted,
                        fontSize = 20.sp * scale,
                        textAlign = TextAlign.Center
                    )
                }
            }

            SlideLayout.QR -> QrSlideCanvas(
                slide, textColor = textColor, muted = muted, scale = scale
            )

            SlideLayout.COUNTDOWN -> CountdownSlideCanvas(
                slide, textColor = textColor, muted = muted, accent = accent, scale = scale
            )

            SlideLayout.SCOREBOARD -> ScoreBoardCanvas(
                slide, textColor = textColor, muted = muted, accent = accent, scale = scale
            )

            SlideLayout.QUIZ -> QuizCanvas(
                slide, textColor = textColor, muted = muted, accent = accent,
                scale = scale, fontFamily = customFont
            )

            SlideLayout.WHEEL -> WheelSlideCanvas(
                slide, textColor = textColor, muted = muted, accent = accent,
                scale = scale, angle = wheelAngle, spinning = wheelSpinning
            )

            SlideLayout.VOTE -> VoteSlideCanvas(
                slide, textColor = textColor, muted = muted, accent = accent, scale = scale,
                countsCsv = voteCountsOverride ?: slide.voteCounts,
                publicVoteUrl = publicVoteUrl
            )

            SlideLayout.BROADCAST -> BroadcastLowerThird(
                slide, textColor = textColor, muted = muted, accent = accent,
                scale = scale, fontFamily = customFont
            )

            SlideLayout.TEXT -> Column(
                Modifier.fillMaxSize().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (slide.title.isNotBlank()) {
                    Text(
                        slide.title,
                        color = accent,
                        fontSize = 22.sp * scale,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                }
                Text(
                    slide.body.ifBlank { "Teks slide" },
                    color = textColor,
                    fontSize = 22.sp * scale,
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp * scale,
                    fontFamily = customFont
                )
            }

            SlideLayout.ARABIC -> Column(
                Modifier.fillMaxSize().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (slide.title.isNotBlank()) {
                    Text(slide.title, color = muted, fontSize = 16.sp * scale)
                    Spacer(Modifier.height(10.dp))
                }
                Text(
                    slide.arabic,
                    color = textColor,
                    fontSize = 40.sp * scale,
                    textAlign = TextAlign.Center,
                    lineHeight = 66.sp * scale,
                    fontFamily = customFont
                )
                if (slide.latin.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        slide.latin,
                        color = muted,
                        fontSize = 18.sp * scale,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                }
                if (slide.translation.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        slide.translation,
                        color = textColor.copy(alpha = 0.92f),
                        fontSize = 18.sp * scale,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp * scale
                    )
                }
                if (slide.source.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(slide.source, color = muted, fontSize = 13.sp)
                }
            }

            SlideLayout.QUOTE -> Column(
                Modifier.fillMaxSize().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "\u201C${slide.body.ifBlank { "Kutipan" }}\u201D",
                    color = textColor,
                    fontSize = 26.sp * scale,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp * scale,
                    fontFamily = customFont
                )
                if (slide.source.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(slide.source, color = muted, fontSize = 16.sp)
                }
            }

            SlideLayout.IMAGE -> Box(Modifier.fillMaxSize()) {
                if (slide.imagePath.isNotBlank()) {
                    AsyncImage(
                        model = File(slide.imagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Rounded.Image,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Belum ada gambar", color = muted, fontSize = 14.sp)
                    }
                }
                if (slide.title.isNotBlank()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                            .padding(16.dp)
                    ) {
                        Text(
                            slide.title,
                            color = Color.White,
                            fontSize = 18.sp * scale,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            else -> Column(
                Modifier.fillMaxSize().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    slide.title.ifBlank { "Slide" },
                    color = textColor,
                    fontSize = 28.sp * scale,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Materi video/audio (Tahap 3 — media profesional).
        if (slide.mediaPath.isNotBlank() && slide.mediaType != SlideMedia.NONE) {
            when {
                // Iterasi 82: materi berupa tautan siaran (HLS/DASH/MP4).
                slide.mediaType == SlideMedia.STREAM && playMedia ->
                    StreamSlideLayer(slide, Modifier.fillMaxSize(), mediaTick = mediaTick)
                slide.mediaType == SlideMedia.VIDEO && playMedia ->
                    VideoLayer(slide, Modifier.fillMaxSize(), mediaTick = mediaTick)
                playMedia ->
                    AudioChip(slide, Modifier.align(Alignment.BottomStart).padding(14.dp))
                else ->
                    MediaPlaceholder(
                        slide,
                        Modifier.align(Alignment.BottomStart).padding(14.dp)
                    )
            }
        }
    }
}

@Composable
fun SlidePreviewBox(
    slide: SlideEntity,
    modifier: Modifier = Modifier,
    playMedia: Boolean = false,
    /** Ornamen latar beranimasi; matikan untuk daftar panjang (Iterasi 94). */
    ornamenHidup: Boolean = false
) {
    SlideCanvas(
        slide = slide,
        modifier = modifier.aspectRatio(16f / 9f),
        playMedia = playMedia,
        ornamenHidup = ornamenHidup
    )
}

// ---------------------------------------------------------------------------
// Lapisan objek bebas + animasi masuk (timeline animation)
// ---------------------------------------------------------------------------

@Composable
private fun ObjectsLayer(
    objects: List<SlideObject>,
    animate: Boolean = false,
    slideKey: Any? = null
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        objects.sortedBy { it.layer }.forEach { obj ->
            androidx.compose.runtime.key(obj.id + "_" + (slideKey ?: "")) {
                AnimatedObjectWrapper(obj, animate, w, h)
            }
        }
    }
}

@Composable
private fun AnimatedObjectWrapper(
    obj: SlideObject,
    animate: Boolean,
    w: androidx.compose.ui.unit.Dp,
    h: androidx.compose.ui.unit.Dp
) {
    // Keyframe (Tahap 4): timeline dinilai dari detik ke-0 saat slide tampil.
    if (animate && obj.keyframes.isNotEmpty()) {
        val maxT = obj.keyframes.maxOf { it.tMs }.coerceAtLeast(1)
        val clock = remember { Animatable(0f) }
        LaunchedEffect(obj.keyframes) {
            clock.animateTo(maxT.toFloat(), tween(maxT.coerceAtLeast(1), easing = LinearEasing))
        }
        val evaluated = obj.evaluateAt(clock.value.roundToInt())
        ObjectBoxFrame(evaluated, w, h, alpha = evaluated.opacity, scale = 1f, dx = 0f, dy = 0f)
        return
    }

    if (!animate || obj.animIn == SlideObject.ANIM_NONE) {
        ObjectBoxFrame(obj, w, h, alpha = obj.opacity, scale = 1f, dx = 0f, dy = 0f)
        return
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(obj.animIn, obj.animDelayMs, obj.animDurationMs) {
        kotlinx.coroutines.delay(obj.animDelayMs.coerceAtLeast(0).toLong())
        progress.animateTo(
            1f,
            animationSpec = tween(
                obj.animDurationMs.coerceIn(100, 3000),
                easing = androidx.compose.animation.core.FastOutSlowInEasing
            )
        )
    }
    val p = progress.value

    val alpha = when (obj.animIn) {
        SlideObject.ANIM_FADE, SlideObject.ANIM_ZOOM -> p
        else -> 1f
    }
    val scale = when (obj.animIn) {
        SlideObject.ANIM_ZOOM -> 0.7f + 0.3f * p
        else -> 1f
    }
    val dx = if (obj.animIn == SlideObject.ANIM_SLIDE) (p - 1f) else 0f
    val dy = if (obj.animIn == SlideObject.ANIM_UP) (1f - p) else 0f

    ObjectBoxFrame(obj, w, h, alpha = alpha * obj.opacity, scale = scale, dx = dx, dy = dy)
}

@Composable
private fun ObjectBoxFrame(
    obj: SlideObject,
    w: androidx.compose.ui.unit.Dp,
    h: androidx.compose.ui.unit.Dp,
    alpha: Float,
    scale: Float,
    dx: Float,
    dy: Float
) {
    Box(
        contentAlignment = when (obj.align) {
            SlideObject.ALIGN_LEFT -> Alignment.CenterStart
            SlideObject.ALIGN_RIGHT -> Alignment.CenterEnd
            else -> Alignment.Center
        },
        modifier = Modifier
            .offset(x = w * (obj.x + dx), y = h * (obj.y + dy))
            .width(w * obj.width)
            .height(h * obj.height)
            .graphicsLayer {
                rotationZ = obj.rotation
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            }
    ) {
        ObjectBody(obj)
    }
}

@Composable
private fun ObjectBody(obj: SlideObject) {
    if (obj.type == SlideObject.TYPE_IMAGE) {
        AsyncImage(
            model = File(obj.imagePath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Text(
            text = obj.text,
            color = obj.colorHex.toColor(),
            fontSize = obj.fontSizeSp.sp,
            lineHeight = (obj.fontSizeSp * 1.35f).sp,
            fontWeight = if (obj.bold) FontWeight.Bold else FontWeight.Normal,
            fontStyle = if (obj.italic) FontStyle.Italic else FontStyle.Normal,
            textAlign = when (obj.align) {
                SlideObject.ALIGN_LEFT -> TextAlign.Left
                SlideObject.ALIGN_RIGHT -> TextAlign.Right
                else -> TextAlign.Center
            },
            softWrap = true,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// Video & audio player (Media3/ExoPlayer) + placeholder pratinjau editor
// ---------------------------------------------------------------------------

/**
 * Alamat media: tautan jaringan dipakai apa adanya, selain itu berkas lokal.
 * (Iterasi 82 — materi slide boleh berupa URL siaran.)
 */
private fun uriMedia(path: String): android.net.Uri =
    if (path.startsWith("http://", true) || path.startsWith("https://", true)) {
        android.net.Uri.parse(path)
    } else {
        android.net.Uri.fromFile(File(path))
    }

/** Berkas lokal wajib ada; tautan jaringan tidak diperiksa di sini. */
private fun berkasMediaAda(path: String): Boolean =
    path.startsWith("http://", true) || path.startsWith("https://", true) ||
        File(path).exists()

/**
 * Pemutar video slide (Iterasi 84).
 *
 * Keluhan: "video tidak autoplay, diklik pun tidak bisa diputar". Versi Iterasi
 * 82 sudah memanggil `play()`, tetapi bila pemutar gagal (format tidak didukung,
 * berkas hilang, tautan mati) komponen ini **diam saja** — layar hitam tanpa
 * penjelasan, dan tidak ada cara memulai ulang karena kontrol pemutar
 * dimatikan. Sekarang:
 *  - autoplay tetap dijalankan saat komposisi pertama **dan** dipaksa lagi
 *    begitu gambar siap (beberapa perangkat mengabaikan `playWhenReady`);
 *  - ketukan pada video = jeda/putar ulang atau "coba lagi" setelah galat;
 *  - setiap kegagalan ditampilkan sebagai kalimat + jalan keluar
 *    ([PesanVideo]), bukan layar hitam.
 */
@Composable
private fun VideoLayer(
    slide: SlideEntity,
    modifier: Modifier = Modifier,
    mediaTick: Int = 0
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val berkasAda = remember(slide.mediaPath) { berkasMediaAda(slide.mediaPath) }
    var galat by remember(slide.mediaPath) { mutableStateOf("") }
    var sedangMemuat by remember(slide.mediaPath) { mutableStateOf(true) }
    var percobaan by remember(slide.mediaPath) { mutableIntStateOf(0) }
    var player by remember(slide.mediaPath) { mutableStateOf<ExoPlayer?>(null) }

    // Kunci efek memakai id slide + jalur + nomor percobaan: pindah slide,
    // ganti berkas, atau tekan "coba lagi" membangun pemutar baru.
    DisposableEffect(slide.id, slide.mediaPath, slide.mediaLoop, percobaan) {
        if (slide.mediaPath.isBlank() || !berkasAda) {
            player = null
            return@DisposableEffect onDispose { }
        }
        galat = ""
        sedangMemuat = true
        val baru = runCatching {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(uriMedia(slide.mediaPath)))
                repeatMode =
                    if (slide.mediaLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        galat = com.tanwir.studio.domain.PesanVideo.alasan(error.errorCodeName)
                        sedangMemuat = false
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        sedangMemuat = playbackState == Player.STATE_IDLE ||
                            playbackState == Player.STATE_BUFFERING
                        // Sebagian perangkat (dan permukaan gambar yang baru
                        // terpasang) mengabaikan playWhenReady awal: pastikan
                        // video benar-benar berjalan begitu siap.
                        if (playbackState == Player.STATE_READY && !isPlaying && playWhenReady) {
                            runCatching { play() }
                        }
                    }
                })
                // Iterasi 82: autoplay (dulu hanya prepare tanpa play).
                playWhenReady = true
                prepare()
                play()
            }
        }.getOrElse { gagal ->
            galat = com.tanwir.studio.domain.PesanVideo.alasan(
                (gagal as? androidx.media3.common.PlaybackException)?.errorCodeName.orEmpty()
            )
            sedangMemuat = false
            null
        }
        player = baru
        onDispose {
            runCatching { baru?.release() }
            player = null
        }
    }

    // (Iterasi 85) Tombol "Putar/jeda" di remote menambah nomor ketukan; efek ini
    // membalikkan keadaan putar — sama seperti mengetuk gambar video.
    androidx.compose.runtime.LaunchedEffect(mediaTick) {
        if (mediaTick <= 0) return@LaunchedEffect
        val exo = player ?: return@LaunchedEffect
        if (galat.isNotBlank()) {
            percobaan += 1
        } else {
            runCatching { if (exo.isPlaying) exo.pause() else exo.play() }
        }
    }

    Box(modifier) {
        player?.let { exo ->
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = exo
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        // Latar hitam bawaan tetap, tetapi tayangan tidak boleh
                        // mati sendiri saat layar dibiarkan lama.
                        keepScreenOn = true
                    }
                },
                update = { view -> view.player = exo },
                modifier = Modifier.fillMaxSize()
            )
            // Ketukan di mana saja pada video = jeda/putar. Tanpa kontrol
            // pemutar, operator tidak punya jalan lain (keluhan "diklik pun
            // tidak bisa diputar").
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (galat.isNotBlank()) {
                            percobaan += 1
                        } else {
                            runCatching {
                                if (exo.isPlaying) exo.pause() else exo.play()
                            }
                        }
                    }
            )
        }

        when {
            !berkasAda -> KartuMasalahVideo(
                teks = com.tanwir.studio.domain.PesanVideo.berkasHilang(
                    slide.mediaPath.substringAfterLast('/')
                )
            )
            galat.isNotBlank() -> KartuMasalahVideo(
                teks = galat,
                aksi = "Coba lagi",
                onAksi = { percobaan += 1 }
            )
            sedangMemuat && player != null -> LabelKecilVideo(
                com.tanwir.studio.domain.PesanVideo.MEMUAT,
                Modifier.align(Alignment.BottomEnd).padding(10.dp)
            )
            player != null -> LabelKecilVideo(
                com.tanwir.studio.domain.PesanVideo.KETUK_JEDA,
                Modifier.align(Alignment.BottomEnd).padding(10.dp)
            )
        }
    }
}


/**
 * Isi dialog yang aman di layar pendek / dimiringkan (Iterasi 89).
 *
 * `AlertDialog` bawaan **tidak** bisa digulir: di HP yang diputar mendatar tinggi
 * layar tinggal ±330 dp, sehingga formulir panjang terpotong dan tombol
 * Simpan/Batal tidak bisa dijangkau. Pembungkus ini membatasi tinggi mengikuti
 * layar (60 %) lalu memberi gulir vertikal.
 */
@Composable
fun IsiDialogGulir(
    modifier: Modifier = Modifier,
    isi: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val batas = (LocalConfiguration.current.screenHeightDp * 0.60f).dp
    androidx.compose.foundation.layout.Column(
        modifier
            .heightIn(max = batas)
            .verticalScroll(rememberScrollState()),
        content = isi
    )
}

/** Kalimat kegagalan video + tombol tindakan (tidak pernah layar hitam bisu). */
@Composable
private fun KartuMasalahVideo(teks: String, aksi: String = "", onAksi: (() -> Unit)? = null) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                teks,
                color = Color.White,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            if (aksi.isNotBlank() && onAksi != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    aksi,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onAksi() }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}

/** Label kecil di sudut video (memuat / petunjuk ketuk). */
@Composable
private fun LabelKecilVideo(teks: String, modifier: Modifier = Modifier) {
    Text(
        teks,
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 10.sp,
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun AudioChip(slide: SlideEntity, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    DisposableEffect(slide.mediaPath, slide.mediaLoop) {
        if (slide.mediaPath.isBlank() || !berkasMediaAda(slide.mediaPath)) {
            player = null
            return@DisposableEffect onDispose { }
        }
        val newPlayer = runCatching {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(uriMedia(slide.mediaPath)))
                repeatMode =
                    if (slide.mediaLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                prepare()
                play()
            }
        }.getOrNull()
        player = newPlayer
        onDispose {
            runCatching { newPlayer?.release() }
            player = null
        }
    }
    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "Audio: " + slide.mediaPath.substringAfterLast('/'),
            color = Color.White,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun MediaPlaceholder(slide: SlideEntity, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            imageVector = when (slide.mediaType) {
                SlideMedia.VIDEO -> Icons.Rounded.PlayCircle
                SlideMedia.STREAM -> Icons.Rounded.LiveTv
                else -> Icons.Rounded.GraphicEq
            },
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            when (slide.mediaType) {
                SlideMedia.VIDEO -> "Video: " + slide.mediaPath.substringAfterLast('/')
                SlideMedia.STREAM -> "Siaran: " + com.tanwir.studio.domain.SumberStream.namaTampil(slide.mediaPath)
                else -> "Audio: " + slide.mediaPath.substringAfterLast('/')
            },
            color = Color.White,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

/**
 * Lower third ala siaran berita TV: bar aksen + kicker "LIVE" + judul topik
 * + nama pembicara, ditempatkan di kiri-bawah layar lebar.
 */
@Composable
private fun BroadcastLowerThird(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float,
    fontFamily: FontFamily? = null
) {
    Box(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
                .fillMaxWidth(0.72f),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                Modifier
                    .padding(bottom = 12.dp)
                    .size(width = 8.dp, height = 92.dp)
                    .background(accent, RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(
                Modifier
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                if (slide.subtitle.isNotBlank()) {
                    Text(
                        slide.subtitle.uppercase(),
                        color = accent,
                        fontSize = 13.sp * scale,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    slide.title.ifBlank { "Judul Topik" },
                    color = Color.White,
                    fontSize = 30.sp * scale,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
                if (slide.body.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(slide.body, color = muted, fontSize = 16.sp * scale)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Live Studio: QR, hitung mundur, papan skor, dan kuis
// ---------------------------------------------------------------------------

/** QR besar (tautan siaran, grup, atau formulir) dengan keterangan. */
@Composable
private fun QrSlideCanvas(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    scale: Float
) {
    val payload = slide.qrPayload.ifBlank { slide.body }
    val qr = remember(payload) {
        if (payload.isBlank()) null
        else runCatching { QrPairing.generate(payload, 512) }.getOrNull()
    }
    Row(
        Modifier.fillMaxSize().padding(28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(190.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(10.dp)
        ) {
            if (qr != null) {
                Image(
                    bitmap = qr.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    "Isi tautan QR di editor slide",
                    color = Color.Black,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        Spacer(Modifier.width(22.dp))
        Column(Modifier.weight(1f)) {
            Text(
                slide.title.ifBlank { "Pindai QR" },
                color = textColor,
                fontSize = 30.sp * scale,
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp * scale
            )
            if (slide.subtitle.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    slide.subtitle,
                    color = muted,
                    fontSize = 16.sp * scale,
                    lineHeight = 22.sp * scale
                )
            }
            if (payload.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    payload,
                    color = muted.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    maxLines = 2
                )
            }
        }
    }
}

/** Hitung mundur besar (hari/jam/menit/detik) menuju waktu target. */
@Composable
private fun CountdownSlideCanvas(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float
) {
    val now = rememberNowMillis()
    val target = slide.targetEpochMillis
    val remaining = (target - now).coerceAtLeast(0L)
    val totalSeconds = remaining / 1000
    val days = totalSeconds / 86_400
    val hours = (totalSeconds % 86_400) / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    val label = when {
        target <= 0L -> "Atur waktu target di editor"
        remaining <= 0L -> "WAKTU HABIS"
        else -> null
    }

    Column(
        Modifier.fillMaxSize().padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (slide.title.isNotBlank()) {
            Text(
                slide.title,
                color = muted,
                fontSize = 20.sp * scale,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
        }
        if (label != null) {
            Text(
                label,
                color = accent,
                fontSize = 34.sp * scale,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CountdownUnit(days.toString().padStart(2, '0'), "HARI", textColor, muted, scale)
                CountdownUnit(hours.toString().padStart(2, '0'), "JAM", textColor, muted, scale)
                CountdownUnit(minutes.toString().padStart(2, '0'), "MENIT", textColor, muted, scale)
                CountdownUnit(seconds.toString().padStart(2, '0'), "DETIK", textColor, muted, scale)
            }
        }
        if (slide.subtitle.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(
                slide.subtitle,
                color = muted,
                fontSize = 16.sp * scale,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CountdownUnit(
    value: String,
    unit: String,
    textColor: Color,
    muted: Color,
    scale: Float
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                value,
                color = textColor,
                fontSize = 40.sp * scale,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(unit, color = muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
    }
}

/** Papan skor dua tim (game show) dengan tombol +/- besar. */
@Composable
private fun ScoreBoardCanvas(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float
) {
    Row(
        Modifier.fillMaxSize().padding(26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TeamScoreCard(
            name = slide.teamA.ifBlank { "Tim A" },
            score = slide.scoreA,
            textColor = textColor,
            muted = muted,
            accent = accent,
            scale = scale,
            modifier = Modifier.weight(1f)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("VS", color = accent, fontSize = 26.sp * scale, fontWeight = FontWeight.Bold)
            if (slide.subtitle.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    slide.subtitle,
                    color = muted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        TeamScoreCard(
            name = slide.teamB.ifBlank { "Tim B" },
            score = slide.scoreB,
            textColor = textColor,
            muted = muted,
            accent = accent,
            scale = scale,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TeamScoreCard(
    name: String,
    score: Int,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.28f))
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            name,
            color = muted,
            fontSize = 15.sp * scale,
            maxLines = 1
        )
        Spacer(Modifier.height(6.dp))
        Text(
            score.toString(),
            color = textColor,
            fontSize = 52.sp * scale,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier
                .size(width = 34.dp, height = 4.dp)
                .background(accent, RoundedCornerShape(2.dp))
        )
    }
}

/** Kuis: pertanyaan + 4 pilihan; jawaban benar disorot. */
@Composable
private fun QuizCanvas(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float,
    fontFamily: FontFamily?
) {
    val options = slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        if (slide.subtitle.isNotBlank()) {
            Text(
                slide.subtitle.uppercase(),
                color = accent,
                fontSize = 12.sp * scale,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(6.dp))
        }
        Text(
            slide.title.ifBlank { "Pertanyaan" },
            color = textColor,
            fontSize = 26.sp * scale,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp * scale,
            fontFamily = fontFamily
        )
        Spacer(Modifier.height(14.dp))
        options.forEachIndexed { index, option ->
            val isAnswer = index == slide.quizAnswer
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isAnswer) accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.22f)
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isAnswer) accent else muted.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        ('A' + index).toString(),
                        // Warna huruf mengikuti keterbacaan aksen slide, bukan hitam paku.
                        color = if (isAnswer) {
                            TemaKontras.teksTerbaca(slide.accentColor, "#0B1220", TemaKontras.AMBANG_BESAR)
                                .toColor()
                        } else {
                            textColor
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    option,
                    color = if (isAnswer) textColor else textColor.copy(alpha = 0.88f),
                    fontSize = 17.sp * scale,
                    fontFamily = fontFamily
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Game: roda undian (lucky wheel) & voting penonton
// ---------------------------------------------------------------------------

/** Palet segmen roda — selalu kontras di latar gelap maupun terang. */
private val WheelPalette = listOf(
    Color(0xFF1E7A57), Color(0xFFD9A94A), Color(0xFF3E7CB1), Color(0xFFB4566A),
    Color(0xFF6C5CA8), Color(0xFF2F8F8A), Color(0xFFC4713C), Color(0xFF4C7A3F)
)

/**
 * Roda undian: segmen berwarna, penunjuk di atas, dan nama pemenang besar
 * di bawah roda. Sudut [angle] dianimasikan oleh layer player/remote.
 */
@Composable
private fun WheelSlideCanvas(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float,
    angle: Float,
    spinning: Boolean
) {
    val names = slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }
    Row(
        Modifier.fillMaxSize().padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(210.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                val sweep = if (names.isEmpty()) 360f else 360f / names.size
                if (names.isEmpty()) {
                    drawCircle(color = muted.copy(alpha = 0.25f), radius = radius, center = center)
                } else {
                    names.indices.forEach { index ->
                        val segmentColor = WheelPalette[index % WheelPalette.size]
                        drawArc(
                            color = segmentColor,
                            startAngle = angle + index * sweep,
                            sweepAngle = sweep - 1.5f,
                            useCenter = true,
                            topLeft = androidx.compose.ui.geometry.Offset(
                                center.x - radius, center.y - radius
                            ),
                            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f)
                        )
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = radius * 0.17f,
                        center = center
                    )
                }
            }
            // Penunjuk tetap di atas roda.
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width / 2f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w - 13f, 0f)
                    lineTo(w + 13f, 0f)
                    lineTo(w, 26f)
                    close()
                }
                drawPath(path, accent)
            }
        }
        Spacer(Modifier.width(24.dp))
        Column(Modifier.weight(1f)) {
            Text(
                slide.title.ifBlank { "Undian Berhadiah" },
                color = textColor,
                fontSize = 26.sp * scale,
                fontWeight = FontWeight.Bold
            )
            if (slide.subtitle.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(slide.subtitle, color = muted, fontSize = 14.sp * scale)
            }
            Spacer(Modifier.height(14.dp))
            if (spinning) {
                Text(
                    "Memutar roda…",
                    color = accent,
                    fontSize = 20.sp * scale,
                    fontWeight = FontWeight.Bold
                )
            } else if (slide.source.isNotBlank()) {
                Text("Pemenang", color = accent, fontSize = 13.sp, letterSpacing = 1.5.sp)
                Text(
                    slide.source,
                    color = textColor,
                    fontSize = 30.sp * scale,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 36.sp * scale
                )
            } else if (names.isEmpty()) {
                Text(
                    "Tambahkan nama peserta di editor slide.",
                    color = muted,
                    fontSize = 14.sp * scale
                )
            } else {
                Text(
                    names.size.toString() + " peserta siap diundi",
                    color = muted,
                    fontSize = 14.sp * scale
                )
            }
            Spacer(Modifier.height(12.dp))
            names.take(6).forEachIndexed { index, name ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(WheelPalette[index % WheelPalette.size])
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(name, color = muted, fontSize = 12.sp)
                }
            }
            if (names.size > 6) {
                Text("+${names.size - 6} peserta lain", color = muted, fontSize = 11.sp)
            }
        }
    }
}

/** Voting penonton: pertanyaan + pilihan dengan bilah hasil & jumlah suara. */
@Composable
private fun VoteSlideCanvas(
    slide: SlideEntity,
    textColor: Color,
    muted: Color,
    accent: Color,
    scale: Float,
    countsCsv: String,
    publicVoteUrl: String
) {
    val options = slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }
    val counts = VoteCodec.parse(countsCsv)
    // Total hanya menghitung pilihan yang tampil, agar persen tidak "hilang"
    // akibat sisa data dari daftar pilihan lama.
    val total = counts.take(options.size).sum()
    Column(Modifier.fillMaxSize().padding(26.dp)) {
        if (slide.subtitle.isNotBlank()) {
            Text(
                slide.subtitle.uppercase(),
                color = accent,
                fontSize = 12.sp * scale,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
        }
        Text(
            slide.title.ifBlank { "Pilih salah satu" },
            color = textColor,
            fontSize = 24.sp * scale,
            fontWeight = FontWeight.Bold,
            lineHeight = 30.sp * scale
        )
        Spacer(Modifier.height(6.dp))
        Text("$total suara masuk", color = muted, fontSize = 12.sp * scale)
        Spacer(Modifier.height(12.dp))
        options.forEachIndexed { index, option ->
            val count = counts.getOrNull(index) ?: 0
            val fraction = if (total > 0) count.toFloat() / total else 0f
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            ('A' + index).toString(),
                            color = textColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        option,
                        color = textColor,
                        fontSize = 15.sp * scale,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        (fraction * 100).toInt().toString() + "% • " + count,
                        color = muted,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(muted.copy(alpha = 0.18f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction.coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )
                }
            }
        }
        if (publicVoteUrl.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Ikut memilih dari HP: " + publicVoteUrl,
                color = accent,
                fontSize = 13.sp * scale,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Grafik batang kecil (offline) untuk memperlihatkan irama partisipasi per menit.
 * Tanpa label & sumbu agar ringkas di dalam dialog.
 */
@Composable
fun SparklineBars(
    values: List<Int>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    if (values.isEmpty()) return
    val peak = values.maxOrNull()?.coerceAtLeast(1) ?: 1
    Canvas(modifier.fillMaxWidth().height(46.dp)) {
        val slot = size.width / values.size
        val barWidth = (slot - 2f).coerceAtLeast(1f)
        values.forEachIndexed { index, value ->
            if (value <= 0) return@forEachIndexed
            val height = (size.height * (value.toFloat() / peak)).coerceAtLeast(3f)
            drawRoundRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(
                    x = index * slot + 1f,
                    y = size.height - height
                ),
                size = androidx.compose.ui.geometry.Size(barWidth, height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
            )
        }
    }
}

/**
 * Info tersembunyi yang bisa dibuka-tutup: penjelasan singkat + contoh nyata.
 * Dipakai di setiap bagian aplikasi agar layar tetap ringkas, tetapi pengguna
 * baru selalu bisa menemukan "apa gunanya" dan "contohnya" tanpa internet.
 */
@Composable
fun HiddenInfo(
    explanation: String,
    examples: List<String> = emptyList(),
    title: String = "Info & contoh",
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        TextButton(
            onClick = { open = !open },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                if (open) "▲ Sembunyikan $title" else "ℹ $title",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (open) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(explanation, style = MaterialTheme.typography.bodySmall)
                if (examples.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Contoh:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    examples.forEach { example ->
                        Text(
                            "•  $example",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
