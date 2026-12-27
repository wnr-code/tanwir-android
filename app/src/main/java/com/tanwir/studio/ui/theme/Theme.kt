package com.tanwir.studio.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tanwir.studio.data.local.entity.DarkMode
import com.tanwir.studio.data.local.entity.SettingsEntity
import com.tanwir.studio.domain.PaletteSpec
import com.tanwir.studio.domain.SkemaTema
import com.tanwir.studio.domain.TemaKontras
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.remote.NadaRemote
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.lerp

data class AppThemePreset(
    val id: String,
    val name: String,
    val palette: PaletteSpec,
    val darkDefault: Boolean
)

/** 12 preset tema tampilan aplikasi (Theme Studio). */
object AppThemes {

    /** Tema default resmi Tanwir: Soft Tactile 3D (ivory sage, emerald, emas). */
    const val DEFAULT_ID = "soft-tactile"

    val presets = listOf(
        AppThemePreset(
            DEFAULT_ID, "Soft Tactile 3D",
            PaletteSpec("#F7F8F4", "#E7EDE3", "#1E7A57", "#16241C", "#FFFFFF", "#6E8275", 22, 9, "sans"),
            false
        ),
        AppThemePreset("emerald", "Islamic Emerald", PaletteSpec("#07120D", "#0E2A1F", "#2E9E6B", "#F2F7F4", "#06231A", "#9DB8AD", 18, 5, "sans"), true),
        AppThemePreset("luxury", "Luxury Gold", PaletteSpec("#101014", "#1C1C24", "#D4AF37", "#F5F1E6", "#201A02", "#B9B39F", 8, 6, "serif"), true),
        AppThemePreset("minimal", "Modern Minimal", PaletteSpec("#FAFAFA", "#EFEFEF", "#1A1A1A", "#111111", "#FFFFFF", "#6B6B6B", 12, 1, "sans"), false),
        AppThemePreset("classic", "Classic Islamic", PaletteSpec("#06302E", "#0A4A44", "#C9A227", "#F3EFE0", "#241C02", "#9CBFB8", 14, 4, "serif"), true),
        AppThemePreset("neon", "Modern Neon", PaletteSpec("#0A0A12", "#14102A", "#F72585", "#F4F4F8", "#20040C", "#8E8EA8", 16, 3, "mono"), true),
        AppThemePreset("elegant", "Elegant Event", PaletteSpec("#2A1216", "#3E1D24", "#D8A48F", "#F8EFEA", "#2A120C", "#C0A196", 18, 4, "serif"), true),
        AppThemePreset("ramadan", "Ramadan Kareem", PaletteSpec("#141034", "#2A1E5C", "#F2B234", "#F6F1DE", "#221A02", "#A9A3C6", 20, 5, "sans"), true),
        AppThemePreset("isra", "Isra Mikraj", PaletteSpec("#050B1E", "#0E1B3E", "#9EC3E8", "#EEF3FA", "#0A1B31", "#8FA3C0", 16, 4, "serif"), true),
        AppThemePreset("maulid", "Maulid Nabi", PaletteSpec("#04240F", "#0B3D1C", "#E3C24B", "#F2F7EA", "#1E1802", "#9CC0A3", 18, 5, "serif"), true),
        AppThemePreset("pesantren", "Pesantren", PaletteSpec("#2B1D12", "#46301C", "#D8B36A", "#F7F0E2", "#221A08", "#C2A98B", 14, 4, "sans"), true),
        AppThemePreset("wedding", "Wedding", PaletteSpec("#FBF6F1", "#F3E4DC", "#B76E79", "#3A2A28", "#FFF7F4", "#8C6F6A", 24, 3, "serif"), false),
        AppThemePreset("seminar", "Seminar", PaletteSpec("#0B2545", "#134074", "#38B6FF", "#EAF4FF", "#06172B", "#9DBBD8", 12, 3, "sans"), true)
    )

    fun byId(id: String): AppThemePreset = presets.firstOrNull { it.id == id } ?: presets.first()

    /** Preset default saat aplikasi pertama kali dibuka. */
    val default: AppThemePreset = byId(DEFAULT_ID)
}

val LocalAppDepth = staticCompositionLocalOf { 4.dp }

private fun lightScheme(p: PaletteSpec): ColorScheme {
    val s = SkemaTema.terang(p)
    return lightColorScheme(
        primary = s.accent.toColor(),
        onPrimary = s.onAccent.toColor(),
        secondary = TemaKontras.campur(s.accent, "#000000", 0.25f).toColor(),
        onSecondary = s.onAccent.toColor(),
        tertiary = TemaKontras.campur(s.accent, "#FFFFFF", 0.3f).toColor(),
        background = s.background.toColor(),
        onBackground = s.onBackground.toColor(),
        surface = s.surface.toColor(),
        onSurface = s.onSurface.toColor(),
        surfaceVariant = s.surfaceVariant.toColor(),
        onSurfaceVariant = s.onSurfaceVariant.toColor(),
        outline = s.outline.toColor(),
        outlineVariant = s.outlineVariant.toColor(),
        error = Color(0xFFB3261E),
        onError = Color.White
    )
}

