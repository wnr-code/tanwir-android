package com.tanwir.studio.domain

import kotlinx.serialization.Serializable

/**
 * Paket bingkai siaran (Iterasi 81).
 *
 * Latar belakang: Iterasi 80 memberi bingkai kamera bentuk tetap (garis emas).
 * Pengguna meminta **banyak pilihan paket per template**, plus kemampuan
 * **membuat atau mengunggah** bingkai sendiri, dengan panduan.
 *
 * Semua aturan di sini murni Kotlin (bisa diuji di JVM tanpa Android):
 * katalog paket bawaan, padanan otomatis dengan tema aplikasi, serta aturan
 * pembuatan bingkai buatan pengguna (nama, warna, tepi, batas jumlah, unggahan).
 */
@Serializable
data class BingkaiSiaran(
    val id: String,
    val nama: String,
    val keterangan: String,
    /** Warna garis & aksen pelat, format #RRGGBB. */
    val aksen: String,
    /** Warna latar pelat nama, format #AARRGGBB atau #RRGGBB. */
    val latarPelat: String,
    /** Salah satu [TepiBingkai]. */
    val gayaTepi: String,
    val sudutDp: Int = 16,
    val tebalDp: Int = 2,
    /** Teks penanda kecil di sudut ("LIVE", "SIRAN", kosong = tanpa penanda). */
    val badge: String = "LIVE",
    /** Salah satu [PelatBingkai]. */
    val gayaPelat: String = PelatBingkai.KAPSUL,
    /** true = paket bawaan aplikasi; false = buatan/unggahan pengguna. */
    val bawaan: Boolean = true,
    /** Berkas gambar bingkai (PNG/JPG) untuk bingkai unggahan; kosong = bingkai vektor. */
    val gambarPath: String = "",
    val dibuatPada: Long = 0L
)

object TepiBingkai {
    const val GARIS = "GARIS"
    const val SUDUT = "SUDUT"
    const val GANDA = "GANDA"
    const val PITA = "PITA"

    val semua = listOf(GARIS, SUDUT, GANDA, PITA)

    fun sah(nilai: String): Boolean = nilai.uppercase() in semua

    fun label(nilai: String): String = when (nilai.uppercase()) {
        SUDUT -> "Sudut penjuru"
        GANDA -> "Garis ganda"
        PITA -> "Pita atas"
        else -> "Garis penuh"
    }
}

object PelatBingkai {
    const val KAPSUL = "KAPSUL"
    const val RIBBON = "RIBBON"
    const val BAR = "BAR"

    val semua = listOf(KAPSUL, RIBBON, BAR)

    fun sah(nilai: String): Boolean = nilai.uppercase() in semua

    fun label(nilai: String): String = when (nilai.uppercase()) {
        RIBBON -> "Pita miring"
        BAR -> "Palang penuh"
        else -> "Kapsul"
    }
}

object KatalogBingkai {

    const val BAWAAN = "emas-klasik"

