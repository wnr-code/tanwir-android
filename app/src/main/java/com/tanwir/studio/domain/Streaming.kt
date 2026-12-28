package com.tanwir.studio.domain

/**
 * Streaming video dari tautan (URL) — Iterasi 82.
 *
 * Permintaan pengguna: "tambahkan fitur untuk streaming video dengan menempelkan
 * URL, autoplay, multi fungsi — harus bisa menggantikan Anicase, bisa buat nobar."
 *
 * Semua aturan di berkas ini murni Kotlin supaya bisa diuji di JVM:
 *  - jenis tautan yang dikenali (HLS, DASH, berkas video, RTSP, YouTube),
 *  - perapian tautan yang ditempel pengguna (spasi, tanpa http, dsb.),
 *  - pesan galat & petunjuk berbahasa manusia,
 *  - mode tampil (penuh layar untuk nobar, atau jendela kecil sambil presentasi).
 *
 * Sejak Iterasi 90 fitur ini **multi sumber**: HLS/DASH/berkas diputar langsung
 * oleh ExoPlayer, sedangkan YouTube, Vidio, Facebook, Instagram, TikTok, Vimeo,
 * Dailymotion, dan Twitch diputar lewat **halaman sematan resmi** platformnya
 * (WebView) — cara yang mereka izinkan, jadi tidak melanggar aturan layanan.
 * Yang tetap ditolak dengan penjelasan jujur: kamera RTSP/RTMP dan platform
 * tanpa sematan (Zoom/Meet) — beserta jalan keluarnya.
 */
object JenisStream {
    const val HLS = "HLS"
    const val DASH = "DASH"
    const val BERKAS = "BERKAS"
    const val YOUTUBE = "YOUTUBE"
    const val FACEBOOK = "FACEBOOK"
    const val INSTAGRAM = "INSTAGRAM"
    const val TIKTOK = "TIKTOK"
    const val VIMEO = "VIMEO"
    const val DAILYMOTION = "DAILYMOTION"
    const val TWITCH = "TWITCH"
    const val VIDIO = "VIDIO"
    const val RTSP = "RTSP"
    const val SOSIAL = "SOSIAL"
    const val LAIN = "LAIN"

    val semua = listOf(
        HLS, DASH, BERKAS, YOUTUBE, FACEBOOK, INSTAGRAM, TIKTOK, VIMEO,
        DAILYMOTION, TWITCH, VIDIO, RTSP, SOSIAL, LAIN
    )

    /**
     * Jenis yang diputar **di dalam aplikasi** memakai pemutar sematan (WebView)
     * milik platformnya sendiri — bukan ExoPlayer. Ini cara resmi memutar
     * YouTube/Facebook/Instagram/TikTok tanpa melanggar aturan layanan mereka.
     */
    val tersemat = setOf(YOUTUBE, FACEBOOK, INSTAGRAM, TIKTOK, VIMEO, DAILYMOTION, TWITCH, VIDIO)

    fun label(jenis: String): String = when (jenis.uppercase()) {
        HLS -> "Siaran HLS (.m3u8)"
        DASH -> "Siaran DASH (.mpd)"
        BERKAS -> "Berkas video (MP4/WebM/MKV)"
        YOUTUBE -> "YouTube"
        FACEBOOK -> "Facebook"
        INSTAGRAM -> "Instagram"
        TIKTOK -> "TikTok"
        VIMEO -> "Vimeo"
        DAILYMOTION -> "Dailymotion"
        TWITCH -> "Twitch"
        VIDIO -> "Vidio"
        RTSP -> "Kamera RTSP/RTMP"
        SOSIAL -> "Tautan media sosial"
        else -> "Tautan video"
    }

    /** True bila jenis ini diputar lewat pemutar sematan platform (WebView). */
    fun perluPemutarPlatform(jenis: String): Boolean = jenis.uppercase() in tersemat
}

