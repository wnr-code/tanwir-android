package com.tanwir.studio.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanwir.studio.domain.KontrolLive
import com.tanwir.studio.domain.PanduanLive

/**
 * Keterangan tersembunyi (Iterasi 80).
 *
 * Tombol "?" kecil di sudut bar kontrol. Isinya baru terlihat setelah diketuk,
 * jadi tidak mengganggu tayangan — tetapi operator selalu bisa mengetahui elemen
 * apa saja yang bisa diubah saat live dan dari HP mana.
 *
 * Isi daftar berasal dari `domain/PanduanLive` yang juga dipakai Panduan
 * Pengguna, sehingga penjelasan di layar dan di panduan tidak bisa berbeda.
 */
@Composable
fun TombolBantuan(
    tint: Color,
    modifier: Modifier = Modifier,
    judul: String = "Keterangan layar presentasi"
) {
    var buka by remember { mutableStateOf(false) }

    IconButton(onClick = { buka = true }, modifier = modifier) {
        Icon(Icons.Rounded.HelpOutline, contentDescription = "Keterangan tombol & lapisan", tint = tint)
    }

    if (buka) {
        DialogLembar(judul = judul, onTutup = { buka = false }) {
            Text(
                "Semua lapisan di layar ini bisa dinyalakan atau dimatikan saat live — " +
                    "tayangan, video, dan suara tetap berjalan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            KelompokKontrol(
                judul = "Dari HP penyorot (layar ini)",
                daftar = PanduanLive.dariLayar,
                tandaiRemote = true
            )
            Spacer(Modifier.height(12.dp))
            KelompokKontrol(
                judul = "Dari HP operator (Remote)",
                daftar = PanduanLive.dariRemote.filter { !it.diLayar },
                tandaiRemote = false
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Tips",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            PanduanLive.tipsLayar.forEach { tips ->
                Text(
                    "• $tips",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Panduan lengkap: Atur → Panduan Penggunaan → \"Siaran langsung\".",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun KelompokKontrol(
    judul: String,
    daftar: List<KontrolLive>,
    tandaiRemote: Boolean
) {
    Text(judul, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(4.dp))
    Column(Modifier.fillMaxWidth()) {
        daftar.forEach { item ->
            Text(
                "• ${item.elemen}" + if (tandaiRemote && item.diRemote) " (juga dari Remote)" else "",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                "   ${item.tips}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
        }
    }
}
