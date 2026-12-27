package com.tanwir.studio.domain

/**
 * Aturan teks berjalan (Iterasi 79).
 *
 * Sebelumnya teks berjalan hanya punya satu arah gerak yang dipaku di kode,
 * satu bentuk tampilan (chip "INFO"), dan lima "gaya cepat" yang hanya mengubah
 * warna. Padahal di lapangan:
 *  - sebagian majelis memasang layar di sisi kanan ruangan dan ingin teks masuk
 *    dari kiri, sebagian lagi terbiasa marquee kanan→kiri;
 *  - teks sponsor perlu gaya dan label sendiri supaya tidak tertukar dengan
 *    informasi acara.
 *
 * Semua aturan di berkas ini **murni** (tanpa Android) supaya bisa diuji di JVM:
 * arah gerak, katalog gaya siap pakai (termasuk sponsor), animasi, contoh teks
 * sponsor, dan ringkasan satu baris untuk ditampilkan di Pengaturan.
 */
object ArahTextBerjalan {

    const val KIRI_KE_KANAN = "KIRI_KE_KANAN"
    const val KANAN_KE_KIRI = "KANAN_KE_KIRI"

    /** Arah bawaan: seperti papan informasi pada umumnya (masuk dari kanan). */
    const val BAWAAN = KANAN_KE_KIRI

    /** Mengembalikan arah yang sah; nilai kosong/asing jatuh ke [BAWAAN]. */
    fun sah(nilai: String?): String = when (nilai?.uppercase()) {
        KIRI_KE_KANAN -> KIRI_KE_KANAN
        KANAN_KE_KIRI -> KANAN_KE_KIRI
        else -> BAWAAN
    }

    /** Benar bila teks bergerak dari kanan ke kiri (arah baca papan informasi). */
    fun dariKanan(nilai: String?): Boolean = sah(nilai) == KANAN_KE_KIRI

    fun label(nilai: String?): String =
        if (dariKanan(nilai)) "Kanan ke kiri" else "Kiri ke kanan"

    /** Keterangan panjang untuk tombol pilihan — menyebut alasan, bukan hanya istilah. */
    fun keterangan(nilai: String?): String =
        if (dariKanan(nilai)) {
            "Teks masuk dari sisi kanan layar — arah yang paling umum dipakai papan informasi."
        } else {
            "Teks masuk dari sisi kiri layar — cocok bila layar dipasang di sisi kanan ruangan."
        }

    fun panah(nilai: String?): String = if (dariKanan(nilai)) "→" else "←"

    val pilihan: List<String> = listOf(KANAN_KE_KIRI, KIRI_KE_KANAN)
}

object AnimasiTextBerjalan {
    const val DIAM = "DIAM"
    const val SHIMMER = "SHIMMER"
    const val NYALA = "NYALA"
    const val KEDIP = "KEDIP"

    fun sah(nilai: String?): String = when (nilai?.uppercase()) {
        SHIMMER, NYALA, KEDIP -> nilai.uppercase()
        else -> DIAM
    }

    fun label(nilai: String?): String = when (sah(nilai)) {
        SHIMMER -> "Kilau bergerak"
        NYALA -> "Nyala berdenyut"
        KEDIP -> "Titik berkedip"
        else -> "Tenang"
    }
}

/**
 * Satu gaya panggung teks berjalan.
 *
 * `label` adalah teks kecil di sisi kiri banner (INFO, SPONSOR, LIVE, …) yang
 * membuat penonton langsung tahu jenis informasinya.
 */
data class GayaTextBerjalan(
    val id: String,
    val nama: String,
    val kelompok: String,
    val latar: String,
    val teks: String,
    val opasitas: Int,
    val kecepatan: Int,
    val ukuran: Int,
    val label: String,
    val animasi: String = AnimasiTextBerjalan.DIAM,
    val tebal: Boolean = true
)

object KatalogTextBerjalan {

    const val KELOMPOK_UMUM = "Umum"
    const val KELOMPOK_SPONSOR = "Sponsor"

    const val BAWAAN = "info-hijau"

