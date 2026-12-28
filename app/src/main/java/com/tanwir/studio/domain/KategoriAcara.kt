package com.tanwir.studio.domain

/**
 * Kategori acara & nuansa ornamennya (Iterasi 94).
 *
 * Permintaan pengguna: "Setiap latar template beda-beda, sesuai dengan kategori.
 * Kategori islami ada ornamen islami, Ramadhan ada lampu dan ketupat, Maulid ada
 * kaligrafi Muhammad dan ornamen islami, begitu juga Isra Miraj. Kategori
 * pesantren: ornamen pesantren. Semua ornamen beranimasi. Berlaku juga ornamen
 * untuk teks berjalan."
 *
 * Semua aturan di berkas ini **murni** (tanpa Android) supaya bisa diuji di JVM:
 * daftar kategori, label & alasan dalam bahasa manusia, padanan nuansa ornamen,
 * serta penebakan kategori dari teks kategori template yang sudah ada
 * ("Pengajian & majelis taklim", "Kegiatan Ramadan", …).
 */
object KategoriAcara {

    const val KAJIAN = "KAJIAN"
    const val ISLAMI = "ISLAMI"
    const val RAMADHAN = "RAMADHAN"
    const val MAULID = "MAULID"
    const val ISRA_MIRAJ = "ISRA_MIRAJ"
    const val PESANTREN = "PESANTREN"
    const val WALIMAH = "WALIMAH"
    const val SEMINAR = "SEMINAR"
    const val SIARAN = "SIARAN"
    const val UMUM = "UMUM"

    /**
     * Satu kategori: nama pendek, alasan dipakai, dan nuansa ornamennya.
     *
     * [warnaCiri] hanya dipakai sebagai petunjuk di layar ("kategori ini bernuansa
     * hijau–emas"), bukan untuk menggambar apa pun.
     */
    data class Info(
        val id: String,
        val nama: String,
        val penjelasan: String,
        val nuansa: String
    )

    /** Urutan tampil: momen keislaman dulu, lalu acara umum. */
    val urutan: List<String> = listOf(
        KAJIAN, RAMADHAN, MAULID, ISRA_MIRAJ, PESANTREN, ISLAMI,
        WALIMAH, SEMINAR, SIARAN, UMUM
    )

    private val peta: Map<String, Info> = mapOf(
        KAJIAN to Info(
            KAJIAN, "Kajian & majelis taklim",
            "Pengajian rutin, majelis taklim, tabligh akbar, haul. Ornamen geometri " +
                "bintang delapan yang berputar pelan — khas mushaf & masjid.",
            NuansaOrnamen.ARABESQUE
        ),
        ISLAMI to Info(
            ISLAMI, "Keislaman umum",
            "Acara keislaman yang tidak terikat momen tertentu. Ornamen arabesque " +
                "emas yang berdenyut halus.",
            NuansaOrnamen.ARABESQUE
        ),
        RAMADHAN to Info(
            RAMADHAN, "Ramadhan",
            "Tarawih, tadarus, buka bersama, sahur. Ornamen lampu lentera yang " +
                "bergoyang, ketupat, bulan sabit, dan bintang berkelip.",
            NuansaOrnamen.LANTERNA
        ),
        MAULID to Info(
            MAULID, "Maulid Nabi",
            "Maulid, shalawat, hadrah. Ornamen kaligrafi \"Muhammad\" yang bercahaya " +
                "dan ornamen islami di sudut layar.",
            NuansaOrnamen.KALIGRAFI
        ),
        ISRA_MIRAJ to Info(
            ISRA_MIRAJ, "Isra Mikraj",
            "Peringatan Isra Mikraj. Ornamen kubah & menara masjid, bintang yang " +
                "berkelip, dan berkas cahaya naik.",
            NuansaOrnamen.MIRAJ
        ),
        PESANTREN to Info(
            PESANTREN, "Pesantren & santri",
            "Kegiatan pesantren, khataman, haflah wisuda. Ornamen kubah, kitab " +
                "bertumpuk, dan pagar bambu pesantren.",
            NuansaOrnamen.PESANTREN
        ),
        WALIMAH to Info(
            WALIMAH, "Walimah & keluarga",
            "Pernikahan, resepsi, aqiqah. Ornamen bunga & lengkung pelaminan.",
            NuansaOrnamen.BUNGA
        ),
        SEMINAR to Info(
            SEMINAR, "Seminar & pelatihan",
            "Seminar, webinar, workshop. Ornamen garis geometri yang bergerak " +
                "searah jarum jam.",
            NuansaOrnamen.GEOMETRI
        ),
        SIARAN to Info(
            SIARAN, "Siaran live",
            "Siaran langsung, lower third, overlay. Ornamen garis siaran yang " +
                "ringan agar tidak menutupi tayangan.",
            NuansaOrnamen.GEOMETRI
        ),
        UMUM to Info(
            UMUM, "Umum",
            "Acara umum tanpa nuansa khusus. Ornamen lingkaran cahaya lembut.",
            NuansaOrnamen.BOKEH
        )
    )

