package com.tanwir.studio.domain

import com.tanwir.studio.ui.theme.AppThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Audit tema di JVM (Iterasi 78).
 *
 * Dua keluhan nyata yang dijaga di sini:
 * 1. **Mode terang dulu menyamakan semua tema** — latar dipaku `#F6F8F7`, jadi
 *    "Modern Minimal", "Wedding", dan "Soft Tactile" tampil sama. Sekarang latar
 *    tiap tema terang berasal dari paletnya sendiri.
 * 2. **Kontras teks tidak pernah diperiksa** — hijau muda untuk status bisa
 *    nyaris tak terbaca. Sekarang setiap pasangan latar/teks wajib lolos 4,5:1.
 *
 * Uji ini menyapu ke-13 preset di kedua mode (26 skema).
 */
class SkemaTemaTest {

    private val semua = AppThemes.presets

    @Test
    fun setiap_tema_terang_memakai_latar_paletnya_sendiri() {
        val latar = semua.map { SkemaTema.terang(it.palette).background }
        // Latar tidak boleh seragam: itulah bug yang diperbaiki.
        assertTrue(
            "latar semua tema terang seragam lagi: $latar",
            latar.toSet().size >= 3
        )
        semua.forEach { preset ->
            val skema = SkemaTema.terang(preset.palette)
            assertEquals(
                "latar ${preset.name} tidak sama dengan bg1 palet",
                preset.palette.bg1.uppercase(),
                skema.background
            )
        }
    }

    @Test
    fun semua_pasangan_latar_teks_lolos_kontras_wcag() {
        val gagal = mutableListOf<String>()
        semua.forEach { preset ->
            listOf("terang" to SkemaTema.terang(preset.palette), "gelap" to SkemaTema.gelap(preset.palette))
                .forEach { (mode, skema) ->
                    SkemaTema.pasanganKontras(skema).forEachIndexed { i, (latar, teks) ->
                        val rasio = TemaKontras.kontras(latar, teks)
                        val ambang = if (i == 3) TemaKontras.AMBANG_BESAR else TemaKontras.AMBANG_TEKS
                        if (rasio < ambang) {
                            gagal += "${preset.name}/$mode pasangan#$i ($latar vs $teks) = " +
                                "%.2f:1 < %.1f".format(rasio, ambang)
                        }
                    }
                }
        }
        assertEquals("kontras kurang:\n" + gagal.joinToString("\n"), 0, gagal.size)
    }

    @Test
    fun mode_gelap_selalu_benar_benar_gelap_untuk_semua_tema() {
        // Laporan #26: tema Soft Tactile 3D (palet terang) memakai bg1 apa adanya
        // untuk mode gelap, sehingga "Gelap" tampil terang dan teks gelapnya
        // hilang di atas lapisan gelap. Sekarang latar mode gelap wajib gelap.
        semua.forEach { preset ->
            val skema = SkemaTema.gelap(preset.palette)
            val luminansLatar = TemaKontras.luminans(skema.background)
            assertTrue(
                "${preset.name}: mode gelap masih terang (luminans %.3f)".format(luminansLatar),
                luminansLatar <= 0.12
            )
            assertTrue(
                "${preset.name}: teks mode gelap tidak terang",
                TemaKontras.luminans(skema.onBackground) > 0.40
            )
        }
    }

    @Test
    fun tema_tiga_dimensi_mode_gelap_tidak_menyisakan_teks_hitam() {
        val preset = AppThemes.byId(AppThemes.DEFAULT_ID)
        val skema = SkemaTema.gelap(preset.palette)
        // Latar, permukaan, dan permukaan varian semuanya gelap…
        listOf(skema.background, skema.surface, skema.surfaceVariant).forEach { latar ->
            assertTrue("latar ${latar} belum gelap", TemaKontras.luminans(latar) <= 0.15)
        }
        // …dan setiap teks di atasnya terang serta lolos WCAG.
        assertTrue(TemaKontras.kontras(skema.background, skema.onBackground) >= TemaKontras.AMBANG_TEKS)
        assertTrue(TemaKontras.kontras(skema.surface, skema.onSurface) >= TemaKontras.AMBANG_TEKS)
        assertTrue(
            TemaKontras.kontras(skema.surfaceVariant, skema.onSurfaceVariant) >=
                TemaKontras.AMBANG_TEKS
        )
        // Teks sekunder tidak lagi jatuh ke hitam di latar gelap.
        assertTrue("teks sekunder masih gelap", TemaKontras.luminans(skema.onSurfaceVariant) > 0.35)
    }

    @Test
    fun warna_status_tetap_hijau_tetapi_terbaca_di_latar_terang_dan_gelap() {
        val hijauMuda = "#54D9A0"
        // Latar putih: warna asli hampir tak terbaca…
        assertTrue(TemaKontras.kontras("#FFFFFF", hijauMuda) < 2.5)
        // …tetapi versi aman wajib lolos.
        val aman = TemaKontras.aman("#FFFFFF", hijauMuda)
        assertTrue(
            "warna aman masih kurang kontras: %.2f".format(TemaKontras.kontras("#FFFFFF", aman)),
            TemaKontras.kontras("#FFFFFF", aman) >= TemaKontras.AMBANG_TEKS
        )
        // Di latar gelap warna aslinya sudah cukup, jadi tidak diubah.
        assertEquals(hijauMuda, TemaKontras.aman("#101014", hijauMuda))
    }

    @Test
    fun campur_dan_luminans_masuk_akal() {
        assertEquals("#000000", TemaKontras.campur("#FFFFFF", "#000000", 1f))
        assertEquals("#FFFFFF", TemaKontras.campur("#FFFFFF", "#000000", 0f))
        assertEquals(1.0, TemaKontras.kontras("#FFFFFF", "#FFFFFF"), 0.001)
        assertEquals(21.0, TemaKontras.kontras("#000000", "#FFFFFF"), 0.01)
        // Hex rusak tidak boleh membuat aplikasi berhenti — dianggap putih.
        assertEquals(1.0, TemaKontras.kontras("bukan-hex", "#FFFFFF"), 0.001)
    }
}