    val semua: List<GayaTextBerjalan> = listOf(
        GayaTextBerjalan(
            "info-hijau", "Info Hijau", KELOMPOK_UMUM,
            "#0E3B2E", "#E9FFF5", 88, 3, 20, "INFO"
        ),
        GayaTextBerjalan(
            "emas-hitam", "Emas–Hitam", KELOMPOK_UMUM,
            "#000000", "#FFC24B", 92, 2, 22, "INFO", AnimasiTextBerjalan.SHIMMER
        ),
        GayaTextBerjalan(
            "kajian-biru", "Kajian Biru", KELOMPOK_UMUM,
            "#0B1D3A", "#FFFFFF", 86, 3, 20, "INFO"
        ),
        GayaTextBerjalan(
            "darurat-merah", "Darurat Merah", KELOMPOK_UMUM,
            "#7A1010", "#FFFFFF", 96, 4, 24, "LIVE", AnimasiTextBerjalan.KEDIP
        ),
        GayaTextBerjalan(
            "bersih-putih", "Bersih Putih", KELOMPOK_UMUM,
            "#FFFFFF", "#101820", 100, 3, 20, "INFO"
        ),
        GayaTextBerjalan(
            "neon-malam", "Neon Malam", KELOMPOK_UMUM,
            "#0A0A12", "#2FE3F5", 90, 3, 21, "INFO", AnimasiTextBerjalan.NYALA
        ),
        GayaTextBerjalan(
            "ucapan-lembut", "Ucapan Lembut", KELOMPOK_UMUM,
            "#1A0F1F", "#F2D6FF", 90, 2, 20, "UCAPAN", AnimasiTextBerjalan.DIAM
        ),
        GayaTextBerjalan(
            "sponsor-emas", "Sponsor Emas", KELOMPOK_SPONSOR,
            "#1C1408", "#FFD77A", 94, 2, 22, "SPONSOR", AnimasiTextBerjalan.SHIMMER
        ),
        GayaTextBerjalan(
            "sponsor-neon", "Sponsor Neon", KELOMPOK_SPONSOR,
            "#05060F", "#7CF7C8", 92, 3, 21, "SPONSOR", AnimasiTextBerjalan.NYALA
        ),
        GayaTextBerjalan(
            "sponsor-anggun", "Sponsor Anggun", KELOMPOK_SPONSOR,
            "#2A1216", "#F8EFEA", 92, 2, 20, "SPONSOR"
        )
    )

    fun cari(id: String?): GayaTextBerjalan =
        semua.firstOrNull { it.id.equals(id, ignoreCase = true) }
            ?: semua.first { it.id == BAWAAN }

    fun kelompok(nama: String): List<GayaTextBerjalan> =
        semua.filter { it.kelompok == nama }

    val sponsor: List<GayaTextBerjalan> get() = kelompok(KELOMPOK_SPONSOR)

    /** Gaya yang dipakai untuk memilih secara cepat di Pengaturan (semua gaya). */
    val pilihan: List<GayaTextBerjalan> get() = semua
}

/** Contoh teks sponsor siap sunting — pengguna tinggal mengganti nama sponsornya. */
object ContohTeksSponsor {

    val daftar: List<String> = listOf(
        "Terima kasih kepada seluruh sponsor dan donatur yang telah mendukung kelancaran acara ini.",
        "Sponsor utama: [Nama Sponsor] — bersama membangun majelis yang mandiri.",
        "Dukung acara berikutnya dengan menjadi sponsor. Hubungi panitia di meja registrasi.",
        "Konsumsi dan perlengkapan acara dipersembahkan oleh [Nama Sponsor]."
    )

    /** Label tombol untuk tiap contoh, supaya pengguna tahu apa yang akan ditambahkan. */
    val judul: List<String> = listOf(
        "Ucapan terima kasih",
        "Sponsor utama",
        "Ajakan jadi sponsor",
        "Konsumsi & perlengkapan"
    )

    fun contoh(index: Int): String = daftar[index.coerceIn(0, daftar.lastIndex)]
}

/**
 * Ringkasan satu baris untuk kepala Pengaturan, mis.
 * "Atas · Kiri → Kanan · Sponsor Emas".
 */
object RingkasanTextBerjalan {

    fun ringkas(arah: String?, gayaId: String?, posisiAtas: Boolean): String {
        val posisi = if (posisiAtas) "Atas" else "Bawah"
        val gaya = KatalogTextBerjalan.cari(gayaId)
        return "$posisi · ${ArahTextBerjalan.label(arah)} ${ArahTextBerjalan.panah(arah)} · ${gaya.nama}"
    }

    /** Keterangan animasi untuk ditampilkan di bawah nama gaya. */
    fun animasi(gayaId: String?): String =
        AnimasiTextBerjalan.label(KatalogTextBerjalan.cari(gayaId).animasi)
}
