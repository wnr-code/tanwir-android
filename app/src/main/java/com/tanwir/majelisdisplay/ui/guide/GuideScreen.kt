package com.tanwir.majelisdisplay.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Panduan penggunaan offline: ringkasan cara memakai Majelis Display dari
 * persiapan acara sampai pemadaman darurat — agar operator baru bisa belajar
 * tanpa internet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panduan Penggunaan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Section("Mulai cepat") {
                Bullet("Buat acara dari tombol + Acara Baru di dasbor (nama, penyelenggara, tanggal).")
                Bullet("Buka acara → tab Agenda: susun urutan acara, petugas, durasi, dan tautkan slide bila perlu.")
                Bullet("Tab Slide: buat slide dari 12 template bawaan atau sisipkan dari Pustaka Islami.")
                Bullet("Untuk kebebasan penuh, gunakan Studio Objek: teks & gambar bebas, grup, dan animasi keyframe.")
                Bullet("Buka Layar Presentasi untuk mulai tayang.")
            }
            Section("Panduan bergambar — semua cara koneksi") {
                Text(
                    "Pilih jalur yang tersedia di lokasi acara. Setiap gambar menunjukkan " +
                        "perangkat, penghubung, dan langkahnya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConnectionGuideCard(ConnectionKind.HDMI_TV)
                    ConnectionGuideCard(ConnectionKind.EXTERNAL_DISPLAY)
                    ConnectionGuideCard(ConnectionKind.CAST_WIRELESS)
                    ConnectionGuideCard(ConnectionKind.REMOTE_QR)
                    ConnectionGuideCard(ConnectionKind.OBS_OVERLAY)
                    ConnectionGuideCard(ConnectionKind.ANDROID_TV_DPAD)
                }
            }
            Section("Catatan penting soal siaran langsung") {
                Bullet("Tanwir membuat tampilan/overlay siaran yang ditangkap OBS atau ditampilkan ke TV lewat layar eksternal.")
                Bullet("Pengiriman video ke YouTube/Facebook/Zoom dilakukan OBS atau aplikasi platform tersebut.")
                Bullet("Tanwir belum mengirim siaran langsung sendiri (RTMP) — jangan mengklaim sebaliknya.")
            }
            Section("Tampilan & tema (Soft Tactile 3D)") {
                Bullet("Tanwir memakai tema default Soft Tactile 3D: tombol timbul, sudut membulat, warna ivory–emerald–emas.")
                Bullet("Tombol terlihat turun saat ditekan dan memberi getaran halus — tanda aksi benar-benar diterima.")
                Bullet("Ganti tema di Pengaturan → Tampilan; atur radius sudut & kedalaman (depth) tombol di Theme Studio.")
                Bullet("Mode terang/gelap bisa mengikuti sistem atau dipaksa; warna ikon bilah status ikut menyesuaikan.")
            }
            Section("Media & batas penyimpanan adaptif") {
                Bullet("Impor gambar, video, audio, dan font Arab dari Media Library; berkas disimpan internal agar tetap offline.")
                Bullet("Batas impor mengikuti ruang HP (bukan angka tetap): cadangan sistem selalu dijaga agar HP tidak penuh.")
                Bullet("Mode Otomatis/Manual, indikator penyimpanan, dan pengaturan batas ada di Pengaturan → Penyimpanan & Batas Media Adaptif.")
                Bullet("Gunakan Hapus Media Tidak Terpakai untuk membebaskan ruang — berkas yang masih dipakai slide dilindungi.")
            }
            Section("Cadangan & pemulihan") {
                Bullet("Ekspor cadangan JSON (ringan, tanpa media) atau ZIP (JSON + seluruh media) di Pengaturan.")
                Bullet("Aktifkan Cadangan Otomatis Harian agar salinan terbaru selalu tersedia di penyimpanan internal.")
                Bullet("Pemulihan bersifat atomik: gagal di tengah proses tidak merusak data yang ada.")
            }
            Section("Saat acara berjalan") {
                Bullet("Geser/kanan-kiri untuk pindah slide; transisi per slide diatur di editor slide.")
                Bullet("Ketuk ikon jam untuk timer pemateri; ikon layar untuk mode hitam; ikon darurat untuk teks mendesak.")
                Bullet("Mode Ikuti agenda: slide otomatis mengikuti acara yang sedang berjalan (tautkan slide pada agenda).")
                Bullet("Teks berjalan multi-pesan dapat diatur per acara (arah, kecepatan, warna, jadwal).")
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Majelis Display — Offline Event Presentation Studio. Semua data tersimpan lokal di HP; tidak ada data yang dikirim ke internet.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun Bullet(text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text("•  ", style = MaterialTheme.typography.bodyMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
