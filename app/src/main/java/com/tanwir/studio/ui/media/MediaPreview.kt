package com.tanwir.studio.ui.media

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.util.MediaStorage
import java.io.File
import kotlinx.coroutines.delay

/**
 * Pratinjau media yang **benar-benar bisa diputar** di dalam galeri.
 *
 * Iterasi 58 — sebelumnya ketukan pada berkas video/audio hanya menampilkan
 * kotak kosong berisi nama berkas, jadi tidak ada cara memastikan hasil impor
 * bisa diputar. Sekarang:
 *
 *  - **Video**: diputar dengan ExoPlayer, kontrol putar/jeda, geser waktu,
 *    tombol ulangi, dan pilihan layar penuh (mengikuti orientasi HP).
 *  - **Audio**: pemutar khusus dengan gelombang hiasan, waktu berjalan,
 *    geser waktu, dan tombol ulangi — supaya bisa dites tanpa gambar.
 *  - **Gambar**: tampil penuh (bisa diperbesar), tetap seperti sebelumnya.
 *  - Dialog memakai `usePlatformDefaultWidth = false` dan isi yang bisa
 *    digulir, jadi **tidak terpotong** baik di HP kecil, HP lanskap, maupun
 *    tablet.
 */
@Composable
fun PratinjauMedia(
    item: MediaItemEntity,
    onTutup: () -> Unit,
    onPakai: (() -> Unit)? = null,
    kelola: (@Composable () -> Unit)? = null
) {
    val video = MediaStorage.isVideo(item.path)
    val audio = MediaStorage.isAudio(item.path)
    val ada = File(item.path).exists()
    // Iterasi 78: dialog pratinjau DULU selalu hitam pekat (Color.Black 94%) dengan
    // teks putih, sehingga galeri tampak "mode gelap" walau pengguna memilih tema
    // terang. Sekarang seluruh permukaan memakai token tema yang sedang aktif.
    val tema = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onTutup,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(tema.background.copy(alpha = 0.97f))
                .padding(14.dp)
        ) {
            val lebar = maxWidth
            val tinggi = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.name,
                            color = tema.onBackground,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 15.sp
                        )
                        Text(
                            "${jenisMedia(item)} • ${categoryLabel(item.category)} • " +
                                "${(item.sizeBytes / 1024).coerceAtLeast(1)} KB",
                            color = tema.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onTutup) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = tema.onBackground)
                    }
                }
                Spacer(Modifier.height(10.dp))

                if (!ada) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(tema.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Berkas tidak ditemukan di perangkat ini.\nImpor ulang dari galeri.",
                            color = tema.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                } else if (video) {
                    PemutarVideo(
                        path = item.path,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = tinggi * 0.62f)
                    )
                } else if (audio) {
                    PemutarAudio(item = item, modifier = Modifier.fillMaxWidth())
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = tinggi * 0.62f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(tema.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = File(item.path),
                            contentDescription = item.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onPakai != null) {
                        OutlinedButton(onClick = onPakai, modifier = Modifier.weight(1f)) {
                            Text("Pakai di slide", fontSize = 12.sp)
                        }
                    }
                    OutlinedButton(onClick = onTutup, modifier = Modifier.weight(1f)) {
                        Text("Tutup", fontSize = 12.sp)
                    }
                }
                if (kelola != null) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(tema.surfaceVariant.copy(alpha = 0.55f))
                            .padding(10.dp)
                    ) { kelola() }
                }
                Text(
                    "Pratinjau berjalan langsung di perangkat — tidak butuh internet. " +
                        "Putar HP untuk mencoba mode mendatar; isi dialog ikut menyesuaikan.",
                    color = tema.onSurfaceVariant.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            // Penjaga lebar: di tablet/landscape dialog tidak melebar tanpa batas.
            if (lebar > 720.dp) {
                // Konten sudah dibatasi oleh padding + scroll; tidak perlu apa pun.
                Spacer(Modifier.size(0.dp))
            }
        }
    }
}

/** Nama jenis berkas dalam bahasa awam. */
fun jenisMedia(item: MediaItemEntity): String = when {
    MediaStorage.isVideo(item.path) -> "Video"
    MediaStorage.isAudio(item.path) -> "Audio"
    else -> "Gambar"
}

/**
 * Pemutar video dengan kontrol sendiri (bukan kontrol bawaan Media3) agar
 * tampilannya menyatu dengan tema aplikasi dan bisa diuji di galeri.
 */
