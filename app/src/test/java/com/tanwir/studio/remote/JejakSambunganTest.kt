package com.tanwir.studio.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji jejak sambungan ber-arah (Iterasi 84).
 *
 * Keluhan pengguna: "jangan kebalik — layar malah mengirim data ke remote".
 * Jejak lama mencatat setiap baris JSON mentah, sehingga 40 baris terakhir
 * hanya berisi data dari layar dan perintah operator tidak pernah terlihat.
 */
class JejakSambunganTest {

    @Test
    fun perintah_dan_data_diberi_arah_berbeda() {
        val jejak = JejakSambungan()
        jejak.keLayar("Putar otomatis")
        jejak.dariLayar("keadaan #1 · slide 1/5")
        assertEquals(
            listOf("→ Putar otomatis", "← keadaan #1 · slide 1/5"),
            jejak.hasil()
        )
    }

    @Test
    fun data_berulang_diringkas_dengan_hitungan() {
        val jejak = JejakSambungan()
        repeat(12) { jejak.dariLayar("keadaan #0 · slide 1/5") }
        assertEquals(1, jejak.hasil().size)
        assertEquals("← keadaan #0 · slide 1/5 (×12)", jejak.hasil().first())
        assertEquals(12, jejak.diterima)
    }

    /**
     * Inti perbaikan: banjir data dari layar tidak boleh menghapus bukti bahwa
     * operator benar-benar mengirim perintah.
     */
    @Test
    fun perintah_tidak_tenggelam_oleh_banjir_data_layar() {
        val jejak = JejakSambungan(batas = 10)
        repeat(200) { jejak.dariLayar("keadaan #0 · slide 1/5") }
        jejak.keLayar("Slide berikutnya")
        assertTrue("perintah hilang dari jejak: ${jejak.hasil()}", jejak.hasil().contains("→ Slide berikutnya"))
    }

    @Test
    fun denyut_tidak_memenuhi_jejak_tetapi_dihitung_gagalnya() {
        val jejak = JejakSambungan()
        repeat(20) { jejak.denyut(true) }
        assertTrue("denyut tidak boleh memenuhi jejak", jejak.hasil().isEmpty())
        jejak.denyut(false)
        assertEquals(1, jejak.denyutGagal)
        assertTrue(jejak.hasil().first().contains("denyut gagal"))
    }

    @Test
    fun jawaban_layar_dicatat_sebagai_bukti_terima() {
        val jejak = JejakSambungan()
        jejak.jawaban(42L)
        assertEquals("✓ dijawab layar · 42 ms", jejak.hasil().first())
        assertEquals(1, jejak.dijawab)
    }

    @Test
    fun kegagalan_kirim_dicatat_dengan_alasan() {
        val jejak = JejakSambungan()
        jejak.gagal("Slide berikutnya", "belum tersambung ke layar")
        assertEquals(
            "! Slide berikutnya tidak terkirim: belum tersambung ke layar",
            jejak.hasil().first()
        )
        assertEquals(1, jejak.gagalKirim)
    }

    /**
     * Iterasi 96 — isu #27: laporan hanya berbunyi "gagal kirim 39" tanpa sebab.
     * Sekarang sebabnya dikelompokkan, sehingga laporan berikutnya bisa
     * menunjuk jenis galat yang sebenarnya.
     */
    @Test
    fun sebab_kegagalan_dihitung_per_jenis() {
        val jejak = JejakSambungan()
        jejak.gagal("Slide berikutnya", "sambungan menulis gagal (SocketException: broken pipe)")
        jejak.gagal("Slide berikutnya", "sambungan menulis gagal (SocketException: broken pipe)")
        jejak.gagal("Timer mulai/jeda", "sambungan menulis gagal (IOException: socket closed)")
        assertEquals(
            "SocketException: broken pipe ×2 · IOException: socket closed ×1",
            jejak.sebabRingkas()
        )
        assertTrue(jejak.ringkasan().contains("sebab SocketException: broken pipe ×2"))
    }

    @Test
    fun sebab_tanpa_kurung_tetap_tercatat() {
        val jejak = JejakSambungan()
        jejak.gagal("Volume naik", "belum tersambung ke layar")
        assertEquals("tanpa keterangan ×1", jejak.sebabRingkas())
        assertTrue(jejak.ringkasan().contains("sebab tanpa keterangan ×1"))
    }

    @Test
    fun sebab_kosong_saat_tidak_ada_kegagalan() {
        val jejak = JejakSambungan()
        jejak.keLayar("Slide berikutnya")
        assertEquals("", jejak.sebabRingkas())
        assertEquals(
            "perintah terkirim 1 · dijawab 0 · data dari layar 0",
            jejak.ringkasan()
        )
    }

    @Test
    fun jejak_dibatasi_agar_tidak_tumbuh_tanpa_batas() {
        val jejak = JejakSambungan(batas = 20)
        repeat(500) { jejak.catatan("catatan $it") }
        assertEquals(20, jejak.hasil().size)
        assertEquals("· catatan 499", jejak.hasil().last())
    }

    @Test
    fun ringkasan_menyebut_arah_dan_jumlah() {
        val jejak = JejakSambungan()
        jejak.keLayar("Slide berikutnya")
        jejak.dariLayar("keadaan #1 · slide 2/5")
        jejak.jawaban(12L)
        assertEquals(
            "perintah terkirim 1 · dijawab 1 · data dari layar 1",
            jejak.ringkasan()
        )
        jejak.denyut(false)
        assertTrue(jejak.ringkasan().contains("denyut gagal 1"))
    }

    @Test
    fun bersihkan_mengosongkan_jejak_dan_hitungan() {
        val jejak = JejakSambungan()
        jejak.keLayar("Slide berikutnya")
        jejak.dariLayar("keadaan #1 · slide 1/5")
        jejak.bersihkan()
        assertTrue(jejak.hasil().isEmpty())
        assertEquals(0, jejak.terkirim)
        assertEquals(0, jejak.diterima)
        assertTrue(jejak.tidakAdaPerintah())
    }
}
