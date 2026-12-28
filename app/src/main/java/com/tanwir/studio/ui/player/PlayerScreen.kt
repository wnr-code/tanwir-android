package com.tanwir.studio.ui.player

import android.widget.Toast
import android.content.Intent
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.automirrored.rounded.BrandingWatermark
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationImportant
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Scoreboard
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.tanwir.studio.domain.KatalogTextBerjalan
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.ContextCompat
import com.tanwir.studio.data.local.entity.AgendaStatus
import com.tanwir.studio.data.local.entity.RunningTextPosition
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.local.entity.SlideTransition
import com.tanwir.studio.domain.GameRecap
import com.tanwir.studio.domain.RecapFilter
import com.tanwir.studio.domain.RecapRow
import com.tanwir.studio.domain.VoteCodec
import com.tanwir.studio.remote.DEFAULT_REMOTE_PORT
import com.tanwir.studio.remote.DEFAULT_VOTE_PORT
import com.tanwir.studio.remote.QrCodeImage
import com.tanwir.studio.remote.QrPairing
import com.tanwir.studio.ui.common.IsiDialogGulir
import com.tanwir.studio.ui.common.MarqueeBanner
import com.tanwir.studio.ui.common.SoftIconButton
import com.tanwir.studio.ui.common.SparklineBars
import com.tanwir.studio.domain.PairingLayar
import com.tanwir.studio.ui.common.SlideCanvas
import com.tanwir.studio.ui.common.HiddenInfo
import com.tanwir.studio.ui.common.TombolBantuan
import com.tanwir.studio.ui.common.rememberMenitMillis
import com.tanwir.studio.util.Format
import com.tanwir.studio.util.HijriDateFormatter
import com.tanwir.studio.util.AlamatLayar
import com.tanwir.studio.util.NetworkUtils
import com.tanwir.studio.util.findActivity
import com.tanwir.studio.util.formatCountdown
import com.tanwir.studio.util.isWithinSchedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId

private val AccentTint = Color(0xFF54D9A0)
private val DangerTint = Color(0xFFFF7043)

