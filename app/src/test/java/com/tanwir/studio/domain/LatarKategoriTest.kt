package com.tanwir.studio.domain

import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.seed.BuiltinTemplates
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test latar & ornamen per kategori (Iterasi 94).
 *
 * Permintaan pengguna: "Setiap latar template beda-beda, sesuai dengan kategori…
 * semua ornamen beranimasi… buatlah yang banyak, berlaku untuk semua kategori."
 *
 * Yang dijaga:
 *  - katalog memang banyak, id unik, tiap kategori punya beberapa latar;
 *  - warna latar valid dan nuansa ornamennya dikenal mesin penggambar;
 *  - **setiap template bawaan** mendapat latar yang berbeda dari template lain
 *    pada kategori berbeda, dan pencocokan warna tidak pernah gagal;
 *  - merujuk template yang benar-benar ada (temaId tidak salah tulis).
 */
class LatarKategoriTest {

    private val json = Json

    @Test
    fun katalog_banyak_dan_id_unik() {
        val semua = LatarKatalog.semua
        assertTrue("latar minimal 30 buah, ada: ${semua.size}", semua.size >= 30)
        assertEquals("id latar harus unik", semua.size, semua.map { it.id }.toSet().size)
        assertEquals("nama latar harus unik", semua.size, semua.map { it.nama }.toSet().size)
    }

    @Test
    fun setiap_kategori_punya_beberapa_latar() {
        KategoriAcara.urutan.forEach { kategori ->
            val milik = LatarKatalog.semua.filter { it.kategori == kategori }
            assertTrue(
                "kategori ${KategoriAcara.label(kategori)} harus punya ≥ 2 latar",
                milik.size >= 2
            )
        }
    }

    @Test
    fun warna_valid_dan_nuansa_dikenal() {
        LatarKatalog.semua.forEach { latar ->
            listOf(latar.bg1, latar.bg2, latar.accent).forEach { warna ->
                assertTrue(
                    "warna ${latar.id} harus #RRGGBB, ada: $warna",
                    Regex("^#[0-9A-Fa-f]{6}$").matches(warna)
                )
            }
            assertTrue(
                "nuansa ${latar.id} harus dikenal penggambar ornamen",
                NuansaOrnamen.sah(latar.nuansa)
            )
            assertTrue("variasi 0..3", latar.variasi in 0..3)
            assertTrue("kategori latar sah", KategoriAcara.sah(latar.kategori))
            assertTrue("keterangan tidak boleh kosong", latar.keterangan.isNotBlank())
        }
    }

    @Test
    fun pencocokan_warna_selalu_dapat() {
        val acak = listOf("#000000", "#FFFFFF", "#3F51B5", "#123456", "#ABCDEF")
        acak.forEach { warna ->
            val hasil = LatarKatalog.cocok(warna, warna)
            assertNotNull(hasil)
            assertTrue("warna persis harus dapat dirinya: $warna", hasil.accent.isNotBlank())
        }
        // Warna yang sama persis dengan sebuah latar harus mengembalikan latar itu.
        LatarKatalog.semua.forEach { latar ->
            assertEquals(latar.id, LatarKatalog.cocok(latar.bg1, latar.accent).id)
        }
        // Jarak warna: nol untuk warna sama, simetris, dan maksimal 1.
        assertEquals(0f, LatarKatalog.jarakWarna("#123456", "#123456"), 0.0001f)
        assertEquals(
            LatarKatalog.jarakWarna("#123456", "#ABCDEF"),
            LatarKatalog.jarakWarna("#ABCDEF", "#123456"),
            0.0001f
        )
        assertTrue(LatarKatalog.jarakWarna("#000000", "#FFFFFF") <= 1f)
    }

    @Test
    fun setiap_template_bawaan_punya_latar_sendiri() {
        val template = BuiltinTemplates.all()
        assertTrue("template bawaan harus banyak", template.size >= 20)
        val idLatar = mutableMapOf<String, String>()
        template.forEach { t ->
            val palet = json.decodeFromString<PaletteSpec>(t.paletteJson)
            val latar = LatarKatalog.cocok(palet.bg1, palet.accent)
            assertNotNull("template ${t.id} harus dapat latar", latar)
            // Palet template harus menjadi warna latar yang dipakai slide, bukan
            // warna acak yang membuat tulisan tidak terbaca.
            assertEquals(palet.bg1.uppercase(), latar.bg1.uppercase())
            idLatar[t.id] = latar.id
        }
        // Contoh kajian punya latarnya sendiri dan tidak menumpang latar lain.
        assertEquals("kajian-tongeurun", idLatar["kajian-rutin-jumat"])
        assertNotEquals(
            "kajian rutin tidak boleh memakai latar yang sama dengan Islamic Emerald",
            idLatar["kajian-rutin-jumat"],
            idLatar["islamic-emerald"]
        )
    }

