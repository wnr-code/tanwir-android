package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Warna pilihan cepat di remote harus selalu sah (Iterasi 86). */
class ContohWarnaMerekTest {

    @Test
    fun semua_warna_pilihan_sah() {
        assertTrue(ContohWarnaMerek.semua.isNotEmpty())
        ContohWarnaMerek.semua.forEach { kode ->
            assertTrue("warna tidak sah: $kode", WarnaHex.sah(kode))
            assertEquals("warna tidak dinormalisasi: $kode", kode, WarnaHex.rapikan(kode))
        }
    }
}
