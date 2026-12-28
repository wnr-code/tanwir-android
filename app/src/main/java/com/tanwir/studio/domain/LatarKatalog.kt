package com.tanwir.studio.domain

/**
 * Katalog **latar template** per kategori (Iterasi 94).
 *
 * Permintaan pengguna: "Setiap latar template beda-beda, sesuai dengan kategori…
 * buatlah yang banyak, berlaku untuk semua kategori."
 *
 * Cara kerjanya:
 *  - setiap butir punya dua warna latar ([LatarTemplate.bg1], [LatarTemplate.bg2]),
 *    satu warna aksen, satu [NuansaOrnamen], dan satu `variasi` gambar;
 *  - [cocok] mencocokkan warna slide dengan butir yang paling dekat, sehingga
 *    **setiap template bawaan** (paletnya unik) otomatis mendapat latar & ornamen
 *    yang berbeda tanpa perlu kolom baru di basis data;
 *  - bila warna slide diubah pengguna, latar ikut menyesuaikan diri ke warna
 *    terdekat — bukan jatuh ke satu latar yang sama untuk semua orang.
 *
 * Semua hitungan di sini murni (tanpa Android) dan diuji di JVM.
 */
data class LatarTemplate(
    val id: String,
    val nama: String,
    /** Salah satu dari [KategoriAcara] urutan. */
    val kategori: String,
    val keterangan: String,
    val bg1: String,
    val bg2: String,
    val accent: String,
    val nuansa: String,
    /** 0–3: variasi gambar di dalam satu nuansa, supaya tidak kembar. */
    val variasi: Int = 0,
    /** Nama template bawaan yang memakai palet ini (kosong = latar umum). */
    val temaId: String = ""
)

object LatarKatalog {

    private fun l(
        id: String,
        nama: String,
        kategori: String,
        keterangan: String,
        bg1: String,
        bg2: String,
        accent: String,
        nuansa: String,
        variasi: Int = 0,
        temaId: String = ""
    ) = LatarTemplate(id, nama, kategori, keterangan, bg1, bg2, accent, nuansa, variasi, temaId)