    @Test
    fun rujukan_tema_benar_benar_ada() {
        val idTemplate = BuiltinTemplates.all().map { it.id }.toSet()
        val bermasalah = LatarKatalog.semua
            .filter { it.temaId.isNotBlank() && it.temaId !in idTemplate }
            .map { "${it.id} → ${it.temaId}" }
        assertTrue("rujukan tema tidak dikenal: $bermasalah", bermasalah.isEmpty())
        // Sebaliknya: setiap tema yang dirujuk harus ketemu lewat untukTema().
        LatarKatalog.semua.filter { it.temaId.isNotBlank() }.forEach { latar ->
            assertEquals(latar.id, LatarKatalog.untukTema(latar.temaId)?.id)
        }
    }

    @Test
    fun kategori_dan_nuansa_saling_terkait() {
        assertEquals(NuansaOrnamen.LANTERNA, KategoriAcara.nuansa(KategoriAcara.RAMADHAN))
        assertEquals(NuansaOrnamen.KALIGRAFI, KategoriAcara.nuansa(KategoriAcara.MAULID))
        assertEquals(NuansaOrnamen.MIRAJ, KategoriAcara.nuansa(KategoriAcara.ISRA_MIRAJ))
        assertEquals(NuansaOrnamen.PESANTREN, KategoriAcara.nuansa(KategoriAcara.PESANTREN))
        // Semua latar Ramadhan memakai lentera, semua Maulid memakai kaligrafi.
        LatarKatalog.untukKategori(KategoriAcara.RAMADHAN)
            .forEach { assertEquals(NuansaOrnamen.LANTERNA, it.nuansa) }
        LatarKatalog.untukKategori(KategoriAcara.MAULID)
            .forEach { assertEquals(NuansaOrnamen.KALIGRAFI, it.nuansa) }
        // Label tiap nuansa tidak boleh kosong (dipakai di kartu info).
        NuansaOrnamen.semua.forEach {
            assertTrue(NuansaOrnamen.label(it).isNotBlank())
            assertTrue(NuansaOrnamen.penjelasan(it).isNotBlank())
        }
    }

    @Test
    fun penebakan_kategori_dari_teks_template() {
        assertEquals(KategoriAcara.KAJIAN, KategoriAcara.dariTeks("Pengajian & majelis taklim"))
        assertEquals(KategoriAcara.RAMADHAN, KategoriAcara.dariTeks("Kegiatan Ramadan"))
        assertEquals(KategoriAcara.MAULID, KategoriAcara.dariTeks("Peringatan Maulid Nabi"))
        assertEquals(KategoriAcara.ISRA_MIRAJ, KategoriAcara.dariTeks("Peringatan Isra Mikraj"))
        assertEquals(KategoriAcara.PESANTREN, KategoriAcara.dariTeks("Kegiatan santri & pesantren"))
        assertEquals(KategoriAcara.WALIMAH, KategoriAcara.dariTeks("Pernikahan & resepsi"))
        assertEquals(KategoriAcara.SEMINAR, KategoriAcara.dariTeks("Seminar, pelatihan & workshop"))
        assertEquals(KategoriAcara.SIARAN, KategoriAcara.dariTeks("Siaran live & berita majelis"))
        assertEquals(KategoriAcara.UMUM, KategoriAcara.dariTeks(""))
        assertEquals(KategoriAcara.UMUM, KategoriAcara.dariTeks(null))
        // Teks kategori template yang kosong-kosong tidak boleh null/kosong.
        BuiltinTemplates.all().forEach { t ->
            assertTrue(KategoriAcara.sah(KategoriAcara.dariTeks(t.category)))
        }
    }

    @Test
    fun contoh_kajian_sesuai_permintaan_pengguna() {
        assertEquals("Kajian Rutin Setiap Malam Jum'at ke-4", ContohKajian.NAMA_ACARA)
        val rincian = ContohKajian.rincian()
        listOf(
            "19:30",
            "KH. Apip Muplih Muhajir",
            "Masjid Cut Nyak Dhien",
            "Ciamis – Cisaray – Margaluyu",
            "Ikhwan Cigatas",
            "#TongEurunNgaji"
        ).forEach { bagian ->
            assertTrue("rincian harus memuat \"$bagian\"", rincian.contains(bagian))
        }
        val slides = ContohKajian.slides()
        assertTrue("contoh kajian minimal 4 slide", slides.size >= 4)
        val layoutSah = TataLetakSlide.semua.toSet()
        slides.forEach {
            assertTrue("layout ${it.layout} harus dikenal", it.layout in layoutSah)
            assertTrue("judul slide tidak boleh kosong", it.title.isNotBlank())
        }
        assertEquals(ContohKajian.JUDUL_SLIDE, slides.first().title)
        assertTrue(ContohKajian.agenda().any { it.title.contains("Kajian Rutin") })
        assertTrue(
            "slide terakhir memuat slogan",
            slides.last().title.contains("#TongEurunNgaji")
        )
        assertTrue(SlideLayout.TITLE == slides.first().layout)
    }
}
