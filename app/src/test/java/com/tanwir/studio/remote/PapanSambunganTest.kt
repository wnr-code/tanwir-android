package com.tanwir.studio.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test papan status remote (Iterasi 83).
 *
 * Keluhan lapangan: "di remote tertulis Siap dikendalikan · layar menjawab,
 * tetapi semua tombol tidak berpengaruh". Penyebabnya status yang dihitung dari
 * sambungan soket saja — bukan dari bukti bahwa perintah benar-benar sampai.
 * Uji ini mengunci aturan tersebut.
 */
class PapanSambunganTest {

    private fun keadaan(
        host: String = "192.168.1.7",
        status: String = "connected",
        kodeSalah: Boolean = false,
        terhubung: Boolean = true,
        siap: Boolean = true,
        segar: Boolean = true,
        ackHilang: Boolean = false,
        ackCmd: String = "",
        ackMs: Long = -1L,
        galat: String = ""
    ) = KeadaanSambungan(
        host = host,
        status = status,
        kodeSalah = kodeSalah,
        terhubung = terhubung,
        siap = siap,
        segar = segar,
        ackHilang = ackHilang,
        ackCmd = ackCmd,
        ackMs = ackMs,
        galat = galat
    )

    @Test
    fun alamat_kosong_meminta_tambah_layar() {
        val pesan = PapanSambungan.pesan(keadaan(host = ""))
        assertEquals(TingkatSambungan.TUNGGU, pesan.tingkat)
        assertTrue(pesan.teks.contains("belum diisi"))
    }

    @Test
    fun kode_pairing_salah_adalah_masalah_merah() {
        val pesan = PapanSambungan.pesan(keadaan(status = "denied", kodeSalah = true))
        assertTrue(pesan.masalah)
        assertTrue(pesan.teks.contains("Kode pairing salah"))
    }

    @Test
    fun menyambung_ditandai_menunggu() {
        val pesan = PapanSambungan.pesan(keadaan(status = "connecting", terhubung = false, siap = false))
        assertEquals(TingkatSambungan.TUNGGU, pesan.tingkat)
        assertTrue(pesan.teks.contains("Menyambungkan"))
    }

    @Test
    fun belum_tersambung_membawa_alasan_dari_galat() {
        val pesan = PapanSambungan.pesan(
            keadaan(status = "disconnected", terhubung = false, siap = false, galat = "Alamat layar menolak sambungan")
        )
        assertTrue(pesan.masalah)
        assertTrue(pesan.teks.contains("menolak sambungan"))
    }

    @Test
    fun tersambung_tetapi_belum_ada_data_bukan_hijau() {
        val pesan = PapanSambungan.pesan(keadaan(siap = false))
        assertEquals(TingkatSambungan.TUNGGU, pesan.tingkat)
        assertFalse(pesan.aman)
        assertTrue(pesan.teks.contains("menunggu data layar"))
    }

    /**
     * Inti perbaikan: data basi TIDAK boleh tampil sebagai "siap dikendalikan".
     * Dulu operator melihat hijau karena soketnya hidup, walau layar sudah diam.
     */
    @Test
    fun data_basi_tidak_pernah_hijau() {
        val pesan = PapanSambungan.pesan(keadaan(segar = false))
        assertTrue(pesan.masalah)
        assertTrue(pesan.teks.contains("berhenti menjawab"))
        assertFalse(pesan.teks.contains("Siap dikendalikan"))
    }

    @Test
    fun perintah_belum_dijawab_ditandai_menunggu() {
        val pesan = PapanSambungan.pesan(keadaan(ackHilang = true, ackCmd = "Slide berikutnya"))
        assertEquals(TingkatSambungan.TUNGGU, pesan.tingkat)
        assertTrue(pesan.teks.contains("belum dijawab"))
    }

    @Test
    fun bukti_terima_tampil_saat_perintah_diterima() {
        val pesan = PapanSambungan.pesan(
            keadaan(ackCmd = "Slide berikutnya", ackMs = 42L)
        )
        assertTrue(pesan.aman)
        assertEquals("Slide berikutnya ✓ diterima layar · 42 ms", pesan.teks)
    }

