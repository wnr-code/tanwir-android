package com.tanwir.majelisdisplay.util

import java.io.EOFException
import java.io.IOException
import java.net.SocketException
import java.util.concurrent.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM (Iterasi 52) untuk dua sumber masalah nyata di perangkat:
 *
 * 1. `SocketException: Socket closed` dari klien remote membuat Android menutup
 *    SELURUH aplikasi (tercatat sebagai "Aplikasi berhenti mendadak" di isu #4/#5).
 * 2. Alamat IP yang dilaporkan untuk remote bisa berupa alamat data seluler
 *    (`rmnet0`), sehingga HP operator tidak pernah bisa menyambung.
 */
class JaringanTest {

    // --------------------------------------------------- kegagalan jaringan wajar

    @Test
    fun soket_ditutup_dianggap_wajar() {
        assertTrue(GalatJaringan.jinak(SocketException("Socket closed")))
        assertTrue(GalatJaringan.jinak(SocketException("Connection reset")))
        assertTrue(GalatJaringan.jinak(IOException("Broken pipe")))
        assertTrue(GalatJaringan.jinak(IOException("Stream closed")))
        assertTrue(GalatJaringan.jinak(EOFException()))
        assertTrue(GalatJaringan.jinak(InterruptedException()))
        assertTrue(GalatJaringan.jinak(CancellationException("dibatalkan")))
    }

    @Test
    fun penyebab_berantai_ikut_diperiksa() {
        val berantai = IOException("gagal membaca", SocketException("Socket closed"))
        assertTrue(GalatJaringan.jinak(berantai))
    }

    @Test
    fun kesalahan_logika_bukan_kegagalan_jaringan() {
        assertFalse(GalatJaringan.jinak(RuntimeException("data tidak sah")))
        assertFalse(GalatJaringan.jinak(NullPointerException("kosong")))
        assertFalse(GalatJaringan.jinak(IllegalStateException("urutan salah")))
        assertFalse(GalatJaringan.jinak(null))
    }

    @Test
    fun ringkasan_satu_baris_tanpa_jejak_penuh() {
        val teks = GalatJaringan.ringkas(SocketException("Socket closed"))
        assertEquals("SocketException: Socket closed", teks)
        assertFalse(teks.contains("\n"))
    }

    // ------------------------------------------------------- pemilihan alamat IP

    @Test
    fun wifi_menang_atas_data_seluler() {
        val kandidat = listOf(
            "rmnet0" to "10.1.2.3",
            "wlan0" to "192.168.1.7"
        )
        assertEquals("192.168.1.7", NetworkUtils.pilihIpWifi(kandidat))
    }

    @Test
    fun hotspot_android_juga_dikenali() {
        assertEquals(
            "192.168.43.1",
            NetworkUtils.pilihIpWifi(listOf("rmnet_data0" to "10.9.9.9", "ap0" to "192.168.43.1"))
        )
        assertEquals(
            "192.168.0.5",
            NetworkUtils.pilihIpWifi(listOf("swlan0" to "192.168.0.5"))
        )
    }

    @Test
    fun hanya_data_seluler_berarti_tidak_ada_alamat_lokal() {
        assertNull(NetworkUtils.pilihIpWifi(listOf("rmnet0" to "10.1.2.3")))
        assertNull(NetworkUtils.pilihIpWifi(listOf("clat4" to "192.0.0.4", "tun0" to "10.8.0.2")))
        assertNull(NetworkUtils.pilihIpWifi(emptyList()))
    }

    @Test
    fun alamat_kosong_diabaikan() {
        assertEquals(
            "192.168.1.9",
            NetworkUtils.pilihIpWifi(listOf("wlan0" to "", "wlan1" to "192.168.1.9"))
        )
    }

    @Test
    fun broadcast_dihitung_dari_alamat_ip() {
        assertEquals("192.168.43.255", NetworkUtils.broadcastDari("192.168.43.10"))
        assertEquals("10.0.0.255", NetworkUtils.broadcastDari(" 10.0.0.1 "))
        assertNull(NetworkUtils.broadcastDari("192.168.1"))
        assertNull(NetworkUtils.broadcastDari("192.168.1.300"))
        assertNull(NetworkUtils.broadcastDari("bukan-ip"))
    }
}