    /**
     * Empat puluh latar siap pakai.
     *
     * Urutannya mengikuti kategori: kajian → ramadhan → maulid → Isra Mikraj →
     * pesantren → keislaman umum → walimah → seminar → siaran → umum.
     */
    val semua: List<LatarTemplate> = listOf(
        // ----------------------------------------------------------- Kajian
        l(
            "kajian-zamrud", "Zamrud Kajian", KategoriAcara.KAJIAN,
            "Hijau zamrud pekat dengan bintang delapan berputar — latar paling umum " +
                "untuk pengajian rutin.",
            "#0A1712", "#123C2C", "#34B27B", NuansaOrnamen.ARABESQUE, 0, "islamic-emerald"
        ),
        l(
            "kajian-masjid-tua", "Masjid Tua", KategoriAcara.KAJIAN,
            "Hijau tua dan emas tua dengan ornamen arabesque di setiap sudut.",
            "#06302E", "#0A4A44", "#C9A227", NuansaOrnamen.ARABESQUE, 1, "classic-islamic"
        ),
        l(
            "kajian-haul", "Haul & Ziarah", KategoriAcara.KAJIAN,
            "Hijau lumut gelap dengan bintang yang berdenyut tenang; cocok untuk haul.",
            "#0B1F16", "#14342A", "#C8A951", NuansaOrnamen.ARABESQUE, 2, "haul-akbar"
        ),
        l(
            "kajian-tabligh", "Tabligh Akbar", KategoriAcara.KAJIAN,
            "Biru malam dengan emas terang; panggung besar, jamaah banyak.",
            "#0B1B33", "#123156", "#F2B33D", NuansaOrnamen.ARABESQUE, 3, "tabligh-akbar"
        ),
        l(
            "kajian-milad", "Milad Majelis", KategoriAcara.KAJIAN,
            "Hijau tua dengan aksen jingga hangat — nuansa syukuran milad.",
            "#0E1A12", "#1B3A28", "#E88C4A", NuansaOrnamen.ARABESQUE, 0, "milad"
        ),
        l(
            "kajian-tahlil", "Tahlil Malam", KategoriAcara.KAJIAN,
            "Nyaris hitam dengan abu-hijau sejuk; dzikir malam tanpa silau.",
            "#0A0F14", "#16212B", "#8FB8A8", NuansaOrnamen.ARABESQUE, 2, "tahlil-bersama"
        ),
        l(
            "kajian-tongeurun", "Tong Eurun Ngaji", KategoriAcara.KAJIAN,
            "Hijau malam dengan emas madu dan ornamen bintang delapan — dipakai contoh " +
                "kajian rutin malam Jum'at.",
            "#071A14", "#0F3327", "#E9C46A", NuansaOrnamen.ARABESQUE, 1, "kajian-rutin-jumat"
        ),

        // --------------------------------------------------------- Ramadhan
        l(
            "ramadhan-kareem", "Ramadhan Kareem", KategoriAcara.RAMADHAN,
            "Ungu malam dengan lentera bergoyang dan ketupat di sudut layar.",
            "#141034", "#2A1E5C", "#F2B234", NuansaOrnamen.LANTERNA, 0, "ramadan-kareem"
        ),
        l(
            "ramadhan-tarawih", "Lentera Tarawih", KategoriAcara.RAMADHAN,
            "Ungu tua dengan lentera lebih banyak dan cahaya keemasan.",
            "#1A0F2E", "#2E1B4F", "#F7C948", NuansaOrnamen.LANTERNA, 1
        ),
        l(
            "ramadhan-ketupat", "Ketupat & Bedug", KategoriAcara.RAMADHAN,
            "Hijau tua dengan ketupat besar dan bintang berkelip; khas kampung.",
            "#0E2419", "#16402B", "#E8C766", NuansaOrnamen.LANTERNA, 2
        ),
        l(
            "ramadhan-sahur", "Sahur Berbintang", KategoriAcara.RAMADHAN,
            "Biru malam dengan bintang sahur dan bulan sabit tipis.",
            "#0A1128", "#132347", "#9AB7E8", NuansaOrnamen.LANTERNA, 3
        ),
        l(
            "ramadhan-idul", "Idul Fitri", KategoriAcara.RAMADHAN,
            "Hijau muda bersih dengan emas lembut — setelah sebulan berpuasa.",
            "#EEF7F1", "#DCEFE3", "#C9A227", NuansaOrnamen.LANTERNA, 1
        ),

        // ----------------------------------------------------------- Maulid
        l(
            "maulid-nabi", "Maulid Nabi", KategoriAcara.MAULID,
            "Hijau tua dengan kaligrafi \"Muhammad\" bercahaya di sisi kanan.",
            "#04240F", "#0B3D1C", "#E3C24B", NuansaOrnamen.KALIGRAFI, 0, "maulid-nabi"
        ),
        l(
            "maulid-burdah", "Shalawat Burdah", KategoriAcara.MAULID,
            "Hijau zaitun dengan kaligrafi lebih besar dan cahaya keemasan.",
            "#131A0A", "#24320F", "#D9C05A", NuansaOrnamen.KALIGRAFI, 1
        ),
        l(
            "maulid-hadrah", "Hadrah & Rebana", KategoriAcara.MAULID,
            "Marun hangat dengan kaligrafi kecil dan ornamen islami di sudut.",
            "#1F0F14", "#3A1A22", "#E8B04B", NuansaOrnamen.KALIGRAFI, 2
        ),
        l(
            "maulid-muhammad", "Kaligrafi Muhammad", KategoriAcara.MAULID,
            "Biru malam dengan kaligrafi perak-ungu; nuansa maulid modern.",
            "#0B1024", "#16204A", "#C9B6F2", NuansaOrnamen.KALIGRAFI, 3
        ),

        // -------------------------------------------------------- Isra Mikraj
        l(
            "isra-mikraj", "Isra Mikraj", KategoriAcara.ISRA_MIRAJ,
            "Biru malam dengan kubah & menara di bawah, bintang berkelip.",
            "#050B1E", "#0E1B3E", "#9EC3E8", NuansaOrnamen.MIRAJ, 0, "isra-mikraj"
        ),
        l(
            "isra-perjalanan", "Perjalanan Malam", KategoriAcara.ISRA_MIRAJ,
            "Ungu malam dengan berkas cahaya naik yang lebih terang.",
            "#070417", "#120C33", "#A9A0F0", NuansaOrnamen.MIRAJ, 1
        ),
        l(
            "isra-sidratul", "Sidratul Muntaha", KategoriAcara.ISRA_MIRAJ,
            "Biru langit dengan bintang rapat dan kubah kecil di kaki layar.",
            "#04121F", "#0A2135", "#7FD4E8", NuansaOrnamen.MIRAJ, 2
        ),
        l(
            "isra-aqsha", "Masjidil Aqsha", KategoriAcara.ISRA_MIRAJ,
            "Hijau malam dengan kubah besar dan menara kembar.",
            "#0A1B12", "#123528", "#88BB9C", NuansaOrnamen.MIRAJ, 3
        ),

        // -------------------------------------------------------- Pesantren
        l(
            "pesantren-hangat", "Pesantren", KategoriAcara.PESANTREN,
            "Cokelat kayu dengan kubah, tumpukan kitab, dan pagar bambu.",
            "#2B1D12", "#46301C", "#D8B36A", NuansaOrnamen.PESANTREN, 0, "pesantren"
        ),
        l(
            "pesantren-khataman", "Khataman Santri", KategoriAcara.PESANTREN,
            "Biru malam dengan kitab terbuka dan bintang kecil.",
            "#08131F", "#0F2438", "#6FB3E0", NuansaOrnamen.PESANTREN, 1, "khataman"
        ),
        l(
            "pesantren-haflah", "Haflah Wisuda", KategoriAcara.PESANTREN,
            "Ungu tua dengan emas; panggung wisuda santri.",
            "#1B1030", "#2C1A50", "#E4B33E", NuansaOrnamen.PESANTREN, 2, "haflah"
        ),
        l(
            "pesantren-kobong", "Kobong Bambu", KategoriAcara.PESANTREN,
            "Hijau dedaunan dengan pagar bambu rapat dan bulan sabit.",
            "#12210F", "#1E3A18", "#B9C76A", NuansaOrnamen.PESANTREN, 3
        ),

        // --------------------------------------------------- Keislaman umum
        l(
            "islami-gold", "Luxury Gold", KategoriAcara.ISLAMI,
            "Hitam pekat dengan emas; ornamen arabesque besar dan tenang.",
            "#101014", "#1C1C24", "#D4AF37", NuansaOrnamen.ARABESQUE, 2, "luxury-gold"
        ),
        l(
            "islami-elegan", "Elegan Islami", KategoriAcara.ISLAMI,
            "Marun lembut dengan ornamen arabesque tipis.",
            "#2A1216", "#3E1D24", "#D8A48F", NuansaOrnamen.ARABESQUE, 3, "elegant-event"
        ),
        l(
            "islami-terang", "Putih Sederhana", KategoriAcara.ISLAMI,
            "Putih bersih tanpa ornamen ramai — untuk ruangan terang.",
            "#FAFAFA", "#EFEFEF", "#1A1A1A", NuansaOrnamen.BOKEH, 0, "modern-minimal"
        ),

        // ----------------------------------------------------------- Walimah
        l(
            "walimah-rose", "Walimah Rose", KategoriAcara.WALIMAH,
            "Marun rose dengan lengkung bunga pelaminan.",
            "#2A1216", "#3E1D24", "#B76E79", NuansaOrnamen.BUNGA, 0, "wedding"
        ),
        l(
            "walimah-putih", "Pelaminan Putih", KategoriAcara.WALIMAH,
            "Putih tulang dengan bunga rose lembut berguguran.",
            "#FBF6F1", "#F3E4DC", "#B76E79", NuansaOrnamen.BUNGA, 1
        ),
        l(
            "walimah-aqiqah", "Aqiqah Hijau", KategoriAcara.WALIMAH,
            "Hijau mint terang dengan bunga kecil dan dedaunan.",
            "#EEF7F1", "#DCEFE3", "#2E8B57", NuansaOrnamen.BUNGA, 2, "aqiqah"
        ),
        l(
            "walimah-pengantin", "Bunga Pengantin", KategoriAcara.WALIMAH,
            "Merah muda pucat dengan kelopak yang melayang turun.",
            "#FBF3F4", "#F5E3E7", "#A85768", NuansaOrnamen.BUNGA, 3, "walimah"
        ),

        // ----------------------------------------------------------- Seminar
        l(
            "seminar-biru", "Seminar Biru", KategoriAcara.SEMINAR,
            "Biru dinas dengan garis geometri bergerak; rapi dan formal.",
            "#0B2545", "#134074", "#38B6FF", NuansaOrnamen.GEOMETRI, 0, "seminar"
        ),
        l(
            "webinar-ungu", "Webinar", KategoriAcara.SEMINAR,
            "Biru-ungu dengan garis tipis; enak dibaca di laptop.",
            "#0E1224", "#1A2242", "#7C9CFF", NuansaOrnamen.GEOMETRI, 1, "webinar-panel"
        ),
        l(
            "seminar-modern", "Modern Minimal", KategoriAcara.SEMINAR,
            "Putih bersih dengan satu garis aksen bergerak.",
            "#FAFAFA", "#EFEFEF", "#111111", NuansaOrnamen.GEOMETRI, 2
        ),
        l(
            "seminar-neon", "Neon Malam", KategoriAcara.SEMINAR,
            "Hitam-ungu dengan garis neon; anak muda & komunitas.",
            "#0A0A12", "#14102A", "#F72585", NuansaOrnamen.GEOMETRI, 3, "modern-neon"
        ),

        // ------------------------------------------------------------ Siaran
        l(
            "siaran-kajian", "Kajian Live", KategoriAcara.SIARAN,
            "Hijau siaran dengan garis tipis; tidak menutupi tayangan kamera.",
            "#07160F", "#0E2A1D", "#4BD38C", NuansaOrnamen.GEOMETRI, 0, "live-broadcast"
        ),
        l(
            "siaran-youtube", "Siaran YouTube", KategoriAcara.SIARAN,
            "Hitam dengan merah siaran.",
            "#0A0A0A", "#1A1A1A", "#FF3D3D", NuansaOrnamen.GEOMETRI, 1, "youtube-live"
        ),
        l(
            "siaran-facebook", "Siaran Facebook", KategoriAcara.SIARAN,
            "Biru siaran dengan garis lengkung.",
            "#0A1428", "#10305E", "#3B82F6", NuansaOrnamen.GEOMETRI, 2, "facebook-live"
        ),
        l(
            "overlay-bening", "Overlay Bening", KategoriAcara.SIARAN,
            "Hitam transparan dengan cahaya emas tipis; untuk menumpang di OBS-less.",
            "#000000", "#0A0A0A", "#F2C879", NuansaOrnamen.BOKEH, 0, "overlay-obs"
        ),

        // -------------------------------------------------------------- Umum
        l(
            "umum-kuis", "Kuis Ceria", KategoriAcara.UMUM,
            "Biru tua dengan kuning cerah; papan skor & kuis.",
            "#101A3D", "#1B2A63", "#FFD166", NuansaOrnamen.GEOMETRI, 2, "quiz-islami"
        ),
        l(
            "umum-gameshow", "Game Show", KategoriAcara.UMUM,
            "Ungu panggung dengan pink neon.",
            "#180A2B", "#2A1250", "#FF7AC8", NuansaOrnamen.GEOMETRI, 3, "game-show-score"
        ),
        l(
            "umum-hangat", "Cahaya Hangat", KategoriAcara.UMUM,
            "Lingkaran cahaya lembut; aman untuk acara apa pun.",
            "#1A1A1A", "#262626", "#F2C879", NuansaOrnamen.BOKEH, 1
        ),
        l(
            "umum-langit", "Langit Sore", KategoriAcara.UMUM,
            "Biru langit dengan cahaya jingga tipis.",
            "#12233A", "#1E3A57", "#F2A65A", NuansaOrnamen.BOKEH, 2
        )
    )