object ModeStream {
    /** Satu layar penuh — dipakai untuk nobar / siaran utama. */
    const val PENUH = "PENUH"

    /** Jendela kecil di sudut — presentasi tetap jalan, siaran mengintip. */
    const val JENDELA = "JENDELA"

    val semua = listOf(PENUH, JENDELA)

    fun sah(nilai: String): Boolean = nilai.uppercase() in semua

    fun label(nilai: String): String = when (nilai.uppercase()) {
        JENDELA -> "Jendela kecil"
        else -> "Penuh layar"
    }

    /** Petunjuk singkat kapan mode ini dipakai (bukan istilah teknis). */
    fun penjelasan(nilai: String): String = when (nilai.uppercase()) {
        JENDELA -> "Siaran tampil di sudut; slide, kamera, dan teks berjalan tetap terlihat."
        else -> "Siaran menutup seluruh layar — paling pas untuk nobar."
    }
}

/** Hasil pemeriksaan satu tautan streaming. */
data class HasilStream(
    val sah: Boolean,
    val url: String,
    val jenis: String,
    val galat: String = ""
) {
    val bisaDiputar: Boolean get() = sah && SumberStream.bisaDiputar(jenis)
    val judul: String get() = SumberStream.namaTampil(url)
}

/** Contoh tautan siap coba, supaya pengguna tidak perlu mencari sendiri. */
data class ContohStream(val nama: String, val url: String, val catatan: String)

object SumberStream {

    /** Batas panjang tautan; cukup untuk URL siaran berparameter token. */
    const val MAKS_PANJANG = 600

    /**
     * Contoh siap tempel — semuanya nyata dan sudah diperiksa lolos
     * [periksa]: HLS & MP4 dari sumber uji publik, YouTube & Facebook sebagai
     * wakil tautan media sosial (Iterasi 90).
     */
    val contoh: List<ContohStream> = listOf(
        ContohStream(
            "Siaran HLS",
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_ts/master.m3u8",
            "Contoh siaran HLS (.m3u8) — format yang juga dipakai TV kabel dan banyak kamera."
        ),
        ContohStream(
            "Berkas MP4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            "Contoh berkas MP4 langsung — cocok untuk nobar film yang dititipkan panitia."
        ),
        ContohStream(
            "YouTube",
            "https://www.youtube.com/watch?v=aqz-KE-bpKQ",
            "Tautan YouTube biasa (watch/shorts/live/youtu.be) — diputar dengan pemutar YouTube."
        ),
        ContohStream(
            "Facebook",
            "https://www.facebook.com/watch/?v=10153231379946729",
            "Video Facebook (termasuk siaran langsung) — diputar dengan pemutar sematan Facebook."
        )
    )

    /**
     * Merapikan tautan yang ditempel: spasi dibuang, dan alamat tanpa skema
     * (mis. "contoh.com/live.m3u8") diberi https:// otomatis supaya tidak
     * langsung ditolak hanya karena pengguna lupa mengetik.
     */
    fun normalisasi(masukan: String): String {
        val bersih = masukan.trim().replace(" ", "")
        if (bersih.isEmpty()) return ""
        val kecil = bersih.lowercase()
        val punyaSkema = kecil.startsWith("http://") || kecil.startsWith("https://") ||
            kecil.startsWith("rtsp://") || kecil.startsWith("rtmp://")
        if (punyaSkema) return bersih
        return if (bersih.contains(".")) "https://$bersih" else bersih
    }