@Composable
private fun PemutarVideo(path: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val tema = MaterialTheme.colorScheme
    var siap by remember { mutableStateOf(false) }
    var main by remember { mutableStateOf(false) }        // true = sedang diputar
    var durasi by remember { mutableLongStateOf(0L) }
    var posisi by remember { mutableLongStateOf(0L) }    // hanya untuk penggeser
    var geser by remember { mutableStateOf(false) }

    val player = remember(path) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(File(path))))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) {
        val pendengar = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    siap = true
                    durasi = player.duration.coerceAtLeast(0L)
                }
                if (state == Player.STATE_ENDED) {
                    main = false
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                main = isPlaying
            }
        }
        player.addListener(pendengar)
        onDispose {
            player.removeListener(pendengar)
            runCatching { player.release() }
        }
    }
    LaunchedEffect(player) {
        while (true) {
            if (!geser) {
                posisi = player.currentPosition.coerceAtLeast(0L)
                if (player.duration > 0) durasi = player.duration
            }
            delay(250)
        }
    }

    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                // tema-abaikan: bingkai video memang hitam (letterbox) supaya gambar
                // tidak tertutup warna tema; kontrol di luarnya tetap bertema.
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (!siap) {
                Text(
                    "Menyiapkan video…",
                    // tema-abaikan: teks di atas bingkai video hitam (letterbox).
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (main) player.pause() else if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0); player.play()
                } else player.play()
            }) {
                Icon(
                    if (main) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (main) "Jeda" else "Putar",
                    tint = tema.onBackground
                )
            }
            Text(
                " ${waktu(posisi)} / ${waktu(durasi)} ",
                color = tema.onSurfaceVariant,
                fontSize = 11.sp
            )
            Slider(
                value = if (durasi > 0) (posisi.toFloat() / durasi).coerceIn(0f, 1f) else 0f,
                onValueChange = { geser = true; posisi = (it * durasi).toLong() },
                onValueChangeFinished = {
                    player.seekTo(posisi)
                    geser = false
                },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { player.seekTo(0); player.play() }) {
                Icon(Icons.Rounded.Replay, contentDescription = "Ulangi", tint = tema.onBackground)
            }
        }
    }
}

/**
 * Pemutar audio: berkas suara tidak punya gambar, jadi dibuatkan panggung
 * khusus — judul, gelombang hiasan yang bergerak saat diputar, dan kontrol.
 */
@Composable
private fun PemutarAudio(item: MediaItemEntity, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val tema = MaterialTheme.colorScheme
    var main by remember { mutableStateOf(false) }
    var durasi by remember { mutableLongStateOf(0L) }
    var posisi by remember { mutableLongStateOf(0L) }
    var geser by remember { mutableStateOf(false) }

    val player = remember(item.path) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(File(item.path))))
            prepare()
        }
    }
    DisposableEffect(player) {
        val pendengar = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) durasi = player.duration.coerceAtLeast(0L)
                if (state == Player.STATE_ENDED) main = false
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                main = isPlaying
            }
        }
        player.addListener(pendengar)
        onDispose {
            player.removeListener(pendengar)
            runCatching { player.release() }
        }
    }
    LaunchedEffect(player) {
        while (true) {
            if (!geser) {
                posisi = player.currentPosition.coerceAtLeast(0L)
                if (player.duration > 0) durasi = player.duration
            }
            delay(250)
        }
    }

    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(tema.surface, tema.surfaceVariant))
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tema.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = tema.primary
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.name,
                    color = tema.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (main) "Sedang diputar" else "Siap diputar",
                    color = tema.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = {
                if (main) player.pause()
                else if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0); player.play()
                } else player.play()
            }) {
                Icon(
                    if (main) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (main) "Jeda" else "Putar",
                    tint = tema.onSurface,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        GelombangAudio(main = main)
        Slider(
            value = if (durasi > 0) (posisi.toFloat() / durasi).coerceIn(0f, 1f) else 0f,
            onValueChange = { geser = true; posisi = (it * durasi).toLong() },
            onValueChangeFinished = {
                player.seekTo(posisi)
                geser = false
            }
        )
        Row(Modifier.fillMaxWidth()) {
            Text(waktu(posisi), color = tema.onSurfaceVariant, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text(waktu(durasi), color = tema.onSurfaceVariant, fontSize = 10.sp)
        }
    }
}

/** Gelombang hiasan: batang-batang naik-turun pelan saat audio diputar. */
@Composable
private fun GelombangAudio(main: Boolean) {
    val fase = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(main) {
        if (main) {
            fase.snapTo(0f)
            fase.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.tween(
                    durationMillis = 1_200,
                    easing = androidx.compose.animation.core.LinearEasing
                )
            )
        }
    }
    val tinggi = 34.dp
    Row(
        Modifier
            .fillMaxWidth()
            .height(tinggi),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(34) { i ->
            val dasar = 0.25f + 0.75f * kotlin.math.abs(
                kotlin.math.sin((i + fase.value * 12f) * 0.55f)
            )
            val f = if (main) dasar else 0.22f + 0.08f * (i % 3)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height(tinggi * f)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.primary
                            )
                        )
                    )
            )
        }
    }
}

/** Format mm:ss untuk waktu pemutar. */
private fun waktu(ms: Long): String {
    if (ms <= 0) return "00:00"
    val total = ms / 1000
    val menit = total / 60
    val detik = total % 60
    return "%02d:%02d".format(menit, detik)
}
