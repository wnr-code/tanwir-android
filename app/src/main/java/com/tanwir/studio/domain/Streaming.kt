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
 * Yang **tidak** diklaim: memutar YouTube/Facebook/Zoom. Layanan itu memblokir
 * pemutaran langsung aplikasi lain, jadi tautannya ditolak dengan penjelasan
 * jujur + jalan keluarnya, bukan dibiarkan gagal tanpa sebab.
 */
object JenisStream {
    const val HLS = "HLS"
    const val DASH = "DASH"
    const val BERKAS = "BERKAS"
    const val YOUTUBE = "YOUTUBE"
    const val RTSP = "RTSP"
    const val LAIN = "LAIN"

    val semua = listOf(HLS, DASH, BERKAS, YOUTUBE, RTSP, LAIN)

    fun label(jenis: String): String = when (jenis.uppercase()) {
        HLS -> "Siaran HLS (.m3u8)"
        DASH -> "Siaran DASH (.mpd)"
        BERKAS -> "Berkas video (MP4/WebM)"
        YOUTUBE -> "Tautan YouTube"
        RTSP -> "Kamera RTSP"
        else -> "Tautan video"
    }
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

    /** Contoh umum (bukan layanan kita): HLS & MP4 dari sumber uji publik. */
    val contoh: List<ContohStream> = listOf(
        ContohStream(
            "Siaran HLS",
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_ts/master.m3u8",
            "Contoh siaran HLS (.m3u8) — sama seperti tautan YouTube Live versi m3u8 atau TV kabel."
        ),
        ContohStream(
            "Berkas MP4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            "Contoh berkas MP4 langsung — cocok untuk nobar film yang dititipkan panitia."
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

    /** Jenis tautan menurut ujung alamatnya (tanpa membuka jaringan). */
    fun jenis(url: String): String {
        val bersih = normalisasi(url)
        if (bersih.isEmpty()) return JenisStream.LAIN
        val kecil = bersih.lowercase()
        val host = kecil.substringAfter("://", kecil).substringBefore('/')
        return when {
            host.contains("youtube.com") || host.contains("youtu.be") ||
                host.contains("youtube-nocookie") || host.contains("ytimg") -> JenisStream.YOUTUBE
            kecil.startsWith("rtsp://") -> JenisStream.RTSP
            kecil.startsWith("rtmp://") -> JenisStream.RTSP
            kecil.substringBefore('?').endsWith(".m3u8") -> JenisStream.HLS
            kecil.substringBefore('?').endsWith(".mpd") -> JenisStream.DASH
            kecil.substringBefore('?').endsWith(".mp4") ||
                kecil.substringBefore('?').endsWith(".webm") ||
                kecil.substringBefore('?').endsWith(".mkv") ||
                kecil.substringBefore('?').endsWith(".mov") -> JenisStream.BERKAS
            else -> JenisStream.LAIN
        }
    }

    /** Jenis yang benar-benar bisa diputar pemutar bawaan aplikasi. */
    fun bisaDiputar(jenis: String): Boolean = when (jenis.uppercase()) {
        JenisStream.HLS, JenisStream.DASH, JenisStream.BERKAS, JenisStream.LAIN -> true
        else -> false
    }

    /** Petunjuk jujur untuk jenis yang tidak bisa diputar langsung. */
    fun petunjuk(jenis: String): String = when (jenis.uppercase()) {
        JenisStream.YOUTUBE ->
            "YouTube melarang aplikasi lain memutar siarannya langsung. Minta tautan " +
                ".m3u8/.mp4 kepada penyedia (atau pakai fitur \"Tayangkan layar\"), " +
                "lalu tempelkan tautan itu di sini."
        JenisStream.RTSP ->
            "Kamera RTSP/RTMP belum didukung pemutar aplikasi ini. Minta tautan HLS " +
                "(.m3u8) dari pemilik kamera — banyak kamera CCTV menyediakannya."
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
        if (!bisaDiputar(jenis)) {
            return HasilStream(sah = false, url = url, jenis = jenis, galat = petunjuk(jenis))
        }
        return HasilStream(sah = true, url = url, jenis = jenis)
    }

    /** Nama pendek untuk ditampilkan di layar/remote (host + berkas terakhir). */
    fun namaTampil(url: String): String {
        val bersih = normalisasi(url)
        if (bersih.isEmpty()) return ""
        val tanpaSkema = bersih.substringAfter("://", bersih)
        val host = tanpaSkema.substringBefore('/').substringBefore('?')
        val berkas = tanpaSkema.substringBefore('?').substringAfterLast('/', "")
        val nama = if (berkas.isBlank() || berkas.contains("=")) host else "$host / $berkas"
        return if (nama.length > 42) nama.take(39) + "…" else nama
    }
}
