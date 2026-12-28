package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji aturan sakelar layar (Iterasi 86).
 *
 * Keluhan lapangan: "jam tidak bisa dihilangkan dari remote", "Brand Kit tidak
 * bisa hilang", "daftar slide tidak bisa ditutup". Penyebabnya: tombol remote
 * tanpa nilai dianggap "nyalakan", sehingga keadaan yang sudah nyala tidak
 * pernah bisa dimatikan.
 */
class SaklarLayarTest {

    @Test
    fun tombol_tanpa_nilai_membalik_keadaan() {
        assertNull(SaklarLayar.target(-1))
        assertTrue("jam yang sudah nyala harus bisa dimatikan", SaklarLayar.perluUbah(-1, true))
        assertTrue("jam yang mati harus bisa dinyalakan", SaklarLayar.perluUbah(-1, false))
    }

    @Test
    fun nilai_eksplisit_menyetel_tanpa_membalik() {
        assertTrue(SaklarLayar.perluUbah(0, true))
        assertFalse("sudah nyala, minta nyala = tidak berubah", SaklarLayar.perluUbah(1, true))
        assertTrue(SaklarLayar.perluUbah(1, false))
        assertFalse("sudah mati, minta mati = tidak berubah", SaklarLayar.perluUbah(0, false))
    }

    @Test
    fun nilai_kirim_kebalikan_keadaan_sekarang() {
        assertEquals(0, SaklarLayar.nilaiKirim(true))
        assertEquals(1, SaklarLayar.nilaiKirim(false))
    }

    @Test
    fun label_sesuai_keadaan() {
        assertEquals("Tampil", SaklarLayar.label(true))
        assertEquals("Sembunyi", SaklarLayar.label(false))
    }
}
