package com.tanwir.studio.domain

/**
 * Daftar elemen yang tampil di layar **saat siaran langsung** dan di mana saja
 * elemen itu bisa dikendalikan (Iterasi 80).
 *
 * Kenapa ini ada sebagai data, bukan hanya teks di panduan:
 *  - pengguna bertanya "apakah semua elemen bisa diganti/dihapus saat live?";
 *    daftar ini menjawabnya satu per satu;
 *  - uji unit memastikan **tidak ada** elemen wajib yang hanya bisa diubah dari
 *    HP penyorot (artinya operator di HP kedua tidak bisa mengubahnya);
 *  - panduan pengguna dan tombol bantuan "?" di layar presentasi membaca daftar
 *    yang sama, jadi dokumentasi tidak pernah tertinggal dari kode.
 */
data class KontrolLive(
    /** Nama elemen seperti yang dikenali pengguna. */
    val elemen: String,
    /** Bisa diubah dari HP yang menayangkan (bar kontrol layar presentasi). */
    val diLayar: Boolean,
    /** Bisa diubah dari HP operator lewat Remote. */
    val diRemote: Boolean,
    /** Harus bisa dikendalikan dari remote (elemen panggung yang sering berubah). */
    val wajibRemote: Boolean,
    /** Cara singkat mengubahnya. */
    val cara: String,
    /** Keterangan tersembunyi: kapan dipakai dan apa efeknya. */
    val tips: String
)

object PanduanLive {

