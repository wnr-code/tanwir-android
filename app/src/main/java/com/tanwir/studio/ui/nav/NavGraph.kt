package com.tanwir.studio.ui.nav

import androidx.compose.animation.AnimatedVisibility
import android.content.res.Configuration
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.di.LocalAppContainer
import com.tanwir.studio.ui.dashboard.DashboardScreen
import com.tanwir.studio.ui.dashboard.DashboardViewModel
import com.tanwir.studio.ui.detail.EventDetailScreen
import com.tanwir.studio.ui.detail.EventDetailViewModel
import com.tanwir.studio.ui.editor.EventEditorScreen
import com.tanwir.studio.ui.editor.EventEditorViewModel
import com.tanwir.studio.ui.editor.ObjectSlideEditorScreen
import com.tanwir.studio.ui.editor.ObjectSlideEditorViewModel
import com.tanwir.studio.ui.editor.SlideEditorScreen
import com.tanwir.studio.ui.editor.SlideEditorViewModel
import com.tanwir.studio.ui.media.MediaLibraryScreen
import com.tanwir.studio.ui.onboarding.FirstRunGuide
import com.tanwir.studio.ui.onboarding.OnboardingScreen
import com.tanwir.studio.ui.media.MediaLibraryViewModel
import com.tanwir.studio.ui.player.PlayerScreen
import com.tanwir.studio.ui.player.PlayerViewModel
import com.tanwir.studio.ui.remote.RemoteScreen
import com.tanwir.studio.ui.report.ReportScreen
import com.tanwir.studio.ui.report.ReportViewModel
import com.tanwir.studio.ui.remote.RemoteViewModel
import com.tanwir.studio.ui.settings.SettingsScreen
import com.tanwir.studio.ui.settings.SettingsViewModel
import com.tanwir.studio.ui.theme.MajelisTheme
import com.tanwir.studio.ui.theme.ThemeStudioScreen
import com.tanwir.studio.ui.theme.ThemeStudioViewModel

object Routes {
    const val DASHBOARD = "dashboard"
    const val THEME = "theme"
    const val MEDIA = "media"
    const val REMOTE = "remote"
    const val SETTINGS = "settings"
    const val GUIDE = "guide"
    const val EVENT_EDITOR = "eventEditor?eventId={eventId}&templateId={templateId}"
    const val EVENT_DETAIL = "event/{eventId}"
    const val SLIDE_EDITOR = "slideEditor/{slideId}"
    const val OBJECT_EDITOR = "objectEditor/{slideId}"
    const val PLAYER = "player/{eventId}"
    const val STUDIO = "studio"
    const val REPORT = "laporkan"

    fun eventEditor(eventId: Long = -1L, templateId: String = "") =
        "eventEditor?eventId=$eventId&templateId=$templateId"
    fun eventDetail(id: Long) = "event/$id"
    fun slideEditor(slideId: Long) = "slideEditor/$slideId"
    fun objectEditor(slideId: Long) = "objectEditor/$slideId"
    fun player(eventId: Long) = "player/$eventId"
}

@Composable
fun AppRoot() {
    val container = LocalAppContainer.current
    val settings by container.settingsRepo.observe().collectAsStateWithLifecycle(initialValue = null)
    MajelisTheme(settings = settings) {
        val navController: NavHostController = rememberNavController()
        // Splash animasi hanya sekali per proses (bukan setiap putar layar).
        var tampilkanSplash by rememberSaveable { mutableStateOf(true) }
        // Iterasi 93: papan ketik. Dengan enableEdgeToEdge() + adjustResize, jendela
        // TIDAK menyusut saat papan ketik muncul di Android 11+. Tanpa imePadding()
        // isian paling bawah tetap di bawah papan ketik dan tidak bisa dijangkau
        // walau halaman sudah bisa digulir — persis keluhan "editor tidak bisa
        // digulir" saat HP dimiringkan. Padding ini menyusutkan isi aplikasi
        // setinggi papan ketik, jadi semua layar bergulir seperti mestinya.
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
        ) {
            MajelisNavHost(navController = navController)
            AnimatedVisibility(
                visible = tampilkanSplash,
                exit = fadeOut(tween(360))
            ) {
                com.tanwir.studio.ui.common.SplashScreen(
                    onFinish = { tampilkanSplash = false }
                )
            }
        }
    }
}

