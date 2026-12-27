package com.tanwir.studio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test paket bingkai siaran (Iterasi 81).
 *
 * Yang dijaga di sini: pilihan paket memang banyak dan berbeda-beda, padanan
 * tema tidak pernah kosong, bingkai buatan pengguna divalidasi dengan pesan
 * berbahasa manusia, dan pelat nama yang diketik operator terbaca bolak-balik
 * dengan benar.
 */
class BingkaiTest {

    @Test
    fun katalog_memuat_banyak_paket_dengan_rasa_berbeda() {
        val semua = KatalogBingkai.semua
        assertTrue("paket bingkai minimal 10", semua.size >= 10)
        assertEquals("id paket harus unik", semua.size, semua.map { it.id }.toSet().size)
        assertEquals("nama paket harus unik", semua.size, semua.map { it.nama }.toSet().size)
        // Setiap paket wajib punya warna & gaya tepi yang sah.
        semua.forEach { paket ->
            assertTrue("aksen ${paket.id} harus hex", BingkaiKustom.hexSah(paket.aksen))
            assertTrue("latar ${paket.id} harus hex", BingkaiKustom.hexSah(paket.latarPelat))
            assertTrue("tepi ${paket.id} dikenali", TepiBingkai.sah(paket.gayaTepi))
            assertTrue("pelat ${paket.id} dikenali", PelatBingkai.sah(paket.gayaPelat))
            assertTrue("tebal ${paket.id} dalam batas", paket.tebalDp in 1..6)
            assertTrue("keterangan ${paket.id} harus menjelaskan", paket.keterangan.length > 15)
        }
    }

    @Test
    fun pencarian_dan_bawaan_aman() {
        assertEquals(KatalogBingkai.BAWAAN, KatalogBingkai.bawaan.id)
        assertEquals("emas-klasik", KatalogBingkai.cari("emas-klasik").id)
        // Id tak dikenal tetap memberi bingkai sah, bukan null (layar tidak boleh kosong).
        assertEquals(KatalogBingkai.bawaan, KatalogBingkai.cari("tidak-ada"))
        // Id kosong (layar belum melaporkan apa pun) tetap jatuh ke paket bawaan.
        assertEquals(KatalogBingkai.bawaan, KatalogBingkai.untukTema(""))
        assertEquals(KatalogBingkai.bawaan, KatalogBingkai.untukTema("tema-antah"))
        assertEquals(4, KatalogBingkai.cepat.size)
    }

    @Test
    fun setiap_tema_punya_bingkai_padanan() {
        val tema = listOf(
            "soft-tactile", "emerald", "luxury", "minimal", "classic", "neon",
            "elegant", "ramadan", "isra", "maulid", "pesantren", "seminar", "wedding"
        )
        tema.forEach { id ->
            val paket = KatalogBingkai.untukTema(id)
            assertEquals("tema $id harus punya padanan", paket.id, KatalogBingkai.cari(paket.id).id)
            assertTrue("padanan $id harus berasal dari katalog", KatalogBingkai.semua.contains(paket))
        }
        // Tema cerah tidak boleh dipadankan ke paket gelap yang menyala (neon).
        assertEquals("minimal-putih", KatalogBingkai.untukTema("minimal").id)
    }

    @Test
    fun validasi_bingkai_buatan_menolak_yang_tidak_layak() {
        val kosong = BingkaiKustom.validasi("", "", "", 99, 99, "")
        assertFalse(kosong.sah)
        assertTrue("harus ada pesan untuk nama", kosong.galat.any { it.contains("Nama", true) })
        assertTrue("pesan warna harus memberi contoh", kosong.galat.any { it.contains("#FFC24B") })

        val namaPanjang = BingkaiKustom.validasi("A".repeat(30), "#FFC24B", TepiBingkai.GARIS, 12, 2, "")
        assertFalse("nama kepanjangan harus ditolak", namaPanjang.sah)

        val warnaSalah = BingkaiKustom.validasi("Bingkai Uji", "emas", TepiBingkai.GARIS, 12, 2, "")
        assertFalse("warna bukan hex harus ditolak", warnaSalah.sah)

        val sudutAneh = BingkaiKustom.validasi("Bingkai Uji", "#FFC24B", TepiBingkai.GARIS, 999, 99, "")
        assertFalse("sudut & tebal di luar batas harus ditolak", sudutAneh.sah)

        val sah = BingkaiKustom.validasi("Bingkai Uji", "#FFC24B", TepiBingkai.GANDA, 18, 3, "T")
        assertTrue("paket yang wajar harus diterima: ${sah.galat}", sah.sah)
    }