    val semua: List<KontrolLive> = listOf(
        KontrolLive(
            elemen = "Slide berikutnya / sebelumnya",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: tombol ← →  ·  Layar: tombol panah di bar kontrol",
            tips = "Perpindahan slide tidak menghentikan video atau musik yang sedang diputar."
        ),
        KontrolLive(
            elemen = "Lompat ke slide tertentu",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: daftar slide (filmstrip) → ketuk nomor",
            tips = "Dipakai saat jamaah bertanya dan penceramah ingin kembali ke slide tertentu."
        ),
        KontrolLive(
            elemen = "Teks berjalan",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → pil \"Teks jalan\"  ·  Layar: tombol Teks berjalan",
            tips = "Arah dan gaya teks diatur di tab Teks Berjalan pada acara; remote hanya " +
                "menyalakan atau mematikannya agar tidak salah ketuk saat live."
        ),
        KontrolLive(
            elemen = "Teks sponsor",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: lembar Sponsor → pilih contoh atau tulis sendiri → Tampilkan",
            tips = "Teks sponsor tampil dengan gaya Sponsor Emas (label SPONSOR) dan menggantikan " +
                "pesan berjalan lain sampai dihentikan. Tidak mengubah daftar pesan acara."
        ),
        KontrolLive(
            elemen = "Jam & tanggal di layar",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → pil \"Jam\"  ·  Layar: tombol jam",
            tips = "Kartu jam memuat tanggal Masehi dan Hijriah; matikan bila slide sudah memuat " +
                "waktu sendiri."
        ),
        KontrolLive(
            elemen = "Daftar slide (filmstrip)",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → pil \"Daftar slide\"",
            tips = "Hanya terlihat di HP penyorot; mematikannya membuat layar TV lebih bersih."
        ),
        KontrolLive(
            elemen = "Logo / Brand Kit",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → pil \"Logo\"  ·  Layar: tombol Brand Kit",
            tips = "Matikan bila logo sudah ada di backdrop panggung agar tidak dobel."
        ),
        KontrolLive(
            elemen = "Kamera penceramah (jendela di layar)",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: pil kamera layar / lembar Kamera  ·  Layar: tombol kamera",
            tips = "Sudut, ukuran (Kecil/Sedang/Besar/Setengah layar/Penuh layar), dan cermin " +
                "jendela bisa diubah dari remote tanpa menyentuh HP yang menayangkan. Dua " +
                "jendela kamera dapat tampil bersamaan bila ukurannya Kecil/Sedang/Besar."
        ),
        KontrolLive(
            elemen = "Bingkai siaran kamera",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Layar: tombol Bingkai di bar kontrol  ·  Remote: Pengaturan layar → pil bingkai",
            tips = "Sepuluh paket siap pakai (Emas Klasik, Zamrud Majelis, Minimal Putih, Neon Malam, " +
                "Ramadan Kareem, Pesantren, Wedding, Seminar, Kaca Gelap, Merah Siaran) dan paket " +
                "buatan Anda sendiri. Bingkai bisa diganti saat live tanpa menghentikan acara."
        ),
        KontrolLive(
            elemen = "Siaran video dari tautan (nobar)",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → Siaran video → tempel tautan → Putar  ·  " +
                "Layar: tombol Siaran di bar kontrol",
            tips = "Autoplay: video langsung berjalan tanpa mengubah slide. Mode Penuh untuk " +
                "nobar, mode Jendela untuk siaran kecil di sudut. YouTube, Vidio, Facebook, " +
                "Instagram, TikTok, Vimeo, Dailymotion, dan Twitch diputar lewat pemutar resmi " +
                "platformnya; .m3u8/.mpd/.mp4 diputar langsung. Zoom/Meet tidak menyediakan " +
                "sematan — rekam dulu lalu tempel berkasnya, atau pakai tayangan layar."
        ),
        KontrolLive(
            elemen = "Pemutar video pada slide",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Kontrol Live → pil \"Video\"  ·  Layar: ketuk gambar video",
            tips = "Video slide langsung berjalan (autoplay) begitu slide tampil; ketuk " +
                "gambarnya — atau pil Video di remote — untuk jeda atau putar lagi. Bila " +
                "formatnya tidak didukung HP, layar menyebut alasannya + tombol Coba lagi, " +
                "bukan layar hitam bisu."
        ),
        KontrolLive(
            elemen = "Pelat nama penceramah",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → baris Pelat nama → \"Atur\" → tulis nama & keterangan",
            tips = "Kosongkan nama (tombol \"Ikuti agenda\") untuk kembali memakai nama penceramah " +
                "dari agenda acara. Berguna saat pembicara berganti di tengah sesi."
        ),
        KontrolLive(
            elemen = "Kamera HP operator (siaran pembicara)",
            diLayar = false, diRemote = true, wajibRemote = true,
            cara = "Remote: lembar Kamera → pilih kamera → Kirim ke layar",
            tips = "HP kedua menjadi kamera nirkabel; gambar dikirim lewat Wi-Fi lokal tanpa internet."
        ),
        KontrolLive(
            elemen = "Kartu info / iklan",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: lembar Info & iklan  ·  Layar: tombol Info",
            tips = "Muncul di atas tayangan tanpa menghentikan acara — cocok untuk info donasi " +
                "atau jadwal kajian berikutnya."
        ),
        KontrolLive(
            elemen = "Layar darurat",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: lembar Darurat  ·  Layar: tombol Mode darurat",
            tips = "Menutup seluruh layar dengan pesan besar (mis. \"Mohon tenang\"). Satu ketukan " +
                "lagi mengembalikan tayangan seperti semula."
        ),
        KontrolLive(
            elemen = "Layar hitam",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: pil Layar hitam  ·  Layar: tombol Layar hitam",
            tips = "Untuk jeda (adzan/ishoma) — suara tetap bisa dikendalikan terpisah."
        ),
        KontrolLive(
            elemen = "Volume & bisu",
            diLayar = false, diRemote = true, wajibRemote = true,
            cara = "Remote: penggeser volume + tombol bisu",
            tips = "Berguna saat video slide terlalu keras dan penceramah sedang berbicara."
        ),
        KontrolLive(
            elemen = "Timer pemateri",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Pengaturan layar → Mulai/Jeda/Reset",
            tips = "Menampilkan sisa waktu bicara; berguna agar sesi tidak melewati jadwal."
        ),
        KontrolLive(
            elemen = "Skor, roda undian, dan voting",
            diLayar = false, diRemote = true, wajibRemote = true,
            cara = "Remote: lembar Permainan",
            tips = "Penonton ikut lewat alamat voting yang tampil di layar (Wi-Fi yang sama)."
        ),
        KontrolLive(
            elemen = "Ikuti agenda (tautan slide otomatis)",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Kontrol Live → pil \"Agenda\"  ·  Layar: tombol Ikuti agenda",
            tips = "Bila menyala, slide berpindah sendiri mengikuti jadwal acara. Dimatikan " +
                "saat penceramah ingin bebas memilih slide; bisa dinyalakan lagi dari remote."
        ),
        KontrolLive(
            elemen = "Mode latihan",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: Kontrol Live → pil \"Latihan\"  ·  Layar: tombol Latihan",
            tips = "Layar berlatih seperti acara sungguhan, tetapi perubahan skor, voting, dan " +
                "rekap tidak disimpan. Berguna untuk gladi bersih tanpa mengotori data acara."
        ),
        KontrolLive(
            elemen = "Keluar dari presentasi",
            diLayar = true, diRemote = true, wajibRemote = true,
            cara = "Remote: lembar Keluar  ·  Layar: tombol Ringkasan acara",
            tips = "Keluar lewat ringkasan agar rekap acara tersimpan lebih dulu."
        ),
        KontrolLive(
            elemen = "Kode pairing remote",
            diLayar = true, diRemote = false, wajibRemote = false,
            cara = "Layar: tombol QR pairing → \"Kode baru\"",
            tips = "Kode disimpan per HP layar dan tidak berganti sendiri; ganti hanya bila ada HP " +
                "operator yang hilang. Remote lama harus memindai QR/kode baru, dan banner remote " +
                "menyebut \"Kode pairing salah\" bila masih memakai kode lama."
        )
    )

    /** Elemen yang seharusnya bisa diubah dari remote tetapi belum bisa. */
    fun belumAdaDiRemote(): List<KontrolLive> =
        semua.filter { it.wajibRemote && !it.diRemote }

    /** Yang bisa diubah dari HP operator — untuk ringkasan di panduan. */
    val dariRemote: List<KontrolLive> get() = semua.filter { it.diRemote }

    /** Yang bisa diubah dari HP penyorot. */
    val dariLayar: List<KontrolLive> get() = semua.filter { it.diLayar }

    /**
     * Tips cepat yang ditampilkan pada tombol bantuan "?" di layar presentasi —
     * sengaja singkat supaya tidak menutupi tayangan.
     */
    val tipsLayar: List<String> = listOf(
        "Ketuk layar sekali untuk memunculkan/menyembunyikan bar kontrol; tayangan tetap jalan.",
        "Semua lapisan (jam, logo, teks berjalan, kamera, info) bisa dimatikan satu per satu " +
            "tanpa menghentikan acara.",
        "Gunakan Remote di HP kedua agar panitia bisa mengubah lapisan tanpa mendekati proyektor.",
        "Tombol ? ini menyimpan daftar lengkap; panduan tertulis ada di Atur → Panduan."
    )
}