    /** Jenis tautan menurut nama host & ujung alamatnya (tanpa membuka jaringan). */
    fun jenis(url: String): String {
        val bersih = normalisasi(url)
        if (bersih.isEmpty()) return JenisStream.LAIN
        val kecil = bersih.lowercase()
        val host = kecil.substringAfter("://", kecil).substringBefore('/').substringBefore(':')
        val ujung = kecil.substringBefore('?').substringBefore('#')
        return when {
            host.contains("youtube.com") || host.endsWith("youtu.be") ||
                host.contains("youtube-nocookie.com") || host.contains("ytimg") -> JenisStream.YOUTUBE
            kecil.startsWith("rtsp://") || kecil.startsWith("rtmp://") -> JenisStream.RTSP
            host.contains("facebook.com") || host == "fb.watch" || host.contains("fb.com") ->
                JenisStream.FACEBOOK
            host.contains("instagram.com") || host == "instagr.am" -> JenisStream.INSTAGRAM
            host.contains("tiktok.com") || host == "vt.tiktok.com" -> JenisStream.TIKTOK
            host.contains("vimeo.com") -> JenisStream.VIMEO
            host.contains("dailymotion.com") || host == "dai.ly" -> JenisStream.DAILYMOTION
            host.contains("twitch.tv") -> JenisStream.TWITCH
            host.contains("vidio.com") -> JenisStream.VIDIO
            ujung.endsWith(".m3u8") || ujung.endsWith(".m3u") -> JenisStream.HLS
            ujung.endsWith(".mpd") -> JenisStream.DASH
            ujung.endsWith(".mp4") || ujung.endsWith(".webm") ||
                ujung.endsWith(".mkv") || ujung.endsWith(".mov") ||
                ujung.endsWith(".m4v") || ujung.endsWith(".ogv") -> JenisStream.BERKAS
            host.contains("zoom.us") || host.contains("meet.google") -> JenisStream.SOSIAL
            else -> JenisStream.LAIN
        }
    }

    /** True bila tautan media sosial ini punya halaman sematan resmi. */
    fun punyaSematan(url: String): Boolean = embedUrl(url) != null

    /**
     * Alamat **sematan resmi** untuk tautan media sosial.
     *
     * Kenapa begini: YouTube/Facebook/Instagram/TikTok melarang aplikasi lain
     * mengambil aliran videonya, tetapi **mengizinkan** halaman sematan mereka
     * dipasang di dalam aplikasi. Jadi pemutar aplikasi memasang halaman itu
     * (WebView) — gambar dan suara tetap keluar, tanpa melanggar aturan mereka.
     * Mengembalikan `null` bila platformnya tidak menyediakan sematan.
     */
    fun embedUrl(url: String, bisu: Boolean = false): String? {
        val bersih = normalisasi(url)
        if (bersih.isEmpty()) return null
        val kecil = bersih.lowercase()
        // `bisu = true` menyuruh pemutar platform langsung tanpa suara; tanpa
        // ini banyak peramban menolak autoplay bersuara.
        return when (jenis(bersih)) {
            JenisStream.YOUTUBE -> idYouTube(bersih)?.let {
                "https://www.youtube.com/embed/$it?autoplay=1&playsinline=1&rel=0" +
                    "&modestbranding=1&enablejsapi=1" + if (bisu) "&mute=1" else ""
            }
            JenisStream.FACEBOOK -> {
                // Hanya tautan video/live yang punya sematan; tautan halaman
                // biasa (facebook.com/namahalaman) bukan video.
                val video = kecil.contains("/watch") || kecil.contains("/videos/") ||
                    kecil.contains("v=") || kecil.contains("/live") ||
                    hostFacebookVideo(kecil)
                if (!video) return null
                val href = java.net.URLEncoder.encode(bersih, "UTF-8")
                "https://www.facebook.com/plugins/video.php?href=$href&show_text=false&autoplay=1"
            }
            JenisStream.INSTAGRAM -> kodeInstagram(bersih)?.let { (jalur, kode) ->
                "https://www.instagram.com/$jalur/$kode/embed/"
            }
            JenisStream.TIKTOK -> idTikTok(bersih)?.let { "https://www.tiktok.com/embed/v2/$it" }
            JenisStream.VIMEO -> idAngkaTerakhir(bersih)?.let {
                "https://player.vimeo.com/video/$it?autoplay=1" +
                    if (bisu) "&muted=1" else ""
            }
            JenisStream.DAILYMOTION -> idDailymotion(bersih)?.let {
                "https://www.dailymotion.com/embed/video/$it?autoplay=1"
            }
            JenisStream.TWITCH -> kanalTwitch(bersih)?.let {
                "https://player.twitch.tv/?channel=$it&parent=twitch.tv&autoplay=true"
            }
            JenisStream.VIDIO -> idVidio(bersih)?.let { "https://www.vidio.com/embed/$it" }
            else -> null
        }
    }

