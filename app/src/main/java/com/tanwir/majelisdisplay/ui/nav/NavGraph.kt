package com.tanwir.majelisdisplay.ui.nav

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tanwir.majelisdisplay.data.local.entity.SlideLayout
import com.tanwir.majelisdisplay.di.LocalAppContainer
import com.tanwir.majelisdisplay.ui.dashboard.DashboardScreen
import com.tanwir.majelisdisplay.ui.dashboard.DashboardViewModel
import com.tanwir.majelisdisplay.ui.detail.EventDetailScreen
import com.tanwir.majelisdisplay.ui.detail.EventDetailViewModel
import com.tanwir.majelisdisplay.ui.editor.EventEditorScreen
import com.tanwir.majelisdisplay.ui.editor.EventEditorViewModel
import com.tanwir.majelisdisplay.ui.editor.ObjectSlideEditorScreen
import com.tanwir.majelisdisplay.ui.editor.ObjectSlideEditorViewModel
import com.tanwir.majelisdisplay.ui.editor.SlideEditorScreen
import com.tanwir.majelisdisplay.ui.editor.SlideEditorViewModel
import com.tanwir.majelisdisplay.ui.media.MediaLibraryScreen
import com.tanwir.majelisdisplay.ui.media.MediaLibraryViewModel
import com.tanwir.majelisdisplay.ui.player.PlayerScreen
import com.tanwir.majelisdisplay.ui.player.PlayerViewModel
import com.tanwir.majelisdisplay.ui.remote.RemoteScreen
import com.tanwir.majelisdisplay.ui.remote.RemoteViewModel
import com.tanwir.majelisdisplay.ui.settings.SettingsScreen
import com.tanwir.majelisdisplay.ui.settings.SettingsViewModel
import com.tanwir.majelisdisplay.ui.theme.MajelisTheme
import com.tanwir.majelisdisplay.ui.theme.ThemeStudioScreen
import com.tanwir.majelisdisplay.ui.theme.ThemeStudioViewModel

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
        MajelisNavHost(navController = navController)
    }
}

@Composable
fun MajelisNavHost(navController: NavHostController) {
    val container = LocalAppContainer.current

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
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
                onOpenStudio = { navController.navigate(Routes.STUDIO) }
            )
        }

        composable(Routes.STUDIO) {
            com.tanwir.majelisdisplay.ui.studio.StudioScreen(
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
            val vm: RemoteViewModel = viewModel(
                initializer = { RemoteViewModel(container) }
            )
            RemoteScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.GUIDE) {
            com.tanwir.majelisdisplay.ui.guide.GuideScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(
                initializer = { SettingsViewModel(container) }
            )
            SettingsScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onOpenTheme = { navController.navigate(Routes.THEME) }
            )
        }
    }
}
