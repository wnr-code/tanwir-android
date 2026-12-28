package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji pemeriksaan warna dari remote (Iterasi 86). */
class WarnaHexTest {

    @Test
    fun warna_enam_digit_sah() {
        assertTrue(WarnaHex.sah("#F2C879"))
        assertTrue(WarnaHex.sah("#0a0b0c"))
        assertTrue(WarnaHex.sah(" #AABBCC "))
    }

    @Test
    fun warna_salah_ketik_ditolak() {
        assertFalse(WarnaHex.sah("F2C879"))
        assertFalse(WarnaHex.sah("#FFF"))
        assertFalse(WarnaHex.sah("#GGGGGG"))
        assertFalse(WarnaHex.sah("merah"))
        assertFalse(WarnaHex.sah(""))
    }

    @Test
    fun rapikan_menambah_pagar_dan_huruf_besar() {
        assertEquals("#F2C879", WarnaHex.rapikan("f2c879"))
        assertEquals("#F2C879", WarnaHex.rapikan(" #F2c879 "))
        assertEquals("", WarnaHex.rapikan("emas"))
        assertEquals("", WarnaHex.rapikan("#12"))
    }
}