    /**
     * Potongan alamat setelah [penanda], **dengan huruf aslinya tetap utuh**.
     *
     * Penting: ID YouTube/Vimeo/Instagram peka huruf besar-kecil. Pencarian
     * penanda dilakukan tanpa peka huruf, tetapi yang dikembalikan adalah
     * potongan asli — kalau tidak, "aqz-KE-bpKQ" berubah menjadi huruf kecil
     * semua dan videonya tidak ditemukan.
     */
    private fun setelah(url: String, penanda: String): String? {
        val asli = url.trim()
        val kecil = asli.lowercase()
        // Kalau huruf kecil mengubah panjang teks (huruf langka), jangan tebak.
        if (asli.length != kecil.length) return null
        val posisi = kecil.indexOf(penanda.lowercase())
        if (posisi < 0) return null
        return asli.substring(posisi + penanda.length)
    }

    /** ID video YouTube dari semua bentuk tautan yang umum dibagikan orang. */
    fun idYouTube(url: String): String? {
        val kandidat = listOf(
            "youtu.be/", "/shorts/", "/embed/", "/live/", "/v/", "v="
        ).firstNotNullOfOrNull { penanda -> setelah(url, penanda) } ?: return null
        val id = kandidat.substringBefore('&').substringBefore('?').substringBefore('/')
            .substringBefore('#')
        return if (id.matches(Regex("[A-Za-z0-9_-]{6,20}"))) id else null
    }

    private fun kodeInstagram(url: String): Pair<String, String>? {
        val jalur = listOf("reel", "p", "tv").firstOrNull { setelah(url, "/$it/") != null }
            ?: return null
        val kode = setelah(url, "/$jalur/")?.substringBefore('/')?.substringBefore('?')
            ?: return null
        return if (kode.matches(Regex("[A-Za-z0-9_-]{4,40}"))) jalur to kode else null
    }

    private fun hostFacebookVideo(kecil: String): Boolean = kecil.contains("fb.watch/")

    /**
     * ID Vidio. Tautan Vidio berbentuk
     * `vidio.com/watch/1659321-judul-video` — angkanya ada di depan judul,
     * bukan di ujung, jadi tidak bisa memakai [idAngkaTerakhir].
     */
    private fun idVidio(url: String): String? {
        val sisa = setelah(url, "/watch/") ?: setelah(url, "/embed/") ?: return null
        val id = sisa.substringBefore('-').substringBefore('/').substringBefore('?')
        return if (id.matches(Regex("[0-9]{3,20}"))) id else null
    }

    private fun idTikTok(url: String): String? {
        val sisa = setelah(url, "/video/") ?: return null
        val id = sisa.substringBefore('/').substringBefore('?')
        return if (id.matches(Regex("[0-9]{6,25}"))) id else null
    }

    /** Angka di ujung alamat (Vimeo, Dailymotion, dsb.). */
    private fun idAngkaTerakhir(url: String): String? {
        val id = url.trim().substringBefore('?').trimEnd('/').substringAfterLast('/')
        return if (id.matches(Regex("[0-9]{4,20}"))) id else null
    }

    private fun idDailymotion(url: String): String? {
        setelah(url, "dai.ly/")?.let { sisa ->
            val id = sisa.substringBefore('/').substringBefore('?')
            return if (id.matches(Regex("[A-Za-z0-9]{4,20}"))) id else null
        }
        val sisa = setelah(url, "/video/") ?: return null
        val id = sisa.substringBefore('_').substringBefore('/').substringBefore('?')
        return if (id.matches(Regex("[A-Za-z0-9]{4,20}"))) id else null
    }

