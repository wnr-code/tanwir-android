package com.tanwir.studio.domain

/**
 * Skema warna aplikasi hasil olahan palet tema (Iterasi 78).
 *
 * Kenapa dipisah dari `ui/theme/Theme.kt`: supaya bisa diuji di JVM tanpa
 * Compose/Android. `Theme.kt` hanya mengubah `SkemaHex` → `ColorScheme` Material.
 *
 * Yang diperbaiki dibanding perilaku lama:
 * - **Mode terang tidak lagi menyamakan semua tema.** Dulu latar mode terang
 *   dipaku `#F6F8F7` (hijau-putih) untuk semua tema, jadi tema "Modern Minimal",
 *   "Wedding", atau "Soft Tactile" tampil sama saja. Sekarang latar diambil dari
 *   `bg1` palet masing-masing.
 * - **Kontras teks dijamin.** Setiap warna teks diperiksa dengan WCAG; bila palet
 *   menghasilkan kontras < 4,5 ia diganti hitam/putih yang paling terbaca.
 */
data class SkemaHex(
    val background: String,
    val onBackground: String,
    val surface: String,
    val onSurface: String,
    val surfaceVariant: String,
    val onSurfaceVariant: String,
    val outline: String,
    val outlineVariant: String,
    val accent: String,
    val onAccent: String
)

object SkemaTema {

    /** Kumpulan pasangan (latar, teks) yang wajib lolos kontras pada uji unit. */
    fun pasanganKontras(skema: SkemaHex): List<Pair<String, String>> = listOf(
        skema.background to skema.onBackground,
        skema.surface to skema.onSurface,
        skema.surfaceVariant to skema.onSurfaceVariant,
        skema.accent to skema.onAccent
    )

    fun terang(p: PaletteSpec): SkemaHex {
        val bg = p.bg1
        val surface = TemaKontras.campur(bg, "#FFFFFF", 0.72f)
        val varian = TemaKontras.campur(bg, p.bg2, 0.85f)
        return SkemaHex(
            background = bg.uppercase(),
            onBackground = TemaKontras.teksTerbaca(bg, p.onBg),
            surface = surface,
            onSurface = TemaKontras.teksTerbaca(surface, p.onBg),
            surfaceVariant = varian,
            onSurfaceVariant = TemaKontras.teksTerbaca(
                varian,
                TemaKontras.campur(p.onBg, p.muted, 0.45f)
            ),
            outline = TemaKontras.campur(p.muted, bg, 0.35f),
            outlineVariant = TemaKontras.campur(p.muted, bg, 0.62f),
            accent = p.accent.uppercase(),
            onAccent = TemaKontras.teksTerbaca(p.accent, p.onAccent)
        )
    }

    /**
     * Skema mode gelap (Iterasi 87 — laporan #26).
     *
     * Dulu palet dipakai apa adanya: `bg1` menjadi latar mode gelap. Untuk tema
     * yang paletnya memang terang — **Soft Tactile 3D** (`#F7F8F4`), Modern
     * Minimal, Wedding — "mode gelap" jadi tetap terang, lalu teks gelapnya
     * (`onBg` `#16241C`) jatuh di atas lapisan gelap (HUD presentasi, panel
     * overlay) sehingga **tidak terlihat**. Itu isi laporan: "di Tema 3D mode
     * gelap sebagian teks berwarna hitam jadi tidak terlihat", "pilihan tema
     * tidak berfungsi dengan baik".
     *
     * Sekarang mode gelap selalu benar-benar gelap: latar & permukaan palet
     * terang digelapkan dulu (dicampur hitam), baru warna teks dihitung dengan
     * [TemaKontras.teksTerbaca] sehingga hasilnya terang dan lolos WCAG.
     */
    fun gelap(p: PaletteSpec): SkemaHex {
        val latar = gelapkan(p.bg1, 0.82f)
        val surface = gelapkan(p.bg2, 0.86f)
        val varian = TemaKontras.campur(latar, "#FFFFFF", 0.08f)
        return SkemaHex(
            background = latar.uppercase(),
            onBackground = TemaKontras.teksTerbaca(latar, p.onBg),
            surface = surface.uppercase(),
            onSurface = TemaKontras.teksTerbaca(surface, p.onBg),
            surfaceVariant = varian,
            onSurfaceVariant = TemaKontras.teksTerbaca(varian, p.muted),
            outline = TemaKontras.campur(p.muted, latar, 0.35f),
            outlineVariant = TemaKontras.campur(p.muted, latar, 0.62f),
            accent = p.accent.uppercase(),
            onAccent = TemaKontras.teksTerbaca(p.accent, p.onAccent)
        )
    }

    /** Gelapkan warna palet yang terlalu terang untuk mode gelap. */
    private fun gelapkan(hex: String, jumlah: Float): String =
        if (TemaKontras.luminans(hex) > 0.45) TemaKontras.campur(hex, "#000000", jumlah)
        else hex.uppercase()
}
