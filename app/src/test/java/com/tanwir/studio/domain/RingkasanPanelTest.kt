package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Uji JVM untuk baris keadaan panel di Pengaturan (Iterasi 72).
 *
 * Yang dijaga: urutan panel tetap (Beranda → Studio → Media → Remote), panel
 * yang ditutup ditandai ✕, kunci asing dari berkas orang lain tidak muncul, dan
 * panel yang belum pernah disentuh dianggap terbuka.
 */
class RingkasanPanelTest {

    @Test
    fun semua_terbuka_ditandai_centang() {
        val teks = RingkasanPanel.teks(KunciNav.PANEL_DIKENAL.associateWith { true })
        assertEquals("Beranda ✓ · Studio ✓ · Media ✓ · Remote ✓", teks)
        assertEquals(4, RingkasanPanel.jumlahTerbuka(emptyMap()))
    }

    @Test
    fun panel_yang_ditutup_ditandai_silang() {
        val teks = RingkasanPanel.teks(
            mapOf("beranda_ringkas" to true, "media_detail" to false, "remote_kanan" to false)
        )
        assertEquals("Beranda ✓ · Studio ✓ · Media ✕ · Remote ✕", teks)
        // Hanya Media yang ditutup; tiga panel lain tetap terbuka (nilai bawaan).
        assertEquals(3, RingkasanPanel.jumlahTerbuka(mapOf("media_detail" to false)))
    }

    @Test
    fun kunci_asing_diabaikan() {
        val teks = RingkasanPanel.teks(
            KunciNav.PANEL_DIKENAL.associateWith { true } + ("kunci_liar" to false)
        )
        assertEquals("Beranda ✓ · Studio ✓ · Media ✓ · Remote ✓", teks)
        assertEquals("kunci_liar", RingkasanPanel.label("kunci_liar"))
        assertEquals("Beranda", RingkasanPanel.label("beranda_ringkas"))
    }

    @Test
    fun daftar_tersembunyi_dan_akhirannya_dipakai_bersama() {
        val peta = mapOf("media_detail" to false, "remote_kanan" to false)
        assertEquals(listOf("Media", "Remote"), RingkasanPanel.tersembunyi(peta))
        assertEquals(" (Media, Remote ✕)", RingkasanPanel.ekorTersembunyi(peta))
        assertEquals("", RingkasanPanel.ekorTersembunyi(emptyMap()))
        // Semua tertutup: urutannya tetap Beranda → Studio → Media → Remote.
        assertEquals(
            " (Beranda, Studio, Media, Remote ✕)",
            RingkasanPanel.ekorTersembunyi(KunciNav.PANEL_DIKENAL.associateWith { false })
        )
    }
}
