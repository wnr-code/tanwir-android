package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji ukuran & letak jendela kamera (Iterasi 85 / isu #14).
 *
 * Permintaan lapangan: "ukuran gambar kamera bisa disesuaikan dengan layar,
 * posisinya bisa dipindah-pindah, bisa full screen dan setengah layar, dan satu
 * layar bisa menampilkan dua gambar".
 */
class KameraJendelaTest {

    @Test
    fun kode_lama_dan_baru_dibaca_sama() {
        assertEquals(KameraJendela.KECIL, KameraJendela.normalisasi("S"))
        assertEquals(KameraJendela.SEDANG, KameraJendela.normalisasi("m"))
        assertEquals(KameraJendela.BESAR, KameraJendela.normalisasi(" L "))
        assertEquals(KameraJendela.SETENGAH, KameraJendela.normalisasi("setengah"))
        assertEquals(KameraJendela.PENUH, KameraJendela.normalisasi("PENUH"))
        assertEquals(KameraJendela.PENUH, KameraJendela.normalisasi("full"))
    }

    @Test
    fun kode_asing_jatuh_ke_sedang_bukan_menghilang() {
        assertEquals(KameraJendela.SEDANG, KameraJendela.normalisasi(""))
        assertEquals(KameraJendela.SEDANG, KameraJendela.normalisasi("XYZ"))
        assertEquals("Sedang", KameraJendela.label("XYZ"))
    }

    @Test
    fun ukuran_bertambah_besar_berurutan() {
        val urutan = listOf(
            KameraJendela.KECIL,
            KameraJendela.SEDANG,
            KameraJendela.BESAR,
            KameraJendela.SETENGAH,
            KameraJendela.PENUH
        ).map { KameraJendela.pecahanLebar(it) }
        assertEquals(urutan, urutan.sorted())
        assertTrue(urutan.last() <= 1f)
    }

    @Test
    fun penuh_layar_dan_setengah_layar_dikenali() {
        assertTrue(KameraJendela.memenuhiLayar("P"))
        assertFalse(KameraJendela.memenuhiLayar("T"))
        assertTrue(KameraJendela.separuhLayar("T"))
        assertFalse(KameraJendela.separuhLayar("L"))
    }

    @Test
    fun dua_jendela_hanya_muat_pada_ukuran_kecil_sedang_besar() {
        assertTrue(KameraJendela.muatDuaJendela("S"))
        assertTrue(KameraJendela.muatDuaJendela("M"))
        assertTrue(KameraJendela.muatDuaJendela("L"))
        assertFalse(KameraJendela.muatDuaJendela("T"))
        assertFalse(KameraJendela.muatDuaJendela("P"))
        assertEquals("", KameraJendela.peringatanDuaJendela("M"))
        assertTrue(KameraJendela.peringatanDuaJendela("P").contains("Penuh"))
        assertTrue(KameraJendela.peringatanDuaJendela("T").contains("Setengah"))
    }

    @Test
    fun setengah_layar_mengikuti_sudut_pilihan() {
        assertTrue(KameraJendela.separuhAtas(SudutLayar.KANAN_ATAS))
        assertTrue(KameraJendela.separuhAtas(SudutLayar.KIRI_ATAS))
        assertFalse(KameraJendela.separuhAtas(SudutLayar.KIRI_BAWAH))
        assertFalse(KameraJendela.separuhAtas(SudutLayar.KANAN_BAWAH))
    }

    @Test
    fun lima_pilihan_ukuran_punya_label_dan_keterangan() {
        assertEquals(5, KameraJendela.semua.size)
        KameraJendela.semua.forEach { pilihan ->
            assertTrue("label kosong", pilihan.label.isNotBlank())
            assertTrue("keterangan ${pilihan.label} terlalu pendek", pilihan.keterangan.length > 15)
            assertEquals(KameraJendela.semua.count { it.label == pilihan.label }, 1)
        }
    }
}
