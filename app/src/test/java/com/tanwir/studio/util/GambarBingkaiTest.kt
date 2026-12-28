package com.tanwir.studio.util

import org.junit.Assert.assertEquals
import org.junit.Test

/** Uji aturan pengecilan gambar bingkai (Iterasi 88). */
class GambarBingkaiTest {

    @Test
    fun gambar_kecil_tidak_diperkecil() {
        assertEquals(1, GambarBingkai.sampel(640, 1280))
        assertEquals(1, GambarBingkai.sampel(1280, 1280))
    }

    @Test
    fun gambar_besar_diperkecil_sampai_di_bawah_batas() {
        assertEquals(2, GambarBingkai.sampel(2560, 1280))
        assertEquals(4, GambarBingkai.sampel(5120, 1280))
        // 4000 px: sampel 2 → 2000 (masih > 1280), sampel 4 → 1000 (aman).
        assertEquals(4, GambarBingkai.sampel(4000, 1280))
    }

    @Test
    fun hasil_selalu_pangkat_dua_dan_sisi_terpanjang_masuk_batas() {
        listOf(1, 999, 1281, 3000, 4000, 8192, 12000).forEach { sisi ->
            val faktor = GambarBingkai.sampel(sisi, 1280)
            assertEquals("$sisi bukan pangkat dua", 0, faktor and (faktor - 1))
            assertEquals("$sisi terlalu besar", true, sisi / faktor <= 1280)
        }
    }

    @Test
    fun nilai_aneh_tidak_membuat_gagal() {
        assertEquals(1, GambarBingkai.sampel(0, 1280))
        assertEquals(1, GambarBingkai.sampel(-5, 1280))
        assertEquals(1, GambarBingkai.sampel(4000, 0))
    }
}