    /** Sepuluh paket siap pakai; masing-masing terasa berbeda di proyektor. */
    val semua: List<BingkaiSiaran> = listOf(
        BingkaiSiaran(
            "emas-klasik", "Emas Klasik",
            "Garis emas tipis dengan pelat kapsul — aman untuk semua acara.",
            "#FFC24B", "#CC0B1D3A", TepiBingkai.GARIS, 18, 2, "LIVE", PelatBingkai.KAPSUL
        ),
        BingkaiSiaran(
            "zamrud-majelis", "Zamrud Majelis",
            "Hijau zamrud tenang, sudut penjuru — cocok tema Soft Tactile & Emerald.",
            "#3FE08B", "#D90B2E22", TepiBingkai.SUDUT, 14, 2, "MAJELIS", PelatBingkai.KAPSUL
        ),
        BingkaiSiaran(
            "minimal-putih", "Minimal Putih",
            "Satu garis putih halus tanpa penanda — paling bersih di layar besar.",
            "#F2F5F7", "#B3101318", TepiBingkai.GARIS, 12, 1, "", PelatBingkai.BAR
        ),
        BingkaiSiaran(
            "neon-malam", "Neon Malam",
            "Garis ganda cyan dengan penanda LIVE — gaya konsol modern.",
            "#2FE3F5", "#CC05060F", TepiBingkai.GANDA, 16, 2, "LIVE", PelatBingkai.RIBBON
        ),
        BingkaiSiaran(
            "ramadan-kareem", "Ramadan Kareem",
            "Ungu malam dengan emas lembut dan pita atas bertuliskan RAMADAN.",
            "#F2B234", "#CC1C1240", TepiBingkai.PITA, 18, 2, "RAMADAN", PelatBingkai.RIBBON
        ),
        BingkaiSiaran(
            "pesantren", "Pesantren",
            "Cokelat kayu dengan emas tua — hangat untuk majelis pesantren.",
            "#D8B36A", "#CC2B1D12", TepiBingkai.SUDUT, 10, 3, "KAJIAN", PelatBingkai.BAR
        ),
        BingkaiSiaran(
            "wedding", "Wedding",
            "Merah muda pucat dengan garis tipis — lembut untuk walimah.",
            "#B76E79", "#CCFBF6F1", TepiBingkai.GARIS, 22, 1, "", PelatBingkai.KAPSUL
        ),
        BingkaiSiaran(
            "seminar", "Seminar",
            "Biru profesional bergaris ganda, penanda SIRAN — gaya berita.",
            "#38B6FF", "#CC0B2545", TepiBingkai.GANDA, 12, 2, "SIRAN", PelatBingkai.BAR
        ),
        BingkaiSiaran(
            "kaca-gelap", "Kaca Gelap",
            "Garis tipis semi transparan, tanpa penanda — menyatu dengan slide apa pun.",
            "#B8C4D0", "#80000000", TepiBingkai.GARIS, 20, 1, "", PelatBingkai.KAPSUL
        ),
        BingkaiSiaran(
            "merah-siaran", "Merah Siaran",
            "Merah tegas dengan pita atas LIVE — untuk pengumuman penting.",
            "#FF4457", "#CC3A0A10", TepiBingkai.PITA, 14, 3, "LIVE", PelatBingkai.RIBBON
        )
    )

    fun cari(id: String?): BingkaiSiaran =
        semua.firstOrNull { it.id.equals(id.orEmpty(), ignoreCase = true) }
            ?: semua.first { it.id == BAWAAN }

    val bawaan: BingkaiSiaran = semua.first { it.id == BAWAAN }

    /**
     * Padanan bingkai untuk tema aplikasi yang dipilih pengguna.
     *
     * Dipakai sebagai usulan awal saat pengguna membuka pengaturan bingkai:
     * tema dan bingkai jadi terasa satu paket ("sesuai dengan aplikasi kita").
     */
    fun untukTema(temaId: String?): BingkaiSiaran = cari(
        when (temaId) {
            "emerald", "soft-tactile" -> "zamrud-majelis"
            "luxury" -> "emas-klasik"
            "minimal" -> "minimal-putih"
            "classic" -> "zamrud-majelis"
            "neon" -> "neon-malam"
            "elegant", "wedding" -> "wedding"
            "ramadan" -> "ramadan-kareem"
            "isra" -> "kaca-gelap"
            "maulid" -> "emas-klasik"
            "pesantren" -> "pesantren"
            "seminar" -> "seminar"
            else -> BAWAAN
        }
    )

    /** Untuk pemilih cepat di panggung/remote: paket yang paling berbeda rasanya. */
    val cepat: List<BingkaiSiaran> get() = semua.take(4)
}

/** Hasil validasi pembuatan bingkai; [galat] kosong berarti sah. */
data class HasilBingkai(val galat: List<String>) {
    val sah: Boolean get() = galat.isEmpty()
}

/**
 * Aturan bingkai buatan pengguna.
 *
 * Semua pesan galat ditulis untuk dibaca pengguna (bukan kode), karena akan
 * ditampilkan langsung di formulir pembuatan bingkai.
 */
object BingkaiKustom {

