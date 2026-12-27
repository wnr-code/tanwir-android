package com.tanwir.studio.ui.common

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tanwir.studio.domain.KunciNav
import com.tanwir.studio.domain.RingkasanPanel

/**
 * Apakah layar ini pantas memakai **tata letak dua panel** (Iterasi 62).
 *
 * Alasan: di HP yang dimiringkan (lanskap) dan di tablet, daftar agenda dan
 * kendali remote tadinya menumpuk ke bawah sehingga pengguna harus menggulir
 * bolak-balik. Dengan dua panel, daftar ada di kiri dan rincian/kendali di
 * kanan — sekali lihat, tanpa menggulir.
 *
 * Syaratnya dua-duanya: orientasi lanskap DAN lebar layar minimal [minWidth]
 * (bawaan 640 dp, kira-kira lebar HP 6" miring). Jadi HP kecil dalam posisi
 * tegak tetap memakai satu kolom seperti sebelumnya, dan tidak ada tata letak
 * yang "dipaksakan" hingga tombol menjadi terlalu sempit.
 */
@Composable
fun duaPanelAktif(minWidth: Dp = 640.dp): Boolean {
    val cfg = LocalConfiguration.current
    return cfg.orientation == Configuration.ORIENTATION_LANDSCAPE &&
        cfg.screenWidthDp >= minWidth.value
}

/**
 * Tombol kecil untuk **menyembunyikan panel sekunder** (Iterasi 65).
 *
 * Pengguna meminta dua panel yang bisa di-hide: saat mengerjakan satu hal
 * (mis. menggeser slide di Studio atau menggulir galeri), panel pendamping bisa
 * ditutup agar panel utama memakai seluruh lebar.
 */
@Composable
fun TombolSembunyikanPanel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    deskripsi: String = "Sembunyikan panel ini"
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(32.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = deskripsi,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Pil kecil untuk **memunculkan kembali** panel yang disembunyikan. Ditempatkan
 * mengapung di pojok kanan-bawah panel utama agar tetap terjangkau ibu jari.
 */
@Composable
fun PilTampilkanPanel(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        contentColor = MaterialTheme.colorScheme.primary,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.List,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(teks, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

/**
 * Penyimpan keadaan panel pendamping (Iterasi 66–68).
 *
 * Semula keadaan ini dibaca sekali per layar lewat `remember(kunci)`, sehingga
 * setelah **memulihkan cadangan** panel tetap memakai nilai lama sampai aplikasi
 * ditutup. Sejak Iterasi 68 seluruh layar membaca satu peta state bersama, dan
 * `muatUlang()` dipanggil setelah pemulihan agar nilai dari berkas cadangan
 * langsung terpakai.
 */
object PanelPrefs {
    private val nilai = mutableStateMapOf<String, Boolean>()
    private var dimuat = false

    fun muat(context: Context) {
        if (dimuat) return
        val p = prefsPanel(context)
        KunciNav.PANEL_DIKENAL.forEach { kunci -> nilai[kunci] = p.getBoolean(kunci, true) }
        dimuat = true
    }

    /** Baca ulang dari penyimpanan (dipakai setelah memulihkan cadangan). */
    fun muatUlang(context: Context) {
        dimuat = false
        muat(context)
    }

    fun terbuka(kunci: String, bawaan: Boolean = true): Boolean = nilai[kunci] ?: bawaan

    /**
     * Keadaan keempat panel sebagai satu baris (Iterasi 72), dibaca dari peta
     * state bersama sehingga teks di Pengaturan ikut berubah saat panel di-hide.
     */
    fun ringkas(): String =
        RingkasanPanel.teks(KunciNav.PANEL_DIKENAL.associateWith { terbuka(it) })

    /** Menampilkan kembali seluruh panel pendamping (dipakai tombol atur ulang). */
    fun kembalikanBawaan(context: Context) {
        KunciNav.PANEL_DIKENAL.forEach { kunci -> ubah(context, kunci, true) }
    }

    fun ubah(context: Context, kunci: String, buka: Boolean) {
        nilai[kunci] = buka
        prefsPanel(context).edit().putBoolean(kunci, buka).apply()
    }

    private fun prefsPanel(context: Context) =
        context.getSharedPreferences(KunciNav.PREFS_PANEL, Context.MODE_PRIVATE)
}

/**
 * Saklar satu panel: [terbuka] untuk dibaca, [ubah] untuk menulis. Dibungkus
 * begini agar layar tidak perlu tahu soal preferensi atau `MutableState`.
 */
class SaklarPanel internal constructor(
    val terbuka: Boolean,
    private val tulis: (Boolean) -> Unit
) {
    fun ubah(nilai: Boolean) = tulis(nilai)
}

/**
 * Keadaan panel pendamping untuk layar ini (mis. daftar template Studio).
 * Nilainya tersimpan di `SharedPreferences` berkas `tanwir_panel`.
 */
@Composable
fun ingatPanelTerbuka(kunci: String): SaklarPanel {
    val context = LocalContext.current
    // Dimuat langsung (bukan di LaunchedEffect) supaya panel yang tersembunyi
    // tidak sempat tampil sekejap lalu menutup lagi pada bingkai pertama.
    PanelPrefs.muat(context)
    return SaklarPanel(PanelPrefs.terbuka(kunci)) { buka -> PanelPrefs.ubah(context, kunci, buka) }
}
