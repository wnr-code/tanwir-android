package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji JVM aturan teks berjalan (Iterasi 79).
 *
 * Yang dijaga — semuanya hal yang dulu tidak bisa dipilih pengguna atau tidak
 * pernah diperiksa:
 * 1. arah gerak: hanya dua nilai sah, nilai asing jatuh ke bawaan (tidak pernah
 *    membuat banner diam karena salah ketik data lama);
 * 2. katalog gaya: id unik, ada kelompok Sponsor, dan **setiap** gaya lolos
 *    kontras 4,5:1 supaya teks sponsor tetap terbaca di proyektor;
 * 3. contoh teks sponsor selalu tersedia dan bisa disunting;
 * 4. ringkasan satu baris di Pengaturan tidak pernah kosong.
 */
class TextBerjalanTest {

    @Test
    fun arah_hanya_dua_nilai_sah_dan_sisanya_jatuh_ke_bawaan() {
        assertEquals(ArahTextBerjalan.KANAN_KE_KIRI, ArahTextBerjalan.sah(null))
        assertEquals(ArahTextBerjalan.KANAN_KE_KIRI, ArahTextBerjalan.sah(""))
        assertEquals(ArahTextBerjalan.KANAN_KE_KIRI, ArahTextBerjalan.sah("KIRI_KE_KANAN_X"))
        assertEquals(ArahTextBerjalan.KIRI_KE_KANAN, ArahTextBerjalan.sah("kiri_ke_kanan"))

        assertTrue(ArahTextBerjalan.dariKanan(ArahTextBerjalan.KANAN_KE_KIRI))
        assertTrue(!ArahTextBerjalan.dariKanan(ArahTextBerjalan.KIRI_KE_KANAN))
        assertEquals(2, ArahTextBerjalan.pilihan.toSet().size)
    }

    @Test
    fun label_arah_menyebut_arah_gerak_bukan_istilah_teknis() {
        assertEquals("Kanan ke kiri", ArahTextBerjalan.label(ArahTextBerjalan.KANAN_KE_KIRI))
        assertEquals("Kiri ke kanan", ArahTextBerjalan.label(ArahTextBerjalan.KIRI_KE_KANAN))
        assertEquals("→", ArahTextBerjalan.panah(ArahTextBerjalan.KANAN_KE_KIRI))
        assertEquals("←", ArahTextBerjalan.panah(ArahTextBerjalan.KIRI_KE_KANAN))
        ArahTextBerjalan.pilihan.forEach {
            assertTrue(ArahTextBerjalan.keterangan(it).length > 30)
        }
    }

    @Test
    fun katalog_gaya_unik_dan_lengkap() {
        val semua = KatalogTextBerjalan.semua
        assertTrue("gaya terlalu sedikit: ${semua.size}", semua.size >= 9)
        assertEquals("id gaya ada yang kembar", semua.size, semua.map { it.id }.toSet().size)
        assertEquals(
            "ada gaya yang namanya kembar",
            semua.size,
            semua.map { it.nama.lowercase() }.toSet().size
        )
    }

    @Test
    fun setiap_gaya_lolos_kontras_dan_batas_nilai() {
        KatalogTextBerjalan.semua.forEach { gaya ->
            val rasio = TemaKontras.kontras(gaya.latar, gaya.teks)
            assertTrue(
                "gaya ${gaya.nama}: kontras %.2f:1 kurang".format(rasio),
                rasio >= TemaKontras.AMBANG_TEKS
            )
            assertTrue("label gaya ${gaya.nama} kosong", gaya.label.isNotBlank())
            assertTrue("label harus huruf kapital: ${gaya.label}", gaya.label == gaya.label.uppercase())
            assertTrue("kecepatan ${gaya.kecepatan} di luar 1..5", gaya.kecepatan in 1..5)
            assertTrue("ukuran ${gaya.ukuran} di luar 12..40", gaya.ukuran in 12..40)
            assertTrue("opasitas ${gaya.opasitas} di luar 30..100", gaya.opasitas in 30..100)
            assertEquals(
                "animasi ${gaya.animasi} tidak dikenal",
                gaya.animasi,
                AnimasiTextBerjalan.sah(gaya.animasi)
            )
        }
    }

    @Test
    fun ada_gaya_khusus_sponsor_dan_labelnya_bukan_info() {
        val sponsor = KatalogTextBerjalan.sponsor
        assertTrue("gaya sponsor kurang dari 2: ${sponsor.size}", sponsor.size >= 2)
        sponsor.forEach { gaya ->
            assertEquals(KatalogTextBerjalan.KELOMPOK_SPONSOR, gaya.kelompok)
            assertEquals("SPONSOR", gaya.label)
        }
        // Gaya umum tidak boleh memakai label SPONSOR agar tidak tertukar.
        KatalogTextBerjalan.kelompok(KatalogTextBerjalan.KELOMPOK_UMUM).forEach {
            assertNotEquals("SPONSOR", it.label)
        }
    }

    @Test
    fun cari_gaya_selalu_mengembalikan_gaya_yang_ada() {
        assertEquals("emas-hitam", KatalogTextBerjalan.cari("EMAS-HITAM").id)
        assertEquals(KatalogTextBerjalan.BAWAAN, KatalogTextBerjalan.cari(null).id)
        assertEquals(KatalogTextBerjalan.BAWAAN, KatalogTextBerjalan.cari("gaya-yang-tidak-ada").id)
        assertEquals(10, KatalogTextBerjalan.pilihan.size)
    }

    @Test
    fun contoh_teks_sponsor_siap_dipakai() {
        assertEquals(ContohTeksSponsor.daftar.size, ContohTeksSponsor.judul.size)
        assertTrue(ContohTeksSponsor.daftar.size >= 3)
        ContohTeksSponsor.daftar.forEach { teks ->
            assertTrue("contoh teks terlalu pendek: $teks", teks.length > 25)
        }
        assertEquals(ContohTeksSponsor.daftar.first(), ContohTeksSponsor.contoh(-5))
        assertEquals(ContohTeksSponsor.daftar.last(), ContohTeksSponsor.contoh(99))
    }

    @Test
    fun ringkasan_satu_baris_menyebut_posisi_arah_dan_gaya() {
        val bawah = RingkasanTextBerjalan.ringkas(
            ArahTextBerjalan.KANAN_KE_KIRI, "sponsor-emas", posisiAtas = false
        )
        assertTrue(bawah, bawah.startsWith("Bawah"))
        assertTrue(bawah, bawah.contains("→"))
        assertTrue(bawah, bawah.contains("Sponsor Emas"))

        val atas = RingkasanTextBerjalan.ringkas(
            ArahTextBerjalan.KIRI_KE_KANAN, null, posisiAtas = true
        )
        assertTrue(atas, atas.startsWith("Atas"))
        assertTrue(atas, atas.contains("←"))
        // Gaya tidak dikenal tetap menghasilkan nama gaya yang sah.
        assertTrue(atas, atas.contains(KatalogTextBerjalan.cari(null).nama))

        assertEquals("Kilau bergerak", RingkasanTextBerjalan.animasi("emas-hitam"))
        assertEquals("Tenang", RingkasanTextBerjalan.animasi("info-hijau"))
    }
}
