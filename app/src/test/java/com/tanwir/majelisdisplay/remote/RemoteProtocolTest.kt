package com.tanwir.majelisdisplay.remote

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test protokol Remote: memastikan data layar dan perintah tetap terbaca
 * benar setelah ditambah fitur baru (multi-layar, multi-kamera, izin pairing).
 */
class RemoteProtocolTest {

    @Test
    fun keadaan_layar_bolak_balik_json() {
        val state = RemoteState(
            index = 2,
            total = 9,
            cameraCorner = 3,
            cameraSize = "L",
            cameraMirror = true,
            filmstrip = true,
            volume = 65,
            muted = false
        )
        val teks = RemoteJson.encodeToString(state)
        val lagi = RemoteJson.decodeFromString<RemoteState>(teks)
        assertEquals(2, lagi.index)
        assertEquals(9, lagi.total)
        assertEquals(3, lagi.cameraCorner)
        assertEquals("L", lagi.cameraSize)
        assertTrue(lagi.cameraMirror)
        assertTrue(lagi.filmstrip)
        assertEquals(65, lagi.volume)
    }

    @Test
    fun perintah_kamera_membawa_slot_dan_ukuran() {
        val perintah = RemoteCommand(cmd = RemoteCommands.CAMERA_LAYOUT, value = 2, text = "S")
        val lagi = RemoteJson.decodeFromString<RemoteCommand>(RemoteJson.encodeToString(perintah))
        assertEquals(RemoteCommands.CAMERA_LAYOUT, lagi.cmd)
        assertEquals(2, lagi.value)
        assertEquals("S", lagi.text)
    }

    @Test
    fun keadaan_dari_versi_lama_tetap_terbaca() {
        // Layar versi lama belum mengirim field kamera/izin.
        val lagi = RemoteJson.decodeFromString<RemoteState>("{\"index\":1,\"total\":3}")
        assertEquals(1, lagi.index)
        assertEquals(3, lagi.total)
        assertEquals(2, lagi.cameraCorner)
        assertEquals("M", lagi.cameraSize)
        assertEquals("", lagi.auth)
        assertFalse(lagi.cameraMirror)
    }

    @Test
    fun penolakan_kode_pairing_terbaca_sebagai_auth() {
        val tolak = RemoteJson.decodeFromString<RemoteState>("{\"auth\":\"rejected\"}")
        assertEquals("rejected", tolak.auth)
        // Keadaan biasa tidak membawa pesan izin.
        assertEquals("", RemoteState().auth)
    }

    @Test
    fun qr_pairing_bolak_balik_dan_menolak_payload_asing() {
        val payload = QrPairing.payload("192.168.1.7", 57823, "123456")
        val hasil = QrPairing.parse(payload) ?: error("payload QR tidak terbaca")
        assertEquals("192.168.1.7", hasil.first)
        assertEquals(57823, hasil.second)
        assertEquals("123456", hasil.third)
        assertNull(QrPairing.parse("https://contoh.id/pair"))
        assertNull(QrPairing.parse("majelis-display://pair?ip=1.2.3.4"))
    }
}