private fun darkScheme(p: PaletteSpec): ColorScheme {
    val s = SkemaTema.gelap(p)
    return darkColorScheme(
        primary = s.accent.toColor(),
        onPrimary = s.onAccent.toColor(),
        secondary = TemaKontras.campur(s.accent, "#FFFFFF", 0.2f).toColor(),
        onSecondary = s.onAccent.toColor(),
        tertiary = TemaKontras.campur(s.accent, "#FFFFFF", 0.35f).toColor(),
        background = s.background.toColor(),
        onBackground = s.onBackground.toColor(),
        surface = s.surface.toColor(),
        onSurface = s.onSurface.toColor(),
        surfaceVariant = s.surfaceVariant.toColor(),
        onSurfaceVariant = s.onSurfaceVariant.toColor(),
        outline = s.outline.toColor(),
        outlineVariant = s.outlineVariant.toColor(),
        error = Color(0xFFEF6C6C),
        onError = Color(0xFF2B0B0B)
    )
}

private fun buildTypography(font: String): Typography {
    val family = when (font) {
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = family),
        displayMedium = base.displayMedium.copy(fontFamily = family),
        displaySmall = base.displaySmall.copy(fontFamily = family),
        headlineLarge = base.headlineLarge.copy(fontFamily = family),
        headlineMedium = base.headlineMedium.copy(fontFamily = family),
        headlineSmall = base.headlineSmall.copy(fontFamily = family),
        titleLarge = base.titleLarge.copy(fontFamily = family),
        titleMedium = base.titleMedium.copy(fontFamily = family),
        titleSmall = base.titleSmall.copy(fontFamily = family),
        bodyLarge = base.bodyLarge.copy(fontFamily = family),
        bodyMedium = base.bodyMedium.copy(fontFamily = family),
        bodySmall = base.bodySmall.copy(fontFamily = family),
        labelLarge = base.labelLarge.copy(fontFamily = family),
        labelMedium = base.labelMedium.copy(fontFamily = family),
        labelSmall = base.labelSmall.copy(fontFamily = family)
    )
}

@Composable
fun MajelisTheme(settings: SettingsEntity?, content: @Composable () -> Unit) {
    val preset = AppThemes.byId(settings?.appThemeId ?: AppThemes.DEFAULT_ID)
    val dark = when (settings?.darkMode ?: DarkMode.SYSTEM) {
        DarkMode.LIGHT -> false
        DarkMode.DARK -> true
        else -> isSystemInDarkTheme()
    }
    val scheme = if (dark) darkScheme(preset.palette) else lightScheme(preset.palette)

    val radius = (settings?.radiusOverride?.takeIf { it > 0 } ?: preset.palette.radius).dp
    val depth = (settings?.depthOverride?.takeIf { it > 0 } ?: preset.palette.depth).dp

    val shapes = Shapes(
        extraSmall = RoundedCornerShape(6.dp),
        small = RoundedCornerShape(radius * 0.6f),
        medium = RoundedCornerShape(radius),
        large = RoundedCornerShape(radius * 1.4f),
        extraLarge = RoundedCornerShape(radius * 2f)
    )

    // Warna ikon bilah status & navigasi mengikuti tema aplikasi (bukan tema sistem),
    // agar tetap terbaca pada mode terang/gelap pilihan pengguna.
    val localView = LocalView.current
    if (!localView.isInEditMode) {
        SideEffect {
            val window = findActivity(localView.context)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, localView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }

    // Remote operator mengikuti nada tema: terang saat tema terang, gelap saat tema gelap.
    SideEffect { NadaRemote.terang = !dark }

    CompositionLocalProvider(LocalAppDepth provides depth) {
        MaterialTheme(
            colorScheme = scheme,
            typography = buildTypography(preset.palette.font),
            shapes = shapes,
            content = content
        )
    }
}

/** Efek tombol timbul 3D sesuai kedalaman (depth) tema. */
@Composable
fun Modifier.tactile(shape: Shape = MaterialTheme.shapes.medium): Modifier {
    val depth: Dp = LocalAppDepth.current
    return this.shadow(
        elevation = depth,
        shape = shape,
        ambientColor = Color(0x33000000),
        spotColor = Color(0x66101418)
    )
}

/** Menelusuri pembungkus konteks (ContextThemeWrapper, dll.) sampai menemukan Activity. */
private fun findActivity(context: android.content.Context): Activity? {
    var current: android.content.Context? = context
    while (current is android.content.ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