    @Test
    fun batas_jumlah_dan_unggahan_dijelaskan_dengan_bahasa_manusia() {
        assertEquals(12, BingkaiKustom.MAKS_BINGKAI)
        assertTrue(BingkaiKustom.masihBisaTambah(11))
        assertFalse(BingkaiKustom.masihBisaTambah(12))

        assertNull(BingkaiKustom.periksaUnggahan("bingkai.png", 1024L))
        assertNull(BingkaiKustom.periksaUnggahan("BINGKAI.JPG", 2_000_000L))

        val pdf = BingkaiKustom.periksaUnggahan("bingkai.pdf", 1024L)
        assertNotNull(pdf)
        assertTrue("pesan harus menyebut jenis gambar", pdf!!.contains("PNG", true))

        val besar = BingkaiKustom.periksaUnggahan("bingkai.png", 5L * 1024 * 1024)
        assertTrue("pesan harus menyebut batas 3 MB", besar!!.contains("3 MB"))

        val kosong = BingkaiKustom.periksaUnggahan("bingkai.png", 0L)
        assertNotNull("berkas kosong harus ditolak", kosong)
    }

    @Test
    fun nama_berkas_simpanan_aman_dan_unik() {
        assertEquals("kustom-1-0.png", BingkaiKustom.namaBerkasAman("kustom-1-0", "Foto Bingkai.PNG"))
        assertEquals("kustom-1-0.webp", BingkaiKustom.namaBerkasAman("kustom-1-0", "a.webp"))
        // Ekstensi aneh tidak boleh menyelip ke penyimpanan aplikasi.
        assertEquals("kustom-2-0.png", BingkaiKustom.namaBerkasAman("kustom-2-0", "jahil.php"))
        assertEquals("bingkai.png", BingkaiKustom.namaBerkasAman("", "x.png"))
        assertTrue(BingkaiKustom.idBaru(1_700_000_000_000, 0) != BingkaiKustom.idBaru(1_700_000_000_000, 1))
        assertTrue(BingkaiKustom.idBaru(1_700_000_000_000, 0).startsWith("kustom-"))
    }

    @Test
    fun pelat_nama_bolak_balik() {
        assertEquals("Ust. Ahmad\nPenceramah", BingkaiKustom.susunPelat(" Ust. Ahmad ", " Penceramah "))
        assertEquals("Ust. Ahmad", BingkaiKustom.susunPelat("Ust. Ahmad", "   "))
        // Nama kosong = kembali memakai data agenda layar.
        assertEquals("", BingkaiKustom.susunPelat("", "Penceramah"))
        assertEquals("" to null, BingkaiKustom.uraiPelat(""))
        assertEquals("" to null, BingkaiKustom.uraiPelat("  \n  "))
        assertEquals("Ust. Ahmad" to "Penceramah", BingkaiKustom.uraiPelat("Ust. Ahmad\nPenceramah"))
        assertEquals("Ust. Ahmad" to null, BingkaiKustom.uraiPelat("Ust. Ahmad"))
        // Nama & jabatan dipotong sesuai batas protokol remote.
        val panjang = BingkaiKustom.uraiPelat("N".repeat(80) + "\n" + "J".repeat(90))
        assertEquals(40, panjang.first.length)
        assertEquals(48, panjang.second!!.length)
    }
}
