package com.tanwir.studio.domain

import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.local.entity.SlideMedia
import com.tanwir.studio.data.local.entity.SlideTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test kategori Editor Slide (Iterasi 91).
 *
 * Yang dijaga:
 *  - setiap tata letak punya kelompok, label, dan penjelasan (tidak ada yang
 *    "hilang" dari editor seperti sebelum Iterasi 91: 6 dari 13 tata letak tidak
 *    bisa dipilih kembali),
 *  - kelompok tidak tumpang tindih,
 *  - ringkasan & daftar kelengkapan menunjuk ke tab tempat memperbaikinya,
 *  - slide biasa yang sudah terisi tidak dituduh kurang.
 */
class EditorSlideTest {

    private fun slide(
        layout: String = SlideLayout.TEXT,
        ubah: SlideEntity.() -> SlideEntity = { this }
    ): SlideEntity = SlideEntity(eventId = 1L, layout = layout).ubah()

    @Test
    fun semua_tata_letak_punya_kelompok_label_dan_penjelasan() {
        val diBasisData = listOf(
            SlideLayout.TITLE, SlideLayout.TEXT, SlideLayout.ARABIC, SlideLayout.QUOTE,
            SlideLayout.IMAGE, SlideLayout.OBJECT, SlideLayout.BROADCAST, SlideLayout.QR,
            SlideLayout.COUNTDOWN, SlideLayout.SCOREBOARD, SlideLayout.QUIZ,
            SlideLayout.WHEEL, SlideLayout.VOTE
        )
        assertEquals(
            "semua tata letak harus ada di kelompok editor",
            diBasisData.toSet(),
            TataLetakSlide.semua.toSet()
        )
        assertEquals("tidak boleh ada tata letak ganda", diBasisData.size, TataLetakSlide.semua.size)
        diBasisData.forEach { layout ->
            assertTrue("label $layout", TataLetakSlide.label(layout).isNotBlank())
            assertTrue("penjelasan $layout", TataLetakSlide.penjelasan(layout).isNotBlank())
            assertTrue("kelompok $layout", TataLetakSlide.kelompokDari(layout) != "Lainnya")
        }
        // Label harus benar-benar berbeda, bukan semua jatuh ke nilai bawaan.
        val label = diBasisData.map { TataLetakSlide.label(it) }
        assertEquals("label tiap tata letak berbeda", label.size, label.toSet().size)
    }

    @Test
    fun kelompok_tidak_tumpang_tindih() {
        val semua = TataLetakSlide.kelompok.flatMap { it.isi }
        assertEquals("tidak ada tata letak di dua kelompok", semua.size, semua.toSet().size)
        TataLetakSlide.kelompok.forEach { kelompok ->
            assertTrue(kelompok.nama.isNotBlank())
            assertTrue("alasan kelompok ${kelompok.nama}", kelompok.alasan.isNotBlank())
            assertTrue(kelompok.isi.isNotEmpty())
        }
    }

    @Test
    fun penanda_khusus_tepat() {
        assertTrue(TataLetakSlide.interaktif(SlideLayout.QUIZ))
        assertTrue(TataLetakSlide.interaktif(SlideLayout.WHEEL))
        assertTrue(TataLetakSlide.interaktif(SlideLayout.VOTE))
        assertFalse(TataLetakSlide.interaktif(SlideLayout.TITLE))
        assertFalse(TataLetakSlide.interaktif(SlideLayout.IMAGE))

        assertTrue(TataLetakSlide.memakaiGambar(SlideLayout.IMAGE))
        assertFalse(TataLetakSlide.memakaiGambar(SlideLayout.BROADCAST))

        // Objek bebas diatur di editor objek, bukan di tab Isi.
        assertFalse(TataLetakSlide.punyaIsianTeks(SlideLayout.OBJECT))
        assertTrue(TataLetakSlide.punyaIsianTeks(SlideLayout.TITLE))
    }

