package com.tanwir.majelisdisplay.data.report

/**
 * Status satu kiriman laporan. Sengaja memakai istilah awam: UI tidak boleh
 * menampilkan alamat server, kunci aplikasi, header, atau kode galat.
 */
enum class StatusKirim {
    TERKIRIM,
    DIANTREKAN,
    BELUM_SIAP,
    DITOLAK,
    KOSONG
}

/** Hasil kiriman laporan yang siap ditampilkan ke pengguna. */
data class HasilKirim(
    val status: StatusKirim,
    val pesan: String,
    /** Benar bila pengguna sebaiknya mengirim lewat WhatsApp/email sebagai jalan lain. */
    val sarankanKirimManual: Boolean = false
) {
    val terkirim: Boolean get() = status == StatusKirim.TERKIRIM
    val diantrekan: Boolean get() = status == StatusKirim.DIANTREKAN
}

/**
 * Aturan "kabel" pengiriman laporan — murni Kotlin supaya bisa diuji unit test
 * JVM tanpa Android.
 *
 * Kenapa perlu: kunci pengiriman dimasukkan lewat **secret CI**. Secret yang
 * ditempel sering membawa spasi/baris baru di ujung, dan `HttpURLConnection`
 * **menolak** nilai header seperti itu (melempar `IllegalArgumentException`).
 * Sebelum Iterasi 50 keluhan seperti itu berakhir sebagai kegagalan yang
 * "diam-diam diantrekan", jadi laporan tidak pernah masuk ke daftar isu.
 * Semua nilai sekarang dibersihkan dulu di satu tempat.
 */
object RelayWire {

    const val DEFAULT_ENDPOINT = "https://laporan.appwnr.workers.dev/api/v1/report"

    const val MAKS_JUDUL = 160
    const val MAKS_ISI = 20_000

    /**
     * Membersihkan kunci aplikasi: semua spasi/baris baru/tab, tanda kutip, dan
     * garis miring terbalik dibuang. Kunci yang sah tidak pernah memuatnya,
     * sedangkan nilai yang ditempel dari surel/chat sering memuat.
     */
    /** Karakter yang tidak pernah sah pada kunci: tanda kutip (34) & garis miring (92). */
    private val KUTIP: Char = 34.toChar()
    private val GARIS_MIRING: Char = 92.toChar()

    fun kredensial(nilai: String?): String = nilai.orEmpty().filterNot { karakter ->
        karakter.isWhitespace() || karakter == KUTIP || karakter == GARIS_MIRING
    }

    /** Alamat kanal laporan yang aman dipakai; nilai aneh dikembalikan ke bawaan. */
    fun endpoint(nilai: String?, cadangan: String = DEFAULT_ENDPOINT): String {
        val bersih = nilai?.trim().orEmpty().trimEnd('/')
        if (!bersih.startsWith("https://") && !bersih.startsWith("http://")) return cadangan
        return bersih
    }

    /** Siap kirim bila fitur hidup dan kedua kunci terisi. */
    fun siap(enabled: Boolean, appId: String?, appKey: String?): Boolean =
        enabled && kredensial(appId).isNotEmpty() && kredensial(appKey).isNotEmpty()

    fun judul(nilai: String): String =
        nilai.trim().ifBlank { "Laporan tanpa judul" }.take(MAKS_JUDUL)

    fun isi(nilai: String): String = nilai.trim().take(MAKS_ISI)

    /** Pesan untuk pengguna — tanpa istilah teknis sama sekali. */
    fun pesan(status: StatusKirim): String = when (status) {
        StatusKirim.TERKIRIM ->
            "Terima kasih — laporan sudah masuk dan akan diperiksa."
        StatusKirim.DIANTREKAN ->
            "Internet belum tersedia. Laporan disimpan di HP ini dan akan dikirim otomatis nanti."
        StatusKirim.BELUM_SIAP ->
            "Pelaporan otomatis belum aktif pada versi aplikasi ini. Laporan Anda tetap bisa " +
                "dikirim lewat WhatsApp/email dengan tombol \"Kirim lewat aplikasi lain\"."
        StatusKirim.DITOLAK ->
            "Kanal laporan belum menerima laporan ini. Agar tetap sampai, gunakan tombol " +
                "\"Kirim lewat aplikasi lain\"."
        StatusKirim.KOSONG -> "Tulis dulu masalah yang Anda temui."
    }

    /** Penjelasan singkat untuk pengaturan (tanpa alamat/kunci). */
    fun statusRingkas(siap: Boolean): String = if (siap) {
        "Pelaporan otomatis: aktif — laporan langsung dikirim tanpa membuka aplikasi lain."
    } else {
        "Pelaporan otomatis: belum aktif di versi ini — laporan tetap bisa dikirim lewat " +
            "WhatsApp/email."
    }
}