    @Test
    fun hanya_keadaan_benar_benar_siap_yang_menulis_siap_dikendalikan() {
        assertEquals(
            "Siap dikendalikan · layar menjawab",
            PapanSambungan.pesan(keadaan()).teks
        )
        // Satu saja syarat gagal -> kalimat itu tidak boleh muncul.
        val gagal = listOf(
            keadaan(siap = false),
            keadaan(segar = false),
            keadaan(terhubung = false),
            keadaan(ackHilang = true),
            keadaan(kodeSalah = true, status = "denied"),
            keadaan(host = "")
        )
        gagal.forEach { k ->
            assertFalse(
                "harus tidak hijau untuk $k",
                PapanSambungan.pesan(k).teks.contains("Siap dikendalikan")
            )
        }
    }

    @Test
    fun alasan_tidak_terkirim_selalu_ada_isi() {
        val contoh = listOf(
            keadaan(host = ""),
            keadaan(kodeSalah = true, status = "denied"),
            keadaan(status = "connecting", terhubung = false),
            keadaan(status = "denied", terhubung = false),
            keadaan(status = "disconnected", terhubung = false, galat = "Belum tersambung ke layar"),
            keadaan(segar = false),
            keadaan(terhubung = true)
        )
        contoh.forEach { k ->
            val alasan = PapanSambungan.alasanTidakTerkirim(k)
            assertTrue("alasan kosong untuk $k", alasan.isNotBlank())
        }
        assertTrue(
            PapanSambungan.alasanTidakTerkirim(keadaan(kodeSalah = true, status = "denied"))
                .contains("Kode pairing salah")
        )
    }

    @Test
    fun kesegaran_data_memakai_batas_detik() {
        val sekarang = 1_000_000L
        assertTrue(PapanSambungan.masihSegar(sekarang, sekarang))
        assertTrue(PapanSambungan.masihSegar(sekarang, sekarang - 3_000L))
        assertTrue(PapanSambungan.masihSegar(sekarang, sekarang - 8_000L))
        assertFalse(PapanSambungan.masihSegar(sekarang, sekarang - 8_001L))
        // Belum pernah menerima data sama sekali -> tidak segar.
        assertFalse(PapanSambungan.masihSegar(sekarang, 0L))
        // Waktu aneh (data dari masa depan) tetap dianggap segar, tidak memicu alarm.
        assertTrue(PapanSambungan.masihSegar(sekarang, sekarang + 500L))
    }

    @Test
    fun denyut_dan_pairing_tidak_pernah_diumumkan_sebagai_perintah() {
        // Kalau ini gagal, layar akan menampilkan "Operator: Minta data layar"
        // berulang-ulang setiap 4 detik (keluhan "notifikasi minta data layar").
        assertTrue(RemoteCommands.tanpaNotice.contains(RemoteCommands.GET_STATE))
        assertTrue(RemoteCommands.tanpaNotice.contains(RemoteCommands.PAIR))
        assertTrue(RemoteCommands.tanpaNotice.contains(RemoteCommands.CAMERA_FRAME))
        // Perintah yang terlihat operator tetap diberi bukti terima.
        assertFalse(RemoteCommands.tanpaNotice.contains(RemoteCommands.NEXT))
        assertFalse(RemoteCommands.tanpaNotice.contains(RemoteCommands.STREAM))
    }

    @Test
    fun gambar_kamera_tidak_perlu_dijawab_keadaan_penuh() {
        // 5 gambar/detik: menjawabnya dengan keadaan penuh akan menggandakan
        // lalu lintas Wi-Fi dan membanjiri jejak operator.
        assertTrue(RemoteCommands.tanpaJawaban.contains(RemoteCommands.CAMERA_FRAME))
        assertFalse(RemoteCommands.tanpaJawaban.contains(RemoteCommands.NEXT))
        assertFalse(RemoteCommands.tanpaJawaban.contains(RemoteCommands.AUTO))
    }
}
