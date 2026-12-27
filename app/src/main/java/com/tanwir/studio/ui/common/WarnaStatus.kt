package com.tanwir.studio.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.tanwir.studio.domain.TemaKontras

/**
 * Warna status acara/agenda yang **selalu terbaca** pada tema apa pun (Iterasi 78).
 *
 * Dulu hijau `#54D9A0` / `#3AA76D` dan oranye `#E08A3C` dipakai apa adanya. Pada
 * tema terang, hijau muda itu hanya punya kontras ~1,9:1 terhadap latar putih —
 * teks "Sedang berlangsung" praktis tidak terbaca. Di sini warnanya tetap hijau
 * (makna tidak hilang), tetapi didekatkan ke gelap/terang sampai lolos WCAG.
 */
object StatusVisual {

    const val AKTIF = "#54D9A0"
    const val SELESAI = "#3AA76D"
    const val DILEWATI = "#E08A3C"

    /** Versi hex yang aman dibaca di atas [latar]. */
    fun aman(latar: String, warna: String): String = TemaKontras.aman(latar, warna)
}

private fun Color.keHex(): String {
    val argb = toArgb()
    return "#%06X".format(argb and 0xFFFFFF)
}

/** Warna status yang sudah disesuaikan dengan latar kartu tema aktif. */
@Composable
fun warnaStatusAman(warna: String): Color {
    val latar = MaterialTheme.colorScheme.surface.keHex()
    return Color(android.graphics.Color.parseColor(StatusVisual.aman(latar, warna)))
}
