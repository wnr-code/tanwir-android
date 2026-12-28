package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji keadaan QR pairing (Iterasi 92).
 *
 * Keluhan pengguna: dialog menampilkan `IP - • Port 57823` tanpa QR. Yang
 * dijaga di sini: statusnya jujur, alamat kosong tidak pernah tampil sebagai
 * "IP -", kode pairing tetap mudah dibaca/diketik, dan langkah perbaikan selalu
 * memberi jalan keluar.
 */
class PairingLayarTest {

    @Test
    fun status_mengikuti_ada_tidaknya_alamat() {
        assertEquals(PairingLayar.SIAP, PairingLayar.status("192.168.43.1"))
        assertEquals(PairingLayar.BELUM_JARINGAN, PairingLayar.status(null))
        assertEquals(PairingLayar.BELUM_JARINGAN, PairingLayar.status("   "))
        assertTrue(PairingLayar.bisaQr("10.0.0.7"))
        assertFalse(PairingLayar.bisaQr(null))
    }

    @Test
    fun alamat_kosong_tidak_ditampilkan_sebagai_min() {
        assertEquals("IP 192.168.43.1 • Port 57823", PairingLayar.barisAlamat("192.168.43.1", 57823))
        assertEquals("Port 57823", PairingLayar.barisAlamat(null, 57823))
        assertFalse(PairingLayar.barisAlamat(null, 57823).contains("IP -"))
    }

    @Test
    fun langkah_selalu_ada_dan_menyebut_tindakan() {
        listOf(PairingLayar.SIAP, PairingLayar.BELUM_JARINGAN).forEach { status ->
            val langkah = PairingLayar.langkah(status)
            assertTrue("langkah $status", langkah.isNotEmpty())
            assertTrue("semua langkah terisi", langkah.all { it.isNotBlank() })
            assertTrue("penjelasan $status", PairingLayar.penjelasan(status).isNotBlank())
            assertTrue("judul $status", PairingLayar.judul(status).isNotBlank())
        }
        assertTrue(
            "harus menyebut cara memperbaiki",
            PairingLayar.langkah(PairingLayar.BELUM_JARINGAN)
                .joinToString(" ").contains("Wi-Fi")
        )
        assertTrue(
            "harus menyebut pemindaian QR saat siap",
            PairingLayar.langkah(PairingLayar.SIAP).first().contains("Pindai QR")
        )
    }

    @Test
    fun kode_pairing_mudah_dibaca_tapi_tetap_sama() {
        assertEquals("230 729", PairingLayar.kodeTampil("230729"))
        assertEquals("230 729", PairingLayar.kodeTampil("230 729"))
        assertEquals("230729", PairingLayar.tanpaSpasi("230 729"))
        // Kode pendek tidak dipecah.
        assertEquals("1234", PairingLayar.kodeTampil("1234"))
    }

    @Test
    fun ringkasan_jaringan_jujur_saat_kosong() {
        assertTrue(PairingLayar.ringkasJaringan(emptyList()).contains("tidak ada"))
        assertEquals(
            "wlan0 192.168.43.1, ap0 10.5.5.1",
            PairingLayar.ringkasJaringan(
                listOf("wlan0" to "192.168.43.1", "ap0" to "10.5.5.1")
            )
        )
    }
}
