package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Audit "semua elemen bisa dikendalikan saat live" (Iterasi 80).
 *
 * Pertanyaan pengguna: apakah setiap elemen di layar bisa diganti/dihapus saat
 * acara berlangsung, termasuk dari HP operator? Uji ini menjawabnya sebagai
 * aturan yang bisa gagal — bukan sekadar janji di dokumentasi:
 *
 *  - tidak boleh ada elemen wajib yang hanya bisa diubah dari HP penyorot;
 *  - setiap elemen harus punya cara dan keterangan yang terisi;
 *  - elemen yang sering berubah saat live (teks sponsor, logo, kamera operator)
 *    wajib ada di daftar.
 */
class PanduanLiveTest {

    private val semua = PanduanLive.semua

    @Test
    fun tidak_ada_elemen_wajib_yang_hanya_bisa_diubah_dari_hp_penyorot() {
        val tertinggal = PanduanLive.belumAdaDiRemote()
        assertEquals(
            "elemen berikut belum bisa dikendalikan dari Remote: " +
                tertinggal.joinToString { it.elemen },
            0,
            tertinggal.size
        )
    }

    @Test
    fun setiap_elemen_punya_cara_dan_keterangan_yang_terisi() {
        semua.forEach { kontrol ->
            assertTrue("nama elemen kosong", kontrol.elemen.isNotBlank())
            assertTrue(
                "cara mengubah ${kontrol.elemen} belum dijelaskan",
                kontrol.cara.length > 8
            )
            assertTrue(
                "keterangan ${kontrol.elemen} belum dijelaskan",
                kontrol.tips.length > 15
            )
            assertTrue(
                "${kontrol.elemen} tidak punya satu pun jalur kendali",
                kontrol.diLayar || kontrol.diRemote
            )
        }
    }

    @Test
    fun nama_elemen_tidak_kembar() {
        val nama = semua.map { it.elemen.lowercase() }
        assertEquals("ada nama elemen yang sama", semua.size, nama.toSet().size)
    }

    @Test
    fun elemen_panggung_penting_ada_di_daftar() {
        val nama = semua.map { it.elemen.lowercase() }
        listOf("teks berjalan", "teks sponsor", "logo / brand kit", "kamera hp operator")
            .forEach { wajib ->
                assertTrue(
                    "elemen \\"$wajib\\" tidak ada di daftar kontrol live",
                    nama.any { it.contains(wajib) }
                )
            }
    }

    @Test
    fun daftar_remote_dan_layar_sama_sama_berisi() {
        assertTrue("tidak ada kontrol dari remote", PanduanLive.dariRemote.size >= 10)
        assertTrue("tidak ada kontrol dari layar", PanduanLive.dariLayar.size >= 8)
    }

    @Test
    fun tips_layar_singkat_dan_berisi() {
        assertTrue(PanduanLive.tipsLayar.size >= 3)
        PanduanLive.tipsLayar.forEach {
            assertTrue("tips terlalu pendek: $it", it.length > 25)
        }
    }
}
