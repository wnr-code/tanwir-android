package com.tanwir.studio.ui.studio

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.di.LocalAppContainer
import com.tanwir.studio.domain.TemplatePreview
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.HiddenInfo
import com.tanwir.studio.ui.common.InfoHint
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.ui.common.PilTampilkanPanel
import com.tanwir.studio.ui.common.ingatPanelTerbuka
import com.tanwir.studio.ui.common.TombolSembunyikanPanel
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang
import com.tanwir.studio.ui.common.SlidePreviewBox
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

/**
 * Tanwir Live Studio — pusat template acara: presentasi, live kajian, webinar,
 * game & quiz, game show, dan broadcast overlay. Semua pratinjau memakai mesin
 * render yang sama dengan layar presentasi.
 *
 * Catatan jujur (ditampilkan di layar): Tanwir menyiapkan **tampilan siaran**
 * yang bisa ditangkap OBS/screen capture atau ditampilkan ke TV lewat layar
 * eksternal. Pengiriman video ke YouTube/Facebook dilakukan oleh OBS/platform —
 * Tanwir belum menyiarkan langsung sendiri.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    onBack: () -> Unit,
    onCreateWithTemplate: (String) -> Unit
) {
    val container = LocalAppContainer.current
    val templates by container.templateRepo.observeAll().collectAsStateWithLifecycle(emptyList())

    val groups = remember {
        listOf(
            "Live Kajian", "Webinar", "Game & Quiz", "Game Show",
            "Undian & Voting", "Broadcast Overlay"
        )
    }
    var category by remember { mutableStateOf(groups.first()) }
    var previewId by remember { mutableStateOf("") }
    var slideIndex by remember(previewId) { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(true) }

    val visible: List<EventTemplateEntity> = remember(templates, category) {
        templates.filter { it.category == category }
    }
    val preview = templates.firstOrNull { it.id == previewId } ?: visible.firstOrNull()
    val previewSlides = remember(preview?.id) {
        preview?.let { TemplatePreview.previewSlides(it) }.orEmpty()
    }

    LaunchedEffect(preview?.id, autoPlay, previewSlides.size) {
        if (!autoPlay || previewSlides.size <= 1) return@LaunchedEffect
        while (true) {
            delay(2800)
            slideIndex = (slideIndex + 1) % previewSlides.size
        }
    }

    // Iterasi 64: potongan tampilan dipakai bersama oleh tata letak tegak (satu
    // kolom) dan lanskap (dua panel) — pratinjau di kiri, daftar template di kanan.
    val pratinjauStudio: @Composable (Modifier) -> Unit = { modifier ->
        // Pratinjau hidup besar
        Box(
            modifier
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
        ) {
            if (previewSlides.isNotEmpty()) {
                AnimatedContent(
                    targetState = (preview?.id ?: "") + "#" + slideIndex,
                    transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(180)) },
                    label = "studioPreview"
                ) { key ->
                    val index = key.substringAfterLast('#').toIntOrNull() ?: 0
                    val slide = previewSlides[index.coerceIn(0, previewSlides.lastIndex)]
                    SlidePreviewBox(slide = slide, modifier = Modifier.fillMaxWidth())
                }
                Row(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                        .clickable { autoPlay = !autoPlay }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (autoPlay) "Pratinjau hidup" else "Dijeda",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(
                    "${(slideIndex % previewSlides.size) + 1}/${previewSlides.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            } else {
                Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada template pada kategori ini.")
                }
            }
        }
    }
    val infoStudio: @Composable () -> Unit = {
        HiddenInfo(
            title = "Info & contoh template",
            explanation = "Template mengisi acara baru dengan susunan slide siap pakai. " +
                "Setelah dibuat, semua slide masih bisa disunting bebas.",
            examples = listOf(
                "Kajian rutin: template 'Live Kajian' dengan jadwal & ayat.",
                "Lomba: template 'Game & Quiz' dengan papan skor.",
                "Acara besar: gabungkan beberapa template dalam satu acara."
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

    }
    val pemilihKategori: @Composable () -> Unit = {
        // Kategori
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(groups, key = { it }) { group ->
                FilterChip(
                    selected = category == group,
                    onClick = { category = group },
                    label = { Text(group, style = MaterialTheme.typography.labelMedium) },
                    leadingIcon = {
                        Icon(
                            when (group) {
                                "Webinar" -> Icons.Rounded.Videocam
                                "Game & Quiz" -> Icons.Rounded.Quiz
                                "Undian & Voting" -> Icons.Rounded.Casino
                                else -> Icons.Rounded.LiveTv
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

    }
    val daftarTemplate: @Composable (Modifier) -> Unit = { modifier ->
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Tampilan siaran, bukan siaran langsung",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tanwir menyiapkan overlay/layar siaran yang bisa ditangkap OBS " +
                                "(Virtual Camera / window capture) atau dipasang ke TV lewat " +
                                "layar eksternal. Pengiriman ke YouTube/Facebook dilakukan OBS " +
                                "atau aplikasi platform tersebut.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        InfoHint(
                            "Fitur live Tanwir yang sudah berjalan: lower third, running text, " +
                                "timer pemateri, agenda live, QR display, brand kit, multi scene, " +
                                "papan skor, hitung mundur, dan kuis."
                        )
                    }
                }
            }
            items(visible, key = { it.id }) { template ->
                StudioTemplateRow(
                    template = template,
                    active = template.id == preview?.id,
                    onPreview = { previewId = template.id; slideIndex = 0 },
                    onCreate = { onCreateWithTemplate(template.id) }
                )
            }
        }

    }
    val tombolBuat: @Composable () -> Unit = {
        if (preview != null) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                PrimaryButton(
                    text = "Buat acara dengan ${preview.name}",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onCreateWithTemplate(preview.id) }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    val lanskap = lanskapSekarang()
    // Iterasi 65: panel daftar template bisa disembunyikan agar pratinjau
    // memakai seluruh lebar (dua panel dengan fitur hide).
    val tampilDaftar = ingatPanelTerbuka("studio_daftar")

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(judul = "Tanwir Live Studio", onBack = onBack)
            } else {
                TopAppBar(
                    title = { Text("Tanwir Live Studio", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    }
                )
            }
        }
    ) { padding ->
        if (lanskap) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        Modifier
                            .weight(if (tampilDaftar.terbuka) 0.52f else 1f)
                            .fillMaxHeight()
                    ) {
                        pratinjauStudio(Modifier.fillMaxWidth())
                        Spacer(Modifier.weight(1f))
                        tombolBuat()
                    }
                    if (tampilDaftar.terbuka) {
                        Column(Modifier.weight(0.48f).fillMaxHeight()) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TombolSembunyikanPanel(
                                    onClick = { tampilDaftar.ubah(false) },
                                    deskripsi = "Sembunyikan daftar template"
                                )
                            }
                            pemilihKategori()
                            daftarTemplate(Modifier.weight(1f))
                        }
                    }
                }
                if (!tampilDaftar.terbuka) {
                    PilTampilkanPanel(
                        teks = "Daftar template",
                        onClick = { tampilDaftar.ubah(true) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    )
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding)) {
                pratinjauStudio(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                Spacer(Modifier.height(10.dp))
                infoStudio()
                pemilihKategori()
                daftarTemplate(Modifier.weight(1f))
                tombolBuat()
            }
        }
    }
}

@Composable
private fun StudioTemplateRow(
    template: EventTemplateEntity,
    active: Boolean,
    onPreview: () -> Unit,
    onCreate: () -> Unit
) {
    val slides = remember(template.id) { TemplatePreview.previewSlides(template) }
    val palette = remember(template.id) { TemplatePreview.paletteOf(template) }
    val agenda = remember(template.id) { TemplatePreview.agendaOf(template) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onPreview),
        colors = CardDefaults.cardColors(
            containerColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(132.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.bg1.toColorSafe())
            ) {
                slides.firstOrNull()?.let { slide ->
                    SlidePreviewBox(slide = slide, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    template.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    template.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${slides.size} slide • ${agenda.size} agenda",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onCreate) { Text("Buat") }
        }
    }
}

/** Warna aman: hex tidak valid tidak membuat aplikasi berhenti. */
private fun String.toColorSafe(): Color = runCatching { toColor() }
    .getOrDefault(Color.DarkGray)