@Composable
fun MajelisNavHost(navController: NavHostController) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    // Panduan memulai muncul sekali pada pemasangan pertama; bisa diputar ulang
    // dari Pengaturan → Tentang.
    var showOnboarding by remember { mutableStateOf(FirstRunGuide.shouldShow(context)) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    // Navigasi melayang hanya di layar tingkat atas; presentasi & editor tetap fokus.
    val showNavBar = topLevelDestinations.any { it.route == currentRoute }
    // Ruang bawah = tinggi kapsul + inset navigasi sistem, agar FAB/konten tidak
    // tertutup. Di LANSKAP tinggi layar hanya ±360 dp, jadi kapsul dibuat lebih
    // ringkas (58 dp) supaya area gulir tetap lega — dulu sisa ruangnya terlalu
    // sempit sehingga halaman terasa "tidak bisa digulir".
    val lanskap = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Iterasi 65–66: posisi navigasi (kanan / kiri / bawah) disimpan sebagai state
    // global, jadi perubahan dari Pengaturan langsung berlaku tanpa restart.
    LaunchedEffect(context) { NavDockPrefs.muat(context) }
    val posisiNav = NavDockPrefs.posisi.value
    val dockTerbuka = NavDockPrefs.dockTerbuka.value
    // Rel lanskap bisa disembunyikan juga (Iterasi 66).
    var railTerbuka by rememberSaveable { mutableStateOf(true) }
    val sideNav = NavDockPrefs.sisiEfektif(posisiNav)
    val pindahSisi: () -> Unit = {
        NavDockPrefs.setPosisi(
            context,
            if (posisiNav == PosisiNav.KANAN) PosisiNav.KIRI else PosisiNav.KANAN
        )
    }
    val ubahDock: (Boolean) -> Unit = { buka -> NavDockPrefs.setDockTerbuka(context, buka) }
    // Konten diberi ruang agar tidak tertutup dock/kapsul yang mengapung.
    // Iterasi 97: rel samping selebar 78 dp + jarak tepi. Dulu ruangnya hanya
    // 60 dp sehingga rel MELINGKUPI 18 dp konten — tombol ⓘ/gear di tepi kanan
    // remote, chip "1 Judul Acara", dan bilah "Slide 1…" tertutup rel.
    val ruangDock = if (!lanskap && showNavBar && dockTerbuka && posisiNav != PosisiNav.BAWAH) {
        84.dp
    } else {
        0.dp
    }
    val ruangBawah = if (!lanskap && showNavBar && posisiNav == PosisiNav.BAWAH && dockTerbuka) {
        64.dp
    } else {
        0.dp
    }

    // Iterasi 64: navigasi pindah posisi otomatis. Di lanskap rel samping (78 dp,
    // tinggi penuh) menggantikan kapsul bawah; tinggi layar jadi milik konten.
    // (Iterasi 86) RemoteViewModel dibuat di sini, bukan di dalam `composable`,
    // supaya sambungan ke layar TETAP HIDUP saat operator pindah tab (mis.
    // memeriksa agenda lalu kembali ke remote). Dulu VM ikut mati bersama
    // halaman, sambungan putus, dan layar melihat operator "pergi".
    val remoteVm: RemoteViewModel = viewModel(initializer = { RemoteViewModel(container) })

    val pilihTujuan: (String) -> Unit = { route ->
        navController.navigate(route) {
            // Kembali ke kerangka utama agar tumpukan tidak menumpuk.
            popUpTo(Routes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    if (lanskap && showNavBar && railTerbuka && sideNav == PosisiNav.KIRI) {
        NavRailSamping(
            currentRoute = currentRoute,
            onSelect = pilihTujuan,
            onSembunyi = { railTerbuka = false }
        )
    }
    Box(Modifier.weight(1f)) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
        // Ruang untuk kapsul navigasi melayang agar konten tidak tertutup.
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (posisiNav == PosisiNav.KIRI) ruangDock else 0.dp,
                end = if (posisiNav != PosisiNav.KIRI) ruangDock else 0.dp,
                // Dock tegak mengapung di tepi; kapsul bawah memakai ruangBawah.
                bottom = navBarInset + ruangBawah
            ),
        // Perpindahan layar halus: masuk dari kanan sedikit, keluar memudar.
        enterTransition = {
            fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 18 }
        },
        exitTransition = { fadeOut(tween(140)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = {
            fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { it / 18 }
        }
    ) {

        composable(Routes.DASHBOARD) {
            val vm: DashboardViewModel = viewModel(
                initializer = { DashboardViewModel(container) }
            )
            DashboardScreen(
                vm = vm,
                onOpenEvent = { id -> navController.navigate(Routes.eventDetail(id)) },
                onNewEvent = { navController.navigate(Routes.eventEditor()) },
                onEditEvent = { id -> navController.navigate(Routes.eventEditor(id)) },
                onOpenTheme = { navController.navigate(Routes.THEME) },
                onOpenMedia = { navController.navigate(Routes.MEDIA) },
                onOpenRemote = { navController.navigate(Routes.REMOTE) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenGuide = { navController.navigate(Routes.GUIDE) },
                onOpenStudio = { navController.navigate(Routes.STUDIO) },
                onOpenPlayer = { id -> navController.navigate(Routes.player(id)) }
            )
        }

        composable(Routes.STUDIO) {
            com.tanwir.studio.ui.studio.StudioScreen(
                onBack = { navController.popBackStack() },
                onCreateWithTemplate = { templateId ->
                    navController.navigate(Routes.eventEditor(templateId = templateId))
                }
            )
        }

        composable(
            route = Routes.EVENT_EDITOR,
            arguments = listOf(
                navArgument("eventId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("templateId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val eventId = entry.arguments?.getLong("eventId") ?: -1L
            val presetTemplate = entry.arguments?.getString("templateId").orEmpty()
            val vm: EventEditorViewModel = viewModel(
                key = "editor-$eventId-$presetTemplate",
                initializer = { EventEditorViewModel(container, eventId, presetTemplate) }
            )
            EventEditorScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onSaved = { savedId ->
                    navController.navigate(Routes.eventDetail(savedId)) {
                        popUpTo(Routes.DASHBOARD)
                    }
                }
            )
        }

        composable(
            route = Routes.EVENT_DETAIL,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { entry ->
            val eventId = entry.arguments?.getLong("eventId") ?: -1L
            val vm: EventDetailViewModel = viewModel(
                key = "event-$eventId",
                initializer = { EventDetailViewModel(container, eventId) }
            )
            EventDetailScreen(
                eventId = eventId,
                vm = vm,
                onBack = { navController.popBackStack() },
                onOpenPlayer = { navController.navigate(Routes.player(it)) },
                onEditEvent = { navController.navigate(Routes.eventEditor(it)) },
                onOpenSlideEditor = { slideId, layout ->
                    navController.navigate(
                        if (layout == SlideLayout.OBJECT) Routes.objectEditor(slideId)
                        else Routes.slideEditor(slideId)
                    )
                }
            )
        }

        composable(
            route = Routes.SLIDE_EDITOR,
            arguments = listOf(navArgument("slideId") { type = NavType.LongType })
        ) { entry ->
            val slideId = entry.arguments?.getLong("slideId") ?: -1L
            val vm: SlideEditorViewModel = viewModel(
                key = "slide-$slideId",
                initializer = { SlideEditorViewModel(container, slideId) }
            )
            SlideEditorScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.OBJECT_EDITOR,
            arguments = listOf(navArgument("slideId") { type = NavType.LongType })
        ) { entry ->
            val slideId = entry.arguments?.getLong("slideId") ?: -1L
            val vm: ObjectSlideEditorViewModel = viewModel(
                key = "object-slide-$slideId",
                initializer = { ObjectSlideEditorViewModel(container, slideId) }
            )
            ObjectSlideEditorScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.PLAYER,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { entry ->
            val eventId = entry.arguments?.getLong("eventId") ?: -1L
            val vm: PlayerViewModel = viewModel(
                key = "player-$eventId",
                initializer = { PlayerViewModel(container, eventId) }
            )
            PlayerScreen(vm = vm, onExit = { navController.popBackStack() })
        }

        composable(Routes.THEME) {
            val vm: ThemeStudioViewModel = viewModel(
                initializer = { ThemeStudioViewModel(container) }
            )
            ThemeStudioScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.MEDIA) {
            val vm: MediaLibraryViewModel = viewModel(
                initializer = { MediaLibraryViewModel(container) }
            )
            MediaLibraryScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.REMOTE) {
            RemoteScreen(vm = remoteVm, onBack = { navController.popBackStack() })
        }

        composable(Routes.GUIDE) {
            com.tanwir.studio.ui.guide.GuideScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REPORT) {
            val vm: ReportViewModel = viewModel(
                initializer = { ReportViewModel(container) }
            )
            ReportScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(
                initializer = { SettingsViewModel(container) }
            )
            SettingsScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onOpenTheme = { navController.navigate(Routes.THEME) },
                onOpenReport = { navController.navigate(Routes.REPORT) }
            )
        }
    }

        // Tegak: dock tegak melayang di tepi, atau kapsul bawah bila dipilih.
        if (!lanskap && showNavBar) {
            if (posisiNav == PosisiNav.BAWAH) {
                if (dockTerbuka) {
                    NavBawahBar(
                        currentRoute = currentRoute,
                        onSelect = pilihTujuan,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onSembunyi = { ubahDock(false) }
                    )
                } else {
                    PeganganNavBawah(
                        onClick = { ubahDock(true) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 6.dp)
                    )
                }
            } else {
                NavDockTegak(
                    currentRoute = currentRoute,
                    posisi = posisiNav,
                    terbuka = dockTerbuka,
                    onTerbuka = ubahDock,
                    onSelect = pilihTujuan,
                    onPindahSisi = pindahSisi,
                    modifier = Modifier
                        .align(
                            if (posisiNav == PosisiNav.KANAN) Alignment.CenterEnd
                            else Alignment.CenterStart
                        )
                        .padding(horizontal = 2.dp)
                )
            }
        }
        // Lanskap: pegangan muncul bila rel disembunyikan.
        if (lanskap && showNavBar && !railTerbuka) {
            PeganganNav(
                onClick = { railTerbuka = true },
                deskripsi = "Buka navigasi",
                sisiKanan = sideNav == PosisiNav.KANAN,
                modifier = Modifier
                    .align(
                        if (sideNav == PosisiNav.KANAN) Alignment.CenterEnd
                        else Alignment.CenterStart
                    )
                    .padding(horizontal = 2.dp)
            )
        }

        // Ditumpuk paling atas agar menutup navigasi & konten saat pertama dibuka.
        if (showOnboarding) {
            OnboardingScreen(
                onFinish = {
                    FirstRunGuide.markDone(context)
                    showOnboarding = false
                }
            )
        }
    }
    if (lanskap && showNavBar && railTerbuka && sideNav == PosisiNav.KANAN) {
        NavRailSamping(
            currentRoute = currentRoute,
            onSelect = pilihTujuan,
            onSembunyi = { railTerbuka = false }
        )
    }
    }
}
