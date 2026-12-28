package com.tanwir.studio.domain

/**
 * Aturan sakelar layar yang dipakai perintah remote (Iterasi 86).
 *
 * Kenapa ada: tombol remote yang **tidak** membawa nilai (mis. pil "Jam" di
 * lembar Pengaturan) dulu dianggap "nilai 1" oleh layar. Akibatnya:
 *  - jam yang sudah menyala tidak bisa dimatikan dari remote,
 *  - logo/Brand Kit tidak bisa disembunyikan,
 *  - daftar slide tidak bisa ditutup,
 * semuanya karena layar membandingkan `valueSafe(1) > 0` dengan keadaan sekarang.
 *
 * Aturan yang benar (dan bisa diuji):
 *  - `nilai < 0`  → **balikkan** keadaan (tombol pil tanpa nilai = tombol sakelar),
 *  - `nilai >= 0` → **setel** ke nilai itu (0 = mati, 1 = nyala) supaya dua HP
 *    operator tidak saling membalik keadaan.
 */
object SaklarLayar {

    /** Target yang diminta perintah; `null` = balikkan keadaan sekarang. */
    fun target(nilai: Int): Boolean? = if (nilai < 0) null else nilai > 0

    /** True bila layar memang perlu mengubah keadaannya. */
    fun perluUbah(nilai: Int, sekarang: Boolean): Boolean =
        target(nilai)?.let { it != sekarang } ?: true

    /** Label pendek untuk tombol remote ("Tampil"/"Sembunyi"). */
    fun label(sekarang: Boolean): String = if (sekarang) "Tampil" else "Sembunyi"

    /** Nilai yang harus dikirim tombol sakelar pada remote. */
    fun nilaiKirim(sekarang: Boolean): Int = if (sekarang) 0 else 1
}

/**
 * Hitungan gerak teks berjalan (Iterasi 86).
 *
 * Keluhan: "teks panjang terpotong". Penyebabnya bukan pemotongan teks, tetapi
 * pengukuran lebar teks yang ikut terbatas selebar layar: jarak tempuh animasi
 * hanya sepanjang layar, sehingga sisa teks tidak pernah masuk.
 *
 * Aturan di sini murni (tanpa Android) supaya bisa diuji:
 *  - jarak tempuh = lebar layar + lebar teks **penuh**,
 *  - durasi sebanding dengan jarak, jadi kecepatan baca (px/detik) tetap sama
 *    untuk teks pendek maupun panjang.
 */
object TeksBerjalanGerak {

    /** Detik untuk satu lintasan selebar layar, per tingkat kecepatan 1..5. */
    private val detikPerLevel = listOf(30, 20, 14, 9, 6)

    fun detikDasar(level: Int): Int = detikPerLevel[(level - 1).coerceIn(0, 4)]

    /**
     * Durasi satu lintasan (ms) agar kecepatan tetap.
     *
     * @param lebarLayarPx lebar kotak teks di layar (px).
     * @param lebarTeksPx  lebar teks penuh (px, tanpa batas layar).
     */
    fun durasiMs(level: Int, lebarLayarPx: Float, lebarTeksPx: Float): Int {
        val dasar = detikDasar(level) * 1000L
        if (lebarLayarPx <= 0f) return dasar.toInt()
        val jarak = lebarLayarPx + lebarTeksPx.coerceAtLeast(0f)
        val rasio = (jarak / lebarLayarPx).coerceIn(1f, 8f)
        return (dasar * rasio).toLong().coerceIn(1_500L, 120_000L).toInt()
    }

    /**
     * Geseran horizontal (px) untuk [jalan] 0..1 (0 = akhir, 1 = awal).
     * [dariKanan] true = teks masuk dari kanan lalu keluar ke kiri.
     */
    fun tempuh(
        lebarLayarPx: Float,
        lebarTeksPx: Float,
        jalan: Float,
        dariKanan: Boolean
    ): Float {
        val layar = lebarLayarPx.coerceAtLeast(0f)
        val teks = lebarTeksPx.coerceAtLeast(0f)
        val maju = jalan.coerceIn(0f, 1f)
        return if (dariKanan) {
            layar - (layar + teks) * maju
        } else {
            -teks + (layar + teks) * maju
        }
    }

    /** True bila teks lebih lebar daripada kotaknya (perlu berjalan, bukan diam). */
    fun perluJalan(lebarLayarPx: Float, lebarTeksPx: Float): Boolean =
        lebarTeksPx > lebarLayarPx
}
