package com.tanwir.studio.ui.common

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Dialog "lembar penuh" yang **aman untuk rotasi**.
 *
 * Masalah yang diperbaiki (Iterasi 58): `AlertDialog` bawaan menyusutkan isinya
 * saat HP diputar mendatar. Daftar pilihan (tema, template, media, slide) jadi
 * terpotong di bagian atas dan tidak bisa digulir karena daftar di dalamnya
 * dipaksa setinggi angka tetap (mis. 420 dp) yang lebih besar dari ruang yang
 * tersisa.
 *
 * Di sini tinggi dialog dihitung dari ruang yang benar-benar tersedia
 * (`maxHeight`), isinya memakai `weight` sehingga daftar **selalu** mendapat
 * sisa ruang dan bisa digulir, baik di HP kecil, mode mendatar, maupun tablet.
 * Lebarnya dibatasi 640 dp agar tetap enak dibaca di layar lebar.
 */
@Composable
fun DialogLembar(
    judul: String,
    onTutup: () -> Unit,
    modifier: Modifier = Modifier,
    aksi: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onTutup,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val tinggiTersedia = maxHeight
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .heightIn(max = tinggiTersedia),
                shape = RoundedCornerShape(20.dp),
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(Modifier.padding(16.dp)) {
                    // (Iterasi 89) Kepala tetap, isi BISA DIGULIR.
                    // Dulu seluruh isi ditumpuk tanpa gulir, jadi di layar miring
                    // (tinggi ±330 dp) tombol paling bawah — "Putar", daftar paket
                    // bingkai, tombol simpan — terpotong dan tidak bisa dijangkau.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            judul,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onTutup) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(
                        Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        content()
                    }
                    if (aksi != null) {
                        Spacer(Modifier.height(8.dp))
                        aksi()
                    }
                }
            }
        }
    }
}

/**
 * Isi **lembar bawah** (`ModalBottomSheet`) yang bisa digulir (Iterasi 93).
 *
 * `ModalBottomSheet` di Compose mengukur isinya tanpa batas tinggi, sehingga
 * `Column` biasa di dalamnya **tidak bisa digulir**: di lanskap (tinggi layar
 * ±330 dp) kartu-kartu paling bawah — termasuk tombol Tutup — terdorong keluar
 * layar dan tidak bisa dijangkau. Itu yang dilaporkan pengguna pada lembar
 * "Tambah Slide".
 *
 * Di sini tinggi isi dibatasi 90 % tinggi layar dan selalu bisa digulir, jadi
 * lembar tetap aman di HP kecil, lanskap, maupun tablet.
 */
@Composable
fun IsiLembarGulir(
    modifier: Modifier = Modifier,
    isi: @Composable ColumnScope.() -> Unit
) {
    val tinggiLayar = LocalConfiguration.current.screenHeightDp.dp
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(max = tinggiLayar * 0.9f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
    ) {
        isi()
    }
}