    @Test
    fun kategori_editor_berurutan_dan_punya_keterangan() {
        assertEquals(4, KategoriEditor.urutan.size)
        assertEquals(
            listOf("Isi", "Tampilan", "Media", "Tayang"),
            KategoriEditor.urutan.map { KategoriEditor.label(it) }
        )
        KategoriEditor.urutan.forEach { kategori ->
            assertTrue(KategoriEditor.sah(kategori))
            assertTrue("penjelasan $kategori", KategoriEditor.penjelasan(kategori).isNotBlank())
        }
        assertFalse(KategoriEditor.sah("HAPUS_SEMUA"))
        assertEquals(KategoriEditor.ISI, KategoriEditor.awal(SlideLayout.IMAGE))
    }

    @Test
    fun ringkasan_menyebut_hal_yang_penting() {
        val s = slide(SlideLayout.ARABIC) {
            copy(
                arabic = "بِسْمِ اللَّهِ",
                translation = "Dengan nama Allah",
                sceneLabel = "Pembuka",
                mediaType = SlideMedia.NONE,
                transition = SlideTransition.SLIDE,
                durationSeconds = 25,
                fontScale = 1.5f
            )
        }
        val baris = RingkasanSlide.baris(s).associate { it.label to it.nilai }
        assertTrue(baris.getValue("Tata letak").startsWith("Arab + Latin"))
        assertTrue(baris.getValue("Tata letak").contains("Teks & kutipan"))
        assertEquals("Geser", baris.getValue("Animasi masuk"))
        assertEquals("25 detik", baris.getValue("Durasi tayang"))
        assertEquals("1.5×", baris.getValue("Ukuran huruf"))
        assertEquals("Pembuka", baris.getValue("Scene"))
        assertEquals("tidak ada", baris.getValue("Materi"))
        // Slide Arab tidak butuh gambar → tidak ditandai kurang.
        assertTrue(RingkasanSlide.baris(s).first { it.label == "Gambar" }.lengkap)
        assertTrue(RingkasanSlide.baris(s).first { it.label == "Materi" }.lengkap)
    }

    @Test
    fun belum_lengkap_menunjuk_tab_tempat_memperbaiki() {
        val gambar = RingkasanSlide.belumLengkap(slide(SlideLayout.IMAGE))
        assertTrue("slide gambar tanpa gambar harus ditandai", gambar.isNotEmpty())
        assertTrue(gambar.first().contains("tab Media"))

        val judul = RingkasanSlide.belumLengkap(slide(SlideLayout.TITLE))
        assertTrue(judul.first().contains("tab Isi"))

        val qr = RingkasanSlide.belumLengkap(slide(SlideLayout.QR))
        assertTrue(qr.first().contains("QR"))

        val hitung = RingkasanSlide.belumLengkap(slide(SlideLayout.COUNTDOWN))
        assertTrue(hitung.first().lowercase().contains("target"))

        // Kuis: pilihan ada tetapi jawaban benar belum ditentukan.
        val kuis = RingkasanSlide.belumLengkap(slide(SlideLayout.QUIZ) { copy(body = "A\nB\nC") })
        assertTrue(kuis.any { it.contains("Jawaban benar") })

        // Slide teks yang sudah terisi → lengkap.
        val selesai = slide(SlideLayout.TEXT) { copy(body = "Susunan acara sudah siap.") }
        assertTrue(RingkasanSlide.belumLengkap(selesai).isEmpty())
        assertTrue(RingkasanSlide.lengkap(selesai))

        // Jenis materi siaran tetapi tautannya kosong → ditandai.
        val siaran = slide(SlideLayout.TEXT) {
            copy(body = "Nobar", mediaType = SlideMedia.STREAM, mediaPath = "")
        }
        assertTrue(RingkasanSlide.belumLengkap(siaran).any { it.contains("tab Media") })
    }

    @Test
    fun label_transisi_dan_media_bahasa_manusia() {
        assertEquals("Lebur", RingkasanSlide.labelTransisi(SlideTransition.FADE))
        assertEquals("Tanpa animasi", RingkasanSlide.labelTransisi(SlideTransition.NONE))
        assertEquals("Tidak ada", RingkasanSlide.labelMedia(SlideMedia.NONE))
        assertEquals("Siaran dari tautan", RingkasanSlide.labelMedia(SlideMedia.STREAM))
        assertEquals("Video", RingkasanSlide.labelMedia(SlideMedia.VIDEO))
    }
}
