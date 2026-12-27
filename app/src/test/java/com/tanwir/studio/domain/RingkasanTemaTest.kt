package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji JVM nama tema pada pratinjau cadangan (Iterasi 74).
 *
 * Yang dijaga: tema tak dikenal tidak ditampilkan kosong, mode gelap dipetakan ke
 * kata yang dimengerti pengguna, dan nama bawaan dipakai bila berkas lama tidak
 * menyimpan tema.
 */
class RingkasanTemaTest {

    @Test
    fun tema_dikenal_memakai_nama_panjang() {
        assertEquals("Islamic Emerald", RingkasanTema.nama("emerald"))
        assertEquals("Soft Tactile 3D", RingkasanTema.nama("soft-tactile"))
    }

    @Test
    fun tema_kosong_atau_asing_tidak_menghasilkan_baris_kosong() {
        assertEquals("Soft Tactile 3D", RingkasanTema.nama(null))
        assertEquals("Soft Tactile 3D", RingkasanTema.nama("   "))
        assertEquals("tema-masa-depan", RingkasanTema.nama("tema-masa-depan"))
    }

    @Test
    fun mode_gelap_diterjemahkan() {
        assertEquals("gelap", RingkasanTema.mode("DARK"))
        assertEquals("terang", RingkasanTema.mode("light"))
        assertEquals("ikut sistem", RingkasanTema.mode(null))
        assertEquals("ikut sistem", RingkasanTema.mode("???"))
    }

    @Test
    fun teks_lengkap_satu_baris() {
        assertEquals(
            "Maulid Nabi · mode gelap",
            RingkasanTema.teks("maulid", "DARK")
        )
        assertTrue(RingkasanTema.NAMA.containsKey(RingkasanTema.BAWAAN))
        assertFalse(RingkasanTema.NAMA.values.any { it.isBlank() })
    }
}
