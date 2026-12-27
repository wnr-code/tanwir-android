package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Uji JVM keputusan "media mana yang tidak terpakai" (Iterasi 77).
 *
 * Fitur "Hapus Media Tidak Terpakai" menghapus berkas dari HP pengguna; kesalahan
 * di sini berarti berkas yang masih dipakai slide ikut hilang. Karena itu aturannya
 * diuji satu per satu di sini alih-alih hanya dicoba manual di HP.
 */
class MediaUsageTest {

    private val foto = "/data/media/foto_1.jpg"
    private val video = "/data/media/video_2.mp4"
    private val logo = "/data/media/brand_logo.png"
    private val musik = "/data/media/audio_3.mp3"

    @Test
    fun berkas_yang_dipakai_dilindungi() {
        val terpakai = setOf(foto, video, logo)
        val hasil = MediaUsage.tidakTerpakai(terpakai, listOf(foto, video, logo, musik))
        assertEquals(listOf(musik), hasil)
        assertEquals(1, MediaUsage.jumlahTidakTerpakai(terpakai, listOf(foto, video, logo, musik)))
    }

    @Test
    fun semua_dipakai_berarti_tidak_ada_yang_dihapus() {
        val semua = listOf(foto, video)
        assertEquals(emptyList<String>(), MediaUsage.tidakTerpakai(semua.toSet(), semua))
    }

    @Test
    fun path_kosong_tidak_pernah_menjadi_kandidat() {
        // Baris basis data lama bisa punya path kosong; jangan sampai "menghapus
        // berkas tanpa nama" ikut terhitung.
        val hasil = MediaUsage.tidakTerpakai(emptySet(), listOf("", "   ", foto))
        assertEquals(listOf(foto), hasil)
    }

    @Test
    fun urutan_mengikuti_daftar_media() {
        val hasil = MediaUsage.tidakTerpakai(emptySet(), listOf(video, foto, musik))
        assertEquals(listOf(video, foto, musik), hasil)
    }
}
