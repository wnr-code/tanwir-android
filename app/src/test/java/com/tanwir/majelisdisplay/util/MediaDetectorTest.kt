package com.tanwir.majelisdisplay.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM (Iterasi 49) untuk pendeteksian jenis berkas.
 *
 * Yang diuji adalah akar masalah "upload media tidak otomatis mendeteksi
 * ekstensi": dulu ekstensi hanya diambil dari MIME (daftar sempit) sehingga
 * `image/jpeg` menjadi `.bin`. Sekarang isi berkas (magic bytes) diperiksa
 * lebih dulu, lalu MIME, lalu nama berkas.
 */
class MediaDetectorTest {

    private fun b(vararg nilai: Int): ByteArray = ByteArray(nilai.size) { nilai[it].toByte() }

    private fun t(teks: String): ByteArray = teks.toByteArray(Charsets.ISO_8859_1)

    private fun kepala(vararg bagian: ByteArray): ByteArray {
        var hasil = ByteArray(0)
        bagian.forEach { hasil += it }
        return hasil
    }

    private val kotakFtyp: ByteArray = b(0x00, 0x00, 0x00, 0x18) + t("ftyp")

    // ------------------------------------------------------------- isi berkas

    @Test
    fun isi_berkas_jpeg_dikenali_sebagai_jpg() {
        val d = MediaDetector.dariIsi(b(0xFF, 0xD8, 0xFF, 0xE0, 0x00, 0x10, 0x4A, 0x46))
        assertNotNull(d)
        assertEquals("image", d?.kind)
        assertEquals("jpg", d?.ekstensi)
        assertEquals("image/jpeg", d?.mime)
    }

