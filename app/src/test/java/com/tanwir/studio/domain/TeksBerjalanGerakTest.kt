package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji hitungan gerak teks berjalan (Iterasi 86).
 *
 * Keluhan: "teks panjang terpotong". Teks tidak dipotong — jarak tempuhnya yang
 * hanya selebar layar, karena lebar teks diukur dengan batas layar. Uji ini
 * mengunci aturan yang benar: tempuh = lebar layar + lebar teks penuh, dan
 * kecepatan (px/detik) tetap sama untuk teks pendek maupun panjang.
 */
class TeksBerjalanGerakTest {

    @Test
    fun kecepatan_tetap_untuk_teks_panjang() {
        val lebarLayar = 1000f
        val pendek = TeksBerjalanGerak.durasiMs(3, lebarLayar, 500f)
        val panjang = TeksBerjalanGerak.durasiMs(3, lebarLayar, 4000f)
        assertTrue("teks panjang butuh waktu lebih lama", panjang > pendek)
        // px/detik harus sama (toleransi pembulatan).
        val kecepatanPendek = (lebarLayar + 500f) / (pendek / 1000f)
        val kecepatanPanjang = (lebarLayar + 4000f) / (panjang / 1000f)
        assertTrue(
            "kecepatan melenceng: $kecepatanPendek vs $kecepatanPanjang",
            kotlin.math.abs(kecepatanPendek - kecepatanPanjang) < 5f
        )
    }

    @Test
    fun teks_panjang_diberi_batas_durasi() {
        val durasi = TeksBerjalanGerak.durasiMs(1, 800f, 100_000f)
        assertTrue("durasi tidak boleh melebihi 120 detik", durasi <= 120_000)
        assertTrue(durasi >= 1_500)
    }

    @Test
    fun tempuh_mencakup_seluruh_teks() {
        val lebarLayar = 1000f
        val lebarTeks = 3000f
        // Awal (jalan = 1) teks berada tepat di tepi kanan, akhir (0) di luar kiri.
        assertEquals(
            lebarLayar,
            TeksBerjalanGerak.tempuh(lebarLayar, lebarTeks, 1f, dariKanan = true),
            0.01f
        )
        assertEquals(
            -lebarTeks,
            TeksBerjalanGerak.tempuh(lebarLayar, lebarTeks, 0f, dariKanan = true),
            0.01f
        )
    }

    @Test
    fun arah_kiri_ke_kanan_kebalikan() {
        val awal = TeksBerjalanGerak.tempuh(1000f, 2000f, 1f, dariKanan = false)
        val akhir = TeksBerjalanGerak.tempuh(1000f, 2000f, 0f, dariKanan = false)
        assertEquals(-2000f, awal, 0.01f)
        assertEquals(1000f, akhir, 0.01f)
    }

    @Test
    fun jalan_dibatasi_nol_sampai_satu() {
        assertEquals(
            TeksBerjalanGerak.tempuh(1000f, 500f, 1f, true),
            TeksBerjalanGerak.tempuh(1000f, 500f, 5f, true),
            0.01f
        )
    }

    @Test
    fun teks_pendek_tidak_perlu_berjalan() {
        assertFalse(TeksBerjalanGerak.perluJalan(1000f, 300f))
        assertTrue(TeksBerjalanGerak.perluJalan(1000f, 1200f))
    }

    @Test
    fun tingkat_kecepatan_dibatasi() {
        assertEquals(TeksBerjalanGerak.detikDasar(1), TeksBerjalanGerak.detikDasar(-3))
        assertEquals(TeksBerjalanGerak.detikDasar(5), TeksBerjalanGerak.detikDasar(99))
        assertTrue(TeksBerjalanGerak.detikDasar(5) < TeksBerjalanGerak.detikDasar(1))
    }
}
