package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji kalimat kegagalan video (Iterasi 84).
 *
 * Keluhan: "video tidak autoplay, diklik pun tidak bisa diputar". Bagian yang
 * bisa dipastikan lewat uji: setiap kode galat pemutar diterjemahkan menjadi
 * kalimat + jalan keluar, bukan layar hitam tanpa penjelasan.
 */
class PesanVideoTest {

    @Test
    fun format_tidak_didukung_menyebut_jalan_keluar() {
        val pesan = PesanVideo.alasan("ERROR_CODE_DECODER_INIT_FAILED")
        assertTrue(pesan.contains("tidak didukung"))
        assertTrue(pesan.contains("MP4"))
    }

    @Test
    fun berkas_hilang_menyuruh_pilih_ulang() {
        val pesan = PesanVideo.alasan("ERROR_CODE_IO_FILE_NOT_FOUND")
        assertTrue(pesan.contains("tidak bisa dibaca"))
        assertTrue(pesan.contains("pilih ulang"))
    }

    @Test
    fun masalah_jaringan_disebut_jelas() {
        assertTrue(PesanVideo.alasan("ERROR_CODE_IO_NETWORK_CONNECTION_FAILED").contains("jaringan"))
        assertTrue(PesanVideo.alasan("ERROR_CODE_TIMEOUT").contains("jaringan"))
    }

    /**
     * Kode jaringan Media3 juga memakai awalan IO_ (mis.
     * ERROR_CODE_IO_NETWORK_CONNECTION_FAILED). Dulu aturan "berkas tidak
     * terbaca" menang, sehingga pesan jaringan salah alamat.
     */
    @Test
    fun kode_jaringan_berawalan_io_tidak_dianggap_berkas_hilang() {
        assertTrue(
            PesanVideo.alasan("ERROR_CODE_IO_NETWORK_CONNECTION_FAILED").contains("jaringan")
        )
        assertTrue(PesanVideo.alasan("ERROR_CODE_IO_BAD_HTTP_STATUS").contains("jaringan"))
        assertTrue(PesanVideo.alasan("ERROR_CODE_IO_FILE_NOT_FOUND").contains("pilih ulang"))
    }

    @Test
    fun kode_tak_dikenal_tetap_memberi_aksi() {
        assertTrue(PesanVideo.alasan("").contains("mencoba lagi"))
        assertTrue(PesanVideo.alasan("ERROR_CODE_SOMETHING_NEW").contains("mencoba lagi"))
    }

    @Test
    fun berkas_hilang_menyebut_nama_berkas() {
        assertEquals(
            "Berkas video \"kajian.mp4\" tidak ditemukan — pilih ulang di editor slide",
            PesanVideo.berkasHilang("kajian.mp4")
        )
        assertTrue(PesanVideo.berkasHilang("").contains("berkas video"))
    }
}
