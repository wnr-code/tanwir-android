package com.tanwir.studio.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji antrean perintah yang gagal terkirim (Iterasi 85).
 *
 * Dari laporan lapangan: `perintah terkirim 0 · dijawab 0 · gagal kirim 67`.
 * Perintah operator hilang begitu sambungan putus. Antrean ini mengirim ulang
 * **sekali** setelah sambungan pulih, tetapi tidak untuk gambar kamera/denyut.
 */
class AntreanTertundaTest {

    private fun cmd(nama: String) = RemoteCommand(cmd = nama)

    @Test
    fun perintah_operator_diulang_setelah_sambungan_pulih() {
        val antrean = AntreanTertunda()
        assertTrue(antrean.simpan(cmd(RemoteCommands.BLACK), 1_000L))
        assertEquals(listOf(RemoteCommands.BLACK), antrean.ambil(2_000L).map { it.cmd })
        assertEquals("antrean harus kosong setelah diambil", 0, antrean.jumlah())
    }

    @Test
    fun gambar_kamera_denyut_dan_pairing_tidak_diulang() {
        val antrean = AntreanTertunda()
        assertFalse(antrean.simpan(cmd(RemoteCommands.CAMERA_FRAME), 0L))
        assertFalse(antrean.simpan(cmd(RemoteCommands.GET_STATE), 0L))
        assertFalse(antrean.simpan(cmd(RemoteCommands.PAIR), 0L))
        assertEquals(0, antrean.jumlah())
    }

    @Test
    fun urutan_tekan_dipertahankan() {
        val antrean = AntreanTertunda()
        antrean.simpan(cmd(RemoteCommands.NEXT), 0L)
        antrean.simpan(cmd(RemoteCommands.AUTO_FOLLOW), 10L)
        antrean.simpan(cmd(RemoteCommands.PRACTICE), 20L)
        assertEquals(
            listOf(RemoteCommands.NEXT, RemoteCommands.AUTO_FOLLOW, RemoteCommands.PRACTICE),
            antrean.ambil(30L).map { it.cmd }
        )
    }

    @Test
    fun perintah_basi_tidak_dikirim_ulang() {
        val antrean = AntreanTertunda(batasUmurMs = 20_000L)
        antrean.simpan(cmd(RemoteCommands.EMERGENCY), 0L)
        antrean.simpan(cmd(RemoteCommands.BLACK), 15_000L)
        val hasil = antrean.ambil(30_000L).map { it.cmd }
        assertEquals("hanya perintah segar yang diulang", listOf(RemoteCommands.BLACK), hasil)
    }

    @Test
    fun antrean_dibatasi_agar_tidak_menumpuk() {
        val antrean = AntreanTertunda(maks = 3)
        repeat(6) { i -> antrean.simpan(cmd("perintah$i"), i.toLong()) }
        assertEquals(3, antrean.jumlah())
        assertEquals(
            listOf("perintah3", "perintah4", "perintah5"),
            antrean.ambil(10L).map { it.cmd }
        )
    }

    @Test
    fun bersihkan_mengosongkan_antrean() {
        val antrean = AntreanTertunda()
        antrean.simpan(cmd(RemoteCommands.STREAM), 0L)
        antrean.bersihkan()
        assertEquals(0, antrean.jumlah())
    }
}
