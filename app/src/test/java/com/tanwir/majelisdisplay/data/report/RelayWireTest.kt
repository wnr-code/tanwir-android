package com.tanwir.majelisdisplay.data.report

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM (Iterasi 50) untuk aturan pengiriman laporan.
 *
 * Akar masalah yang diuji: kunci pengiriman dari **secret CI** sering membawa
 * spasi/baris baru di ujung. `HttpURLConnection` menolak nilai header seperti itu,
 * sehingga laporan gagal terkirim dan tidak pernah menjadi isu — tanpa pesan yang
 * jujur ke pengguna.
 */
class RelayWireTest {

    // ------------------------------------------------------------- kredensial

    @Test
    fun kredensial_membersihkan_baris_baru_spasi_dan_kutip() {
        assertEquals("abc123", RelayWire.kredensial(" abc123\n"))
        assertEquals("abc123", RelayWire.kredensial("\r\nabc123\t "))
        assertEquals("kunciX", RelayWire.kredensial("\"kunciX\""))
        assertEquals("kunciX", RelayWire.kredensial("kunci X"))
    }

    @Test
    fun kredensial_mempertahankan_karakter_sah() {
        val asli = "AbC-123_xyz.789"
        assertEquals(asli, RelayWire.kredensial(asli))
    }

    @Test
    fun kredensial_kosong_atau_null_menjadi_string_kosong() {
        assertEquals("", RelayWire.kredensial(null))
        assertEquals("", RelayWire.kredensial(""))
        assertEquals("", RelayWire.kredensial("  \n\t "))
    }

    // ---------------------------------------------------------------- siap?

    @Test
    fun siap_butuh_fitur_hidup_dan_kedua_kunci_terisi() {
        assertTrue(RelayWire.siap(true, "id", "kunci"))
        // Baris baru di ujung tetap dianggap terisi setelah dibersihkan.
        assertTrue(RelayWire.siap(true, "id\n", "\nkunci\n"))
        assertFalse(RelayWire.siap(false, "id", "kunci"))
        assertFalse(RelayWire.siap(true, "", "kunci"))
        assertFalse(RelayWire.siap(true, "id", "   "))
        assertFalse(RelayWire.siap(true, null, null))
    }

    // -------------------------------------------------------------- alamat

    @Test
    fun endpoint_aman_dipakai_atau_kembali_ke_bawaan() {
        assertEquals(RelayWire.DEFAULT_ENDPOINT, RelayWire.endpoint(null))
        assertEquals(RelayWire.DEFAULT_ENDPOINT, RelayWire.endpoint("   "))
        assertEquals("https://contoh.test/api", RelayWire.endpoint(" https://contoh.test/api/ "))
        assertEquals("http://10.0.0.2:9000/lapor", RelayWire.endpoint("http://10.0.0.2:9000/lapor"))
        // Bukan http/https → pakai bawaan, jangan sampai menembak protokol aneh.
        assertEquals(RelayWire.DEFAULT_ENDPOINT, RelayWire.endpoint("ftp://contoh"))
        assertEquals(RelayWire.DEFAULT_ENDPOINT, RelayWire.endpoint("contoh.test/api"))
    }

    @Test
    fun endpoint_bawaan_bisa_diganti() {
        assertEquals("https://lain.test/r", RelayWire.endpoint("", "https://lain.test/r"))
    }

    // ------------------------------------------------------------ isi laporan

    @Test
    fun judul_dirapikan_dan_dibatasi() {
        assertEquals("Laporan tanpa judul", RelayWire.judul("   "))
        assertEquals("Tombol macet", RelayWire.judul("  Tombol macet  "))
        assertEquals(RelayWire.MAKS_JUDUL, RelayWire.judul("x".repeat(500)).length)
    }

    @Test
    fun isi_laporan_dirapikan_dan_dibatasi() {
        assertEquals("Tidak bisa tayang", RelayWire.isi("  Tidak bisa tayang \n"))
        assertEquals(RelayWire.MAKS_ISI, RelayWire.isi("y".repeat(50_000)).length)
    }

    // ---------------------------------------------------------------- pesan

    @Test
    fun setiap_status_mempunyai_pesan() {
        StatusKirim.entries.forEach { status ->
            assertTrue("Pesan kosong untuk $status", RelayWire.pesan(status).isNotBlank())
        }
    }

    @Test
    fun pesan_tidak_memuat_istilah_teknis() {
        // Aturan produk: alamat server, kunci aplikasi, header, dan kode galat
        // tidak boleh muncul di teks yang dibaca pengguna.
        val terlarang = listOf(
            "http", "app id", "app-id", "app key", "app-key", "x-app",
            "endpoint", "kunci", "relay", "header", "token", "401", "403",
            "404", "500", "json"
        )
        StatusKirim.entries.forEach { status ->
            val pesan = RelayWire.pesan(status).lowercase()
            terlarang.forEach { kata ->
                assertFalse("Pesan $status memuat \"$kata\": $pesan", pesan.contains(kata))
            }
        }
        listOf(true, false).forEach { siap ->
            val ringkas = RelayWire.statusRingkas(siap).lowercase()
            terlarang.forEach { kata ->
                assertFalse("Status ringkas memuat \"$kata\"", ringkas.contains(kata))
            }
        }
    }

    @Test
    fun status_ringkas_membedakan_siap_dan_belum() {
        assertTrue(RelayWire.statusRingkas(true).contains("aktif"))
        assertTrue(RelayWire.statusRingkas(false).contains("belum aktif"))
    }

    // ------------------------------------------------------------ hasil kirim

    @Test
    fun hasil_kirim_memetakan_status_dengan_benar() {
        val terkirim = HasilKirim(StatusKirim.TERKIRIM, RelayWire.pesan(StatusKirim.TERKIRIM))
        assertTrue(terkirim.terkirim)
        assertFalse(terkirim.diantrekan)

        val antre = HasilKirim(StatusKirim.DIANTREKAN, RelayWire.pesan(StatusKirim.DIANTREKAN))
        assertFalse(antre.terkirim)
        assertTrue(antre.diantrekan)

        val belum = HasilKirim(
            StatusKirim.BELUM_SIAP,
            RelayWire.pesan(StatusKirim.BELUM_SIAP),
            sarankanKirimManual = true
        )
        assertFalse(belum.terkirim)
        assertTrue(belum.sarankanKirimManual)
    }

    // ------------------------------------------------------- bentuk data kirim

    @Test
    fun badan_laporan_memakai_kolom_yang_diharapkan_kanal_laporan() {
        val payload = BugReportPayload(
            title = "Tombol tayang macet",
            description = "Ditekan tapi layar tetap gelap.",
            appVersion = "0.1.0",
            metadata = mapOf("device" to "X", "source" to "user-report")
        )
        val teks = Json { encodeDefaults = true }.encodeToString(BugReportPayload.serializer(), payload)
        assertTrue(teks.contains("\"type\":\"bug\""))
        assertTrue(teks.contains("\"app_version\":\"0.1.0\""))
        assertTrue(teks.contains("\"platform\":\"android\""))
        assertTrue(teks.contains("\"title\":\"Tombol tayang macet\""))
        assertTrue(teks.contains("\"source\":\"user-report\""))
        assertFalse(teks.contains("REPORT_APP"))
    }
}
