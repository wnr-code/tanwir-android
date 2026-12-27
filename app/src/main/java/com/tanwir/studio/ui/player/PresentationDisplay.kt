package com.tanwir.studio.ui.player

import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationImportant
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.tanwir.studio.domain.KatalogTextBerjalan
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanwir.studio.data.local.entity.AgendaStatus
import com.tanwir.studio.data.local.entity.RunningTextPosition
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.MarqueeBanner
import com.tanwir.studio.ui.common.SlideCanvas
import com.tanwir.studio.ui.common.rememberMenitMillis
import com.tanwir.studio.util.Format
import com.tanwir.studio.util.HijriDateFormatter
import com.tanwir.studio.util.isWithinSchedule
import java.io.File
import java.time.Instant
import java.time.ZoneId

/**
 * External Display API (P1): menampilkan presentasi pada layar kedua
 * (TV HDMI / Wireless Display) sementara layar HP menjadi konsol operator.
 */
class ComposablePresentation(
    context: Context,
    display: Display,
    private val content: @Composable () -> Unit
) : Presentation(context, display) {

    private val owners = PresentationOwners()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = ComposeView(context).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool
            )
            // Pemilik siklus hidup untuk ComposeView di dalam Presentation.
            setViewTreeLifecycleOwner(owners)
            setViewTreeSavedStateRegistryOwner(owners)
            setContent {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLifecycleOwner provides owners
                ) {
                    content()
                }
            }
        }
        owners.onCreateState()
        setContentView(view)
    }

    override fun onStop() {
        owners.onDestroyState()
        super.onStop()
    }
}

/** Lifecycle/ViewModelStore/SavedStateRegistry sederhana untuk ComposeView di Presentation. */
private class PresentationOwners :
    LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreateState() {
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    fun onDestroyState() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    }
}

/**
 * Mendeteksi semua display eksternal (kategori presentation) dan memperbarui
 * daftar secara otomatis saat TV dicolok / dilepas.
 */
@Composable
fun rememberExternalDisplays(): List<Display> {
    val context = LocalContext.current
    var displays by remember { mutableStateOf(emptyList<Display>()) }

    DisposableEffect(context) {
        val displayManager =
            context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {
                displays = displayManager
                    ?.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
                    ?.toList() ?: emptyList()
            }

            override fun onDisplayRemoved(displayId: Int) {
                displays = displayManager
                    ?.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
                    ?.toList() ?: emptyList()
            }

            override fun onDisplayChanged(displayId: Int) {}
        }
        displayManager?.registerDisplayListener(listener, Handler(Looper.getMainLooper()))
        displays = displayManager
            ?.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            ?.toList() ?: emptyList()
        onDispose { displayManager?.unregisterDisplayListener(listener) }
    }
    return displays
}

/**
 * Konten yang dirender di layar eksternal: slide aktif + jam + agenda +
 * teks berjalan + layar hitam/darurat + brand — tanpa kontrol operator.
 */
@Composable
fun ExternalDisplayContent(vm: PlayerViewModel) {
    val slides by vm.slides.collectAsStateWithLifecycle()
    val agenda by vm.agenda.collectAsStateWithLifecycle()
    val config by vm.runningConfig.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val brand by vm.brandSettings.collectAsStateWithLifecycle()

    // Iterasi 80: penyaring jadwal cukup per menit; jam punya ticker sendiri.
    val menit = rememberMenitMillis()
    val slide = slides.getOrNull(vm.index) ?: slides.firstOrNull()
    val activeAgenda = agenda.firstOrNull { it.status == AgendaStatus.ACTIVE }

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

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (slide != null) {
            SlideCanvas(
                slide = slide,
                modifier = Modifier.fillMaxSize(),
                playMedia = !vm.blackScreen && vm.emergencyText == null,
                // Iterasi 85: video slide di TV juga bisa dijeda/diputar dari remote.
                mediaTick = vm.mediaTick
            )
        }

        val overlayBlocked = vm.blackScreen || vm.emergencyText != null

        // Iterasi 82: kamera & siaran benar-benar tampil di layar eksternal.
        // Urutan dari bawah ke atas: siaran (nobar) → kamera HP operator →
        // kamera HP layar. Jendela kecil tidak pernah bertumpuk sudut karena
        // TataLetakLive membagikan sudut.
        if (!overlayBlocked) {
            StreamOverlay(vm)
            RemoteCameraPipOverlay(vm)
            MenungguKameraOverlay(vm)
            CameraPipOverlay(vm)
        }

        // Layar eksternal (TV/proyektor) juga menampilkan kartu info/iklan.
        LiveOverlayLayer(vm)

        if (vm.clockVisible && !overlayBlocked) {
            JamLayar(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                ukuranJam = 28.sp,
                ringkas = true
            )
        }

        if (activeAgenda != null && !overlayBlocked) {
            Column(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    "Sedang: ${activeAgenda.title}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (slide?.sceneLabel?.isNotBlank() == true) {
                    Text(
                        "Scene: ${slide.sceneLabel}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
                if (activeAgenda.officer.isNotBlank()) {
                    Text(activeAgenda.officer, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }
        }

        if (vm.runningVisible && pesanTampil.isNotEmpty() && !overlayBlocked) {
            Column(
                Modifier
                    .align(
                        if (config.position == RunningTextPosition.BOTTOM) Alignment.BottomCenter
                        else Alignment.TopCenter
                    )
                    .fillMaxWidth()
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

        if (vm.brandVisible && !overlayBlocked) {
            BrandChip(
                name = brand?.brandName ?: "",
                tagline = brand?.brandTagline ?: "",
                logoPath = brand?.brandLogoPath ?: "",
                colorHex = brand?.brandColor ?: "#F2C879",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
            )
        }

        if (vm.blackScreen) {
            Box(Modifier.fillMaxSize().background(Color.Black))
        }

        vm.emergencyText?.let { message ->
            Box(Modifier.fillMaxSize().background(Color(0xFF7A1010))) {
                Column(
                    Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.NotificationImportant,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp).padding(bottom = 12.dp)
                    )
                    Text(
                        message,
                        color = Color.White,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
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
}

/** Chip identitas organisasi (Brand Kit) untuk layar presentasi. */
@Composable
fun BrandChip(
    name: String,
    tagline: String,
    logoPath: String,
    colorHex: String,
    modifier: Modifier = Modifier
) {
    if (name.isBlank() && tagline.isBlank() && logoPath.isBlank()) return
    val accent = colorHex.toColor()
    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (logoPath.isNotBlank()) {
            coil.compose.AsyncImage(
                model = File(logoPath),
                contentDescription = null,
                modifier = Modifier.size(22.dp).padding(end = 0.dp)
            )
            androidx.compose.foundation.layout.Spacer(Modifier.padding(end = 6.dp))
        }
        Column {
            if (name.isNotBlank()) {
                Text(
                    name,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (tagline.isNotBlank()) {
                Text(tagline, color = accent, fontSize = 10.sp)
            }
        }
    }
}
