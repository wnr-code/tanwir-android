package com.tanwir.studio.domain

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
     * Geseran horizontal (px) untuk [jalan] 0..1 (0 = **awal** lintasan sepi,
     * 1 = **akhir** — teks sudah lewat seluruh layar).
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