    val jumlah: Int get() = semua.size

    fun byId(id: String?): LatarTemplate? = semua.firstOrNull { it.id == id }

    /** Latar bawaan sebuah kategori: butir pertama pada kategori tersebut. */
    fun bawaan(kategori: String?): LatarTemplate {
        val id = KategoriAcara.info(kategori).id
        return semua.firstOrNull { it.kategori == id }
            ?: semua.first()
    }

    fun untukKategori(kategori: String?): List<LatarTemplate> {
        val id = KategoriAcara.info(kategori).id
        val milik = semua.filter { it.kategori == id }
        return if (milik.isEmpty()) semua else milik
    }

    /** Latar milik template bawaan tertentu (mis. "ramadan-kareem"). */
    fun untukTema(temaId: String?): LatarTemplate? =
        semua.firstOrNull { it.temaId.isNotBlank() && it.temaId == temaId }

    /** Semua kategori yang benar-benar punya latar. */
    fun kategoriTerpakai(): List<String> =
        KategoriAcara.urutan.filter { kategori -> semua.any { it.kategori == kategori } }

    // --------------------------------------------------------------- warna

    private fun rgb(hex: String): Triple<Int, Int, Int> {
        val bersih = hex.trim().removePrefix("#")
        val isi = if (bersih.length >= 8) bersih.takeLast(6) else bersih.padStart(6, '0')
        fun bagi(i: Int): Int = isi.substring(i, i + 2).toIntOrNull(16) ?: 0
        return Triple(bagi(0), bagi(2), bagi(4))
    }

