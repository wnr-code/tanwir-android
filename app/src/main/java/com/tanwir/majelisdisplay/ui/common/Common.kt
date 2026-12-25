package com.tanwir.majelisdisplay.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideMedia
import com.tanwir.majelisdisplay.domain.ObjectCodec
import com.tanwir.majelisdisplay.domain.evaluateAt
import com.tanwir.majelisdisplay.data.local.entity.SlideLayout
import com.tanwir.majelisdisplay.domain.SlideObject
import com.tanwir.majelisdisplay.domain.toColor
import com.tanwir.majelisdisplay.util.formatCountdown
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

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MaterialTheme.shapes.large
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Text(text = text)
    }
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = modifier, colors = CardDefaults.cardColors()) {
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
            TextButton(onClick = onDismiss) { Text("Batal") }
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

@Composable
fun MarqueeBanner(
    messages: List<String>,
    speedLevel: Int,
    textSizeSp: Int,
    textColorHex: String,
    bgColorHex: String,
    opacityPercent: Int,
    gapSeconds: Int,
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
    var textWidthPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(text, speedLevel, gapSeconds) {
        while (true) {
            anim.snapTo(1f)
            anim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = speedSeconds(speedLevel) * 1000, easing = LinearEasing)
            )
            delay(gapSeconds.coerceAtLeast(0) * 1000L)
            messageIndex = (messageIndex + 1) % messages.size
        }
    }

    val textColor = textColorHex.toColor()
    val baseBg = bgColorHex.toColor()
    val bg = baseBg.copy(alpha = baseBg.alpha * (opacityPercent.coerceIn(10, 100) / 100f))

    BoxWithConstraints(modifier = modifier.background(bg)) {
        val containerWidth = maxWidth
        Text(
            text = text,
            color = textColor,
            fontSize = textSizeSp.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { textWidthPx = it.size.width },
            modifier = Modifier.graphicsLayer {
                val w = containerWidth.toPx()
                translationX = w - (w + textWidthPx) * anim.value
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Renderer slide (dipakai editor & layar presentasi agar tampilan konsisten)
// ---------------------------------------------------------------------------

@Composable
fun SlideCanvas(
    slide: SlideEntity,
    modifier: Modifier = Modifier,
    playMedia: Boolean = false
) {
    val bg = slide.bgColor.toColor()
    val bgDeep = lerp(bg, Color.Black, 0.4f)
    val accent = slide.accentColor.toColor()
    val textColor = slide.textColor.toColor()
    val muted = lerp(textColor, bg, 0.5f)
    val scale = slide.fontScale.coerceAtLeast(0.5f)
    // Font pilihan slide (bawaan / terunduh / berkas HP); null = ikut tema.
    val customFont = rememberFontFamily(slide.fontPath)

    Box(modifier.background(Brush.verticalGradient(listOf(bg, bgDeep)))) {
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
                            imageVector = androidx.compose.material.icons.Icons.Filled.Image,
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
                slide.mediaType == SlideMedia.VIDEO && playMedia ->
                    VideoLayer(slide, Modifier.fillMaxSize())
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
    playMedia: Boolean = false
) {
    SlideCanvas(
        slide = slide,
        modifier = modifier.aspectRatio(16f / 9f),
        playMedia = playMedia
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

@Composable
private fun VideoLayer(slide: SlideEntity, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    DisposableEffect(slide.mediaPath, slide.mediaLoop) {
        val newPlayer = ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(File(slide.mediaPath))))
            repeatMode =
                if (slide.mediaLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            prepare()
        }
        player = newPlayer
        onDispose {
            newPlayer.release()
            player = null
        }
    }
    player?.let { exo ->
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = exo
                    useController = false
                }
            },
            modifier = modifier
        )
    }
}

@Composable
private fun AudioChip(slide: SlideEntity, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    DisposableEffect(slide.mediaPath, slide.mediaLoop) {
        val newPlayer = ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(File(slide.mediaPath))))
            repeatMode =
                if (slide.mediaLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            prepare()
            play()
        }
        player = newPlayer
        onDispose {
            newPlayer.release()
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
            imageVector = Icons.Filled.GraphicEq,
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
            imageVector = if (slide.mediaType == SlideMedia.VIDEO) Icons.Filled.PlayCircle else Icons.Filled.GraphicEq,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            (if (slide.mediaType == SlideMedia.VIDEO) "Video: " else "Audio: ") +
                slide.mediaPath.substringAfterLast('/'),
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
