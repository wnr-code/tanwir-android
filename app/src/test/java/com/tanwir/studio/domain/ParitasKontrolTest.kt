package com.tanwir.studio.domain

import com.tanwir.studio.remote.RemoteCommands
import com.tanwir.studio.remote.RemoteLabels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji paritas kendali layar ↔ remote (Iterasi 85).
 *
 * Keluhan: "remote setengah" — fitur yang ada di HP layar tidak semuanya bisa
 * dikendalikan dari remote, sehingga operator harus berjalan ke HP penyorot.
 * Uji ini menahan kemunduran itu: setiap elemen panduan wajib punya padanan
 * perintah remote, atau alasan tertulis mengapa tidak.
 */
class ParitasKontrolTest {

    @Test
    fun setiap_elemen_panduan_punya_padanan_remote_atau_alasan() {
        val tertinggal = ParitasKontrol.panduanTertinggal()
        assertEquals(
            "elemen tanpa padanan remote dan tanpa alasan: " + tertinggal.joinToString(),
            0,
            tertinggal.size
        )
    }

    @Test
    fun semua_perintah_paritas_dikenal_layar() {
        val asing = ParitasKontrol.semua
            .map { it.perintah }
            .filterNot { it in RemoteCommands.semua }
        assertEquals("perintah tidak dikenal layar: " + asing.joinToString(), 0, asing.size)
    }

    @Test
    fun tidak_ada_baris_tanpa_perintah() {
        assertEquals(
            "baris paritas tanpa perintah: " +
                ParitasKontrol.tanpaPadanan().joinToString { it.diLayar },
            0,
            ParitasKontrol.tanpaPadanan().size
        )
    }

    @Test
    fun kendali_yang_dulu_hanya_di_layar_sekarang_ada_di_remote() {
        listOf(
            "Ikuti agenda (tautan slide otomatis)",
            "Mode latihan",
            "Pemutar video pada slide"
        ).forEach { elemen ->
            val baris = ParitasKontrol.perintahUntuk(elemen)
            assertTrue("$elemen belum punya perintah remote", baris.isNotEmpty())
            val kontrol = PanduanLive.semua.firstOrNull { it.elemen == elemen }
            assertTrue("$elemen tidak ada di panduan", kontrol != null)
            assertTrue("$elemen masih ditandai layar-saja", kontrol!!.diRemote)
        }
    }

    @Test
    fun setiap_alasan_pengecualian_tertulis_jelas() {
        assertTrue("pengecualian kosong", ParitasKontrol.pengecualian.isNotEmpty())
        ParitasKontrol.pengecualian.forEach { (elemen, alasan) ->
            assertTrue("alasan untuk $elemen terlalu pendek", alasan.length > 30)
            assertTrue(
                "$elemen dikecualikan tetapi tidak ada di panduan",
                PanduanLive.semua.any { it.elemen == elemen }
            )
        }
    }

    @Test
    fun kode_pairing_tidak_bisa_diganti_dari_remote() {
        // Keputusan sadar: mengganti kode dari remote akan mengunci remote lain.
        val baris = ParitasKontrol.semua.filter { it.panduan == "Kode pairing remote" }
        assertEquals("kode pairing tidak boleh punya perintah remote", 0, baris.size)
        assertTrue(
            "alasan pengecualian kode pairing hilang",
            ParitasKontrol.pengecualian.containsKey("Kode pairing remote")
        )
    }

    @Test
    fun tombol_remote_baru_tercatat_di_label_jejak() {
        // Agar baris jejak "→ …" tidak menampilkan kode mentah.
        listOf(
            RemoteCommands.AUTO_FOLLOW,
            RemoteCommands.PRACTICE,
            RemoteCommands.CAMERA_SWITCH,
            RemoteCommands.MEDIA_TOGGLE
        ).forEach { cmd ->
            val label = RemoteLabels.nama(cmd)
            assertTrue("label jejak untuk $cmd masih kode mentah", label != cmd)
        }
    }
}
