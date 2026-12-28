package com.tanwir.studio.domain

/**
 * Nuansa ornamen (Iterasi 94) — "set ornamen" yang digambar beranimasi di latar.
 *
 * Satu kategori acara memakai satu nuansa (lihat [KategoriAcara]), tetapi tiap
 * varian latar di dalam kategori yang sama boleh memilih variasi gambar yang
 * berbeda (lihat `LatarTemplate.variasi`), sehingga **dua template dalam
 * kategori yang sama tetap tidak kembar**.
 */
object NuansaOrnamen {

    const val ARABESQUE = "ARABESQUE"
    const val LANTERNA = "LANTERNA"
    const val KALIGRAFI = "KALIGRAFI"
    const val MIRAJ = "MIRAJ"
    const val PESANTREN = "PESANTREN"
    const val BUNGA = "BUNGA"
    const val GEOMETRI = "GEOMETRI"
    const val BOKEH = "BOKEH"

    val semua: List<String> = listOf(
        ARABESQUE, LANTERNA, KALIGRAFI, MIRAJ, PESANTREN, BUNGA, GEOMETRI, BOKEH
    )

    fun sah(nilai: String?): Boolean = nilai?.uppercase() in semua

    fun sahAtauBawaan(nilai: String?): String =
        if (sah(nilai)) nilai!!.uppercase() else BOKEH

    fun label(nilai: String?): String = when (sahAtauBawaan(nilai)) {
        ARABESQUE -> "Bintang delapan berputar"
        LANTERNA -> "Lentera & ketupat bergoyang"
        KALIGRAFI -> "Kaligrafi bercahaya"
        MIRAJ -> "Kubah, menara & bintang"
        PESANTREN -> "Kubah, kitab & pagar bambu"
        BUNGA -> "Bunga & lengkung pelaminan"
        GEOMETRI -> "Garis geometri bergerak"
        else -> "Lingkaran cahaya"
    }

    /** Alasan dalam bahasa manusia — dipakai di kartu info & panduan. */
    fun penjelasan(nilai: String?): String = when (sahAtauBawaan(nilai)) {
        ARABESQUE ->
            "Pola bintang delapan khas mushaf berputar sangat pelan; familiar untuk " +
                "jamaah kajian dan tidak mengganggu bacaan."
        LANTERNA ->
            "Lentera bergoyang di bagian atas dan ketupat di sudut bawah — penanda " +
                "Ramadhan yang langsung dikenali."
        KALIGRAFI ->
            "Kaligrafi \"Muhammad\" bersinar pelan di sisi kanan, dikelilingi ornamen " +
                "islami yang berdenyut."
        MIRAJ ->
            "Kubah dan menara masjid di bawah, bintang berkelip, dan berkas cahaya " +
                "naik — mengingatkan perjalanan malam."
        PESANTREN ->
            "Kubah, tumpukan kitab, dan pagar bambu pesantren — nuansa santri yang " +
                "hangat."
        BUNGA ->
            "Lengkung bunga pelaminan yang lembut, bergerak turun perlahan."
        GEOMETRI ->
            "Garis geometri tipis bergerak searah jarum jam; bersih dan netral."
        else -> "Lingkaran cahaya lembut yang mengapung; aman untuk acara apa pun."
    }

    /** Versi pendek untuk chip kecil. */
    fun namaPendek(nilai: String?): String = when (sahAtauBawaan(nilai)) {
        ARABESQUE -> "Arabesque"
        LANTERNA -> "Lentera"
        KALIGRAFI -> "Kaligrafi"
        MIRAJ -> "Miraj"
        PESANTREN -> "Pesantren"
        BUNGA -> "Bunga"
        GEOMETRI -> "Geometri"
        else -> "Cahaya"
    }
}
