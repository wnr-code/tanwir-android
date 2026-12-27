package com.tanwir.studio.domain

/**
 * Hitungan kontras warna yang murni Kotlin (tanpa `android.graphics.Color`),
 * supaya bisa diuji di JVM (Iterasi 78).
 *
 * Alasan keberadaan: tema aplikasi punya 13 palet, masing-masing punya warna
 * latar, teks, dan aksen sendiri. Dulu `lightScheme()` di `Theme.kt` memakai
 * latar & teks yang **sama untuk semua tema terang** (sehingga semua tema terang
 * terlihat hijau-putih), sedangkan `darkScheme()` mengikuti palet. Akibatnya
 * kontras teks tidak pernah diperiksa: tema tertentu bisa menghasilkan teks yang
 * sulit dibaca. Di sini warna dihitung, dicampur, dan diperiksa secara eksplisit.
 *
 * Rumus: WCAG 2.1 — luminans relatif lalu rasio (L1 + 0,05) / (L2 + 0,05).
 */
object TemaKontras {

    /** Ambang teks biasa WCAG AA. */
    const val AMBANG_TEKS = 4.5

    /** Ambang teks besar/ikon (≥ 18,66 px tebal atau ≥ 24 px). */
    const val AMBANG_BESAR = 3.0

    private fun kanal(hex: String, geser: Int): Double {
        val bersih = hex.trim().removePrefix("#")
        val mulai = if (bersih.length >= 8) 2 + geser else geser
        val dua = bersih.substring(mulai, mulai + 2)
        return dua.toInt(16) / 255.0
    }

    private fun linear(nilai: Double): Double =
        if (nilai <= 0.03928) nilai / 12.92 else Math.pow((nilai + 0.055) / 1.055, 2.4)

    /** Luminans relatif 0…1. Warna yang tidak bisa dibaca dianggap putih. */
    fun luminans(hex: String): Double = runCatching {
        val r = linear(kanal(hex, 0))
        val g = linear(kanal(hex, 2))
        val b = linear(kanal(hex, 4))
        0.2126 * r + 0.7152 * g + 0.0722 * b
    }.getOrDefault(1.0)

    /** Rasio kontras 1…21 antara dua warna. */
    fun kontras(a: String, b: String): Double {
        val la = luminans(a)
        val lb = luminans(b)
        val terang = maxOf(la, lb)
        val gelap = minOf(la, lb)
        return (terang + 0.05) / (gelap + 0.05)
    }

    /** Mencampur dua warna; `t` = 0 menghasilkan [a], `t` = 1 menghasilkan [b]. */
    fun campur(a: String, b: String, t: Float): String {
        val k = t.coerceIn(0f, 1f)
        val hasil = StringBuilder("#")
        for (geser in intArrayOf(0, 2, 4)) {
            val ka = (kanal(a, geser) * 255).toInt().coerceIn(0, 255)
            val kb = (kanal(b, geser) * 255).toInt().coerceIn(0, 255)
            val nilai = (ka + (kb - ka) * k).toInt().coerceIn(0, 255)
            hasil.append(nilai.toString(16).padStart(2, '0'))
        }
        return hasil.toString().uppercase()
    }

    /**
     * Mengembalikan [kandidat] bila kontrasnya cukup terhadap [latar]; bila tidak,
     * memilih hitam atau putih mana pun yang paling terbaca. Jadi teks tidak pernah
     * "hilang" walau palet tema kurang berhati-hati.
     */
    fun teksTerbaca(latar: String, kandidat: String, ambang: Double = AMBANG_TEKS): String {
        if (kontras(latar, kandidat) >= ambang) return kandidat.uppercase()
        return if (kontras(latar, "#000000") >= kontras(latar, "#FFFFFF")) "#000000" else "#FFFFFF"
    }

    /**
     * Menjaga [warna] tetap dikenali (tidak diganti hitam/putih) tetapi cukup
     * terbaca di atas [latar]: warna didekatkan ke hitam (bila latar terang) atau
     * ke putih (bila latar gelap) bertahap sampai ambang tercapai.
     *
     * Dipakai untuk warna status ("Sedang berlangsung", "Selesai", "Dilewati")
     * yang dulu dipaku hijau/oranye muda sehingga nyaris tak terbaca pada tema
     * terang.
     */
    fun aman(latar: String, warna: String, ambang: Double = AMBANG_TEKS): String {
        if (kontras(latar, warna) >= ambang) return warna.uppercase()
        val tujuan = if (luminans(latar) > 0.5) "#000000" else "#FFFFFF"
        var langkah = 0
        while (langkah < 20) {
            langkah++
            val coba = campur(warna, tujuan, langkah * 0.08f)
            if (kontras(latar, coba) >= ambang) return coba
        }
        return teksTerbaca(latar, warna, ambang)
    }
}
