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
