package com.tanwir.studio.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.domain.ModeStream
import com.tanwir.studio.domain.SudutLayar
import com.tanwir.studio.domain.SumberStream
import com.tanwir.studio.domain.TataLetakLive
import com.tanwir.studio.ui.common.PemutarStream

/**
 * Overlay **siaran video dari tautan** di atas tayangan (Iterasi 82).
 *
 * Dua mode, keduanya bisa dipilih operator saat live:
 *  - `PENUH`  → satu layar penuh, untuk **nobar** (nonton bareng) atau siaran
 *    utama; slide di belakangnya tetap ada dan kembali begitu siaran dihentikan.
 *  - `JENDELA` → jendela kecil di sudut, presentasi tetap berjalan. Sudutnya
 *    dipesan lewat [TataLetakLive] supaya tidak bertumpuk dengan jendela kamera.
 *
 * Siaran tidak pernah menghentikan slide, kamera, teks berjalan, atau timer.
 */
@Composable
fun StreamOverlay(vm: PlayerViewModel) {
    val url = vm.streamUrl
    if (url.isBlank()) return
    if (vm.blackScreen || vm.emergencyText != null) return

    val mode = vm.streamMode.uppercase()
    val nama = SumberStream.namaTampil(url)

    if (mode == ModeStream.PENUH) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            PemutarStream(
                url = url,
                modifier = Modifier.fillMaxSize(),
                bisu = vm.streamMuted,
                ulang = vm.streamLoop,
                mediaTick = vm.mediaTick
            )
            LencanaStream(
                nama = nama,
                bisu = vm.streamMuted,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            )
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val lebar = (maxWidth * TataLetakLive.ukuranJendela(vm.streamSize))
            .coerceAtMost(maxWidth - 28.dp)
        val tinggi = lebar * 0.5625f
        val ruangBawah = maxHeight * TataLetakLive.ruangBawah(
            vm.overlayPosition == OverlayPosition.BAWAH
        )
        val susunan = when (vm.streamCorner) {
            SudutLayar.KANAN_ATAS -> Alignment.TopEnd
            SudutLayar.KIRI_ATAS -> Alignment.TopStart
            SudutLayar.KANAN_BAWAH -> Alignment.BottomEnd
            else -> Alignment.BottomStart
        }
        Box(
            Modifier
                .align(susunan)
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = 14.dp,
                    bottom = 14.dp + ruangBawah
                )
                .width(lebar)
                .height(tinggi)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(2.dp, Color(0xFFFFC24B), RoundedCornerShape(16.dp))
        ) {
            PemutarStream(
                url = url,
                modifier = Modifier.fillMaxSize(),
                bisu = vm.streamMuted,
                ulang = vm.streamLoop,
                mediaTick = vm.mediaTick
            )
            LencanaStream(
                nama = nama,
                bisu = vm.streamMuted,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            )
        }
    }
}

/** Lencana kecil: sumber siaran + status suara, supaya operator tahu apa yang tampil. */
@Composable
private fun LencanaStream(nama: String, bisu: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFFF4457))
        )
        Spacer(Modifier.width(5.dp))
        Text(
            "SIARAN" + if (bisu) " · BISU" else "",
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
        )
        if (nama.isNotBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(
                nama,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
