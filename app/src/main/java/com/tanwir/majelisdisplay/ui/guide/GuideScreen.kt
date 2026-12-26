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
            Section("Alur kerja 5 langkah") {
                Bullet("1. Buat acara — tombol + Acara Baru di dasbor (nama, penyelenggara, tanggal).")
                Bullet("2. Susun isi — tab Agenda (urutan & petugas) dan tab Slide (tampilan).")
                Bullet("3. Sambungkan layar — HDMI, layar eksternal, atau Cast/Miracast (lihat gambar di bawah).")
                Bullet("4. Jalankan — buka Layar Presentasi; ketuk layar untuk memunculkan/menyembunyikan kontrol.")
                Bullet("5. Kendalikan — HP kedua membuka Remote Control, pindai QR di layar presentasi.")
            }
            Section("Mulai cepat") {
                Bullet("Buat acara dari tombol + Acara Baru di dasbor (nama, penyelenggara, tanggal).")
                Bullet("Tab Agenda: susun urutan acara, petugas, durasi, dan tautkan slide bila perlu.")
                Bullet("Tab Slide: pakai template bawaan Tanwir Live Studio (lebih dari 30 gaya) atau Pustaka Islami.")
                Bullet("Untuk kebebasan penuh, gunakan Studio Objek: teks & gambar bebas, grup, dan animasi keyframe.")
                Bullet("Buka Layar Presentasi untuk mulai tayang.")
            }
            Section("Permainan di panggung: undian, voting, papan skor") {
                Bullet("Slide Roda undian: isi daftar peserta (satu per baris) di editor, lalu Putar dari layar atau remote.")
                Bullet("Pemenang roda muncul besar di TV dan tersimpan di slide — aman walau aplikasi ditutup.")
                Bullet("Slide Voting: isi pilihan (A, B, C…) satu per baris; tambah suara lewat tombol di panel operator atau remote.")
                Bullet("Hasil voting tampil sebagai bilah persen + jumlah suara; tombol Reset memulai sesi baru.")
                Bullet("Slide Papan skor: tombol −/+ di panel operator (bawah layar) atau di remote operator.")
                Bullet("Semua panel permainan hanya muncul pada slide yang sesuai, jadi tampilan TV tetap bersih.")
                Bullet("Tombol Ulangi mengosongkan pemenang lama lalu memutar roda lagi dalam satu ketukan.")
                Bullet("Rekap hasil: buka acara → menu ⋮ → Rekap hasil permainan, lalu Ekspor CSV untuk laporan panitia.")
                Bullet("Pemenang undian, suara tiap pilihan, dan skor akhir semuanya ikut masuk rekap — tanpa internet.")
                Bullet("Ikon grafik di bar kontrol presentasi membuka Ringkasan acara: durasi tayang, jumlah slide, dan hasil permainan; CSV bisa langsung diekspor dari sana.")
                Bullet("Di ringkasan ada tombol Bagikan ringkasan (teks) dan tombol keluar juga lewat ringkasan — tidak ada keluar tidak sengaja.")
                Bullet("Rekap CSV mencatat siapa melakukan apa: kolom Waktu & Operator/Pelaku berisi jejak putaran roda, suara, reset, dan perubahan skor.")
                Bullet("Dialog rekap punya penyaring: Semua, Hasil, Jejak aksi, Undian, Voting, Papan skor (CSV tetap memuat semua baris).")
                Bullet("Jejak aksi ikut tersimpan di cadangan JSON/ZIP, jadi riwayat tidak hilang saat data dipulihkan.")
                Bullet("Mode latihan (ikon topi di bar kontrol) membuat semua hasil hanya di memori: lencana oranye 'MODE LATIHAN' tampil, data asli tidak berubah, remote menandai 'Latihan'.")
                Bullet("Ketuk lencana MODE LATIHAN untuk 'Selesai latihan': nilai latihan dibuang, layar kembali ke slide 1, penyimpanan normal aktif lagi.")
                Bullet("Statistik ringkas (suara web vs panggung vs remote, jumlah putaran roda, ubah skor, menit aktivitas) muncul di dialog ringkasan/rekap.")
                Bullet("Dialog rekap punya penyaring waktu: Semua waktu / 10 / 30 / 60 menit terakhir untuk jejak aksi.")
                Bullet("Grafik batang kecil 'Suara per menit (30 menit terakhir)' memperlihatkan irama partisipasi penonton.")
                Bullet("CSV memuat blok RINGKASAN di bawah tabel (total suara, porsi web, putaran, reset, skor, menit aktivitas).")
                Bullet("Bila rekap belum diekspor, dialog keluar memperingatkan dan tombolnya berubah menjadi 'Keluar tanpa ekspor'.")
                Bullet("Navigasi melayang di bawah: Acara · Studio · Media · Remote · Atur. Kapsul membulat ini hanya muncul di layar utama, jadi presentasi tetap bersih.")
                Bullet("Grafik partisipasi bisa diganti rentangnya: 15, 30, atau 60 menit terakhir.")
                Bullet("Bila aplikasi berhenti mendadak, dashboard menampilkan kartu pemulihan dan laporan kerusakan tersimpan offline (Pengaturan → Laporan Kerusakan).")
                Bullet("Berkas media yang sudah terhapus/dipindah tidak lagi membuat pemutar crash — slide hanya menampilkan latar tanpa video/audio.")
                Bullet("Pengaturan → Relay laporan bug: tempel App ID & App Key relay, lalu 'Kirim laporan kerusakan sekarang'. Ada juga 'Laporkan bug / fitur tidak berfungsi' untuk laporan manual.")
                Bullet("Laporan hanya berisi teks kerusakan + versi aplikasi + model perangkat; data acara, nama jamaah, dan media tidak dikirim. Tanpa internet, pengiriman hanya gagal dengan pesan.")
                Bullet("Laporan yang gagal karena jaringan disimpan di antrean (maks 20) dan dikirim ulang otomatis saat aplikasi dibuka; ada juga tombol 'Kirim ulang' di Pengaturan.")
                Bullet("Setiap laporan dicoba 3 kali (jeda 1,2 s & 2,4 s) dengan idempotency-key yang sama, jadi relay tidak mencatat laporan ganda.")
                Bullet("Bila APK dibangun lewat CI dengan secret LAPORAN_APP_ID & LAPORAN_APP_KEY, kredensial relay otomatis terisi; tombol 'Tes kredensial' memastikan pasangan kunci benar.")
                Bullet("Galat kredensial (401/403) tidak diantrekan — perbaiki App ID/App Key lalu uji lagi.")
                Bullet("Pesan darurat (tombol peringatan di bilah kendali) menutup slide sejenak dengan satu pesan besar di layar TV — untuk pengumuman mendesak; video/audio jeda, timer tetap jalan, tekan lagi untuk kembali.")
                Bullet("Bagian laporan di Pengaturan dipisah: 'Laporan kerusakan (offline)' berisi catatan crash di perangkat, 'Laporan bug ke relay (internet)' berisi pengiriman ke server laporan.")
                Bullet("Beranda menampilkan kartu 'Panduan memulai' dengan progres nyata (acara, agenda, slide, brand, media, tayang, remote, permainan, rekap) dan tombol 'Buka langkah ini'.")
                Bullet("Panduan memulai 9 langkah (buat acara → agenda → slide → tema → media → tayang → remote → permainan → rekap) tampil otomatis pada pemasangan pertama; bisa diputar ulang di Pengaturan → Tentang.")
                Bullet("Pemasangan APK: hapus versi lama dulu bila muncul 'aplikasi tidak terpasang' — APK debug dari CI berbeda tanda tangan setiap build, kecuali secret DEBUG_KEYSTORE_BASE64 diisi.")
                Bullet("Pemasangan bisa 1–2 menit untuk APK debug ±20 MB. Jangan matikan layar, sediakan ruang ≥ 300 MB, dan ekstrak dulu berkas .zip artifact sebelum memasang .apk.")
                Bullet("Bila Play Protect menolak, pilih 'Instal saja/Tetap instal'. Untuk distribusi jangka panjang pakai APK rilis bertanda tangan (job release-apk).")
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
            Section("Voting publik dari HP penonton (Wi-Fi lokal)") {
                Bullet("Buka slide Voting → panel operator di bawah layar → tombol QR penonton.")
                Bullet("Penonton memindai QR (atau mengetik alamat http://ip-hp-presentasi:8081 di browser).")
                Bullet("Tidak perlu aplikasi tambahan dan tidak memakai internet — semua lewat Wi-Fi yang sama.")
                Bullet("Satu perangkat satu suara; tombol Reset suara mengosongkan hitungan sekaligus izin memilih lagi.")
                Bullet("Bila halaman tidak terbuka: pastikan Wi-Fi sama, jaringan tidak mengisolasi antar-perangkat (AP isolation), dan port tidak dipakai aplikasi lain.")
                Bullet("Halaman voting bisa dimatikan atau portnya diganti di Pengaturan → Jaringan & voting.")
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
