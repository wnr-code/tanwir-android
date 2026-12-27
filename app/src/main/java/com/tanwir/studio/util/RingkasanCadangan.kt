package com.tanwir.studio.util

/**
 * Penyusun ringkasan isi berkas cadangan (Iterasi 61–62).
 *
 * Sebelumnya pengguna menekan "Pulihkan" tanpa tahu isi berkasnya — padahal
 * pemulihan MENGGANTI seluruh acara. Sekarang isi berkas dibaca lebih dulu dan
 * ditampilkan dalam bahasa awam: "3 acara · 24 slide · …".
 *
 * Fungsi ini sengaja bebas Android (tanpa Context) supaya bisa diuji unit di
 * JVM: kesalahan format di sini langsung terlihat sebelum APK dibangun.
 */
object RingkasanCadangan {

    /** Jumlah isi cadangan; semua bidang bersifat opsional (berkas lama). */
    data class Isi(
        val acara: Int = 0,
        val slide: Int = 0,
        val agenda: Int = 0,
        val media: Int = 0,
        val template: Int = 0,
        val gayaFavorit: Int = 0,
        /** Jumlah berkas media fisik di dalam ZIP (0 = berkas JSON biasa). */
        val berkasZip: Int = 0,
        /** Ukuran total berkas media di dalam ZIP. */
        val byteZip: Long = 0,
        /**
         * Ringkasan pengaturan tampilan yang ikut dipulihkan
         * (Iterasi 68): "Navigasi kanan • dock terbuka • 2/4 panel terbuka".
         * Ditampilkan pada baris kedua (Iterasi 69).
         */
        val tampilan: String? = null,
        /**
         * Tema & mode gelap yang ikut dipulihkan (Iterasi 74):
         * "Soft Tactile 3D · mode ikut sistem".
         */
        val tema: String? = null
    )

    /**
     * Ringkasan satu baris. Bagian nol tidak ditampilkan agar tidak bertele-tele;
     * bila semuanya nol, dikatakan terus terang bahwa berkasnya kosong.
     */
    fun teks(isi: Isi): String {
        val bagian = mutableListOf<String>()
        if (isi.acara > 0) bagian += "${isi.acara} acara"
        if (isi.slide > 0) bagian += "${isi.slide} slide"
        if (isi.agenda > 0) bagian += "${isi.agenda} agenda"
        if (isi.media > 0) bagian += "${isi.media} media"
        if (isi.template > 0) bagian += "${isi.template} template pribadi"
        if (isi.gayaFavorit > 0) bagian += "${isi.gayaFavorit} gaya teks berjalan"
        if (isi.berkasZip > 0) {
            bagian += "${isi.berkasZip} berkas media (${ukuran(isi.byteZip)})"
        }
        val data = if (bagian.isEmpty()) "Berkas cadangan ini tidak berisi data"
        else bagian.joinToString(" · ")
        // Iterasi 69: pengaturan tampilan dipisah ke baris kedua agar kalimatnya
        // tidak menjadi satu baris panjang yang terpotong di layar 360 dp.
        val tampilan = isi.tampilan?.trim()
        val tema = isi.tema?.trim()
        var hasil = data
        if (!tampilan.isNullOrBlank()) hasil += "\nTampilan: $tampilan"
        if (!tema.isNullOrBlank()) hasil += "\nTema: $tema"
        return hasil
    }

    /**
     * Ukuran dalam gaya bahasa Indonesia: pemisah desimal koma
     * ("42,3 MB"), bukan titik. Dihitung tanpa Locale perangkat agar hasilnya
     * sama di semua HP dan bisa diuji.
     */
    fun ukuran(bytes: Long): String {
        val kb = 1024.0
        val mb = kb * 1024
        val gb = mb * 1024
        return when {
            bytes >= gb -> "%.1f GB".format(java.util.Locale.US, bytes / gb).gantiTitik()
            bytes >= mb -> "%.1f MB".format(java.util.Locale.US, bytes / mb).gantiTitik()
            bytes >= kb -> "%.0f KB".format(java.util.Locale.US, bytes / kb)
            else -> "$bytes B"
        }
    }

    private fun String.gantiTitik(): String = replace('.', ',')

    /**
     * Nama berkas cadangan berlabel tanggal — dipakai saat mengekspor agar
     * pengguna tidak tertukar antara "cadangan lama" dan "cadangan baru".
     * Contoh: `tanwir-cadangan-2026-12-25-1930.zip`.
     */
    fun namaBerkas(waktuEpochMillis: Long, zip: Boolean): String {
        val pola = java.text.SimpleDateFormat("yyyy-MM-dd-HHmm", java.util.Locale.US)
        val cap = pola.format(java.util.Date(waktuEpochMillis))
        return if (zip) "tanwir-cadangan-$cap.zip" else "tanwir-cadangan-$cap.json"
    }
}
