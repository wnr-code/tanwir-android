package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test siaran video dari tautan (Iterasi 82, diperluas di Iterasi 90).
 *
 * Yang dijaga: tautan yang wajar diterima; tautan media sosial (YouTube, Vidio,
 * Facebook, Instagram, TikTok, Vimeo, Dailymotion, Twitch) diterima **dan**
 * diubah menjadi alamat sematan resmi platformnya; tautan yang benar-benar
 * mustahil (RTSP, Zoom, tautan profil) ditolak **dengan penjelasan**; nama
 * tampil tetap pendek supaya tidak merusak tata letak layar maupun remote.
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
    fun semua_media_sosial_diterima_dan_punya_alamat_sematan() {
        // Pasangan tautan → jenis yang harus dikenali.
        val daftar = listOf(
            "https://www.youtube.com/watch?v=aqz-KE-bpKQ" to JenisStream.YOUTUBE,
            "https://youtu.be/aqz-KE-bpKQ?t=10" to JenisStream.YOUTUBE,
            "https://www.youtube.com/shorts/aqz-KE-bpKQ" to JenisStream.YOUTUBE,
            "https://www.youtube.com/live/aqz-KE-bpKQ" to JenisStream.YOUTUBE,
            "https://www.facebook.com/watch/?v=10153231379946729" to JenisStream.FACEBOOK,
            "https://www.facebook.com/siaran/videos/1234567890" to JenisStream.FACEBOOK,
            "https://www.instagram.com/reel/CxYz123AbCd/" to JenisStream.INSTAGRAM,
            "https://www.instagram.com/p/CxYz123AbCd/" to JenisStream.INSTAGRAM,
            "https://www.tiktok.com/@majelis/video/7312345678901234567" to JenisStream.TIKTOK,
            "https://vimeo.com/76979871" to JenisStream.VIMEO,
            "https://www.dailymotion.com/video/x8abcd1" to JenisStream.DAILYMOTION,
            "https://dai.ly/x8abcd1" to JenisStream.DAILYMOTION,
            "https://www.twitch.tv/tanwirstudio" to JenisStream.TWITCH,
            "https://www.vidio.com/watch/1659321-kajian-rutin" to JenisStream.VIDIO
        )
        daftar.forEach { (tautan, jenis) ->
            assertEquals("jenis $tautan", jenis, SumberStream.jenis(tautan))
            assertTrue("$tautan harus bisa diputar", SumberStream.bisaDiputar(jenis))
            assertTrue(
                "pemutar platform dipakai untuk $tautan",
                JenisStream.perluPemutarPlatform(jenis)
            )
            val hasil = SumberStream.periksa(tautan)
            assertTrue("$tautan harus diterima: ${hasil.galat}", hasil.sah)
            assertTrue("$tautan harus bisa diputar", hasil.bisaDiputar)
            val sematan = SumberStream.embedUrl(tautan)
            assertTrue("$tautan harus punya alamat sematan", sematan != null)
            assertTrue(
                "alamat sematan wajib https: $sematan",
                sematan!!.startsWith("https://")
            )
        }
    }

    @Test
    fun alamat_sematan_benar_untuk_tiap_platform() {
        assertEquals(
            "https://www.youtube.com/embed/aqz-KE-bpKQ?autoplay=1&playsinline=1&rel=0" +
                "&modestbranding=1&enablejsapi=1",
            SumberStream.embedUrl("https://youtu.be/aqz-KE-bpKQ")
        )
        assertTrue(
            "mode bisu harus ikut dikirim ke YouTube",
            SumberStream.embedUrl("https://youtu.be/aqz-KE-bpKQ", bisu = true)!!.contains("mute=1")
        )
        assertEquals(
            "https://player.vimeo.com/video/76979871?autoplay=1",
            SumberStream.embedUrl("https://vimeo.com/76979871?share=copy")
        )
        assertEquals(
            "https://www.instagram.com/reel/CxYz123AbCd/embed/",
            SumberStream.embedUrl("https://www.instagram.com/reel/CxYz123AbCd/?igsh=abc")
        )
        assertEquals(
            "https://www.tiktok.com/embed/v2/7312345678901234567",
            SumberStream.embedUrl("https://www.tiktok.com/@majelis/video/7312345678901234567")
        )
        assertEquals(
            "https://www.vidio.com/embed/1659321",
            SumberStream.embedUrl("https://www.vidio.com/watch/1659321-kajian-rutin")
        )
        assertTrue(
            "sematan Facebook harus membawa alamat aslinya",
            SumberStream.embedUrl("https://www.facebook.com/watch/?v=10153231379946729")!!
                .contains("plugins/video.php?href=")
        )
        // Tautan yang bukan video tidak boleh dipaksa disemati.
        assertEquals(null, SumberStream.embedUrl("https://www.youtube.com/@majelis"))
        assertEquals(null, SumberStream.embedUrl("https://www.instagram.com/majelis/"))
        assertEquals(null, SumberStream.embedUrl("https://www.facebook.com/majelis"))
        assertEquals(null, SumberStream.embedUrl("https://a.com/live.m3u8"))
    }

    @Test
    fun tautan_media_sosial_tanpa_video_ditolak_dengan_jalan_keluar() {
        val profil = SumberStream.periksa("https://www.youtube.com/@majelis")
        assertFalse(profil.sah)
        assertTrue("sebut platformnya", profil.galat.contains("YouTube"))
        assertTrue("sebut jalan keluarnya", profil.galat.contains("tautan video"))

        val ig = SumberStream.periksa("https://www.instagram.com/majelis/")
        assertFalse(ig.sah)
        assertTrue(ig.galat.contains("Instagram"))

        // Zoom & Meet tetap jujur ditolak: tidak ada halaman sematannya.
        val zoom = SumberStream.periksa("https://zoom.us/j/123456789")
        assertFalse(zoom.sah)
        assertEquals(JenisStream.SOSIAL, zoom.jenis)
        assertTrue(zoom.galat.contains("Tayangkan layar"))

        // RTSP tetap ditolak dengan saran HLS.
        val rtsp = SumberStream.periksa("rtsp://192.168.1.9/live")
        assertFalse(rtsp.sah)
        assertTrue(rtsp.galat.contains("HLS"))
    }

    @Test
    fun keterangan_platform_bahasa_manusia() {
        assertTrue(JenisStream.label(JenisStream.VIDIO).contains("Vidio"))
        assertTrue(JenisStream.label(JenisStream.YOUTUBE).contains("YouTube"))
        assertTrue(SumberStream.catatan(JenisStream.YOUTUBE).contains("pemutar YouTube"))
        assertTrue(SumberStream.catatan(JenisStream.VIDIO).contains("Vidio"))
        assertTrue(SumberStream.catatan(JenisStream.HLS).contains("langsung"))
        // Jenis yang bisa disemati tidak boleh punya "petunjuk penolakan".
        assertEquals("", SumberStream.petunjuk(JenisStream.YOUTUBE))
        assertEquals("", SumberStream.petunjuk(JenisStream.VIDIO))
        assertTrue(SumberStream.petunjuk(JenisStream.SOSIAL).contains("Tayangkan layar"))
    }

    @Test
    fun nama_tampil_media_sosial_menyebut_platform() {
        assertEquals("YouTube · aqz-KE-bpKQ", SumberStream.namaTampil("https://youtu.be/aqz-KE-bpKQ"))
        assertEquals(
            "Vidio · 1659321",
            SumberStream.namaTampil("https://www.vidio.com/watch/1659321-kajian-rutin")
        )
        assertTrue(SumberStream.namaTampil("https://www.youtube.com/@majelis").startsWith("YouTube"))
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
