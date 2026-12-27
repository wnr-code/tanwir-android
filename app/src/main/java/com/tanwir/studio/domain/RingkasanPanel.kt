package com.tanwir.studio.domain

/**
 * Ringkasan keadaan keempat panel pendamping (Iterasi 72).
 *
 * Pengaturan hanya menyebut "posisi navigasi"; padahal yang ikut tercadang dan
 * ikut dipulihkan juga **panel mana yang disembunyikan**. Pengguna baru sadar
 * hal itu setelah panelnya hilang di HP baru. Karena itu Pengaturan kini
 * menampilkan satu baris keadaan, mis.
 * `Beranda ✓ · Studio ✓ · Media ✕ · Remote ✓`.
 *
 * Fungsi ini bebas Android (tanpa Context) supaya bisa diuji di JVM — termasuk
 * kunci asing dari berkas cadangan orang lain, yang harus diabaikan.
 */
object RingkasanPanel {

    private val LABEL = mapOf(
        "beranda_ringkas" to "Beranda",
        "studio_daftar" to "Studio",
        "media_detail" to "Media",
        "remote_kanan" to "Remote"
    )

    /** Nama pendek panel; kunci tak dikenal dikembalikan apa adanya. */
    fun label(kunci: String): String = LABEL[kunci] ?: kunci

    /**
     * Baris keadaan panel, urutannya tetap mengikuti [KunciNav.PANEL_DIKENAL].
     * Kunci yang tidak ada dalam [terbuka] dianggap **terbuka** (nilai bawaan
     * aplikasi), dan kunci asing tidak ikut ditampilkan.
     */
    fun teks(terbuka: Map<String, Boolean>): String =
        KunciNav.PANEL_DIKENAL.joinToString(" · ") { kunci ->
            "${label(kunci)} ${if (buka(terbuka, kunci)) "✓" else "✕"}"
        }

    /** Berapa panel yang sedang ditampilkan (0–4). */
    fun jumlahTerbuka(terbuka: Map<String, Boolean>): Int =
        KunciNav.PANEL_DIKENAL.count { buka(terbuka, it) }

    /**
     * Nama panel yang disembunyikan, urut sesuai [KunciNav.PANEL_DIKENAL].
     * Dipakai bersama oleh baris Pengaturan **dan** pratinjau cadangan
     * (`NavigasiBackup`) agar keduanya tidak pernah berbeda penulisan.
     */
    fun tersembunyi(terbuka: Map<String, Boolean>): List<String> =
        KunciNav.PANEL_DIKENAL.filter { terbuka[it] == false }.map { label(it) }

    /** Akhiran ringkas untuk pratinjau: " (Media, Remote ✕)" atau kosong. */
    fun ekorTersembunyi(terbuka: Map<String, Boolean>): String {
        val nama = tersembunyi(terbuka)
        return if (nama.isEmpty()) "" else " (${nama.joinToString(", ")} ✕)"
    }

    private fun buka(nilai: Map<String, Boolean>, kunci: String): Boolean =
        nilai[kunci] ?: true
}
