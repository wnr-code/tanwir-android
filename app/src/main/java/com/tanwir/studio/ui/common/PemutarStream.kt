package com.tanwir.studio.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.domain.JenisStream
import com.tanwir.studio.domain.SumberStream

/**
 * Pemutar video dari **tautan jaringan** — Iterasi 82, diperluas di Iterasi 90
 * menjadi **multi sumber**: HLS/DASH/berkas lewat ExoPlayer, sedangkan tautan
 * media sosial (YouTube, Facebook, Instagram, TikTok, Vimeo, Dailymotion,
 * Twitch, Vidio) lewat pemutar sematan resmi platform ([PemutarSematan]).
 *
 * Pemilihan pemutar terjadi di sini, jadi semua tempat pemakaian (overlay
 * siaran, slide tautan, pratinjau dialog) otomatis menerima semua jenis tautan
 * tanpa perubahan.
 *
 * Satu komponen dipakai tiga tempat supaya perilakunya sama:
 *  1. overlay "siaran" di atas tayangan (nobar penuh layar atau jendela kecil),
 *  2. slide yang materinya berupa tautan (mediaType = STREAM),
 *  3. pratinjau di dialog pengaturan streaming.
 *
 * Sifat penting:
 *  - **autoplay**: `playWhenReady = true`, jadi begitu tautan ditempel langsung
 *    berjalan tanpa perlu menekan tombol putar;
 *  - **tahan gangguan**: bila tautan/jaringan bermasalah, layar menampilkan
 *    alasan berbahasa manusia + tombol "Coba lagi", bukan layar hitam bisu;
 *  - **tidak pernah memblokir** slide: pemutar hidup di dalam kotaknya sendiri.
 */
@Composable
fun PemutarStream(
    url: String,
    modifier: Modifier = Modifier,
    bisu: Boolean = false,
    ulang: Boolean = true,
    /** Bertambah = operator menekan putar/jeda dari remote (Iterasi 85). */
    mediaTick: Int = 0,
    onGalat: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val bersih = remember(url) { SumberStream.normalisasi(url) }
    val jenis = remember(bersih) { SumberStream.jenis(bersih) }

    // Media sosial: serahkan ke pemutar sematan platform (jalur resmi).
    if (JenisStream.perluPemutarPlatform(jenis)) {
        PemutarSematan(
            url = bersih,
            modifier = modifier,
            bisu = bisu,
            mediaTick = mediaTick,
            onGalat = onGalat
        )
        return
    }

    // State ditulis juga dari pendengar ExoPlayer (objek anonim), jadi dipakai
    // langsung sebagai MutableState — bukan properti terdelegasi — agar pasti
    // bisa ditangkap dan diubah dari luar komposisi.
    val percobaan = remember(url) { mutableStateOf(0) }
    val galat = remember(url, percobaan.value) { mutableStateOf("") }
    val menunggu = remember(url, percobaan.value) { mutableStateOf(true) }

    val player = remember(url, percobaan.value) {
        runCatching {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(bersih))
                repeatMode = if (ulang) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                volume = if (bisu) 0f else 1f
                playWhenReady = true
                prepare()
            }
        }.getOrNull()
    }

    // Putar/jeda dari remote: nomor ketukan bertambah → balikkan keadaan putar.
    androidx.compose.runtime.LaunchedEffect(mediaTick) {
        if (mediaTick <= 0) return@LaunchedEffect
        val p = player ?: return@LaunchedEffect
        if (p.isPlaying) p.pause() else runCatching { p.play() }
    }

    DisposableEffect(player) {
        val pendengar = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) menunggu.value = false
                if (playbackState == Player.STATE_BUFFERING) menunggu.value = true
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    menunggu.value = false
                    galat.value = ""
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val pesan = "Siaran gagal diputar (${error.errorCodeName}). " +
                    "Periksa tautan, Wi-Fi/internet, lalu coba lagi."
                galat.value = pesan
                menunggu.value = false
                onGalat(pesan)
            }
        }
        player?.addListener(pendengar)
        onDispose {
            runCatching { player?.removeListener(pendengar) }
            runCatching { player?.release() }
        }
    }

    LaunchedEffect(bisu, player) {
        runCatching { player?.volume = if (bisu) 0f else 1f }
    }

    Box(modifier.background(Color.Black)) {
        if (player != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    }
                },
                update = { view -> view.player = player },
                modifier = Modifier.fillMaxSize()
            )
        }
        if (player == null || galat.value.isNotBlank()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = Color(0xFFFFC24B),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    galat.value.ifBlank { "Pemutar video tidak tersedia di perangkat ini." },
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    SumberStream.namaTampil(url),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = { percobaan.value++ }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Coba lagi", color = Color(0xFFFFC24B), fontSize = 12.sp)
                }
            }
        } else if (menunggu.value) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFFFC24B),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Menghubungkan siaran…",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }
        // Label kecil: tautan mana yang sedang diputar (penting saat nobar
        // berganti-ganti sumber; operator dapat memastikan sumbernya benar).
        RowLabelStream(url, bisu)
    }
}

/** Label kecil di sudut kiri atas kotak siaran. */
@Composable
private fun RowLabelStream(url: String, bisu: Boolean) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(8.dp),
        contentAlignment = Alignment.TopStart
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(Color(0xFFFF4457), RoundedCornerShape(50))
            )
            Spacer(Modifier.size(5.dp))
            Text(
                "SIARAN" + if (bisu) " · BISU" else "",
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(Modifier.size(5.dp))
            Text(
                SumberStream.namaTampil(url),
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 8.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Slide yang materinya berupa **tautan siaran** (mediaType = STREAM).
 * Dipakai `SlideCanvas`, jadi tampil sama di pratinjau editor maupun tayangan.
 */
@Composable
fun StreamSlideLayer(
    slide: SlideEntity,
    modifier: Modifier = Modifier,
    bisu: Boolean = false,
    mediaTick: Int = 0
) {
    val url = slide.mediaPath
    if (url.isBlank()) {
        Box(modifier.background(Color.Black))
        return
    }
    PemutarStream(
        url = url,
        modifier = modifier,
        bisu = bisu,
        ulang = slide.mediaLoop,
        mediaTick = mediaTick
    )
}