private fun formatTimer(millis: Long): String {
    val totalSeconds = millis / 1000
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

/**
 * Membuka setelan sistem yang relevan (Iterasi 97).
 *
 * Dipakai tombol "Wi-Fi" / "Hotspot" di dialog QR pairing: operator tidak perlu
 * keluar dari aplikasi mencari menu setelan saat QR belum bisa dibuat.
 * Setelan hotspot tidak punya Intent resmi di semua versi Android, jadi ada
 * dua percobaan lalu jatuh ke setelan jaringan umum.
 */
private fun bukaSetelan(context: android.content.Context, jenis: String) {
    val calon = when (jenis) {
        "wifi" -> listOf(
            android.provider.Settings.ACTION_WIFI_SETTINGS
        )
        else -> listOf(
            "android.settings.TETHER_SETTINGS",
            android.provider.Settings.ACTION_WIRELESS_SETTINGS
        )
    }
    calon.forEach { aksi ->
        val berhasil = runCatching {
            context.startActivity(
                android.content.Intent(aksi).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.getOrDefault(false)
        if (berhasil) return
    }
}

/** Ikon kecil "Wi-Fi mati" untuk kotak petunjuk QR pairing. */
@Composable
private fun WifiOffIcon() {
    Icon(
        Icons.Rounded.WifiOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(26.dp)
    )
}

@Composable
fun PlayerScreen(
    vm: PlayerViewModel,
    onExit: () -> Unit
) {
    val event by vm.event.collectAsStateWithLifecycle()
    val slides by vm.slides.collectAsStateWithLifecycle()
    val agenda by vm.agenda.collectAsStateWithLifecycle()
    val config by vm.runningConfig.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()

    // Iterasi 80: hanya menit yang dipakai untuk menyaring jadwal pesan, jadi
    // layar tidak lagi disusun ulang tiap detik. Jam punya tickernya sendiri.
    val menit = rememberMenitMillis()
    val slide = slides.getOrNull(vm.index)
    val activeAgenda = agenda.firstOrNull { it.status == AgendaStatus.ACTIVE }
    val nextAgenda = agenda.firstOrNull { it.status == AgendaStatus.PENDING }

    var showEmergencyDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showOverlayDialog by remember { mutableStateOf(false) }
    var showBingkaiDialog by remember { mutableStateOf(false) }
    var showStreamDialog by remember { mutableStateOf(false) }
    // Izin kamera diminta sekali saja; bila ditolak, tayangan tetap normal.
    val context = LocalContext.current
    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.setCameraPiP(true)
        else Toast.makeText(context, "Izin kamera ditolak — jendela penceramah tidak aktif", Toast.LENGTH_SHORT).show()
    }
    val brand by vm.brandSettings.collectAsStateWithLifecycle()

    val localTime = Instant.ofEpochMilli(menit).atZone(ZoneId.systemDefault()).toLocalTime()
    val activeMessages = remember(messages, localTime) {
        messages
            .filter { it.enabled && isWithinSchedule(it.scheduleStart, it.scheduleEnd, localTime) }
            .map { it.text }
    }
    // Iterasi 80: teks sponsor dari remote menimpa daftar pesan selama aktif, dan
    // memakai gaya Sponsor Emas (label SPONSOR) agar tidak tertukar dengan info acara.
    val sponsorAktif = vm.sponsorText
    val pesanTampil = remember(activeMessages, sponsorAktif) {
        sponsorAktif?.let { listOf(it) } ?: activeMessages
    }
    val gayaTeks = remember(sponsorAktif, config.styleId) {
        KatalogTextBerjalan.cari(if (sponsorAktif != null) "sponsor-emas" else config.styleId)
    }

    // Layar tetap menyala & imersif (fullscreen) selama presentasi.
    val view = LocalView.current
    DisposableEffect(view) {
        val activity = view.context.findActivity()
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    BackHandler { vm.requestExit() }

    LaunchedEffect(vm.exitRequested) {
        if (vm.exitRequested) onExit()
    }

    // Maju otomatis sesuai durasi tiap slide.
    LaunchedEffect(vm.autoMode, vm.index, slides.size) {
        if (vm.autoMode) {
            val durationSeconds = (slide?.durationSeconds ?: 10).coerceAtLeast(3)
            delay(durationSeconds * 1000L)
            vm.next()
        }
    }

    // Filmstrip mengikuti slide aktif.
    val filmstripState = rememberLazyListState()
    LaunchedEffect(vm.index, slides.size) {
        if (slides.isNotEmpty()) {
            filmstripState.animateScrollToItem(vm.index.coerceIn(0, slides.lastIndex))
        }
    }

    // External Display API: tampil di TV HDMI / wireless display sekunder.
    val activityContext = LocalContext.current
    var showSummary by remember { mutableStateOf(false) }
    var summaryFilter by remember { mutableStateOf(RecapFilter.SEMUA) }
    var showEndPractice by remember { mutableStateOf(false) }
    var sparkMinutes by remember { mutableStateOf(30) }

    // Ekspor rekap hasil permainan langsung dari layar presentasi.
    val recapLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            vm.exportRecap(uri) { ok ->
                Toast.makeText(
                    activityContext,
                    if (ok) "Rekap hasil diekspor ke CSV" else "Gagal mengekspor rekap",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    val externalDisplays = rememberExternalDisplays()
    DisposableEffect(externalDisplays) {
        val presentations = externalDisplays.map { display ->
            ComposablePresentation(activityContext, display) {
                ExternalDisplayContent(vm)
            }.apply { runCatching { show() } }
        }
        onDispose {
            presentations.forEach { runCatching { it.dismiss() } }
        }
    }

    // (Iterasi 89) Tinggi bar kontrol **diukur**, bukan ditebak angka 124 dp.
    // Di layar kecil/miring bar kontrol bisa dua-tiga baris, sehingga angka tebakan
    // membuat jam, timer, dan teks berjalan menimpanya (lihat keluhan "tumpang
    // tindih"). Semua lapisan yang bergantung padanya memakai nilai ini.
    var tinggiKontrolPx by remember { mutableIntStateOf(0) }
    val kepadatan = LocalDensity.current
    val ruangKontrol: Dp = if (vm.controlsVisible) with(kepadatan) { tinggiKontrolPx.toDp() } else 0.dp

    // Dukungan D-pad Android TV (Tahap 4).
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyUp) {
                    when (keyEvent.key) {
                        Key.DirectionRight -> {
                            vm.next(); true
                        }
                        Key.DirectionLeft -> {
                            vm.prev(); true
                        }
                        Key.DirectionCenter, Key.Enter -> {
                            vm.toggleControls(); true
                        }
                        Key.DirectionUp -> {
                            vm.toggleFilmstrip(); true
                        }
                        Key.DirectionDown -> {
                            vm.toggleFilmstrip(); true
                        }
                        // Pintasan gaya studio (keyboard eksternal, DeX, Chromebook):
                        // spasi = maju, B = layar hitam, T = timer, F = daftar slide,
                        // C = jam, M = bisu, Esc = sembunyikan panel kendali.
                        Key.Spacebar -> {
                            vm.next(); true
                        }
                        Key.B -> {
                            vm.toggleBlack(); true
                        }
                        Key.T -> {
                            vm.toggleTimer(); true
                        }
                        Key.F -> {
                            vm.toggleFilmstrip(); true
                        }
                        Key.C -> {
                            vm.toggleClock(); true
                        }
                        Key.M -> {
                            vm.toggleMute(); true
                        }
                        Key.Escape -> {
                            vm.toggleControls(); true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { vm.toggleControls() }
            }
    ) {
        // Konten slide dengan transisi sesuai pengaturan tiap slide.
        AnimatedContent(
            targetState = slide?.id,
            transitionSpec = {
                // Pergantian scene (label scene berubah): lebur + sedikit zoom
                // sebagai penanda pergantian bagian acara, mengesampingkan transisi slide.
                val incoming = slides.firstOrNull { it.id == targetState }
                val outgoing = slides.firstOrNull { it.id == initialState }
                if (incoming?.sceneLabel?.isNotBlank() == true && incoming.sceneLabel != outgoing?.sceneLabel) {
                    (scaleIn(initialScale = 0.96f, animationSpec = tween(420)) + fadeIn(tween(420))) togetherWith
                        fadeOut(tween(320))
                } else {
                when (slides.firstOrNull { it.id == targetState }?.transition ?: SlideTransition.FADE) {
                    SlideTransition.SLIDE ->
                        slideInHorizontally(tween(300)) { it } togetherWith
                            slideOutHorizontally(tween(300)) { -it }
                    SlideTransition.WIPE ->
                        (scaleIn(initialScale = 0.85f, animationSpec = tween(300)) + fadeIn(tween(300))) togetherWith
                            (scaleOut(targetScale = 1.08f, animationSpec = tween(250)) + fadeOut(tween(250)))
                    SlideTransition.NONE -> EnterTransition.None togetherWith ExitTransition.None
                    else -> fadeIn(tween(350)) togetherWith fadeOut(tween(250))
                }
                }
            },
            label = "slideTransition",
            modifier = Modifier.fillMaxSize()
        ) { slideId ->
            val target = slides.firstOrNull { it.id == slideId }
            if (target != null) {
                SlideCanvas(
                    slide = vm.displaySlide(target),
                    modifier = Modifier.fillMaxSize(),
                    playMedia = !vm.blackScreen && vm.emergencyText == null,
                    wheelAngle = vm.wheelAngle,
                    voteCountsOverride = vm.voteCountsOf(target),
                    publicVoteUrl = if (vm.voteServerReady) vm.publicVoteUrl else "",
                    wheelSpinning = vm.wheelSpinning,
                    mediaTick = vm.mediaTick
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Image,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Belum ada slide.\nTambahkan slide dari Studio Slide acara ini.",
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        val overlayBlocked = vm.blackScreen || vm.emergencyText != null

        // Iterasi 82 — perbaikan "kamera tidak berfungsi": dulu CameraPipOverlay &
        // RemoteCameraPipOverlay tidak pernah dipanggil sehingga kamera HP tidak
        // pernah muncul di tayangan. Sekarang ketiga lapisan gambar dirender di
        // sini, dengan sudut yang dibagikan agar tidak saling menimpa.
        if (!overlayBlocked) {
            StreamOverlay(vm)
            RemoteCameraPipOverlay(vm)
            MenungguKameraOverlay(vm)
            CameraPipOverlay(vm)
        }

        // Lencana mode latihan: jelas terlihat agar panitia tidak salah sangka.
        if (vm.practiceMode && !overlayBlocked) {
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp + ruangKontrol)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF8A5A00).copy(alpha = 0.92f))
                    .clickable { showEndPractice = true }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "MODE LATIHAN · hasil tidak disimpan · ketuk untuk selesai",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Kartu jam digital + tanggal Masehi & Hijriah (+ hitung mundur).
        // Ticker jam ada di dalam JamLayar, bukan di sini (Iterasi 80).
        if (vm.clockVisible && !overlayBlocked) {
            JamLayar(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .padding(top = ruangKontrol),
                ukuranJam = 30.sp,
                hitungMundurKe = event?.dateTimeEpochMillis
            )
        }

        // Kartu kiri atas: agenda berlangsung/berikutnya + timer sesi (pemateri).
        Column(
            Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .padding(top = ruangKontrol)
        ) {
            if (!overlayBlocked && (activeAgenda != null || nextAgenda != null)) {
                Column(
                    Modifier
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    activeAgenda?.let { agendaItem ->
                        Text(
                            "Sedang: ${agendaItem.title}",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (agendaItem.officer.isNotBlank()) {
                            Text(agendaItem.officer, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }
                    nextAgenda?.let { agendaItem ->
                        Text(
                            "Berikutnya: ${agendaItem.title}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (vm.timerVisible && !overlayBlocked) {
                Row(
                    Modifier
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (vm.timerRunning) AccentTint else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Timer pemateri",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                        Text(
                            formatTimer(vm.timerNow),
                            color = if (vm.timerRunning) AccentTint else Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Bawah: filmstrip pilih slide + teks berjalan (posisi bawah).
        val marqueeOnTop = config.position == RunningTextPosition.TOP
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                // (Iterasi 89) Di HP miring tinggi layar hanya ±330 dp. Panel
                // permainan + filmstrip + teks berjalan menumpuk melebihi tinggi
                // itu, sehingga banner teks terdorong keluar layar. Sekarang
                // tumpukan dibatasi 55 % tinggi layar **dan** bisa digulir, dengan
                // teks berjalan diletakkan paling atas agar selalu terlihat.
                .heightIn(
                    max = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp *
                        0.55f).dp
                )
                .verticalScroll(rememberScrollState())
        ) {
            if (vm.runningVisible && pesanTampil.isNotEmpty() && !marqueeOnTop) {
                MarqueeBanner(
                    messages = pesanTampil,
                    speedLevel = config.speedLevel,
                    textSizeSp = config.textSizeSp,
                    textColorHex = config.textColor,
                    bgColorHex = config.bgColor,
                    opacityPercent = config.opacityPercent,
                    gapSeconds = config.gapSeconds,
                    direction = config.direction,
                    gaya = gayaTeks,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Panel operator menyusul di bawah banner agar banner (yang dibaca
            // jamaah) tidak pernah terdorong keluar layar.
            if (vm.controlsVisible && vm.filmstripVisible && slides.isNotEmpty()) {
                FilmstripRow(
                    slides = slides,
                    currentIndex = vm.index,
                    state = filmstripState,
                    onJump = { vm.jump(it) }
                )
            }
            if (vm.controlsVisible && !overlayBlocked) {
                PlayerGameBar(vm = vm, slide = slides.getOrNull(vm.index))
            }
            Spacer(Modifier.height(6.dp))
        }

        // Teks berjalan (posisi atas) di bawah bar kontrol.
        if (vm.runningVisible && pesanTampil.isNotEmpty() && marqueeOnTop && !overlayBlocked) {
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 4.dp + ruangKontrol)
            ) {
                MarqueeBanner(
                    messages = pesanTampil,
                    speedLevel = config.speedLevel,
                    textSizeSp = config.textSizeSp,
                    textColorHex = config.textColor,
                    bgColorHex = config.bgColor,
                    opacityPercent = config.opacityPercent,
                    gapSeconds = config.gapSeconds,
                    direction = config.direction,
                    gaya = gayaTeks,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Kontrol operator (dua baris, dapat disembunyikan dengan ketuk).
        if (vm.controlsVisible) {
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    // Tinggi diukur supaya lapisan lain (jam, timer, teks berjalan)
                    // bisa menghindarinya di layar sekecil apa pun.
                    .onSizeChanged { tinggiKontrolPx = it.height }
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                // (Iterasi 89) Baris bisa DIGESER menyamping. Dulu ±10 tombol dalam
                // satu baris hanya muat di layar lebar; di HP tegak/miring tombol
                // terakhir terpotong dan tidak bisa dijangkau sama sekali.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        // Keluar lewat ringkasan: panitia melihat hasil acara lebih dulu.
                        showSummary = true
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Keluar", tint = Color.White)
                    }
                    Text(
                        event?.name ?: "",
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        // `weight` tidak berlaku di baris yang bisa digeser, jadi
                        // lebarnya dibatasi dan nama panjang dipotong elipsis.
                        modifier = Modifier.widthIn(max = 220.dp)
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.Schedule,
                        description = "Tampilkan/sembunyikan jam",
                        active = vm.clockVisible,
                        onClick = { vm.toggleClock() }
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.Subtitles,
                        description = "Teks berjalan",
                        active = vm.runningVisible,
                        onClick = { vm.toggleRunning() }
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.DarkMode,
                        description = "Layar hitam",
                        active = vm.blackScreen,
                        onClick = { vm.toggleBlack() }
                    )
                    IconButton(onClick = {
                        if (vm.cameraVisible) {
                            vm.setCameraPiP(false)
                        } else if (ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.CAMERA
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        ) {
                            vm.setCameraPiP(true)
                        } else {
                            cameraPermission.launch(android.Manifest.permission.CAMERA)
                        }
                    }) {
                        Icon(
                            Icons.Rounded.Videocam,
                            contentDescription = "Jendela kamera penceramah",
                            tint = if (vm.cameraVisible) Color(0xFFFFC24B)
                            else Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = { showBingkaiDialog = true }) {
                        Icon(
                            Icons.Rounded.FilterFrames,
                            contentDescription = "Bingkai siaran kamera",
                            tint = if (vm.cameraVisible) Color(0xFFFFC24B)
                            else Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = { showStreamDialog = true }) {
                        Icon(
                            Icons.Rounded.LiveTv,
                            contentDescription = "Siaran video dari tautan (nobar)",
                            tint = if (vm.streamAktif) Color(0xFFFFC24B)
                            else Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = { showOverlayDialog = true }) {
                        Icon(
                            Icons.Rounded.Campaign,
                            contentDescription = "Info/iklan di atas tayangan",
                            tint = if (vm.overlayText.isNotBlank()) Color(0xFFFFC24B)
                            else Color.White.copy(alpha = 0.8f)
                        )
                    }
                    // Keterangan tersembunyi: daftar lapisan & tombol (Iterasi 80).
                    TombolBantuan(tint = Color.White.copy(alpha = 0.85f))
                    IconButton(onClick = { showSummary = true }) {
                        Icon(
                            Icons.Rounded.Insights,
                            contentDescription = "Ringkasan acara",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = {
                        if (vm.emergencyText != null) vm.clearEmergency()
                        else showEmergencyDialog = true
                    }) {
                        Icon(
                            Icons.Rounded.NotificationImportant,
                            contentDescription = "Mode darurat",
                            tint = if (vm.emergencyText != null) DangerTint
                            else Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerIconToggle(
                        icon = Icons.Rounded.SettingsRemote,
                        description = "Remote control",
                        active = vm.remoteEnabled,
                        onClick = { vm.toggleRemote() }
                    )
                    IconButton(onClick = { showQrDialog = true }) {
                        Icon(
                            Icons.Rounded.QrCode2,
                            contentDescription = "QR pairing",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    PlayerIconToggle(
                        icon = Icons.AutoMirrored.Rounded.BrandingWatermark,
                        description = "Brand Kit di layar",
                        active = vm.brandVisible,
                        onClick = { vm.toggleBrand() }
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.Link,
                        description = "Ikuti agenda (tautan slide otomatis)",
                        active = vm.autoFollowAgenda,
                        onClick = { vm.toggleAutoFollow() }
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.School,
                        description = "Mode latihan (data tidak disimpan)",
                        active = vm.practiceMode,
                        onClick = { vm.togglePracticeMode() }
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.GridView,
                        description = "Filmstrip slide",
                        active = vm.filmstripVisible,
                        onClick = { vm.toggleFilmstrip() }
                    )
                    PlayerIconToggle(
                        icon = Icons.Rounded.Timer,
                        description = "Timer pemateri",
                        active = vm.timerVisible,
                        onClick = { vm.toggleTimerVisible() }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Slide ${vm.index + 1}/${slides.size}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = { vm.jump(0) }) {
                        Icon(Icons.Rounded.Replay, contentDescription = "Slide pembuka", tint = Color.White)
                    }
                    IconButton(onClick = { vm.prev() }) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Slide sebelumnya", tint = Color.White)
                    }
                    IconButton(onClick = { vm.toggleAuto() }) {
                        Icon(
                            if (vm.autoMode) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Mode otomatis",
                            tint = if (vm.autoMode) AccentTint else Color.White
                        )
                    }
                    IconButton(onClick = { vm.next() }) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Slide berikutnya", tint = Color.White)
                    }
                }
                if (vm.remoteEnabled) {
                    val ipHud = NetworkUtils.wifiIpv4() ?: NetworkUtils.localIpv4()
                    Text(
                        "Remote: ${ipHud ?: "sambungkan Wi-Fi dulu"} " +
                            "port $DEFAULT_REMOTE_PORT • kode pairing ${vm.pairCode}" +
                            (if (vm.operators.isNotEmpty()) " • Operator: ${vm.operators.joinToString(", ")}" else ""),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        textAlign = TextAlign.Center
                    )
                    if (vm.pairPeringatan.isNotBlank()) {
                        // Iterasi 83: remote yang ditolak tidak boleh tak terlihat.
                        // Dulu layar diam saja, operator mengira tombolnya rusak.
                        Text(
                            vm.pairPeringatan,
                            color = AccentTint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Bukti visual perintah remote: muncul 2,5 detik setiap ada tombol ditekan
        // dari HP operator ("Operator: Slide berikutnya"). Sebelumnya tidak ada
        // umpan balik apa pun, sehingga remote terasa tidak bekerja (isu #12).
        if (vm.remoteNotice.isNotBlank()) {
            Surface(
                color = Color.Black.copy(alpha = 0.62f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AccentTint.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp + ruangKontrol)
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(AccentTint, CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        vm.remoteNotice,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Chip Brand Kit di layar presentasi (bisa dimatikan lewat HUD).
        val brandCurrent = brand
        if (vm.brandVisible && !overlayBlocked && brandCurrent != null) {
            BrandChip(
                name = brandCurrent.brandName,
                tagline = brandCurrent.brandTagline,
                logoPath = brandCurrent.brandLogoPath,
                colorHex = brandCurrent.brandColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    // Naikkan chip bila panel operator & filmstrip sedang tampil
                    // agar tidak saling menutupi.
                    .padding(bottom = if (vm.controlsVisible) 150.dp else 84.dp, end = 14.dp)
            )
        }

        // Layar hitam sementara.
        if (vm.blackScreen) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                if (vm.controlsVisible) {
                    Text(
                        "Layar ditutup sementara",
                        color = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        // Layar darurat.
        vm.emergencyText?.let { message ->
            Box(Modifier.fillMaxSize().background(Color(0xFF7A1010))) {
                Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.NotificationImportant,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Layar Darurat", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        message,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 34.sp
                    )
                }
            }
                // Bar breaking-news ala siaran berita di bagian bawah.
                Row(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color(0xFF1A0202)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "SIARAN DARURAT",
                        modifier = Modifier
                            .background(Color(0xFFE02424))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    MarqueeBanner(
                        messages = listOf(message),
                        speedLevel = 4,
                        textSizeSp = 20,
                        textColorHex = "#FFFFFF",
                        bgColorHex = "#00000000",
                        opacityPercent = 100,
                        gapSeconds = 1,
                        direction = config.direction,
                        gaya = KatalogTextBerjalan.cari("darurat-merah"),
                        modifier = Modifier.weight(1f)
                    )
                }
        }
    }

    if (showEndPractice) {
        AlertDialog(
            onDismissRequest = { showEndPractice = false },
            title = { Text("Selesai latihan?") },
            text = {
                Text(
                    "Nilai latihan (skor, roda, suara) akan dibuang, layar kembali ke slide 1, " +
                        "dan penyimpanan normal aktif lagi. Data acara asli tidak pernah berubah.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showEndPractice = false
                    vm.endPractice()
                }) { Text("Selesai latihan") }
            },
            dismissButton = {
                TextButton(onClick = { showEndPractice = false }) { Text("Lanjut latihan") }
            }
        )
    }

    if (showSummary) {
        val allRows = vm.recapRows()
        val rows = GameRecap.filter(allRows, summaryFilter)
        AlertDialog(
            onDismissRequest = { showSummary = false },
            title = { Text("Ringkasan acara") },
            text = {
                // Tinggi mengikuti layar: saat HP diputar mendatar ruang menyusut,
                // jadi batas 380 dp tetap membuat isi terpotong. Sekarang 55 % tinggi.
                val batasTinggi =
                    (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.55f).dp
                Column(
                    Modifier
                        .heightIn(max = batasTinggi)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Durasi tayang: " + formatSessionDuration(vm.sessionDurationMillis()),
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Slide: " + (vm.index + 1) + " dari " + slides.size +
                            " · Agenda: " + agenda.size + " butir",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    val stats = vm.stats()
                    if (stats.totalVotes > 0 || stats.spins > 0 || stats.scoreChanges > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Partisipasi & aktivitas",
                            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            buildString {
                                append("Suara masuk: ${stats.totalVotes} (")
                                append("penonton web ${stats.votesWeb}")
                                append(" · panggung ${stats.votesStage}")
                                append(" · remote ${stats.votesRemote})")
                            },
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Putaran roda: ${stats.spins} · Reset suara: ${stats.voteResets} · " +
                                "Ubah skor: ${stats.scoreChanges}",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                        )
                        if (stats.activeMinutes > 0) {
                            Text(
                                "Aktivitas permainan: ${stats.activeMinutes} menit · " +
                                    "porsi suara dari HP penonton: ${stats.webSharePercent}%",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        val perMinute = vm.votesPerMinute(sparkMinutes)
                        if (perMinute.any { it > 0 }) {
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Suara per menit ($sparkMinutes menit terakhir)",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    color = Color.Gray,
                                    modifier = Modifier.weight(1f)
                                )
                                listOf(15, 30, 60).forEach { minutes ->
                                    FilterChip(
                                        selected = sparkMinutes == minutes,
                                        onClick = { sparkMinutes = minutes },
                                        label = { Text("$minutes m", fontSize = 10.sp) },
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                            }
                            SparklineBars(values = perMinute)
                        }
                    }
                    if (!vm.recapExported && allRows.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Rekap sesi ini belum diekspor. Sebaiknya ekspor CSV dulu " +
                                "sebelum menutup acara.",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB26A00)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RecapFilter.entries.forEach { option ->
                            FilterChip(
                                selected = summaryFilter == option,
                                onClick = { summaryFilter = option },
                                label = { Text(option.label, fontSize = 11.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (rows.isEmpty()) {
                        Text(
                            if (allRows.isEmpty()) {
                                "Belum ada slide undian, voting, atau papan skor pada acara ini."
                            } else {
                                "Tidak ada baris untuk pilihan ini."
                            },
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                        )
                    } else {
                        rows.take(12).forEach { row ->
                            Text(
                                GameRecap.describe(row),
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                        if (rows.size > 10) {
                            Text(
                                "… dan " + (rows.size - 12) + " baris lain. Ekspor CSV untuk daftar lengkap.",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(
                        onClick = {
                            val text = buildSummaryText(
                                eventName = event?.name.orEmpty(),
                                duration = formatSessionDuration(vm.sessionDurationMillis()),
                                slideCount = slides.size,
                                slideIndex = vm.index + 1,
                                agendaCount = agenda.size,
                                rows = rows
                            )
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            val safe = runCatching {
                                activityContext.startActivity(
                                    Intent.createChooser(share, "Bagikan ringkasan acara")
                                )
                            }.isSuccess
                            if (!safe) {
                                Toast.makeText(
                                    activityContext,
                                    "Tidak ada aplikasi untuk membagikan ringkasan",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) { Text("Bagikan ringkasan") }
                    TextButton(
                        enabled = allRows.isNotEmpty(),
                        onClick = {
                            showSummary = false
                            val safeName = (event?.name ?: "acara")
                                .replace(Regex("[^A-Za-z0-9]+"), "-")
                                .trim('-')
                                .ifBlank { "acara" }
                                .lowercase()
                            recapLauncher.launch("rekap-$safeName.csv")
                        }
                    ) { Text("Ekspor CSV") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSummary = false
                    vm.requestExit()
                }) {
                    Text(if (!vm.recapExported && allRows.isNotEmpty()) "Keluar tanpa ekspor" else "Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSummary = false }) { Text("Tetap tayang") }
            }
        )
    }

    if (showStreamDialog) {
        DialogStreaming(vm = vm, onTutup = { showStreamDialog = false })
    }

    if (showBingkaiDialog) {
        DialogBingkai(vm = vm, onTutup = { showBingkaiDialog = false })
    }

    if (showQrDialog) {
        // Iterasi 92: alamat jaringan diperiksa BERULANG selama dialog terbuka.
        // Dulu hanya sekali saat kotak dibuka, jadi HP yang baru tersambung ke
        // Wi-Fi tetap melihat "QR tidak muncul" sampai dialog ditutup-buka.
        var alamatLayar by remember { mutableStateOf<String?>(null) }
        var jaringanTerlihat by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
        var periksaKe by remember { mutableIntStateOf(0) }
        LaunchedEffect(showQrDialog, periksaKe) {
            if (!showQrDialog) return@LaunchedEffect
            while (true) {
                // Iterasi 97 (isu #28): alamat dibaca dari tiga sumber —
                // NetworkInterface, ConnectivityManager, dan WifiManager —
                // supaya HP yang menyembunyikan antarmuka Wi-Fi tetap bisa
                // membuat QR pairing.
                val hasil = withContext(Dispatchers.IO) {
                    AlamatLayar.terbaik(context) to AlamatLayar.daftar(context)
                }
                alamatLayar = hasil.first
                jaringanTerlihat = hasil.second
                if (hasil.first != null) break
                delay(2_500)
            }
        }
        val statusPairing = PairingLayar.status(alamatLayar)
        val qrPayload = QrPairing.payload(
            ip = alamatLayar ?: "",
            port = DEFAULT_REMOTE_PORT,
            code = PairingLayar.tanpaSpasi(vm.pairCode)
        )
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("QR Pairing HP Operator") },
            text = {
                IsiDialogGulir {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (PairingLayar.bisaQr(alamatLayar)) {
                            QrCodeImage(payload = qrPayload, size = 208.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                PairingLayar.judul(statusPairing),
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(14.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    WifiOffIcon()
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        PairingLayar.judul(statusPairing),
                                        style = MaterialTheme.typography.titleSmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Kode pairing",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            PairingLayar.kodeTampil(vm.pairCode),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            PairingLayar.barisAlamat(alamatLayar, DEFAULT_REMOTE_PORT),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            PairingLayar.penjelasan(statusPairing),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = if (PairingLayar.bisaQr(alamatLayar))
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                        PairingLayar.langkah(statusPairing).forEach { langkah ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", style = MaterialTheme.typography.labelSmall)
                                // Iterasi 97: beri sisa lebar, kalau tidak kalimat
                                // panjang melewati tepi dialog dan terpotong.
                                Text(
                                    langkah,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TextButton(onClick = {
                                alamatLayar = null
                                periksaKe++
                            }) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text("Periksa ulang")
                            }
                            // Iterasi 97: jalan pintas supaya operator tidak perlu
                            // keluar dari aplikasi untuk menyalakan Wi-Fi/hotspot.
                            // Tanpa alamat lokal, QR memang tidak mungkin dibuat.
                            // Ditumpuk (bukan sebaris dengan "Periksa ulang") agar
                            // tidak meluber di HP sempit.
                            if (!PairingLayar.bisaQr(alamatLayar)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { bukaSetelan(context, "wifi") }) {
                                        Icon(
                                            Icons.Rounded.Wifi,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.size(4.dp))
                                        Text("Wi-Fi")
                                    }
                                    TextButton(onClick = { bukaSetelan(context, "hotspot") }) {
                                        Icon(
                                            Icons.Rounded.WifiTethering,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.size(4.dp))
                                        Text("Hotspot")
                                    }
                                }
                            }
                        }
                        if (vm.pairPeringatan.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                vm.pairPeringatan,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                        // Keterangan tersembunyi: antarmuka apa yang dilihat aplikasi.
                        // Dipakai saat melaporkan masalah lewat laporan otomatis.
                        HiddenInfo(
                            title = "Rincian jaringan (untuk laporan)",
                            explanation = "Buka bila QR tetap tidak muncul walau Wi-Fi menyala.",
                            examples = listOf(
                                "Wajar: wlan0/ap0 dengan alamat 192.168.x.x atau 10.x.x.x.",
                                "Belum tersambung: tidak ada jaringan lokal terdeteksi.",
                                "Hanya data seluler: antarmuka rmnet/ccmni (tidak dipakai pairing)."
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Terlihat: " + PairingLayar.ringkasJaringan(jaringanTerlihat),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            dismissButton = {
                // Iterasi 83: kode pairing bisa diganti kapan saja. HP operator
                // yang hilang/tidak dikenal tidak lagi bisa mengendalikan layar.
                TextButton(onClick = { vm.kodePairingBaru() }) { Text("Kode baru") }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) { Text("Tutup") }
            }
        )
    }

    if (showOverlayDialog) {
        LiveOverlayDialog(
            vm = vm,
            currentSlide = slide,
            onDismiss = { showOverlayDialog = false }
        )
    }

    if (showEmergencyDialog) {
        var emergencyInput by remember { mutableStateOf(vm.emergencyText ?: "") }
        AlertDialog(
            onDismissRequest = { showEmergencyDialog = false },
            title = { Text("Pesan darurat") },
            text = {
                IsiDialogGulir {
                Column {
                    Text(
                        "Gunanya: menghentikan slide sejenak dan menampilkan satu pesan besar di " +
                            "seluruh layar TV — untuk pengumuman mendesak yang harus dilihat jamaah " +
                            "saat itu juga.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(6.dp))
                    HiddenInfo(
                        title = "Info & contoh pesan darurat",
                        explanation = "Tulis 2–3 baris saja: pesan ditampilkan sangat besar dan dibaca " +
                            "dari jauh. Hindari singkatan yang tidak umum.",
                        examples = listOf(
                            "\"Mohon tenang, acara dimulai 10 menit lagi\"",
                            "\"Sholat berjamaah segera dimulai\"",
                            "\"Ada barang tertinggal di ruang wudhu\"",
                            "\"Mohon pindah ke tenda karena hujan\""
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Selama pesan tampil, video/suara slide dihentikan sementara dan timer tetap " +
                            "berjalan. Tekan tombol darurat lagi (atau \"Tutup\") untuk kembali ke slide.",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = emergencyInput,
                        onValueChange = { emergencyInput = it },
                        label = { Text("Pesan darurat") },
                        placeholder = { Text("Tulis pesan singkat, maksimal 2–3 baris") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.showEmergency(emergencyInput)
                    showEmergencyDialog = false
                }) { Text("Tampilkan") }
            },
            dismissButton = {
                TextButton(onClick = { showEmergencyDialog = false }) { Text("Batal") }
            }
        )
    }
}


@Composable
private fun PlayerIconToggle(
    icon: ImageVector,
    description: String,
    active: Boolean,
    onClick: () -> Unit
) {
    SoftIconButton(
        icon = icon,
        description = description,
        active = active,
        tint = if (active) AccentTint else Color.White.copy(alpha = 0.9f),
        // Latar gelap transparan / aksen: ikon putih selalu terbaca di atas
        // tayangan apa pun, dan tidak menjadi kotak putih di tema terang.
        background = if (active) AccentTint.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.45f),
        onClick = onClick
    )
}

@Composable
private fun FilmstripRow(
    slides: List<SlideEntity>,
    currentIndex: Int,
    state: androidx.compose.foundation.lazy.LazyListState,
    onJump: (Int) -> Unit
) {
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        itemsIndexed(slides) { position, slideItem ->
            val selected = position == currentIndex
            Row(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) AccentTint.copy(alpha = 0.25f)
                        else Color.Black.copy(alpha = 0.55f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) AccentTint else Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onJump(position) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${position + 1}",
                    color = if (selected) AccentTint else Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    slideItem.title.ifBlank { "Slide ${position + 1}" },
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp)
                )
            }
        }
    }
}

/** Kontrol skor ringkas di layar operator: − [nama] skor +. */
@Composable
private fun ScoreControl(name: String, score: Int, onDelta: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onDelta(-1) }) {
            Icon(
                Icons.Rounded.RemoveCircleOutline,
                contentDescription = "Kurangi skor $name",
                tint = Color.White.copy(alpha = 0.85f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                name,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 11.sp,
                maxLines = 1
            )
            Text(
                score.toString(),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        IconButton(onClick = { onDelta(1) }) {
            Icon(
                Icons.Rounded.AddCircleOutline,
                contentDescription = "Tambah skor $name",
                tint = AccentTint
            )
        }
    }
}

/**
 * Panel operator untuk slide permainan: skor dua tim, putar roda undian, atau
 * tambah suara voting. Diletakkan di bar bawah agar tidak bertumpuk dengan jam,
 * agenda, dan teks berjalan di bagian atas layar.
 */
@Composable
private fun PlayerGameBar(vm: PlayerViewModel, slide: SlideEntity?) {
    val raw = slide ?: return
    // Nilai latihan (bila aktif) ikut terlihat di panel operator.
    val s = vm.displaySlide(raw)
    var showJoinQr by remember { mutableStateOf(false) }
    if (s.layout != SlideLayout.SCOREBOARD &&
        s.layout != SlideLayout.WHEEL &&
        s.layout != SlideLayout.VOTE
    ) {
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.62f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "OPERATOR",
            color = AccentTint,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        Spacer(Modifier.width(10.dp))
        when (s.layout) {
            SlideLayout.SCOREBOARD -> {
                Icon(
                    Icons.Rounded.Scoreboard,
                    contentDescription = null,
                    tint = AccentTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                ScoreControl(
                    name = s.teamA.ifBlank { "Tim A" },
                    score = s.scoreA,
                    onDelta = { delta -> vm.adjustScore(true, delta) }
                )
                Text(
                    ":",
                    color = Color.White.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                ScoreControl(
                    name = s.teamB.ifBlank { "Tim B" },
                    score = s.scoreB,
                    onDelta = { delta -> vm.adjustScore(false, delta) }
                )
            }

            SlideLayout.WHEEL -> {
                Icon(
                    Icons.Rounded.Casino,
                    contentDescription = null,
                    tint = AccentTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (vm.wheelSpinning) "Memutar roda…"
                    else s.source.ifBlank { "Roda siap diputar" },
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(10.dp))
                val pesertaAda = vm.wheelNames(s).isNotEmpty()
                if (!pesertaAda) {
                    Text(
                        "Tambahkan nama peserta di editor slide",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
                GameChip(
                    label = if (vm.wheelSpinning) "…" else "Putar",
                    enabled = !vm.wheelSpinning && pesertaAda
                ) { vm.spinWheel() }
                if (pesertaAda && s.source.isNotBlank() && !vm.wheelSpinning) {
                    GameChip(label = "Ulangi", enabled = true) { vm.respinWheel() }
                }
            }

            else -> {
                Icon(
                    Icons.Rounded.Poll,
                    contentDescription = null,
                    tint = AccentTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    VoteCodec.total(vm.voteCountsOf(s)).toString() + " suara",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(8.dp))
                val options = s.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }
                options.forEachIndexed { index, _ ->
                    if (index < 26) GameChip(label = ('A' + index).toString()) { vm.addVote(index) }
                }
                Spacer(Modifier.width(6.dp))
                GameChip(label = "QR penonton") {
                    vm.ensureVoteServer()
                    showJoinQr = true
                }
                Text(
                    "Reset",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { vm.resetVotes() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (showJoinQr) {
        AlertDialog(
            onDismissRequest = { showJoinQr = false },
            title = { Text("Penonton ikut memilih") },
            text = {
                IsiDialogGulir {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (vm.voteServerReady && vm.publicVoteUrl.isNotBlank()) {
                        QrCodeImage(payload = vm.publicVoteUrl, size = 200.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            vm.publicVoteUrl,
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Penonton memindai QR ini (atau mengetik alamat di browser) " +
                                "selama HP tersambung ke Wi-Fi yang sama dengan perangkat ini. " +
                                "Satu perangkat satu suara; tanpa internet. " +
                                "Port bisa diubah di Pengaturan → Jaringan & voting.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    } else if (vm.voteServerReady) {
                        Text(
                            "Wi-Fi belum tersambung, jadi penonton belum punya alamat tujuan. " +
                                "Sambungkan HP ke Wi-Fi/jaringan lokal lalu buka dialog ini lagi.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            "Halaman voting belum bisa dibuka di port ${vm.votePort}. " +
                                "Pastikan HP tersambung Wi-Fi dan port tersebut tidak dipakai " +
                                "aplikasi lain (port bisa diubah di Pengaturan → Jaringan & voting).",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                }
            },
            confirmButton = {
                TextButton(onClick = { showJoinQr = false }) { Text("Tutup") }
            }
        )
    }
}

/** Tombol kecil di panel operator (tetap ≥ 48 dp tinggi sentuh). */
@Composable
private fun GameChip(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AccentTint.copy(alpha = if (enabled) 0.20f else 0.08f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) AccentTint else Color.White.copy(alpha = 0.4f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Durasi tayang versi ringkas: "1 j 12 m", "12 m", atau "45 d". */
private fun formatSessionDuration(millis: Long): String {
    val totalMinutes = (millis / 60_000).coerceAtLeast(0)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 -> "$hours j $minutes m"
        minutes > 0 -> "$minutes m"
        else -> "${(millis / 1000).coerceAtLeast(0)} d"
    }
}

/** Teks ringkasan siap dibagikan (WhatsApp/WA grup panitia, catatan, dsb). */
private fun buildSummaryText(
    eventName: String,
    duration: String,
    slideCount: Int,
    slideIndex: Int,
    agendaCount: Int,
    rows: List<RecapRow>
): String = buildString {
    appendLine("Ringkasan Acara" + if (eventName.isBlank()) "" else " — $eventName")
    appendLine("Durasi tayang: $duration")
    appendLine("Slide ditampilkan: $slideIndex dari $slideCount")
    appendLine("Agenda: $agendaCount butir")
    if (rows.isEmpty()) {
        appendLine("Belum ada hasil undian/voting/skor.")
    } else {
        appendLine()
        appendLine("Hasil & jejak aksi:")
        rows.forEach { appendLine("• " + GameRecap.describe(it)) }
    }
    appendLine()
    append(com.tanwir.studio.domain.Brand.SHARE_SIGNATURE)
}
