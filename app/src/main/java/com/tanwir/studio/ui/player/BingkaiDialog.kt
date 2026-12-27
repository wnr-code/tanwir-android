package com.tanwir.studio.ui.player

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.domain.BingkaiKustom
import com.tanwir.studio.domain.BingkaiSiaran
import com.tanwir.studio.domain.KatalogBingkai
import com.tanwir.studio.domain.PelatBingkai
import com.tanwir.studio.domain.TepiBingkai
import com.tanwir.studio.domain.toColor
import com.tanwir.studio.ui.common.ColorSwatchPickerDialog
import com.tanwir.studio.ui.common.DialogLembar
import com.tanwir.studio.ui.common.PrimaryButton
import com.tanwir.studio.util.MediaStorage
import kotlin.math.roundToInt

/**
 * Pengaturan **bingkai siaran kamera** (Iterasi 81).
 *
 * Isi, berurutan supaya tidak membingungkan:
 *  1. pratinjau bingkai + pelat nama dengan data contoh;
 *  2. paket bawaan (10 pilihan) — bisa diketuk langsung saat live;
 *  3. bingkai buatan/unggahan pengguna (bisa dihapus);
 *  4. formulir "Buat bingkai" (nama, warna, gaya tepi, gaya pelat, sudut, penanda);
 *  5. "Unggah bingkai" (PNG/JPG/WEBP ≤ 3 MB) — gambar dipakai apa adanya.
 */
