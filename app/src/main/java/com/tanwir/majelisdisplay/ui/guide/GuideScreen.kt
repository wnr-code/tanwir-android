package com.tanwir.majelisdisplay.ui.guide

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
import com.tanwir.majelisdisplay.ui.common.Bullet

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
            Section("Tayang ke TV / proyektor") {
                Bullet("HDMI / wireless display: colokkan ke HP — presentasi otomatis pindah ke layar kedua; HP menjadi konsol operator.")
                Bullet("Android TV: pasang APK ini di TV, buka Layar Presentasi, kendalikan dengan D-pad (kanan/kiri slide, atas/bawah pilih slide).")
                Bullet("Layar tetap menyala saat tayang; aman dari rotasi dan pemutusan sesi.")
            }
            Section("Hubungkan HP operator (remote)") {
                Bullet("Di Layar Presentasi, ketuk ikon QR — muncul kode QR + kode pairing 6 digit.")
                Bullet("Di HP operator: menu Remote → Pindai QR (kamera) atau Cari Otomatis (daftar perangkat di Wi-Fi yang sama).")
                Bullet("Masukkan kode 6 digit bila diminta; kendali slide, timer, layar hitam, dan mode darurat dari HP.")
                Bullet("Nama operator tampil di TV; beberapa operator bisa terhubung sekaligus.")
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