    private fun kanalTwitch(url: String): String? {
        val sisa = setelah(url, "twitch.tv/") ?: return null
        val kecil = sisa.lowercase()
        if (sisa.isBlank()) return null
        if (kecil.startsWith("videos/") || kecil.startsWith("directory")) return null
        val kanal = sisa.substringBefore('/').substringBefore('?')
        return if (kanal.matches(Regex("[A-Za-z0-9_]{2,30}"))) kanal else null
    }

    /**
     * True bila tautan ini bisa ditayangkan di dalam aplikasi — entah lewat
     * pemutar bawaan (HLS/DASH/berkas) atau lewat pemutar sematan platform
     * (YouTube/Facebook/Instagram/TikTok/Vimeo/Dailymotion/Twitch/Vidio).
     */
    fun bisaDiputar(jenis: String): Boolean = when (jenis.uppercase()) {
        JenisStream.HLS, JenisStream.DASH, JenisStream.BERKAS, JenisStream.LAIN -> true
        else -> jenis.uppercase() in JenisStream.tersemat
    }

    /** Keterangan singkat apa yang akan terjadi (dipakai di dialog & remote). */
    fun catatan(jenis: String): String = when (jenis.uppercase()) {
        JenisStream.YOUTUBE ->
            "Diputar dengan pemutar YouTube di dalam aplikasi (cara resmi). Video yang " +
                "embednya dinonaktifkan pemiliknya tidak bisa tampil — minta tautan lain."
        JenisStream.FACEBOOK ->
            "Diputar dengan pemutar sematan Facebook. Video publik & siaran langsung " +
                "berjalan; video yang dibatasi pertemanan/regional tidak bisa tampil."
        JenisStream.INSTAGRAM, JenisStream.TIKTOK ->
            "Diputar dengan pemutar sematan platform. Gunakan tautan video/reel publik, " +
                "bukan tautan profil."
        JenisStream.VIMEO, JenisStream.DAILYMOTION ->
            "Diputar dengan pemutar sematan platform. Video yang dibatasi penyematannya " +
                "tidak akan tampil."
        JenisStream.TWITCH ->
            "Diputar dengan pemutar sematan Twitch. Kanal yang mematikan sematan menolak " +
                "tampil di aplikasi."
        JenisStream.VIDIO ->
            "Diputar dengan halaman sematan Vidio. Sebagian video berlangganan/DRM memang " +
                "tidak bisa diputar di luar aplikasi Vidio."
        JenisStream.HLS, JenisStream.DASH ->
            "Diputar langsung oleh pemutar aplikasi — paling mulus, tanpa iklan platform."
        JenisStream.BERKAS ->
            "Berkas video langsung (MP4/WebM/MKV) — paling mulus dan bisa diulang otomatis."
        else -> ""
    }

    /** Petunjuk jujur untuk jenis yang tidak bisa ditayangkan sama sekali. */
    fun petunjuk(jenis: String): String = when (jenis.uppercase()) {
        JenisStream.RTSP ->
            "Kamera RTSP/RTMP belum bisa diputar aplikasi ini. Minta tautan HLS (.m3u8) " +
                "dari pemilik kamera — banyak kamera CCTV menyediakannya."
        JenisStream.SOSIAL ->
            "Platform ini tidak menyediakan halaman sematan (mis. Zoom/Meet). Untuk rapat " +
                "daring, gunakan \"Tayangkan layar\" atau minta rekamannya dalam bentuk " +
                ".mp4/.m3u8 lalu tempelkan di sini."
        JenisStream.LAIN ->
            "Tautan ini belum dikenali. Yang didukung: .m3u8, .mpd, .mp4/.webm/.mkv, " +
                "YouTube, Facebook, Instagram, TikTok, Vimeo, Dailymotion, Twitch, dan Vidio. " +
                "Untuk tautan lain, pakai tayangan layar."
        else -> ""
    }

