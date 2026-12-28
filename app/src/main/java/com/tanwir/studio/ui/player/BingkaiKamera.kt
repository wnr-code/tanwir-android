package com.tanwir.studio.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.domain.BingkaiSiaran
import com.tanwir.studio.domain.PelatBingkai
import com.tanwir.studio.domain.TepiBingkai
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.util.GambarBingkai
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Penggambar bingkai siaran kamera (Iterasi 81).
 *
 * Satu tempat untuk semua gaya tepi (garis penuh, sudut penjuru, garis ganda,
 * pita atas), penanda kecil, pelat nama, dan **bingkai unggahan pengguna**
 * (gambar PNG/JPG yang digambar di atas jendela kamera).
 *
 * Kenapa dipisah dari `CameraPip`: bingkai dipakai di dua tempat (kamera lokal
 * penceramah dan pratinjau di Pengaturan), dan pengguna sekarang bisa membuat
 * bingkai sendiri — jadi gayanya harus data, bukan kode warna yang tersebar.
 */
@Composable
fun BingkaiKamera(
    bingkai: BingkaiSiaran,
    modifier: Modifier = Modifier
) {
    val aksen = bingkai.aksen.toColor()
    val bentuk = RoundedCornerShape(bingkai.sudutDp.dp)
    val tebal = bingkai.tebalDp.coerceIn(1, 6).dp

    Box(modifier.fillMaxSize()) {
        // Bingkai unggahan pengguna: gambar menutupi jendela kamera apa adanya.
        // (Iterasi 88) Dimuat di thread IO + diperkecil, bukan didekode di thread
        // utama saat komposisi — dulu ini membekukan tayangan sepersekian detik
        // setiap bingkai dipasang/dipratinjau.
        val gambar by produceState<android.graphics.Bitmap?>(
            initialValue = null,
            key1 = bingkai.gambarPath
        ) {
            value = if (bingkai.gambarPath.isBlank()) {
                null
            } else {
                withContext(Dispatchers.IO) {
                    runCatching { GambarBingkai.muat(bingkai.gambarPath) }.getOrNull()
                }
            }
        }
        // Simpan ke variabel lokal: `gambar` adalah properti delegasi, jadi smart
        // cast tidak berlaku (galat kompilasi "Smart cast to 'Bitmap' is impossible").
        val gambarTampil = gambar
        if (gambarTampil != null) {
            Image(
                bitmap = gambarTampil.asImageBitmap(),
                contentDescription = "Bingkai siaran ${bingkai.nama}",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(bentuk)
            )
        }

        when (bingkai.gayaTepi.uppercase()) {
            TepiBingkai.GANDA -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .border(tebal, aksen, bentuk)
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .border(1.dp, aksen.copy(alpha = 0.45f), bentuk)
                )
            }

            TepiBingkai.SUDUT -> {
                // Empat penjuru: dua batang tipis per sudut, tanpa garis penuh.
                val panjang = 22.dp
                val tebalSudut = tebal
                Corners(
                    aksen = aksen,
                    panjang = panjang,
                    tebal = tebalSudut
                )
            }

            TepiBingkai.PITA -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .border(tebal, aksen.copy(alpha = 0.85f), bentuk)
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(topStart = bingkai.sudutDp.dp, topEnd = bingkai.sudutDp.dp))
                        .background(aksen.copy(alpha = 0.88f))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        bingkai.badge.ifBlank { bingkai.nama.uppercase() },
                        color = Color.Black.copy(alpha = 0.82f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        maxLines = 1
                    )
                }
            }

            else -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .border(tebal, aksen, bentuk)
                )
            }
        }

        // Penanda kecil (LIVE/SIRAN/…) untuk gaya tepi selain pita.
        if (bingkai.badge.isNotBlank() && bingkai.gayaTepi.uppercase() != TepiBingkai.PITA) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(aksen)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    bingkai.badge,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun BoxScope.Corners(
    aksen: Color,
    panjang: androidx.compose.ui.unit.Dp,
    tebal: androidx.compose.ui.unit.Dp
) {
    Sudut(Modifier.align(Alignment.TopStart).padding(6.dp), aksen, panjang, tebal, kiri = true, atas = true)
    Sudut(Modifier.align(Alignment.TopEnd).padding(6.dp), aksen, panjang, tebal, kiri = false, atas = true)
    Sudut(Modifier.align(Alignment.BottomStart).padding(6.dp), aksen, panjang, tebal, kiri = true, atas = false)
    Sudut(Modifier.align(Alignment.BottomEnd).padding(6.dp), aksen, panjang, tebal, kiri = false, atas = false)
}

/** Satu sudut penjuru: satu batang horizontal + satu batang vertikal. */
@Composable
private fun Sudut(
    modifier: Modifier,
    aksen: Color,
    panjang: androidx.compose.ui.unit.Dp,
    tebal: androidx.compose.ui.unit.Dp,
    kiri: Boolean,
    atas: Boolean
) {
    val baris = if (atas) Alignment.TopStart else Alignment.BottomStart
    val kolom = when {
        kiri && atas -> Alignment.TopStart
        kiri -> Alignment.BottomStart
        atas -> Alignment.TopEnd
        else -> Alignment.BottomEnd
    }
    Box(modifier.size(panjang)) {
        Box(
            Modifier
                .align(baris)
                .fillMaxWidth()
                .height(tebal)
                .background(aksen)
        )
        Box(
            Modifier
                .align(kolom)
                .width(tebal)
                .height(panjang)
                .background(aksen)
        )
    }
}

/**
 * Pelat nama (lower third) sesuai gaya paket bingkai.
 *
 * [nama] diisi otomatis dari agenda berjalan, atau dari operator lewat remote;
 * [jabatan] opsional (mis. "Penceramah", "Ketua Panitia").
 */
@Composable
fun BingkaiPelat(
    bingkai: BingkaiSiaran,
    nama: String,
    jabatan: String,
    modifier: Modifier = Modifier
) {
    val aksen = bingkai.aksen.toColor()
    val latar = bingkai.latarPelat.toColor()
    val gaya = bingkai.gayaPelat.uppercase()

    Column(
        modifier
            .then(
                when (gaya) {
                    PelatBingkai.BAR -> Modifier.fillMaxWidth()
                    else -> Modifier
                }
            )
            .clip(
                when (gaya) {
                    PelatBingkai.BAR -> RoundedCornerShape(6.dp)
                    PelatBingkai.RIBBON -> RoundedCornerShape(topEnd = 12.dp, bottomStart = 12.dp)
                    else -> RoundedCornerShape(8.dp)
                }
            )
            .background(latar)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .height(10.dp)
                    .width(if (gaya == PelatBingkai.RIBBON) 4.dp else 2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(aksen)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                bingkai.badge.ifBlank { "SIARAN" },
                color = aksen,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
        if (nama.isNotBlank()) {
            Text(
                nama,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (jabatan.isNotBlank()) {
            Text(
                jabatan,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