    @Test
    fun isi_berkas_png_dikenali() {
        val d = MediaDetector.dariIsi(b(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
        assertEquals("png", d?.ekstensi)
        assertEquals("image", d?.kind)
    }

    @Test
    fun riff_dibedakan_antara_webp_dan_wav() {
        val webp = kepala(t("RIFF"), b(0x24, 0x00, 0x00, 0x00), t("WEBPVP8 "))
        val wav = kepala(t("RIFF"), b(0x24, 0x00, 0x00, 0x00), t("WAVEfmt "))
        assertEquals("image/webp", MediaDetector.dariIsi(webp)?.mime)
        assertEquals("audio/wav", MediaDetector.dariIsi(wav)?.mime)
    }

    @Test
    fun kotak_ftyp_dibedakan_heic_mov_mp4_dan_m4a() {
        assertEquals("heic", MediaDetector.dariIsi(kepala(kotakFtyp, t("heicmif1")))?.ekstensi)
        assertEquals("mov", MediaDetector.dariIsi(kepala(kotakFtyp, t("qt  ")))?.ekstensi)
        assertEquals("mp4", MediaDetector.dariIsi(kepala(kotakFtyp, t("isomiso2")))?.ekstensi)
        assertEquals("audio", MediaDetector.dariIsi(kepala(kotakFtyp, t("M4A isom")))?.kind)
        assertEquals("m4a", MediaDetector.dariIsi(kepala(kotakFtyp, t("M4A isom")))?.ekstensi)
    }

    @Test
    fun ebml_dibedakan_mkv_dan_webm() {
        val ebml = b(0x1A, 0x45, 0xDF, 0xA3, 0x01, 0x00, 0x00, 0x00)
        assertEquals("mkv", MediaDetector.dariIsi(ebml + t("DocTypematroska"))?.ekstensi)
        assertEquals("webm", MediaDetector.dariIsi(ebml + t("DocTypewebm"))?.ekstensi)
    }

    @Test
    fun audio_dikenali_dari_id3_flac_ogg_dan_amr() {
        assertEquals("mp3", MediaDetector.dariIsi(kepala(t("ID3"), b(0x04, 0x00)))?.ekstensi)
        assertEquals("flac", MediaDetector.dariIsi(kepala(t("fLaC"), b(0x00, 0x00, 0x00, 0x22)))?.ekstensi)
        assertEquals("ogg", MediaDetector.dariIsi(kepala(t("OggS"), b(0x00, 0x02, 0x00, 0x00)))?.ekstensi)
        assertEquals("amr", MediaDetector.dariIsi(kepala(t("#!AMR"), b(0x0A, 0x3C)))?.ekstensi)
    }

    @Test
    fun font_dikenali_dari_otto_dan_true_type() {
        val otf = MediaDetector.dariIsi(kepala(t("OTTO"), b(0x00, 0x0C, 0x00, 0x80)))
        val ttf = MediaDetector.dariIsi(b(0x00, 0x01, 0x00, 0x00, 0x00, 0x0C))
        assertEquals("font", otf?.kind)
        assertEquals("otf", otf?.ekstensi)
        assertEquals("ttf", ttf?.ekstensi)
        assertEquals("font/ttf", ttf?.mime)
    }

    // -------------------------------------------------------------------- MIME

    @Test
    fun mime_jpeg_tidak_lagi_menjadi_bin() {
        val d = MediaDetector.dariMime("image/jpeg")
        assertEquals("jpg", d?.ekstensi)
        assertEquals("mime", d?.sumber)
    }

    @Test
    fun mime_umum_tidak_informatif_diabaikan() {
        assertNull(MediaDetector.dariMime(null))
        assertNull(MediaDetector.dariMime(""))
        assertNull(MediaDetector.dariMime("application/octet-stream"))
        assertNull(MediaDetector.dariMime("binary/octet-stream"))
    }

    @Test
    fun mime_svg_ditolak_karena_bukan_bitmap() {
        assertNull(MediaDetector.dariMime("image/svg+xml"))
    }

    // ------------------------------------------------------------- nama berkas

    @Test
    fun nama_berkas_menjadi_cadangan_terakhir() {
        val d = MediaDetector.dariNama("Rapat Majelis.FOTO.HEIC")
        assertEquals("image", d?.kind)
        assertEquals("heic", d?.ekstensi)
        assertEquals("nama berkas", d?.sumber)

        assertEquals("mkv", MediaDetector.dariNama("pembuka.mkv")?.ekstensi)
        assertEquals("opus", MediaDetector.dariNama("murottal.opus")?.ekstensi)
    }

    @Test
    fun ekstensi_dari_nama_dibersihkan() {
        assertEquals("jpg", MediaDetector.ekstensiDari("Foto.JPG"))
        assertEquals("jpeg", MediaDetector.ekstensiDari("  latar.jpeg  "))
        assertNull(MediaDetector.ekstensiDari("tanpaekstensi"))
        assertNull(MediaDetector.ekstensiDari(""))
        assertNull(MediaDetector.ekstensiDari(null))
        // Ekstensi panjang/berisi simbol bukan ekstensi berkas.
        assertNull(MediaDetector.ekstensiDari("aneh.abcdefghij"))
        assertNull(MediaDetector.ekstensiDari("aneh.jp g"))
    }

    @Test
    fun ekstensi_dikenal_hanya_untuk_daftar_dukungan() {
        assertTrue(MediaDetector.ekstensiDikenal("media/image_1.jpg"))
        assertTrue(MediaDetector.ekstensiDikenal("media/audio_1.flac"))
        assertFalse(MediaDetector.ekstensiDikenal("media/image_1.bin"))
        assertFalse(MediaDetector.ekstensiDikenal("media/berkas_tanpa_ekstensi"))
    }

    // ------------------------------------------------------- urutan prioritas

    @Test
    fun isi_berkas_menang_atas_mime_dan_nama() {
        // MIME bohong (video/mp4) tetapi isinya PNG: yang dipakai isi berkas.
        val d = MediaDetector.deteksi(
            "video/mp4",
            "salah_nama.mp4",
            b(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        )
        assertEquals("image", d?.kind)
        assertEquals("png", d?.ekstensi)
        assertEquals("isi berkas", d?.sumber)
    }

    @Test
    fun mime_generik_dengan_nama_berekstensi_tetap_diterima() {
        // Kasus nyata WhatsApp/Drive: octet-stream, nama "foto.jpg".
        val d = MediaDetector.deteksi("application/octet-stream", "foto.jpg")
        assertEquals("image", d?.kind)
        assertEquals("jpg", d?.ekstensi)
        assertEquals("nama berkas", d?.sumber)

        val font = MediaDetector.deteksi("application/octet-stream", "Amiri-Regular.otf")
        assertEquals("font", font?.kind)
        assertEquals("otf", font?.ekstensi)
    }

    @Test
    fun tanpa_mime_tanpa_nama_tanpa_isi_tidak_dikenal() {
        assertNull(MediaDetector.deteksi(null, null, ByteArray(0)))
        assertNull(MediaDetector.deteksi("application/octet-stream", "berkas", ByteArray(0)))
    }

    @Test
    fun kategori_media_mengikuti_jenis_deteksi() {
        assertEquals("FOTO", MediaDetector.kategoriUntuk("image"))
        assertEquals("VIDEO", MediaDetector.kategoriUntuk("video"))
        assertEquals("AUDIO", MediaDetector.kategoriUntuk("audio"))
        assertEquals("FOTO", MediaDetector.kategoriUntuk("font"))
    }

    @Test
    fun ekstensi_tujuan_tidak_pernah_bin() {
        val mime = listOf(
            "image/jpeg", "image/png", "image/webp", "image/gif", "image/heic",
            "video/mp4", "video/quicktime", "video/x-matroska", "video/webm",
            "audio/mpeg", "audio/mp4", "audio/flac", "audio/opus", "audio/amr",
            "font/ttf", "font/otf"
        )
        mime.forEach { m ->
            val d = MediaDetector.dariMime(m)
            assertNotNull("MIME $m belum dikenali", d)
            assertTrue("MIME $m menghasilkan ${d?.ekstensi}", d?.ekstensi != "bin")
        }
    }
}
