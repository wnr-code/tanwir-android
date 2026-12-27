package com.tanwir.studio.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM untuk ringkasan isi berkas cadangan (Iterasi 61–62).
 *
 * Yang dijaga: pengguna melihat isi berkas SEBELUM data lamanya diganti.
 * Kalau format ringkasan berubah/rusak, kesalahan harus terlihat di sini —
 * bukan setelah pengguna menekan "Pulihkan" dan kehilangan acaranya.
 */
class RingkasanCadanganTest {

    @Test
    fun ringkasan_menyebut_bagian_yang_ada_saja() {
        val teks = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = 3,
                slide = 24,
                agenda = 12,
                media = 0,
                template = 2,
                gayaFavorit = 4
            )
        )
        assertEquals("3 acara · 24 slide · 12 agenda · 2 template pribadi · 4 gaya teks berjalan", teks)
        // Bagian nol tidak boleh muncul — "0 media" hanya membingungkan.
        assertFalse(teks.contains("0 media"))
    }

    @Test
    fun ringkasan_berkas_kosong_dinyatakan_terus_terang() {
        assertEquals(
            "Berkas cadangan ini tidak berisi data",
            RingkasanCadangan.teks(RingkasanCadangan.Isi())
        )
    }

    @Test
    fun berkas_zip_menyebut_jumlah_dan_ukuran_media() {
        val teks = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = 1,
                slide = 5,
                berkasZip = 8,
                byteZip = 44_400_000L
            )
        )
        assertTrue(teks.contains("8 berkas media (42,3 MB)"))
        assertTrue(teks.startsWith("1 acara · 5 slide"))
    }

    @Test
    fun ukuran_memakai_koma_sebagai_pemisah_desimal() {
        assertEquals("0 B", RingkasanCadangan.ukuran(0))
        assertEquals("900 B", RingkasanCadangan.ukuran(900))
        assertEquals("2 KB", RingkasanCadangan.ukuran(2048))
        assertEquals("1,5 MB", RingkasanCadangan.ukuran(1_572_864))
        assertEquals("2,0 GB", RingkasanCadangan.ukuran(2L * 1024 * 1024 * 1024))
    }

    @Test
    fun nama_berkas_cadangan_berlabel_tanggal() {
        val json = RingkasanCadangan.namaBerkas(0L, zip = false)
        val zip = RingkasanCadangan.namaBerkas(0L, zip = true)
        assertTrue(json.startsWith("tanwir-cadangan-"))
        assertTrue(json.endsWith(".json"))
        assertTrue(zip.endsWith(".zip"))
        // Pola: tanwir-cadangan-2026-12-25-1930.zip
        assertTrue(
            "pola nama berkas tidak sesuai: $zip",
            Regex("""^tanwir-cadangan-\d{4}-\d{2}-\d{2}-\d{4}\.zip$""").matches(zip)
        )
    }

    @Test
    fun ringkasan_menyebut_pengaturan_tampilan_yang_ikut_dipulihkan() {
        val teks = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = 2,
                tampilan = "Navigasi kanan • dock tersembunyi • 2/4 panel terbuka"
            )
        )
        assertEquals(
            "2 acara\nTampilan: Navigasi kanan • dock tersembunyi • 2/4 panel terbuka",
            teks
        )
        // Baris kedua dipisah agar tidak terpotong di layar sempit (Iterasi 69).
        assertTrue(teks.contains("\nTampilan: "))
    }

    @Test
    fun tampilan_kosong_tidak_menambah_kata_menggantung() {
        val teks = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(acara = 1, tampilan = "   ")
        )
        assertEquals("1 acara", teks)
        assertFalse(teks.contains("Navigasi"))
    }

    @Test
    fun berkas_kosong_namun_bertampilan_tetap_menyebut_tampilan() {
        val teks = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(tampilan = "Navigasi bawah • dock terbuka • 4/4 panel terbuka")
        )
        assertEquals(
            "Berkas cadangan ini tidak berisi data\n" +
                "Tampilan: Navigasi bawah • dock terbuka • 4/4 panel terbuka",
            teks
        )
    }

    @Test
    fun tampilan_dan_tema_masing_masing_satu_baris() {
        val teks = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = 3,
                tampilan = "Navigasi kanan • dock terbuka • 4/4 panel terbuka",
                tema = "Islamic Emerald · mode gelap"
            )
        )
        assertEquals(
            "3 acara\n" +
                "Tampilan: Navigasi kanan • dock terbuka • 4/4 panel terbuka\n" +
                "Tema: Islamic Emerald · mode gelap",
            teks
        )
    }
}
