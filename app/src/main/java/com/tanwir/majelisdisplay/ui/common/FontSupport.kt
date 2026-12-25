package com.tanwir.majelisdisplay.ui.common

import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import com.tanwir.majelisdisplay.data.font.FontCatalog
import java.io.File

/**
 * Menerjemahkan nilai `SlideEntity.fontPath` menjadi [FontFamily]:
 * `""` = ikut tema, `builtin:*` = keluarga font sistem, selain itu = berkas TTF/OTF internal.
 */
fun resolveFontFamily(fontPath: String): FontFamily? = when {
    fontPath.isBlank() -> null
    fontPath.startsWith(FontCatalog.BUILTIN_PREFIX) -> when (
        fontPath.removePrefix(FontCatalog.BUILTIN_PREFIX)
    ) {
        "sans" -> FontFamily.SansSerif
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        "cursive" -> FontFamily.Cursive
        "sans-serif-condensed" -> runCatching {
            FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
        }.getOrNull()
        else -> null
    }
    else -> {
        val file = File(fontPath)
        if (file.exists()) {
            runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrNull()
        } else {
            null
        }
    }
}

/** Versi [resolveFontFamily] yang di-cache per nilai `fontPath`. */
@Composable
fun rememberFontFamily(fontPath: String): FontFamily? =
    remember(fontPath) { resolveFontFamily(fontPath) }