    fun sah(nilai: String?): Boolean = nilai?.uppercase() in peta.keys

    fun info(nilai: String?): Info = peta[nilai?.uppercase()] ?: peta.getValue(UMUM)

    fun nama(nilai: String?): String = info(nilai).nama

    fun penjelasan(nilai: String?): String = info(nilai).penjelasan

    fun nuansa(nilai: String?): String = info(nilai).nuansa

    /** Label pendek untuk chip: tanpa kata "&" yang panjang. */
    fun label(nilai: String?): String = when (info(nilai).id) {
        KAJIAN -> "Kajian"
        ISLAMI -> "Islami"
        RAMADHAN -> "Ramadhan"
        MAULID -> "Maulid"
        ISRA_MIRAJ -> "Isra Mikraj"
        PESANTREN -> "Pesantren"
        WALIMAH -> "Walimah"
        SEMINAR -> "Seminar"
        SIARAN -> "Siaran"
        else -> "Umum"
    }

    /**
     * Menebak kategori dari teks kategori template yang sudah ada di basis data,
     * mis. "Kegiatan Ramadan" → [RAMADHAN], "Pengajian & majelis taklim" → [KAJIAN].
     */
    fun dariTeks(teks: String?): String {
        val t = teks?.lowercase().orEmpty()
        if (t.isBlank()) return UMUM
        return when {
            t.contains("ramad") || t.contains("tarawih") || t.contains("puasa") -> RAMADHAN
            t.contains("maulid") || t.contains("shalawat") || t.contains("hadrah") -> MAULID
            t.contains("isra") || t.contains("mikraj") || t.contains("mi'raj") -> ISRA_MIRAJ
            t.contains("pesantren") || t.contains("santri") || t.contains("khataman") ||
                t.contains("haflah") || t.contains("wisuda") -> PESANTREN
            // "Live Kajian"/"Siaran live & berita majelis" harus jadi SIARAN walau
            // memuat kata "kajian"/"majelis", jadi siaran diperiksa lebih dulu.
            t.contains("live") || t.contains("siaran") || t.contains("broadcast") ||
                t.contains("overlay") -> SIARAN
            t.contains("kajian") || t.contains("pengajian") || t.contains("taklim") ||
                t.contains("majelis") || t.contains("haul") || t.contains("tabligh") ||
                t.contains("tahlil") || t.contains("milad") -> KAJIAN
            t.contains("wedding") || t.contains("pernikahan") || t.contains("walimah") ||
                t.contains("aqiqah") || t.contains("resepsi") -> WALIMAH
            t.contains("seminar") || t.contains("webinar") || t.contains("workshop") ||
                t.contains("pelatihan") -> SEMINAR
            t.contains("islam") || t.contains("keislaman") -> ISLAMI
            else -> UMUM
        }
    }

    /** Ringkasan satu baris untuk keterangan tersembunyi / panduan. */
    fun ringkas(nilai: String?): String {
        val i = info(nilai)
        return i.nama + " · " + NuansaOrnamen.label(i.nuansa)
    }
}
