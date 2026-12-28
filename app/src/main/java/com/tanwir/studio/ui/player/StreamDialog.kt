package com.tanwir.studio.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tanwir.studio.domain.HasilStream
import com.tanwir.studio.domain.JenisStream
import com.tanwir.studio.domain.ModeStream
import com.tanwir.studio.domain.SumberStream
import com.tanwir.studio.ui.common.DialogLembar
import com.tanwir.studio.ui.common.PrimaryButton

/**
 * Dialog **siaran video dari tautan** di HP layar (Iterasi 82).
 *
 * Susunan dibuat berurutan agar tidak membingungkan:
 *  1. keterangan singkat apa yang terjadi (autoplay, menggantikan Anicase/nobar);
 *  2. kolom tautan + contoh siap tempel;
 *  3. pilihan mode (penuh layar untuk nobar / jendela kecil);
 *  4. sakelar suara & putar ulang;
 *  5. tombol Putar / Hentikan + panduan singkat.
 */
@Composable
fun DialogStreaming(vm: PlayerViewModel, onTutup: () -> Unit) {
    var tautan by remember { mutableStateOf(vm.streamUrl) }
    var mode by remember { mutableStateOf(vm.streamMode) }
    var bisu by remember { mutableStateOf(vm.streamMuted) }
    var ulang by remember { mutableStateOf(vm.streamLoop) }
    var galat by remember { mutableStateOf("") }

    DialogLembar(judul = "Siaran video dari tautan", onTutup = onTutup) {
        Text(
            "Tempelkan tautan apa pun: YouTube, Vidio, Facebook, Instagram, TikTok, Vimeo, " +
                "Dailymotion, Twitch, atau berkas .m3u8/.mpd/.mp4. Lalu tekan Putar — video " +
                "langsung berjalan tanpa mengubah slide acara. Cocok untuk nobar, siaran " +
                "kajian dari pesantren lain, atau video sponsor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = tautan,
            onValueChange = {
                tautan = it
                galat = ""
            },
            label = { Text("Tautan video (URL)") },
            placeholder = { Text("https://www.youtube.com/watch?v=…  atau  https://vidio.com/watch/…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Text("Contoh siap tempel", style = MaterialTheme.typography.labelMedium)
        SumberStream.contoh.forEach { contoh ->
            TextButton(
                onClick = {
                    tautan = contoh.url
                    galat = ""
                }
            ) {
                Icon(Icons.Rounded.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(contoh.nama, style = MaterialTheme.typography.labelMedium)
            }
        }
        val jenis = SumberStream.jenis(tautan)
        if (tautan.isNotBlank()) {
            Text(
                "Dikenali sebagai: " + JenisStream.label(jenis) + " · " +
                    SumberStream.namaTampil(tautan),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val catatan = SumberStream.catatan(jenis)
            if (catatan.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    catatan,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("Cara tampil", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeStream.semua.forEach { pilihan ->
                val aktif = mode == pilihan
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (aktif) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                        .border(
                            1.dp,
                            if (aktif) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { mode = pilihan }
                        .padding(10.dp)
                ) {
                    Text(
                        ModeStream.label(pilihan),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        ModeStream.penjelasan(pilihan),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Bisukan suara siaran", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = bisu, onCheckedChange = { bisu = it })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Putar ulang bila siaran berakhir", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = ulang, onCheckedChange = { ulang = it })
        }

        if (galat.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                galat,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton(
                text = if (vm.streamAktif) "Ganti siaran" else "Putar sekarang",
                onClick = {
                    val hasil: HasilStream = vm.putarStream(tautan, mode)
                    if (hasil.sah) {
                        vm.aturSuaraStream(bisu)
                        vm.aturModeStream(mode)
                        onTutup()
                    } else {
                        galat = hasil.galat
                    }
                },
                modifier = Modifier.weight(1f)
            )
            if (vm.streamAktif) {
                TextButton(
                    onClick = {
                        vm.hentikanStream()
                        onTutup()
                    }
                ) {
                    Icon(Icons.Rounded.StopCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hentikan")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .padding(10.dp)
        ) {
            Text(
                "Cara kerjanya: YouTube, Vidio, dan media sosial lain diputar lewat pemutar " +
                    "resmi platformnya di dalam aplikasi, sedangkan .m3u8/.mpd/.mp4 diputar " +
                    "langsung. Bila sebuah video menolak tampil, itu keputusan pemilik video " +
                    "(penyematan dimatikan atau berlangganan) — cari tautan lain. Siaran hanya " +
                    "butuh internet/Wi-Fi; slide, kamera, dan teks berjalan tetap jalan.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
