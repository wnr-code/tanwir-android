package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test penataan jendela di atas tayangan (Iterasi 82).
 *
 * Keluhan pengguna: "penempatan harus disesuaikan agar tidak tercampur aduk".
 * Uji ini memastikan aturan pembagian sudut benar-benar menghasilkan jendela
 * yang tidak bertumpuk, termasuk saat siaran (nobar) dan dua kamera aktif.
 */
class TataLetakLiveTest {

    @Test
    fun sudut_bebas_dipakai_bila_masih_kosong() {
        assertEquals(SudutLayar.KANAN_BAWAH, TataLetakLive.sudutBebas(emptySet(), SudutLayar.KANAN_BAWAH))
        assertEquals(SudutLayar.KANAN_ATAS, TataLetakLive.sudutBebas(setOf(SudutLayar.KANAN_BAWAH), SudutLayar.KANAN_ATAS))
    }

    @Test
    fun sudut_bergeser_bila_sudah_dipesan() {
        // Usul kiri bawah sudah dipakai siaran → geser searah jarum jam.
        val geser = TataLetakLive.sudutBebas(setOf(SudutLayar.KIRI_BAWAH), SudutLayar.KIRI_BAWAH)
        assertTrue("harus pindah dari sudut yang dipakai", geser != SudutLayar.KIRI_BAWAH)
        assertTrue(SudutLayar.sah(geser))

        val dipakai = setOf(SudutLayar.KANAN_ATAS, SudutLayar.KIRI_ATAS)
        val hasil = TataLetakLive.sudutBebas(dipakai, SudutLayar.KANAN_ATAS)
        assertFalse("tidak boleh menimpa sudut terpakai", hasil in dipakai)
    }

    @Test
    fun tiga_jendela_tidak_pernah_bertumpuk() {
        val dipakai = mutableSetOf<Int>()
        // Skenario nyata: siaran nobar (jendela) + kamera operator + kamera layar.
        dipakai += TataLetakLive.sudutBebas(dipakai, SudutLayar.KANAN_ATAS)
        dipakai += TataLetakLive.sudutBebas(dipakai, SudutLayar.KANAN_BAWAH)
        dipakai += TataLetakLive.sudutBebas(dipakai, SudutLayar.KANAN_BAWAH)
        assertEquals("tiga jendela memakai tiga sudut berbeda", 3, dipakai.size)
        assertFalse("tidak boleh ada sudut ganda", TataLetakLive.bertumpuk(dipakai))
    }

    @Test
    fun empat_jendela_penuh_tetap_memberi_sudut_sah() {
        val dipakai = SudutLayar.semua.toSet()
        val hasil = TataLetakLive.sudutBebas(dipakai, SudutLayar.KANAN_ATAS)
        assertTrue("jendela tidak boleh hilang saat semua sudut dipakai", SudutLayar.sah(hasil))
        // Daftar (bukan himpunan) dipakai agar sudut ganda benar-benar terlihat.
        assertTrue(
            "memang bertumpuk bila empat sudut terpakai",
            TataLetakLive.bertumpuk(dipakai.toList() + hasil)
        )
    }

    @Test
    fun sudut_seberang_dan_label() {
        assertEquals(SudutLayar.KIRI_BAWAH, SudutLayar.seberang(SudutLayar.KANAN_ATAS))
        assertEquals(SudutLayar.KANAN_ATAS, SudutLayar.seberang(SudutLayar.KIRI_BAWAH))
        assertEquals("Kanan atas", SudutLayar.label(SudutLayar.KANAN_ATAS))
        assertFalse(SudutLayar.sah(7))
    }

    @Test
    fun ukuran_dan_ruang_bawah() {
        assertEquals(0.34f, TataLetakLive.ukuranJendela("S"), 0.001f)
        assertEquals(0.46f, TataLetakLive.ukuranJendela("M"), 0.001f)
        assertEquals(0.62f, TataLetakLive.ukuranJendela("L"), 0.001f)
        assertEquals(0.46f, TataLetakLive.ukuranJendela("tidak-ada"), 0.001f)
        assertTrue(TataLetakLive.ukuranSah("m"))
        assertFalse(TataLetakLive.ukuranSah("XL"))
        assertEquals(0f, TataLetakLive.ruangBawah(false), 0.001f)
        assertEquals(0.28f, TataLetakLive.ruangBawah(true), 0.001f)
    }
}