    /** Jarak warna 0..1 (0 = sama). Bobot mata manusia: hijau paling dominan. */
    fun jarakWarna(a: String, b: String): Float {
        val (r1, g1, b1) = rgb(a)
        val (r2, g2, b2) = rgb(b)
        val dr = (r1 - r2).toFloat()
        val dg = (g1 - g2).toFloat()
        val db = (b1 - b2).toFloat()
        val kuadrat = 0.30f * dr * dr + 0.59f * dg * dg + 0.11f * db * db
        return kotlin.math.sqrt(kuadrat) / 255f
    }

    /**
     * Latar yang paling cocok untuk sepasang warna slide.
     *
     * Warna aksen diberi bobot lebih besar karena dialah yang menentukan "rasa"
     * sebuah template (emas, perak, neon, merah siaran), sedangkan latar gelap
     * sering mirip satu sama lain.
     */
    fun cocok(bg: String, accent: String): LatarTemplate {
        semua.firstOrNull {
            it.bg1.equals(bg, true) && it.accent.equals(accent, true)
        }?.let { return it }
        var terbaik = semua.first()
        var jarakTerbaik = Float.MAX_VALUE
        for (butir in semua) {
            val jarak = 0.45f * jarakWarna(butir.bg1, bg) + 0.55f * jarakWarna(butir.accent, accent)
            if (jarak < jarakTerbaik) {
                jarakTerbaik = jarak
                terbaik = butir
            }
        }
        return terbaik
    }

    /** Ringkasan satu baris untuk kartu info: "Zamrud Kajian · Kajian". */
    fun ringkas(latar: LatarTemplate): String =
        latar.nama + " · " + KategoriAcara.label(latar.kategori) + " · " +
            NuansaOrnamen.namaPendek(latar.nuansa) +
            if (latar.variasi > 0) " #" + (latar.variasi + 1) else ""
}
