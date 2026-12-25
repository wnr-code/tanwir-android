package com.tanwir.majelisdisplay.data.font

/**
 * Pilihan font yang selalu tersedia di perangkat (tanpa unduhan).
 * Nilainya disimpan pada `SlideEntity.fontPath` dengan awalan [FontCatalog.BUILTIN_PREFIX].
 */
data class BuiltinFont(
    val value: String,
    val label: String,
    val hint: String
)

/**
 * Font yang dapat diunduh langsung dari dalam aplikasi (sekali unduh, lalu 100% offline).
 *
 * Sumber: repositori resmi Google Fonts (`github.com/google/fonts`, lisensi OFL —
 * bebas dipakai komersial). `repoPath` adalah folder font di repositori tersebut.
 */
data class DownloadableFont(
    val id: String,
    val label: String,
    val script: String,
    val hint: String,
    val repoPath: String,
    val fileName: String,
    val approxKb: Int
) {
    /** Nama berkas lokal yang aman dipakai di penyimpanan internal. */
    val localName: String get() = id + ".ttf"
}

object FontCatalog {

    /** Awalan penanda font bawaan: `builtin:serif`, `builtin:mono`, dst. */
    const val BUILTIN_PREFIX = "builtin:"

    /** Nilai `fontPath` untuk "ikut tema" (font bawaan aplikasi). */
    const val INHERIT = ""

    val builtin: List<BuiltinFont> = listOf(
        BuiltinFont(INHERIT, "Ikut Tema", "Mengikuti font tema acara — paling aman."),
        BuiltinFont("" + BUILTIN_PREFIX + "sans", "Sans", "Bersih & modern untuk teks Latin."),
        BuiltinFont("" + BUILTIN_PREFIX + "serif", "Serif / Naskh", "Klasik; cocok untuk teks Arab."),
        BuiltinFont("" + BUILTIN_PREFIX + "mono", "Monospace", "Lebar seragam, seperti teks berjalan."),
        BuiltinFont("" + BUILTIN_PREFIX + "cursive", "Cursive", "Gaya tulisan tangan."),
        BuiltinFont("" + BUILTIN_PREFIX + "sans-serif-condensed", "Condensed", "Ringkas — untuk judul panjang.")
    )

    /**
     * Katalog unduhan: font kaligrafi Arab & Latin populer. Semua dari Google Fonts (OFL).
     */
    val downloadable: List<DownloadableFont> = listOf(
        DownloadableFont(
            "amiri", "Amiri", "Arab", "Naskh klasik — standar mushaf & kitab.",
            "ofl/amiri", "Amiri-Regular.ttf", 430
        ),
        DownloadableFont(
            "scheherazade", "Scheherazade New", "Arab", "Harakat jelas & lebar — mudah dibaca dari jauh.",
            "ofl/scheherazadenew", "ScheherazadeNew-Regular.ttf", 520
        ),
        DownloadableFont(
            "lateef", "Lateef", "Arab", "Ringkas & elegan untuk terjemahan berdampingan.",
            "ofl/lateef", "Lateef-Regular.ttf", 460
        ),
        DownloadableFont(
            "noto-naskh", "Noto Naskh Arabic", "Arab", "Naskh netral, sangat lengkap (variabel).",
            "ofl/notonaskharabic", "NotoNaskhArabic%5Bwght%5D.ttf", 200
        ),
        DownloadableFont(
            "reem-kufi", "Reem Kufi", "Arab", "Kufi geometris — modern untuk judul (variabel).",
            "ofl/reemkufi", "ReemKufi%5Bwght%5D.ttf", 90
        ),
        DownloadableFont(
            "noto-kufi", "Noto Kufi Arabic", "Arab", "Kufi tegas, kuat untuk layar besar (variabel).",
            "ofl/notokufiarabic", "NotoKufiArabic%5Bwght%5D.ttf", 130
        ),
        DownloadableFont(
            "el-messiri", "El Messiri", "Arab + Latin", "Humanis modern untuk judul dwibahasa (variabel).",
            "ofl/elmessiri", "ElMessiri%5Bwght%5D.ttf", 200
        ),
        DownloadableFont(
            "cairo", "Cairo", "Arab + Latin", "Sans populer, pas untuk teks berjalan (variabel).",
            "ofl/cairo", "Cairo%5Bslnt%2Cwght%5D.ttf", 320
        ),
        DownloadableFont(
            "katibeh", "Katibeh", "Arab", "Kaligrafi dekoratif untuk judul acara.",
            "ofl/katibeh", "Katibeh-Regular.ttf", 120
        ),
        DownloadableFont(
            "aref-ruqaa", "Aref Ruqaa", "Arab", "Gaya Ruq'ah klasik, tegas & berwibawa.",
            "ofl/arefruqaa", "ArefRuqaa-Regular.ttf", 210
        ),
        DownloadableFont(
            "harmattan", "Harmattan", "Arab + Latin", "Ringan & cepat dirender di HP lama.",
            "ofl/harmattan", "Harmattan-Regular.ttf", 180
        )
    )

    /** Label ringkas untuk sebuah nilai `fontPath` (untuk chip/ringkasan). */
    fun labelOf(fontPath: String): String {
        if (fontPath.isBlank()) return "Ikut Tema"
        builtin.firstOrNull { it.value == fontPath }?.let { return it.label }
        downloadable.firstOrNull { localNameOf(it) == fontPath.substringAfterLast('/') }?.let { return it.label }
        return fontPath.substringAfterLast('/')
    }

    fun localNameOf(font: DownloadableFont): String = font.localName

    fun byId(id: String): DownloadableFont? = downloadable.firstOrNull { it.id == id }
}
