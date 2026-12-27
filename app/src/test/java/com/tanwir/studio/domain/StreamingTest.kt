package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test siaran video dari tautan (Iterasi 82).
 *
 * Yang dijaga: tautan yang wajar diterima, tautan yang mustahil diputar
 * (YouTube/RTSP) ditolak **dengan penjelasan**, dan nama tampil tetap pendek
 * supaya tidak merusak tata letak layar maupun remote.
 */
class StreamingTest {

    @Test
    fun tautan_yang_ditempel_dirapikan() {
        assertEquals("", SumberStream.normalisasi("   "))
        assertEquals("https://contoh.com/live.m3u8", SumberStream.normalisasi("  https://contoh.com/live.m3u8  "))
        // Tanpa skema → otomatis https, jangan langsung ditolak.
        assertEquals("https://contoh.com/live.m3u8", SumberStream.normalisasi("contoh.com/live.m3u8"))
        // Spasi (sisa salin-tempel) dibuang.
        assertEquals("https://contoh.com/live.m3u8", SumberStream.normalisasi("https://contoh.com/live.m3 u8"))
        // Skema lain dibiarkan apa adanya supaya bisa dijelaskan alasannya.
        assertEquals("rtsp://kamera.local/live", SumberStream.normalisasi("rtsp://kamera.local/live"))
    }

    @Test
    fun jenis_tautan_dikenali() {
        assertEquals(JenisStream.HLS, SumberStream.jenis("https://a.com/live.m3u8?token=1"))
        assertEquals(JenisStream.DASH, SumberStream.jenis("https://a.com/live.mpd"))
        assertEquals(JenisStream.BERKAS, SumberStream.jenis("https://a.com/nobar.mp4"))
        assertEquals(JenisStream.BERKAS, SumberStream.jenis("https://a.com/nobar.webm"))
        assertEquals(JenisStream.YOUTUBE, SumberStream.jenis("https://www.youtube.com/watch?v=abc"))
        assertEquals(JenisStream.YOUTUBE, SumberStream.jenis("https://youtu.be/abc"))
        assertEquals(JenisStream.RTSP, SumberStream.jenis("rtsp://192.168.1.9/live"))
        assertEquals(JenisStream.LAIN, SumberStream.jenis("https://a.com/siaran"))
    }

    @Test
    fun tautan_siap_diputar_diterima() {
        val hls = SumberStream.periksa("https://a.com/live.m3u8")
        assertTrue(hls.sah)
        assertTrue(hls.bisaDiputar)
        assertEquals(JenisStream.HLS, hls.jenis)
        assertEquals("", hls.galat)

        val mp4 = SumberStream.periksa("contoh.com/nobar.mp4")
        assertTrue("tanpa https tetap diterima", mp4.sah)
        assertEquals("https://contoh.com/nobar.mp4", mp4.url)

        // Semua contoh bawaan harus benar-benar bisa diputar aplikasi.
        SumberStream.contoh.forEach { contoh ->
            val hasil = SumberStream.periksa(contoh.url)
            assertTrue("contoh ${contoh.nama} harus sah: ${hasil.galat}", hasil.sah)
            assertTrue("contoh ${contoh.nama} harus bisa diputar", hasil.bisaDiputar)
        }
    }

    @Test
    fun tautan_mustahil_ditolak_dengan_penjelasan() {
        val kosong = SumberStream.periksa("   ")
        assertFalse(kosong.sah)
        assertTrue("harus memberi contoh tautan", kosong.galat.contains("m3u8"))

        val youtube = SumberStream.periksa("https://www.youtube.com/watch?v=abc")
        assertFalse("YouTube tidak bisa diputar langsung", youtube.sah)
        assertTrue("alasan harus jujur & memberi jalan keluar", youtube.galat.contains("m3u8"))

        val rtsp = SumberStream.periksa("rtsp://192.168.1.9/live")
        assertFalse(rtsp.sah)
        assertTrue(rtsp.galat.contains("HLS"))

        val aneh = SumberStream.periksa("bukan tautan")
        assertFalse(aneh.sah)
        assertTrue(aneh.galat.contains("http"))

        val panjang = SumberStream.periksa("https://a.com/" + "x".repeat(SumberStream.MAKS_PANJANG))
        assertFalse(panjang.sah)
        assertTrue(panjang.galat.contains("panjang"))
    }

    @Test
    fun nama_tampil_pendek_dan_berguna() {
        assertEquals("a.com / live.m3u8", SumberStream.namaTampil("https://a.com/live.m3u8"))
        assertEquals("a.com / nobar.mp4", SumberStream.namaTampil("https://a.com/nobar.mp4?token=abc"))
        // Tautan tanpa berkas → pakai host saja.
        assertEquals("a.com", SumberStream.namaTampil("https://a.com/?stream=1"))
        assertEquals("", SumberStream.namaTampil(""))
        assertTrue(SumberStream.namaTampil("https://" + "s".repeat(80) + ".com/x").length <= 42)
    }

    @Test
    fun mode_siaran_punya_petunjuk_bahasa_manusia() {
        assertTrue(ModeStream.sah(ModeStream.PENUH))
        assertTrue(ModeStream.sah(ModeStream.JENDELA))
        assertFalse(ModeStream.sah("LAYAR_PENUH_SEKALI"))
        assertTrue(ModeStream.penjelasan(ModeStream.PENUH).contains("nobar", ignoreCase = true))
        assertTrue(ModeStream.penjelasan(ModeStream.JENDELA).contains("slide"))
        assertEquals("Jendela kecil", ModeStream.label(ModeStream.JENDELA))
    }
}
