package com.tanwir.studio.ui.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import com.tanwir.studio.domain.PanduanLive
import com.tanwir.studio.ui.common.HiddenInfo
import com.tanwir.studio.domain.Brand
import com.tanwir.studio.ui.common.BrandLockupCard
import com.tanwir.studio.ui.common.TopBarRingkas
import com.tanwir.studio.ui.common.lanskapSekarang

/**
 * Panduan penggunaan offline: ringkasan cara memakai Tanwir Studio dari
 * persiapan acara sampai pemadaman darurat — agar operator baru bisa belajar
 * tanpa internet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(onBack: () -> Unit) {
    val lanskap = lanskapSekarang()

    Scaffold(
        topBar = {
            if (lanskap) {
                TopBarRingkas(judul = "Panduan Penggunaan", onBack = onBack)
            } else {
            TopAppBar(
                title = { Text("Panduan Penggunaan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Section("Tentang ${Brand.NAME}") {
                BrandLockupCard(logoHeight = 150.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${Brand.NAME_ARABIC} — ${Brand.MEANING}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${Brand.CATEGORY} · ${Brand.TAGLINE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Bullet("${Brand.NAME} adalah studio presentasi offline: menyusun slide, menampilkan ke TV/proyektor, mengendalikan dari HP, dan menyimpan rekap acara — tanpa internet.")
            }
            Section("Alur kerja 5 langkah", JenisIlustrasi.SLIDE) {
                Bullet("1. Buat acara — tombol + Acara Baru di dasbor (nama, penyelenggara, tanggal).")
                Bullet("2. Susun isi — tab Agenda (urutan & petugas) dan tab Slide (tampilan).")
                Bullet("3. Siapkan media — gambar/video/audio dari menu Media bila diperlukan.")
                Bullet("4. Sambungkan layar — HDMI, layar eksternal, atau Cast/Miracast (lihat gambar di bawah).")
                Bullet("5. Jalankan — buka Layar Presentasi; ketuk layar untuk memunculkan/menyembunyikan kontrol.")
                HiddenInfo(
                    explanation = "Operator baru sebaiknya mengikuti urutan ini sekali dari awal; " +
                        "setelah itu semua langkah bisa dikerjakan dari navigasi melayang di bawah.",
                    examples = listOf(
                        "Kajian rutin mingguan: buat acara → agenda 4 sesi → 6 slide → tayangkan.",
                        "Acara besar: siapkan slide undian & papan skor agar panitia tidak mencatat manual.",
                        "Gladi bersih: aktifkan Mode Latihan sebelum acara dimulai."
                    )
                )
            }
            Section("Mengenal layar utama", JenisIlustrasi.ACARA) {
                Bullet("Navigasi melayang tegak di tepi kanan: Acara · Studio · Media · Remote · Atur.")
                Bullet("Dock navigasi bisa disembunyikan (tombol ✕) — yang tersisa hanya pegangan tipis di tepi; ketuk pegangan untuk membukanya lagi.")
                Bullet("Tombol panah pada dock memindahkannya ke kiri atau ke kanan; pilihan itu diingat aplikasi, termasuk saat HP dimiringkan (rel samping ikut pindah).")
                Bullet("Pengaturan → Navigasi → Posisi navigasi: pilih Kanan, Kiri, atau Bawah (kapsul ringkas). Di lanskap navigasi selalu di samping agar layar tidak termakan.")
                Bullet("Kapsul bawah juga bisa disembunyikan (✕); yang tersisa pegangan kecil di tengah bawah — ketuk untuk membukanya lagi.")
                Bullet("Saat HP dimiringkan, navigasi otomatis pindah menjadi rel di tepi kiri (lebar 78 dp) supaya tinggi layar sepenuhnya untuk isi.")
                Bullet("Di lanskap, bar judul dipangkas menjadi satu baris 44 dp — tombol yang dulu di header (menu ⋮, Panduan, + Acara Baru) tetap ada di baris itu.")
                Bullet("Tombol Impor Media juga pindah ke bar judul di lanskap, jadi tidak lagi menutupi kotak pencarian.")
                Bullet("Beranda menampilkan kartu 'Panduan memulai' berisi progres 9 langkah; tombolnya langsung membuka layar yang relevan.")
                Bullet("Kapsul navigasi hanya muncul di layar utama — saat presentasi, layar tetap bersih.")
                Bullet("Tombol [+] mengambang untuk membuat acara baru ada di Beranda; tombol Impor Media ada di menu Media.")
            }
            Section("Pindah HP atau setelah pasang versi baru", JenisIlustrasi.CADANGAN) {
                Bullet("Pengaturan → Cadangan: tekan \"Ekspor Cadangan ZIP (termasuk media)\" agar acara, agenda, slide, pengaturan, dan berkas media ikut tersimpan dalam satu berkas.")
                Bullet("Di HP atau versi baru, buka Pengaturan → Cadangan → \"Pulihkan dari ZIP (media lengkap)\", lalu pilih berkas tadi.")
                Bullet("Bila hanya butuh teks/isi acara (tanpa foto & video), cukup \"Ekspor Cadangan Lengkap\" lalu \"Pulihkan dari Berkas\".")
                Bullet("Bila aplikasi dipasang dengan nama paket baru (mis. setelah berganti identitas), keduanya bisa hidup berdampingan — ekspor dari yang lama, pulihkan di yang baru, baru kemudian hapus yang lama.")
                Bullet("Aktifkan \"Cadangan otomatis harian\" agar data aman tanpa internet; maksimal tiga berkas terbaru disimpan di dalam aplikasi.")
                Bullet("Sebelum memulihkan, aplikasi membaca berkasnya lebih dulu dan menampilkan \"Isi berkas: …\" — termasuk isi ZIP (jumlah acara + berkas media), tanpa mengekstrak apa pun.")
                Bullet("Nama berkas cadangan otomatis berlabel tanggal & jam (mis. tanwir-cadangan-2026-12-25-1930.zip) supaya cadangan lama dan baru tidak tertukar.")
                Bullet("Untuk arsip besar, pembacaan isi ZIP menampilkan kemajuan (mis. \"42 MB terbaca\") dan dapat dihentikan dengan tombol Batalkan — tidak ada berkas yang ditulis bila dibatalkan.")
                Bullet("Sejak versi 0.7.0 cadangan ikut menyimpan pengaturan tampilan: posisi navigasi (Kanan/Kiri/Bawah), dock tersembunyi/terbuka, dan panel mana yang Anda sembunyikan — begitu dipulihkan, HP baru langsung terasa sama.")
                Bullet("Dock yang tersembunyi bisa dibuka dengan mengetuk pegangan kecilnya atau menggesernya ke dalam layar (±24 dp). Di Pengaturan → Posisi navigasi ada tombol \"Kembalikan tampilan bawaan\" untuk memunculkan lagi semua panel sekaligus.")
                Bullet("Sebelum memulihkan cadangan, dialog isi berkas menyebut pengaturan tampilan yang akan ikut dipulihkan, mis. \"Navigasi kanan • dock terbuka • 4/4 panel terbuka\".")
                Bullet("Pembaca layar (TalkBack): pegangan dibacakan \"Buka navigasi, Navigasi tersembunyi\", tombol ✕ dibacakan \"Sembunyikan navigasi\", dan tiap tab di dock menyebut \"Buka Beranda/Studio/…\" serta keadaannya sedang dipilih atau tidak.")
            }
            Section("HP dimiringkan: daftar & kendali berdampingan", JenisIlustrasi.REMOTE) {
                Bullet("Putar HP ke mendatar: tab Agenda menampilkan daftar susunan acara di kiri dan rincian agenda terpilih di kanan, lengkap dengan tombol Mulai / Selesai / Lewati.")
                Bullet("Halaman Remote juga terbagi dua: panel tombol arah selalu di kiri (paling sering ditekan), kartu kendali lain (daya, live & audio, fungsi cepat) di kanan dan bisa digeser ke samping.")
                Bullet("Tab Slide juga terbagi dua: daftar slide di kiri, pratinjau mini berwarna asli slide di kanan, lengkap dengan tombol Edit / Duplikat / Hapus.")
                Bullet("Media Library memakai dua panel: kisi berkas di kiri, keterangan + pratinjau besar + tombol hapus di kanan.")
                Bullet("Daftar semua layar pada tab \"Semua Layar\" tersusun tiga kolom saat mendatar, sehingga semua TV terlihat tanpa menggulir.")
                Bullet("Bila HP dipegang tegak atau layarnya sempit, tampilan kembali satu kolom — tidak ada tombol yang dipaksa mengecil.")
                Bullet("Setiap panel pendamping punya tombol ✕ untuk disembunyikan: ringkasan acara di Beranda, daftar template di Studio, detail berkas di Media, dan kendali lain di Remote. Pil kecil di pojok memunculkannya kembali.")
                Bullet("Rel navigasi lanskap juga punya tombol ✕ — menyisakan pegangan tipis di tepi. Pilihan panel tersembunyi diingat, jadi bila Anda menutup daftar template, ia tetap tertutup saat aplikasi dibuka lagi.")
            }
            Section("Gaya teks berjalan favorit per acara", JenisIlustrasi.RUNNING) {
                Bullet("Atur teks berjalan sampai terasa pas (warna, ukuran, kecepatan, posisi), lalu tekan \"Simpan gaya\" dan beri nama, mis. \"Kajian Jumat\".")
                Bullet("Gaya tersimpan muncul sebagai chip berwarna di bawah \"Gaya cepat\" — sekali ketuk, semua pengaturan langsung dipakai lagi.")
                Bullet("Setiap acara punya daftar sendiri (maksimal 12 gaya), jadi gaya kajian rutin tidak bercampur dengan gaya acara haul.")
                Bullet("Tekan tanda × pada chip untuk menghapus; teks berjalan yang sedang dipakai tidak ikut berubah.")
                Bullet("Gaya favorit ikut tersimpan di berkas cadangan (JSON maupun ZIP).")
                Bullet("Tombol \"Salin dari acara lain\" memindahkan satu gaya dari acara lain tanpa mengetik ulang — berguna untuk acara rutin yang gayanya sama.")
                Bullet("Tombol \"Bagikan gaya\" menyimpan gaya acara ini sebagai berkas .json kecil; penerima menekan \"Impor gaya\" untuk menggabungkannya ke acaranya (nama sama diperbarui, batas 12 tetap dijaga).")
            }
            Section("Siaran langsung: semua lapisan bisa diubah tanpa berhenti") {
                Bullet(
                    "Selama presentasi, setiap lapisan di layar (jam, daftar slide, teks berjalan, " +
                        "teks sponsor, logo, kamera, kartu info, layar darurat, layar hitam, timer) " +
                        "bisa dinyalakan atau dimatikan — slide, video, dan suara tetap berjalan."
                )
                Bullet(
                    "Tombol bantuan \"?\" di bar kontrol layar presentasi menampilkan daftar lapisan " +
                        "beserta tipsnya. Tabel di bawah ini isi yang sama, dari data yang sama."
                )
                Bullet("Rincian tiap elemen dan cara mengubahnya:")
                PanduanLive.semua.forEach { kontrol ->
                    val dari = when {
                        kontrol.diLayar && kontrol.diRemote -> "HP layar & Remote"
                        kontrol.diRemote -> "Remote"
                        else -> "HP layar"
                    }
                    Text(
                        "• ${kontrol.elemen} — $dari",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "   ${kontrol.cara}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "   ${kontrol.tips}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Bullet(
                    "Teks sponsor: buka Remote → Pengaturan layar → \"Atur\" pada baris Teks sponsor. " +
                        "Contoh siap pakai bisa langsung dipilih, lalu tekan Tampilkan; teks berjalan " +
                        "acara kembali seperti semula setelah \"Hentikan\"."
                )
                Bullet(
                    "Agar tayangan tidak tersendat: jam di layar punya pembaru sendiri, jadi " +
                        "penyorot hanya menyusun ulang teks jam sekali tiap detik — bukan seluruh layar. " +
                        "Jadwal pesan berjalan diperiksa sekali per menit."
                )
            }
            Section("Nobar & siaran dari tautan (menggantikan Anicase)", JenisIlustrasi.REMOTE) {
                Bullet(
                    "Dua jalan masuk: (1) tombol Siaran di bar kontrol layar presentasi, " +
                        "(2) Remote → Pengaturan layar → bagian \"Siaran video\"."
                )
                Bullet(
                    "Tempelkan tautan apa pun: YouTube (watch/shorts/live/youtu.be), Vidio, " +
                        "Facebook, Instagram, TikTok, Vimeo, Dailymotion, Twitch, atau berkas " +
                        "HLS .m3u8 / DASH .mpd / video .mp4. Alamat tanpa https:// tetap diterima " +
                        "(otomatis dilengkapi), sisa spasi dari salin-tempel dibuang."
                )
                Bullet(
                    "Begitu ditekan Putar, video langsung berjalan (autoplay) di atas tayangan. " +
                        "Slide, kamera, jam, dan teks berjalan tidak berhenti — jadi tidak perlu " +
                        "aplikasi tambahan seperti Anicase atau OBS."
                )
                Bullet(
                    "Dua mode: \"Penuh layar\" untuk nobar, dan \"Jendela kecil\" agar siaran " +
                        "mengintip di sudut sambil penceramah tetap tampil. Sudut jendela dibagi " +
                        "otomatis dengan jendela kamera supaya tidak bertumpuk."
                )
                Bullet(
                    "Slide juga bisa memuat tautan: Studio Slide → Media video / audio → tempel " +
                        "\"URL streaming\" lalu Pakai. Slide itu menjadi slide siaran, dan pratinjau " +
                        "di editor memakai pemutar yang sama dengan tayangan."
                )
                Bullet(
                    "Cara kerjanya: .m3u8/.mpd/.mp4 diputar langsung oleh pemutar aplikasi " +
                        "(paling mulus), sedangkan YouTube, Vidio, dan media sosial lain diputar " +
                        "lewat halaman sematan resmi platformnya di dalam aplikasi — gambar dan " +
                        "suara tetap keluar. Bila sebuah video menolak tampil, itu keputusan " +
                        "pemiliknya (penyematan dimatikan atau khusus pelanggan); cari tautan lain."
                )
                Bullet(
                    "Bila jaringan terputus, layar menampilkan alasan + tombol \"Coba lagi\" " +
                        "(bukan layar hitam tanpa penjelasan). Tombol Bisukan meredam suara siaran " +
                        "tanpa mengubah volume slide. Zoom/Meet tidak menyediakan sematan — rekam " +
                        "dulu rapatnya, atau pakai \"Tayangkan layar\" dari HP."
                )
            }
            Section("Video slide: autoplay, ketuk untuk jeda, dan alasan bila gagal", JenisIlustrasi.SLIDE) {
                Bullet(
                    "Video pada slide berjalan sendiri begitu slide tampil. Ketuk gambarnya " +
                        "sekali untuk menjeda, ketuk lagi untuk memutar — tidak perlu kontrol " +
                        "pemutar yang menutupi tayangan."
                )
                Bullet(
                    "Bila video tidak muncul, layar menyebut alasannya: format tidak didukung " +
                        "(ubah ke MP4/H.264), berkas terhapus, atau tautan jaringan bermasalah. " +
                        "Ada tombol \"Coba lagi\" — bukan layar hitam tanpa penjelasan."
                )
                Bullet(
                    "Di editor slide, gunakan tombol \"Mainkan media\" untuk memeriksa hasilnya " +
                        "sebelum acara; pratinjau memakai pemutar yang sama dengan tayangan."
                )
            }
            Section("Satu ketukan: laporan remote langsung ke pengembang", JenisIlustrasi.REMOTE) {
                Bullet(
                    "Di HP operator: buka Diagnosa kendali → \"Kirim laporan\". Isinya keadaan " +
                        "sambungan, arah data (→ perintah ke layar, ← data dari layar), sesi layar, " +
                        "dan jejak terakhir — persis yang dibutuhkan untuk menelusuri tombol yang " +
                        "tidak bekerja."
                )
                Bullet(
                    "Laporan memakai jalur lapor yang sama dengan halaman Laporkan: bila tidak ada " +
                        "internet, laporan disimpan dan dikirim otomatis saat internet kembali. " +
                        "Tidak ada data pribadi penonton yang ikut terkirim."
                )
                Bullet(
                    "Bila ingin mengirim sendiri lewat WhatsApp, tekan \"Salin\" — teksnya sama " +
                        "persis dengan yang dikirim otomatis."
                )
            }
            Section("Remote putus-nyambung & kode pairing", JenisIlustrasi.REMOTE) {
                Bullet(
                    "Kode pairing sekarang tersimpan di HP layar. Dulu kode dibuat baru setiap " +
                        "aplikasi dibuka, sehingga remote yang sudah dipasangkan tiba-tiba ditolak: " +
                        "banner menulis siap, tetapi semua tombol tidak berpengaruh."
                )
                Bullet(
                    "Layar menjawab \"masih hidup?\" setiap 3 detik, dan HP operator meminta data " +
                        "setiap 4 detik. Karena itu sambungan tidak lagi tampak putus-nyambung saat " +
                        "operator menganggur, dan data di HP operator tidak pernah basi."
                )
                Bullet(
                    "Bila tombol tidak bereaksi, banner di HP operator menyebut alasannya — belum " +
                        "tersambung, kode pairing salah, atau layar berhenti menjawab — bukan menulis " +
                        "\"layar menjawab\" tanpa bukti. Tekan tombol putar-ulang di banner untuk " +
                        "menyambung lagi."
                )
                Bullet(
                    "HP operator yang hilang atau tidak dikenal? Buka QR pairing di layar, tekan " +
                        "\"Kode baru\", lalu pindai QR itu dari HP yang masih dipakai. Kode lama " +
                        "langsung tidak berlaku."
                )
                Bullet(
                    "Syarat yang sering terlewat: kedua HP di Wi-Fi/hotspot yang sama, port 57823 " +
                        "tidak diblokir, dan izin \"akses jaringan lokal\" untuk aplikasi ini tetap " +
                        "menyala (Android 11 ke atas). Hotspot dari HP layar sendiri paling jarang gagal."
                )
            }
            Section("Bingkai siaran: banyak paket, bisa dibuat & diunggah sendiri", JenisIlustrasi.KAMERA) {
                Bullet(
                    "Buka presentasi → tekan tombol Bingkai di bar kontrol. Muncul pratinjau besar " +
                        "dengan daftar 10 paket: Emas Klasik, Zamrud Majelis, Minimal Putih, Neon Malam, " +
                        "Ramadan Kareem, Pesantren, Wedding, Seminar, Kaca Gelap, dan Merah Siaran."
                )
                Bullet(
                    "Paket bawaan sudah dicocokkan dengan tema aplikasi: tema Luxury Gold memilih Emas " +
                        "Klasik, Islamic Emerald memilih Zamrud Majelis, Modern Minimal memilih Minimal " +
                        "Putih. Jadi bingkai tidak pernah terasa \"beda gaya\" dengan aplikasinya."
                )
                Bullet(
                    "Pilih satu paket, tekan \"Pakai bingkai ini\" — jendela kamera penceramah langsung " +
                        "berganti bingkai, tanpa memutus siaran kamera."
                )
                Bullet(
                    "Membuat sendiri: isi Nama bingkai (maks. 24 huruf), pilih warna aksen dari palet " +
                        "(atau ketik kode warna sendiri, mis. #FFC24B), pilih gaya tepi (garis penuh, " +
                        "sudut penjuru, garis ganda, pita atas) dan gaya pelat nama (kapsul, pita miring, " +
                        "palang penuh). Geser Sudut (0–40) dan Ketebalan (1–6), lalu isi penanda sudut " +
                        "bila perlu — kosongkan bila tidak ingin tulisan LIVE."
                )
                Bullet(
                    "Mengunggah gambar: tekan \"Unggah gambar bingkai\". Berkas harus PNG, JPG, atau " +
                        "WEBP dengan ukuran maksimal 3 MB; gunakan gambar berpola transparan (PNG) agar " +
                        "gambar kamera tetap terlihat di tengahnya."
                )
                Bullet(
                    "Batas 12 bingkai buatan sendiri per perangkat. Bila penuh, hapus satu lewat ikon " +
                        "tempat sampah pada daftar \"Bingkai saya\". Bingkai buatan Anda tetap ada setelah " +
                        "aplikasi ditutup, dan gambarnya disalin ke penyimpanan aplikasi supaya tidak " +
                        "hilang saat berkas asli dipindah."
                )
                Bullet(
                    "Saat live, bingkai bisa diganti dari Remote juga: Pengaturan layar → bagian " +
                        "\"Bingkai\" (empat paket tercepat) dan baris \"Pelat nama\" untuk mengganti nama " +
                        "penceramah. Perubahan sampai ke TV dalam hitungan milidetik."
                )
            }
            Section("Latar & ornamen sesuai kategori acara", JenisIlustrasi.SLIDE) {
                Bullet(
                    "Setiap template punya latar sendiri, jadi tidak ada dua acara yang " +
                        "tampil sama persis. Latarnya juga menentukan ornamen yang bergerak " +
                        "di belakang tulisan."
                )
                Bullet(
                    "Ramadhan: lentera bergoyang, ketupat, bulan sabit, dan bintang berkelip. " +
                        "Maulid: kaligrafi \"Muhammad\" bercahaya dengan ornamen islami. Isra Mikraj: " +
                        "kubah & menara masjid dengan berkas cahaya naik. Pesantren: kubah, " +
                        "tumpukan kitab, dan pagar bambu. Kajian: bintang delapan berputar."
                )
                Bullet(
                    "Mau latar lain? Buka editor slide → tab Tampilan → kartu \"Latar & ornamen\". " +
                        "Pilih kategorinya, lalu ketuk latar yang diinginkan — warna latar, aksen, " +
                        "dan warna tulisan ikut disesuaikan agar tetap terbaca."
                )
                Bullet(
                    "Ornamen juga muncul di teks berjalan (lambang kecil berdenyut di ujung " +
                        "kanan banner) dan otomatis mengikuti warna banner, jadi tidak perlu " +
                        "disetel terpisah."
                )
                Bullet(
                    "Semua ornamen digambar langsung oleh aplikasi: tanpa unduhan, tanpa " +
                        "internet, dan tidak membuat tayangan tersendat saat live."
                )
                HiddenInfo(
                    explanation = "Ornamen sengaja dibuat redup (alpha 5–22 %) dan dijauhkan " +
                        "dari bagian tengah layar supaya tulisan tetap terbaca dari jauh.",
                    examples = listOf(
                        "Bila ruangan sangat terang, pilih latar gelap (mis. Zamrud Kajian) agar aksen emas lebih tegas.",
                        "Untuk siaran live, pilih kategori Siaran agar ornamennya paling ringan.",
                        "Pratinjau kecil di daftar slide tidak dianimasikan supaya daftar tetap mulus; di layar presentasi tetap bergerak."
                    )
                )
            }
            Section("Kalau tombol remote terasa tidak bekerja", JenisIlustrasi.REMOTE) {
                Bullet("Lihat banner di bawah tab layar: hijau = siap dikendalikan, kuning = masih menyambung, merah = belum tersambung.")
                Bullet("Setiap tombol yang ditekan memberi bukti: nama perintah + waktu jawaban layar (mis. \"Slide berikutnya ✓ 24 ms\").")
                Bullet("Bila tertulis \"belum dijawab layar\", tekan tombol ⓘ di banner untuk membuka Diagnosa kendali lalu \"Salin diagnosa\".")
                Bullet("Layar presentasi juga menampilkan pemberitahuan kecil di atas (mis. \"Budi: Slide berikutnya\"), jadi Anda tahu perintahnya sampai.")
                Bullet("Kode pairing berganti setiap tayangan dibuka — salin kode terbaru dari layar bila sambungan ditolak.")
            }
            Section("Tampil tanpa proyektor — cukup 3 HP", JenisIlustrasi.KAMERA) {
                Bullet("HP 1 sebagai LAYAR: buka acara → Tayangkan. Putar HP ke mendatar (lanskap) dan naikkan kecerahan. Seluruh slide tampil di HP itu.")
                Bullet("HP 2 sebagai REMOTE: Remote → pindai QR di HP 1 (atau tekan Cari otomatis). Semua tombol slide, timer, dan efek dikendalikan dari sini.")
                Bullet("HP 3 sebagai KAMERA: dari remote, ketuk ikon kamera → kirim gambar ke layar HP 1 (jendela penceramah).")
                Bullet("Semua HP cukup satu Wi-Fi yang sama — tanpa internet, tanpa TV.")
                HiddenInfo(
                    explanation = "Cara ini juga dipakai untuk gladi bersih: semua yang akan tampil di proyektor dapat diperiksa dulu di layar HP.",
                    examples = listOf(
                        "Kajian kecil: HP 1 ditopang di meja, HP 2 di tangan penceramah.",
                        "Uji sebelum acara: matikan data seluler, pastikan remote tetap tersambung.",
                        "Jika ingin melihat slide di HP operator juga: remote menampilkan pratinjau mini slide aktif."
                    )
                )
            }
            Section("Panduan bergambar — semua cara koneksi", JenisIlustrasi.REMOTE) {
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
                    ConnectionGuideCard(ConnectionKind.CAMERA_PHONE2)
                    ConnectionGuideCard(ConnectionKind.MULTI_LAYAR)
                    ConnectionGuideCard(ConnectionKind.MULTI_KAMERA)
                    ConnectionGuideCard(ConnectionKind.VOTING_PENONTON)
                }
                HiddenInfo(
                    explanation = "Semua koneksi di atas memakai Wi-Fi/kabel lokal. Aplikasi tidak " +
                        "mengirim siaran sendiri; ia menyiapkan tampilan yang ditangkap TV, proyektor, " +
                        "atau OBS.",
                    examples = listOf(
                        "Masjid dengan TV HDMI: cukup satu kabel, tanpa internet.",
                        "Aula dengan proyektor + laptop OBS: pilih tampilan overlay siaran.",
                        "HP operator di belakang: sambungkan lewat Remote (QR) di Wi-Fi yang sama."
                    )
                )
            }
            Section("HP 1 & HP 2 — siapa memegang apa") {
                Bullet("HP 1 = perangkat LAYAR. Dipasang ke TV/proyektor (HDMI, cast, atau TV Android). " +
                    "HP inilah yang membuka acara lalu menekan \"Tayangkan\"; aplikasinya menampilkan slide ke layar besar.")
                Bullet("HP 2 = perangkat OPERATOR. Tidak perlu tersambung ke TV. Buka menu Remote, " +
                    "pindai QR yang tampil di HP 1 (atau pilih nama perangkat di daftar), masukkan kode 6 digit.")
                Bullet("Keduanya cukup di Wi-Fi/hotspot yang sama; tanpa internet. HP 2 bisa lebih dari satu " +
                    "(mis. satu untuk slide, satu untuk undian).")
                Bullet("Kalau TV hanya punya HDMI dan bukan Android: HP 1 tetap jadi sumber gambar lewat kabel/" +
                    "cast; HP 2 mengendalikan HP 1 dari jauh.")
                HiddenInfo(
                    title = "Info & contoh pembagian tugas",
                    explanation = "Aturan mudahnya: yang menempel ke layar = HP 1, yang dipegang panitia = HP 2. " +
                        "Semua tombol di HP 2 hanya mengirim perintah ke HP 1; isi acara tetap tersimpan di HP 1.",
                    examples = listOf(
                        "Masjid: HP 1 (Android) dirakit ke TV lewat HDMI, operator duduk di belakang dengan HP 2.",
                        "Aula: HP 1 tersambung ke proyektor + laptop OBS (mode overlay), HP 2 memindah slide.",
                        "Acara besar: HP 1 di panggung, dua HP 2 — satu untuk slide, satu untuk undian/voting.",
                        "Darurat: HP 2 menekan tombol darurat, layar TV langsung menampilkan pesan."
                    )
                )
            }
            Section("Jam & waktu: cukup ketuk, tanpa mengetik") {
                Bullet("Semua isian jam sekarang berupa tombol: ketuk kolom jam → pilih angka " +
                    "jam (00–23) → pilih menit (kelipatan 5) → Simpan.")
                Bullet("Tombol bantu: Sekarang (jam HP saat ini), +15 menit, dan Kosongkan.")
                Bullet("Dipakai di form agenda, jadwal teks berjalan, dan pemilih jam acara — " +
                    "tidak ada lagi isian \"HH:mm\" yang harus diketik.")
                Bullet("Durasi agenda juga punya tombol cepat 10/15/20/30/45/60/90/120 menit.")
                HiddenInfo(
                    title = "Info & contoh",
                    explanation = "Pemilih jam dibuat besar agar nyaman ditekan ibu jari dan " +
                        "tidak mungkin salah format.",
                    examples = listOf(
                        "Agenda Kajian: ketuk jam → 16 → 30 → Simpan (16:30).",
                        "Teks berjalan hanya siang: Aktif mulai 11:00, Sampai 13:00.",
                        "Acara molor 15 menit: buka jam, ketuk +15 menit, Simpan."
                    )
                )
            }
            Section("Remote cerdas: banyak layar & banyak kamera") {
                Bullet("Remote baru memakai satu layar penuh HP: tab layar di atas, panel kendali " +
                    "di tengah, bilah status di bawah — tidak perlu menggulir untuk fungsi utama.")
                Bullet("Banyak layar: ketuk + di samping tab → isi nama & alamat tiap layar. Tab " +
                    "\"Semua Layar\" menampilkan matriks semua layar beserta statusnya.")
                Bullet("Kendali per layar: ketuk kartu layar → panel Daya & Sumber Input, Navigasi, " +
                    "Kontrol Live & Audio, dan Fungsi Cepat khusus layar itu.")
                Bullet("Banyak kamera: ikon kamera di kepala remote → Tambah kamera (depan/belakang), " +
                    "pilih mana yang dikirim, atur letak jendela (4 sudut) dan ukurannya (S/M/L).")
                Bullet("Warna indikator selalu sama artinya: cyan = aktif/sehat, merah = daya padam & " +
                    "LIVE, hijau = kamera, amber = pengaturan/timer, ungu = permainan & voting.")
                Bullet("Kamera: pilih mutu Hemat Wi-Fi / Normal / Tajam dan sakelar Cermin untuk " +
                    "mode selfie.")
                Bullet("Bila kode pairing salah, kartu layar menampilkan KODE SALAH (merah) dan " +
                    "tombol ⚙ membuka isian kode untuk diperbaiki.")
                HiddenInfo(
                    title = "Info & contoh",
                    explanation = "Semua layar dan kamera bekerja di Wi-Fi lokal yang sama tanpa " +
                        "internet. Remote hanya menyimpan daftar layar di HP operator.",
                    examples = listOf(
                        "Masjid besar: Layar 1 proyektor utama, Layar 2 TV selasar, Layar 3 ruang panitia.",
                        "Undangan ustadz dari luar kota: kamera HP panitia tampil di proyektor utama.",
                        "Acara game show: matriks dipakai memantau layar skor dan layar soal sekaligus.",
                        "Wi-Fi lemah: kirim kamera dari HP yang paling dekat dengan router."
                    )
                )
            }
            Section("Kamera HP 2 tampil di layar TV") {
                Bullet("HP 1 tetap yang menempel ke TV dan menayangkan slide.")
                Bullet("Di HP 2: Remote → sambungkan → ketuk ikon kamera di kepala remote → pilih " +
                    "kamera → Kirim.")
                Bullet("Gambar kamera muncul sebagai jendela kecil di TV; bisa dipadukan dengan kartu " +
                    "info/iklan dan slide tetap berjalan.")
                Bullet("Matikan sakelar untuk menghentikan; bila sambungan putus, jendela kamera " +
                    "menutup sendiri.")
                HiddenInfo(
                    title = "Info & contoh",
                    explanation = "Kamera dikirim lewat sambungan Remote yang sudah ada (Wi-Fi lokal), " +
                        "dengan ukuran gambar kecil agar tidak membebani jaringan. Tidak ada internet " +
                        "dan tidak ada data yang dikirim ke luar.",
                    examples = listOf(
                        "Menyorot penceramah dari dekat saat slide tetap tampil.",
                        "Menampilkan suasana jamaah di aula lain.",
                        "Menunjukkan kitab/halaman yang sedang dibahas.",
                        "Perlu gambar lebih tajam? Dekatkan HP 2 ke objek — ukuran gambar dibatasi 480 px."
                    )
                )
            }
            Section("Info/iklan saat acara tetap berjalan") {
                Bullet("Buka Info/iklan (ikon pengeras suara di bilah kendali HP 1, atau panel \"Info/iklan di layar\" " +
                    "di HP 2).")
                Bullet("Tulis pengumuman singkat → pilih posisi (bawah/atas/kiri atas/kanan atas) → Tampilkan. " +
                    "Slide, video, timer, dan teks berjalan TETAP jalan.")
                Bullet("Bisa hilang sendiri (10/30 detik) atau disembunyikan manual kapan saja.")
                Bullet("Judul slide yang sedang tampil juga bisa disunting langsung dari dialog itu — " +
                    "perubahan langsung terlihat di layar tanpa menghentikan acara.")
                HiddenInfo(
                    title = "Info & contoh pemakaian",
                    explanation = "Kartu ini kecil dan tidak menutup seluruh layar, jadi jamaah tetap melihat " +
                        "slide/penceramah sementara informasi penting muncul di atasnya.",
                    examples = listOf(
                        "\"INFAQ & DONASI — transfer ke rekening panitia\" selama ceramah.",
                        "\"KAJIAN BERIKUTNYA — Sabtu 20.00, Masjid Al-Hikmah\" di akhir acara.",
                        "\"Mohon matikan nada dering\" saat pembacaan ayat.",
                        "\"Rekaman tersedia di YouTube Tanwir Studio\" setelah acara selesai."
                    )
                )
            }
            Section("Saat acara berjalan") {
                Bullet("Ketuk layar untuk memunculkan bilah kendali: slide berikutnya/sebelumnya, timer, layar hitam, pesan darurat.")
                Bullet("Mode Ikuti agenda: slide otomatis mengikuti agenda yang sedang aktif.")
                Bullet("Teks berjalan multi-pesan dapat diatur per acara (arah, kecepatan, warna, jadwal).")
                Bullet("Remote operator (HP kedua) bisa memindah slide, memutar undian, menambah suara, dan mengubah skor.")
            }
            Section("Pesan darurat — untuk pengumuman mendesak") {
                Bullet("Tombol peringatan di bilah kendali menutup slide sejenak dan menampilkan satu pesan besar di layar TV.")
                Bullet("Video/audio slide dijeda selama pesan tampil; timer tetap berjalan.")
                Bullet("Tekan tombol darurat lagi (atau 'Tutup') untuk kembali ke slide semula.")
                HiddenInfo(
                    title = "Info & contoh pesan darurat",
                    explanation = "Gunakan hanya untuk hal yang harus dilihat jamaah saat itu juga. " +
                        "Tulis singkat (2–3 baris) karena ditampilkan dalam huruf besar dan dibaca dari jauh.",
                    examples = listOf(
                        "\"Mohon tenang, acara dimulai 10 menit lagi\"",
                        "\"Sholat berjamaah segera dimulai\"",
                        "\"Ada barang tertinggal di ruang wudhu\"",
                        "\"Mohon pindah ke tenda karena hujan\"",
                        "\"Kendaraan yang menghalangi jalan mohon dipindahkan\""
                    )
                )
            }
            Section("Undian, voting & papan skor") {
                Bullet("Slide Undian: isi daftar peserta (satu per baris), lalu Putar; pemenang tampil besar dan tersimpan.")
                Bullet("Slide Voting: isi pilihan (A, B, C…); tambah suara dari panel operator atau remote; tombol Reset memulai sesi baru.")
                Bullet("Slide Papan Skor: tombol −/+ untuk mengubah skor tiap tim.")
                Bullet("Tombol Ulangi memutar roda lagi untuk pemenang baru.")
                HiddenInfo(
                    explanation = "Semua hasil permainan dicatat otomatis bersama pelakunya, sehingga " +
                        "rekap bisa dipertanggungjawabkan tanpa catatan manual.",
                    examples = listOf(
                        "Undian doorprize: peserta 20 nama, putar 3 kali, tiap pemenang tersimpan.",
                        "Voting tema kajian: penonton memindai QR di slide, hasil langsung berupa persen.",
                        "Cerdas cermat: dua tim, skor diubah dari HP operator di belakang."
                    )
                )
            }
            Section("Voting penonton dari HP (Wi-Fi lokal)") {
                Bullet("Buka slide Voting → panel operator → tombol QR penonton.")
                Bullet("Penonton memindai QR atau mengetik alamat yang tampil di browser (mis. http://192.168.1.5:8081).")
                Bullet("Tidak perlu aplikasi tambahan dan tidak memakai internet — cukup Wi-Fi yang sama.")
                Bullet("Satu perangkat satu suara; Reset suara mengosongkan hitungan sekaligus izin memilih lagi.")
                Bullet("Bila halaman tidak terbuka: pastikan Wi-Fi sama, jaringan tidak mengisolasi antar-perangkat, dan port tidak bentrok (bisa diganti di Pengaturan → Jaringan & voting).")
            }
            Section("Ringkasan & rekap acara") {
                Bullet("Ikon grafik di bilah kendali membuka Ringkasan acara: durasi tayang, jumlah slide, statistik partisipasi.")
                Bullet("Tombol Ekspor CSV menyimpan rekap untuk panitia; Bagikan ringkasan mengirim teks ringkas ke WhatsApp dan sejenisnya.")
                Bullet("Bila rekap belum diekspor, tombol keluar berubah menjadi 'Keluar tanpa ekspor' sebagai pengingat.")
                Bullet("Mode Latihan (ikon topi) membuat hasil hanya di memori — untuk gladi bersih; ketuk lencana untuk menyelesaikan latihan.")
                HiddenInfo(
                    explanation = "Rekap mencatat hasil akhir sekaligus jejak aksi (siapa memutar roda, " +
                        "menambah suara, atau mengubah skor) beserta waktunya.",
                    examples = listOf(
                        "Laporan panitia: buka di Excel/Sheets, kolom Waktu & Operator menjawab pertanyaan 'siapa yang memutar?'.",
                        "Evaluasi acara: lihat porsi suara dari HP penonton untuk mengukur partisipasi.",
                        "Arsip: simpan CSV bersama cadangan acara."
                    )
                )
            }
            Section("Tampilan & tema") {
                Bullet("Tema bawaan Soft Tactile 3D: tombol timbul, sudut membulat, warna ivory–emerald–emas.")
                Bullet("Ganti tema & warna di Pengaturan → Tampilan; atur sudut dan kedalaman tombol di Studio Tema.")
                Bullet("Mode terang/gelap mengikuti sistem atau bisa dipaksa — berguna saat ruangan redup.")
                HiddenInfo(
                    title = "Info & contoh tema",
                    explanation = "Tema memengaruhi seluruh tampilan aplikasi, sedangkan setiap slide " +
                        "punya warna sendiri. Untuk acara malam, mode gelap lebih nyaman dilihat.",
                    examples = listOf(
                        "Kajian pagi: mode terang, aksen emerald.",
                        "Acara malam/tarawih: mode gelap agar layar tidak menyilaukan.",
                        "Identitas organisasi: atur warna aksen brand agar seragam dengan spanduk."
                    )
                )
            }
            Section("Media & penyimpanan") {
                Bullet("Impor gambar, video, audio, dan font Arab dari menu Media; berkas disimpan di dalam HP sehingga tetap offline.")
                Bullet("Batas impor mengikuti ruang kosong HP (bukan angka tetap) — ruang cadangan sistem selalu dijaga.")
                Bullet("Gunakan Hapus Media Tidak Terpakai untuk membebaskan ruang; berkas yang masih dipakai slide dilindungi.")
                Bullet("Bila berkas media hilang/dipindah di luar aplikasi, slide tetap tampil dengan latar saja — tidak error.")
            }
            Section("Cadangan & pemulihan") {
                Bullet("Ekspor cadangan JSON (ringan, tanpa media) atau ZIP (JSON + seluruh media) di Pengaturan.")
                Bullet("Aktifkan Cadangan Otomatis Harian agar salinan terbaru selalu tersedia.")
                Bullet("Pemulihan bersifat atomik: gagal di tengah proses tidak merusak data yang ada.")
                HiddenInfo(
                    explanation = "Cadangan berguna saat berganti HP atau sebelum mengubah banyak slide. " +
                        "Berkas cadangan bisa disimpan di kartu SD, Google Drive, atau dikirim ke diri sendiri.",
                    examples = listOf(
                        "Ganti HP operator: ekspor ZIP di HP lama, impor di HP baru.",
                        "Sebelum eksperimen tema baru: buat cadangan JSON dulu.",
                        "Acara tahunan: simpan ZIP per tahun sebagai arsip."
                    )
                )
            }
            Section("Pemasangan & pembaruan aplikasi") {
                Bullet("Pasang berkas .apk dari penyimpanan/WhatsApp; bila diminta, izinkan 'Instal dari sumber tidak dikenal'.")
                Bullet("Bila muncul 'aplikasi tidak terpasang', hapus versi lama lebih dulu lalu pasang lagi.")
                Bullet("Bila Play Protect bertanya, pilih 'Instal saja/Tetap instal'.")
                Bullet("Sediakan ruang kosong ±300 MB dan jangan matikan layar saat pemasangan berlangsung.")
                Bullet("Versi terpasang bisa dilihat di Pengaturan → Tentang (versi, kode, jenis build).")
            }
            Section("Bila ada masalah") {
                Bullet("Buka Pengaturan → Laporkan masalah (halaman khusus): pilih jenis masalah, tulis " +
                    "1–3 kalimat, lalu Kirim. Tidak perlu mengisi pengaturan teknis apa pun.")
                Bullet("Aplikasi berhenti mendadak: buka lagi — Beranda menampilkan kartu pemulihan dan catatan kerusakan tersimpan offline.")
                Bullet("Kirim laporan: Pengaturan → bagian 'Laporan bug', lalu 'Laporkan bug / fitur tidak berfungsi' (butuh internet).")
                Bullet("Laporan hanya berisi teks masalah + versi aplikasi + model perangkat; data acara, nama jamaah, dan media tidak dikirim.")
                HiddenInfo(
                    explanation = "Sebelum mengirim laporan, catat layar dan langkah yang Anda lakukan. " +
                        "Semakin jelas langkahnya, semakin cepat masalahnya diperbaiki.",
                    examples = listOf(
                        "\"Buka acara → Tayangkan → tekan Undian → aplikasi menutup\".",
                        "\"Remote tidak menemukan layar walau Wi-Fi sama\".",
                        "\"Media video tidak bersuara setelah pindah slide\"."
                    )
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "${Brand.ABOUT_LINE} · ${Brand.CATEGORY}. ${Brand.TAGLINE} " +
                    "Semua data tersimpan lokal di HP; tidak ada data yang dikirim ke internet.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Section(
    title: String,
    ilustrasi: JenisIlustrasi? = null,
    content: @Composable () -> Unit
) {
    // Iterasi 97: tiap bagian dibungkus kartu beraksen. Dulu semuanya teks
    // mengalir tanpa pemisah, sehingga halaman panduan terasa seperti satu
    // dinding tulisan dan sulit dicari saat acara berjalan.
    val lanskap = lanskapSekarang()
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .width(4.dp)
                    .heightIn(min = 48.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
            Column(Modifier.padding(start = 10.dp, top = 10.dp, end = 12.dp, bottom = 12.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (ilustrasi != null) {
                    Spacer(Modifier.height(8.dp))
                    IlustrasiPanduan(jenis = ilustrasi, tinggi = if (lanskap) 104.dp else 140.dp)
                }
                Spacer(Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun Bullet(text: String) {
    // Iterasi 97: teks butir memakai sisa lebar (`weight(1f)`). Tanpa itu, Row
    // mengukur teks dengan lebar penuh sehingga kalimat panjang bisa melewati
    // tepi kartu dan terpotong di layar sempit.
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text("•  ", style = MaterialTheme.typography.bodyMedium)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}
