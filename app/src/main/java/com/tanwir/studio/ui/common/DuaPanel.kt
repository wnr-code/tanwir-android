package com.tanwir.studio.ui.common

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
