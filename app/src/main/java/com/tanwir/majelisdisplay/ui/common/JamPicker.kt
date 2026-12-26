package com.tanwir.majelisdisplay.ui.common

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

/**
 * Pemilih JAM tanpa mengetik (Iterasi 47).
 *
 * Dulu jam diisi dengan mengetik "HH:mm" di papan ketik kecil — rawan salah dan
 * merepotkan di HP. Sekarang cukup **ketuk**: jam 00–23 dan menit per 5,
 * ditampilkan sebagai kisi tombol besar yang nyaman untuk jari.
 *
 * Dipakai di form Agenda, teks berjalan, dan pemilih waktu acara.
 */
@Composable
fun JamField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    bolehKosong: Boolean = true,
    keterangan: String? = null
) {
    var buka by remember { mutableStateOf(false) }
    val terisi = value.isNotBlank()

    Column(modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(14.dp)
                )
                .clickable { buka = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (terisi) value else if (bolehKosong) "Kapan saja" else "Ketuk untuk pilih jam",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (terisi) FontWeight.Bold else FontWeight.Normal,
                color = if (terisi) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        if (keterangan != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                keterangan,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (buka) {
        JamPickerDialog(
            nilai = value,
            bolehKosong = bolehKosong,
            onDismiss = { buka = false },
            onPilih = { hasil ->
                onChange(hasil)
                buka = false
            }
        )
    }
}

/**
 * Dialog pemilih jam: ketuk angka jam lalu menit, tanpa papan ketik.
 * Tombol "Sekarang" mengisi jam perangkat saat ini.
 */
@Composable
fun JamPickerDialog(
    nilai: String,
    bolehKosong: Boolean,
    onDismiss: () -> Unit,
    onPilih: (String) -> Unit
) {
    val kalender = Calendar.getInstance()
    val jamSekarang = kalender.get(Calendar.HOUR_OF_DAY)
    val menitSekarang = kalender.get(Calendar.MINUTE)

    val awal = uraiJam(nilai)
    var jam by remember(nilai) { mutableStateOf(awal?.first ?: jamSekarang) }
    var menit by remember(nilai) { mutableStateOf(awal?.second ?: menitSekarang) }

    val daftarMenit = run {
        val dasar = listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55)
        if (menit % 5 == 0) dasar else (dasar + menit).sorted()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih jam", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Pratinjau besar: operator melihat hasil sebelum menyimpan.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "%02d:%02d".format(jam, menit),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KotakBantu(
                        teks = "Sekarang",
                        onClick = {
                            jam = jamSekarang
                            menit = menitSekarang
                        }
                    )
                    KotakBantu(
                        teks = "+15 menit",
                        onClick = {
                            val total = (jam * 60 + menit + 15) % (24 * 60)
                            jam = total / 60
                            menit = total % 60
                        }
                    )
                    if (bolehKosong) {
                        KotakBantu(
                            teks = "Kosongkan",
                            onClick = { onPilih("") }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "JAM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                (0..23).toList().chunked(6).forEach { baris ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        baris.forEach { angka ->
                            KotakWaktu(
                                teks = "%02d".format(angka),
                                dipilih = jam == angka,
                                modifier = Modifier.weight(1f),
                                onClick = { jam = angka }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "MENIT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                daftarMenit.chunked(6).forEach { baris ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        baris.forEach { angka ->
                            KotakWaktu(
                                teks = "%02d".format(angka),
                                dipilih = menit == angka,
                                modifier = Modifier.weight(1f),
                                onClick = { menit = angka }
                            )
                        }
                        // Isi sisa baris agar lebar tombol tetap sama.
                        repeat(6 - baris.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPilih("%02d:%02d".format(jam, menit)) }) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

/** Tombol angka jam/menit di dalam dialog. */
@Composable
private fun KotakWaktu(
    teks: String,
    dipilih: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (dipilih) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
            .border(
                1.dp,
                if (dipilih) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            teks,
            fontSize = 13.sp,
            fontWeight = if (dipilih) FontWeight.Bold else FontWeight.Medium,
            color = if (dipilih) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Tombol bantu kecil (Sekarang / +15 menit / Kosongkan). */
@Composable
private fun KotakBantu(teks: String, onClick: () -> Unit) {
    Box(
        Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            teks,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

/** Baris pilihan durasi cepat (menit) supaya tidak perlu mengetik angka. */
@Composable
fun DurasiCepat(
    nilai: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    pilihan: List<Int> = listOf(10, 15, 20, 30, 45, 60, 90, 120)
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            "DURASI CEPAT (MENIT)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        pilihan.chunked(4).forEach { baris ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                baris.forEach { angka ->
                    KotakWaktu(
                        teks = angka.toString(),
                        dipilih = nilai == angka.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = { onPilih(angka.toString()) }
                    )
                }
                repeat(4 - baris.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Membaca "HH:mm" menjadi pasangan (jam, menit); null bila tidak sah. */
fun uraiJam(teks: String): Pair<Int, Int>? {
    val bersih = teks.trim()
    if (bersih.isEmpty() || !bersih.contains(":")) return null
    val jam = bersih.substringBefore(":").toIntOrNull() ?: return null
    val menit = bersih.substringAfter(":").substringBefore(":").toIntOrNull() ?: return null
    if (jam !in 0..23 || menit !in 0..59) return null
    return jam to menit
}
