package com.tanwir.studio.domain

/**
 * Nama tema & mode gelap untuk pratinjau cadangan (Iterasi 74).
 *
 * Berkas cadangan memuat `SettingsEntity` (tema, mode gelap, radius, depth, Brand
 * Kit) — bukan hanya navigasi. Sebelumnya pratinjau hanya menyebut tata letak,
 * sehingga pengguna tidak tahu temanya juga akan berganti setelah memulihkan.
 *
 * Nama tema sengaja didaftar ulang di sini (bukan mengambil `AppThemes` yang
 * bergantung pada Compose) agar berkas ini bisa diuji unit di JVM. Uji
 * instrumentasi `RingkasanTemaTest` memeriksa bahwa daftar ini tetap sama dengan
 * `AppThemes.presets`, jadi keduanya tidak bisa melenceng diam-diam.
 */
object RingkasanTema {

    /** id tema → nama yang dipakai di Theme Studio. */
    val NAMA: Map<String, String> = linkedMapOf(
        "soft-tactile" to "Soft Tactile 3D",
        "emerald" to "Islamic Emerald",
        "luxury" to "Luxury Gold",
        "minimal" to "Modern Minimal",
        "classic" to "Classic Islamic",
        "neon" to "Modern Neon",
        "elegant" to "Elegant Event",
        "ramadan" to "Ramadan Kareem",
        "isra" to "Isra Mikraj",
        "maulid" to "Maulid Nabi",
        "pesantren" to "Pesantren",
        "wedding" to "Wedding",
        "seminar" to "Seminar"
    )

    const val BAWAAN = "soft-tactile"

    fun nama(id: String?): String {
        val bersih = id?.trim().orEmpty()
        if (bersih.isEmpty()) return NAMA.getValue(BAWAAN)
        return NAMA[bersih] ?: bersih
    }

    /** "ikut sistem" / "terang" / "gelap"; nilai asing jatuh ke "ikut sistem". */
    fun mode(darkMode: String?): String = when (darkMode?.trim()?.uppercase()) {
        "LIGHT" -> "terang"
        "DARK" -> "gelap"
        else -> "ikut sistem"
    }

    /** "Soft Tactile 3D · mode ikut sistem". */
    fun teks(id: String?, darkMode: String?): String = "${nama(id)} · mode ${mode(darkMode)}"
}