    /**
     * Memeriksa tautan sebelum dipakai. Selalu mengembalikan [HasilStream];
     * [HasilStream.galat] kosong berarti tautan siap diputar.
     */
    fun periksa(masukan: String): HasilStream {
        val url = normalisasi(masukan)
        if (url.isEmpty()) {
            return HasilStream(
                sah = false,
                url = "",
                jenis = JenisStream.LAIN,
                galat = "Tempelkan tautan video lebih dulu — misalnya https://contoh.com/live.m3u8"
            )
        }
        if (url.length > MAKS_PANJANG) {
            return HasilStream(
                sah = false, url = url, jenis = JenisStream.LAIN,
                galat = "Tautan terlalu panjang (maksimal $MAKS_PANJANG huruf)."
            )
        }
        val kecil = url.lowercase()
        if (!kecil.startsWith("http://") && !kecil.startsWith("https://") &&
            !kecil.startsWith("rtsp://") && !kecil.startsWith("rtmp://")
        ) {
            return HasilStream(
                sah = false, url = url, jenis = JenisStream.LAIN,
                galat = "Tautan harus dimulai dengan http:// atau https:// — " +
                    "salin ulang dari aplikasi penyedia."
            )
        }
        val jenis = jenis(url)
        if (JenisStream.perluPemutarPlatform(jenis)) {
            // Media sosial: hanya diterima bila platformnya punya halaman sematan
            // untuk tautan ini (mis. tautan profil YouTube tidak bisa disemati).
            return if (embedUrl(url) != null) {
                HasilStream(sah = true, url = url, jenis = jenis)
            } else {
                HasilStream(
                    sah = false, url = url, jenis = jenis,
                    galat = "Tautan ${JenisStream.label(jenis)} ini tidak bisa disemati — " +
                        "pakai tautan video/kanal langsung. " + petunjuk(jenis)
                )
            }
        }
        if (!bisaDiputar(jenis)) {
            return HasilStream(sah = false, url = url, jenis = jenis, galat = petunjuk(jenis))
        }
        return HasilStream(sah = true, url = url, jenis = jenis)
    }

    /** Nama pendek untuk ditampilkan di layar/remote (host + berkas terakhir). */
    fun namaTampil(url: String): String {
        val bersih = normalisasi(url)
        if (bersih.isEmpty()) return ""
        // Media sosial: sebut platform + kode videonya, jauh lebih berguna
        // daripada "www.youtube.com / watch".
        val jenis = jenis(bersih)
        if (JenisStream.perluPemutarPlatform(jenis)) {
            val kecil = bersih.lowercase()
            val kode = when (jenis) {
                JenisStream.YOUTUBE -> idYouTube(bersih)
                JenisStream.TIKTOK -> idTikTok(bersih)
                JenisStream.INSTAGRAM -> kodeInstagram(bersih)?.second
                JenisStream.VIMEO -> idAngkaTerakhir(bersih)
                JenisStream.VIDIO -> idVidio(bersih)
                JenisStream.DAILYMOTION -> idDailymotion(bersih)
                JenisStream.TWITCH -> kanalTwitch(bersih)
                else -> null
            }
            val dasar = JenisStream.label(jenis) + if (kode.isNullOrBlank()) "" else " · $kode"
            return if (dasar.length > 42) dasar.take(39) + "…" else dasar
        }
        val tanpaSkema = bersih.substringAfter("://", bersih)
        val host = tanpaSkema.substringBefore('/').substringBefore('?')
        val berkas = tanpaSkema.substringBefore('?').substringAfterLast('/', "")
        val nama = if (berkas.isBlank() || berkas.contains("=")) host else "$host / $berkas"
        return if (nama.length > 42) nama.take(39) + "…" else nama
    }
}