    const val MAKS_BINGKAI = 12
    const val MAKS_BERKAS_BYTES = 3L * 1024 * 1024

    val ekstensiSah = listOf("png", "jpg", "jpeg", "webp")

    fun validasi(
        nama: String,
        aksen: String,
        gayaTepi: String,
        sudutDp: Int,
        tebalDp: Int,
        badge: String
    ): HasilBingkai {
        val galat = mutableListOf<String>()
        val namaBersih = nama.trim()
        when {
            namaBersih.isEmpty() -> galat += "Nama bingkai belum diisi."
            namaBersih.length > 24 -> galat += "Nama bingkai maksimal 24 huruf."
        }
        if (!hexSah(aksen)) galat += "Warna aksen tidak sah (contoh benar: #FFC24B)."
        if (!TepiBingkai.sah(gayaTepi)) galat += "Gaya tepi tidak dikenal."
        if (sudutDp !in 0..40) galat += "Sudut bingkai harus 0–40."
        if (tebalDp !in 1..6) galat += "Ketebalan garis harus 1–6."
        if (badge.length > 12) galat += "Penanda maksimal 12 huruf (mis. LIVE)."
        return HasilBingkai(galat)
    }

    /** Benar bila string berupa #RRGGBB atau #AARRGGBB. */
    fun hexSah(nilai: String): Boolean {
        val bersih = nilai.trim().removePrefix("#")
        if (bersih.length != 6 && bersih.length != 8) return false
        return bersih.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
    }

    /** Id unik untuk bingkai baru; berbasis waktu agar tidak bertabrakan. */
    fun idBaru(sekarang: Long, urut: Int): String =
        "kustom-" + sekarang.toString(36) + "-" + urut.coerceAtLeast(0).toString(36)

    /**
     * Memeriksa berkas gambar yang diunggah. Mengembalikan null bila sah,
     * atau alasan penolakan yang siap ditampilkan.
     */
    fun periksaUnggahan(namaBerkas: String, ukuranBytes: Long): String? {
        val ext = namaBerkas.substringAfterLast('.', "").lowercase()
        if (ext !in ekstensiSah) return "Berkas harus gambar PNG, JPG, atau WEBP."
        if (ukuranBytes <= 0L) return "Berkas kosong."
        if (ukuranBytes > MAKS_BERKAS_BYTES) {
            val mb = String.format("%.1f", ukuranBytes / 1024.0 / 1024.0)
            return "Ukuran berkas $mb MB — maksimal 3 MB agar tetap ringan saat live."
        }
        return null
    }

    fun masihBisaTambah(jumlahSekarang: Int): Boolean = jumlahSekarang < MAKS_BINGKAI

    /**
     * Menyusun teks pelat nama untuk perintah remote: baris pertama nama, baris
     * kedua jabatan. Nama kosong menghasilkan teks kosong (= kembali ke agenda).
     */
    fun susunPelat(nama: String, jabatan: String): String {
        val n = nama.trim().take(40)
        if (n.isBlank()) return ""
        val j = jabatan.trim().take(48)
        return if (j.isBlank()) n else n + "\n" + j
    }

    /**
     * Membaca teks pelat dari remote. Mengembalikan nama (boleh kosong = pakai
     * data agenda) dan jabatan (null bila tidak diisi).
     */
    fun uraiPelat(teks: String): Pair<String, String?> {
        val bagian = teks.trim().split("\n", limit = 2)
        val nama = bagian.firstOrNull()?.trim().orEmpty().take(40)
        if (nama.isBlank()) return "" to null
        val jabatan = bagian.getOrNull(1)?.trim()?.take(48)?.takeIf { it.isNotBlank() }
        return nama to jabatan
    }

    /** Nama berkas gambar yang aman untuk disimpan di penyimpanan aplikasi. */
    fun namaBerkasAman(id: String, namaAsli: String): String {
        val ext = namaAsli.substringAfterLast('.', "png").lowercase()
        val extAman = if (ext in ekstensiSah) ext else "png"
        val dasar = id.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "bingkai" }
        return "$dasar.$extAman"
    }
}