@Composable
fun DialogBingkai(vm: PlayerViewModel, onTutup: () -> Unit) {
    val context = LocalContext.current
    var galat by remember { mutableStateOf<List<String>>(emptyList()) }
    var pilihWarna by remember { mutableStateOf(false) }

    // Formulir bingkai baru.
    var nama by remember { mutableStateOf("") }
    var aksen by remember { mutableStateOf("#FFC24B") }
    var gayaTepi by remember { mutableStateOf(TepiBingkai.GARIS) }
    var gayaPelat by remember { mutableStateOf(PelatBingkai.KAPSUL) }
    var sudut by remember { mutableStateOf(16f) }
    var badge by remember { mutableStateOf("LIVE") }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (!BingkaiKustom.masihBisaTambah(vm.bingkaiKustom.size)) {
            galat = listOf("Bingkai sudah mencapai batas ${BingkaiKustom.MAKS_BINGKAI}.")
            return@rememberLauncherForActivityResult
        }
        val namaBerkas = MediaStorage.queryName(context, uri) ?: "bingkai.png"
        val ukuran = MediaStorage.querySize(context, uri) ?: 0L
        val tolak = BingkaiKustom.periksaUnggahan(namaBerkas, ukuran)
        if (tolak != null) {
            galat = listOf(tolak)
            return@rememberLauncherForActivityResult
        }
        val id = BingkaiKustom.idBaru(System.currentTimeMillis(), vm.bingkaiKustom.size)
        val path = vm.salinGambarBingkai(uri, id, namaBerkas)
        if (path == null) {
            galat = listOf("Gambar tidak bisa dibaca. Coba pilih berkas lain.")
            return@rememberLauncherForActivityResult
        }
        val baru = BingkaiSiaran(
            id = id,
            nama = namaBerkas.substringBeforeLast('.').take(24).ifBlank { "Bingkai saya" },
            keterangan = "Bingkai unggahan sendiri",
            aksen = aksen,
            latarPelat = "#CC0B1D3A",
            gayaTepi = TepiBingkai.GARIS,
            sudutDp = 16,
            tebalDp = 2,
            badge = badge,
            gayaPelat = gayaPelat,
            bawaan = false,
            gambarPath = path,
            dibuatPada = System.currentTimeMillis()
        )
        if (vm.tambahBingkai(baru)) {
            vm.pilihBingkai(baru.id)
            galat = emptyList()
            Toast.makeText(context, "Bingkai diunggah & langsung dipakai", Toast.LENGTH_SHORT).show()
        } else {
            galat = listOf("Bingkai gagal disimpan (batas ${BingkaiKustom.MAKS_BINGKAI}).")
        }
    }

    DialogLembar(judul = "Bingkai siaran kamera", onTutup = onTutup) {
        Text(
            "Bingkai dipakai pada jendela kamera penceramah. Pilih paket bawaan, atau buat sendiri " +
                "agar warnanya sama dengan backdrop acara Anda. Bingkai juga bisa diganti dari " +
                "HP operator lewat Remote → Kamera.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        // 1. Pratinjau
        Box(
            Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0B1D3A))
        ) {
            Box(Modifier.fillMaxWidth().height(132.dp).padding(8.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(116.dp)
                        .clip(RoundedCornerShape(vm.bingkai.sudutDp.dp))
                        .background(Color(0xFF16233D))
                )
                BingkaiKamera(bingkai = vm.bingkai)
                BingkaiPelat(
                    bingkai = vm.bingkai,
                    nama = vm.plateNama ?: "Nama Penceramah",
                    jabatan = vm.plateJabatan ?: "Contoh pelat nama",
                    modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Dipakai sekarang: ${vm.bingkai.nama}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // 2. Paket bawaan
        Spacer(Modifier.height(12.dp))
        Text("Paket bawaan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        KatalogBingkai.semua.forEach { paket ->
            BarisBingkai(
                bingkai = paket,
                terpilih = paket.id == vm.bingkaiId,
                onPilih = { vm.pilihBingkai(paket.id) },
                onHapus = null
            )
            Spacer(Modifier.height(6.dp))
        }

        // 3. Bingkai pengguna
        Spacer(Modifier.height(6.dp))
        Text("Bingkai saya", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(
            if (vm.bingkaiKustom.isEmpty()) {
                "Belum ada. Buat sendiri di bawah, atau unggah gambar bingkai (PNG transparan " +
                    "paling bagus)."
            } else {
                "${vm.bingkaiKustom.size}/${BingkaiKustom.MAKS_BINGKAI} bingkai tersimpan di perangkat ini."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        vm.bingkaiKustom.forEach { paket ->
            BarisBingkai(
                bingkai = paket,
                terpilih = paket.id == vm.bingkaiId,
                onPilih = { vm.pilihBingkai(paket.id) },
                onHapus = { vm.hapusBingkai(paket.id) }
            )
            Spacer(Modifier.height(6.dp))
        }

        // 4. Buat sendiri
        Spacer(Modifier.height(8.dp))
        Text("Buat bingkai sendiri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it.take(24) },
            label = { Text("Nama bingkai") },
            placeholder = { Text("mis. Bingkai Haul 2026") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(aksen.toColor())
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(10.dp))
            Text("Warna aksen $aksen", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = { pilihWarna = true }) { Text("Ubah warna") }
        }
        Text("Gaya tepi", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TepiBingkai.semua.forEach { gaya ->
                PilihanKecil(
                    teks = TepiBingkai.label(gaya),
                    aktif = gayaTepi == gaya,
                    onClick = { gayaTepi = gaya }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Gaya pelat nama", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PelatBingkai.semua.forEach { gaya ->
                PilihanKecil(
                    teks = PelatBingkai.label(gaya),
                    aktif = gayaPelat == gaya,
                    onClick = { gayaPelat = gaya }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Sudut membulat: ${sudut.roundToInt()}", style = MaterialTheme.typography.labelMedium)
        Slider(
            value = sudut,
            onValueChange = { sudut = it },
            valueRange = 0f..40f
        )
        OutlinedTextField(
            value = badge,
            onValueChange = { badge = it.take(12) },
            label = { Text("Penanda kecil (LIVE, KAJIAN, kosongkan bila tak perlu)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (galat.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            galat.forEach { pesan ->
                Text(pesan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton(
                text = "Simpan bingkai",
                onClick = {
                    val hasil = BingkaiKustom.validasi(
                        nama = nama,
                        aksen = aksen,
                        gayaTepi = gayaTepi,
                        sudutDp = sudut.roundToInt(),
                        tebalDp = 2,
                        badge = badge.trim()
                    )
                    if (!hasil.sah) {
                        galat = hasil.galat
                    } else if (!BingkaiKustom.masihBisaTambah(vm.bingkaiKustom.size)) {
                        galat = listOf("Bingkai sudah mencapai batas ${BingkaiKustom.MAKS_BINGKAI}.")
                    } else {
                        val id = BingkaiKustom.idBaru(System.currentTimeMillis(), vm.bingkaiKustom.size)
                        val baru = BingkaiSiaran(
                            id = id,
                            nama = nama.trim(),
                            keterangan = "Bingkai buatan sendiri",
                            aksen = aksen,
                            latarPelat = "#CC0B1D3A",
                            gayaTepi = gayaTepi,
                            sudutDp = sudut.roundToInt(),
                            tebalDp = 2,
                            badge = badge.trim().uppercase(),
                            gayaPelat = gayaPelat,
                            bawaan = false,
                            dibuatPada = System.currentTimeMillis()
                        )
                        if (vm.tambahBingkai(baru)) {
                            vm.pilihBingkai(baru.id)
                            galat = emptyList()
                            nama = ""
                        } else {
                            galat = listOf("Bingkai gagal disimpan.")
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { launcher.launch("image/*") }) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Unggah")
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Panduan singkat: untuk acara resmi pilih \"Emas Klasik\" atau \"Seminar\"; untuk kajian " +
                "rutin \"Zamrud Majelis\"; bingkai unggahan sebaiknya PNG dengan latar transparan " +
                "agar gambar penceramah tetap terlihat. Bingkai tidak mengubah slide maupun suara.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (pilihWarna) {
        ColorSwatchPickerDialog(
            title = "Warna aksen bingkai",
            currentHex = aksen,
            onPick = { aksen = it },
            onDismiss = { pilihWarna = false }
        )
    }
}

@Composable
private fun PilihanKecil(teks: String, aktif: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (aktif) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .border(
                1.dp,
                if (aktif) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(teks, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun BarisBingkai(
    bingkai: BingkaiSiaran,
    terpilih: Boolean,
    onPilih: () -> Unit,
    onHapus: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (terpilih) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
            .border(
                1.dp,
                if (terpilih) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onPilih)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Contoh kecil gaya tepi supaya bisa dibandingkan tanpa membuka satu-satu.
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(bingkai.sudutDp.dp.coerceAtMost(18.dp)))
                .background(Color(0xFF0B1D3A))
                .border(
                    (bingkai.tebalDp.coerceIn(1, 4)).dp,
                    bingkai.aksen.toColor(),
                    RoundedCornerShape(bingkai.sudutDp.dp.coerceAtMost(18.dp))
                )
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                bingkai.nama,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                bingkai.keterangan + if (bingkai.badge.isBlank()) "" else " · ${bingkai.badge}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (terpilih) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = "Sedang dipakai",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        if (onHapus != null) {
            IconButton(onClick = onHapus) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "Hapus bingkai ${bingkai.nama}",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
