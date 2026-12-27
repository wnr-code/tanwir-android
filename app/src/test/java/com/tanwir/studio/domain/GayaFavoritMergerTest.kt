package com.tanwir.studio.domain

import com.tanwir.studio.data.local.entity.RunningTextPosition
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM untuk penggabung gaya favorit (Iterasi 63).
 *
 * Yang dijaga: impor/salin gaya tidak boleh membuat daftar penuh duplikat,
 * tidak boleh melewati batas 12 gaya per acara, dan tidak boleh menyimpan
 * nilai aneh dari berkas kiriman orang lain.
 */
class GayaFavoritMergerTest {

    private fun gaya(
        nama: String,
        id: Long = 0,
        eventId: Long = 1,
        latar: String = "#000000",
        teks: String = "#FFC24B",
        opasitas: Int = 92,
        kecepatan: Int = 2,
        ukuran: Int = 22,
        posisi: String = RunningTextPosition.BOTTOM,
        jeda: Int = 3
    ) = RunningTextPresetEntity(
        id = id,
        eventId = eventId,
        name = nama,
        bgColor = latar,
        textColor = teks,
        opacityPercent = opasitas,
        speedLevel = kecepatan,
        textSizeSp = ukuran,
        position = posisi,
        gapSeconds = jeda
    )

    @Test
    fun gaya_baru_masuk_dengan_event_tujuan_dan_id_nol() {
        val hasil = GayaFavoritMerger.gabung(
            yangAda = emptyList(),
            masuk = listOf(gaya("Kajian Jumat", eventId = 99)),
            eventId = 7
        )
        assertEquals(1, hasil.jumlahTersimpan)
        assertEquals(7L, hasil.tersimpan.first().eventId)
        assertEquals(0L, hasil.tersimpan.first().id)
    }

    @Test
    fun nama_sama_memperbarui_gaya_lama_bukan_menambah_duplikat() {
        val lama = listOf(gaya("Kajian Jumat", id = 5, latar = "#000000"))
        val hasil = GayaFavoritMerger.gabung(
            yangAda = lama,
            masuk = listOf(gaya("kajian jumat", latar = "#0B1D3A", ukuran = 28)),
            eventId = 1
        )
        assertEquals(1, hasil.diperbarui)
        assertEquals(1, hasil.jumlahTersimpan)
        val terbaru = hasil.tersimpan.first()
        assertEquals(5L, terbaru.id) // id lama dipertahankan = tidak ada baris ganda
        assertEquals("#0B1D3A", terbaru.bgColor)
        assertEquals(28, terbaru.textSizeSp)
        assertEquals("Kajian Jumat", terbaru.name) // nama lama (huruf besar) dipertahankan
    }

    @Test
    fun batas_dua_belas_gaya_per_acara_dihormati() {
        val lama = (1..GayaFavoritMerger.BATAS_PER_ACARA).map { gaya("Gaya $it", id = it.toLong()) }
        val hasil = GayaFavoritMerger.gabung(
            yangAda = lama,
            masuk = listOf(gaya("Gaya baru 1"), gaya("Gaya baru 2")),
            eventId = 1
        )
        assertEquals(0, hasil.jumlahTersimpan)
        assertEquals(2, hasil.ditolakKarenaBatas)
    }

    @Test
    fun memperbarui_gaya_lama_tetap_boleh_saat_daftar_sudah_penuh() {
        val lama = (1..GayaFavoritMerger.BATAS_PER_ACARA).map { gaya("Gaya $it", id = it.toLong()) }
        val hasil = GayaFavoritMerger.gabung(
            yangAda = lama,
            masuk = listOf(gaya("Gaya 3", ukuran = 30)),
            eventId = 1
        )
        assertEquals(1, hasil.diperbarui)
        assertEquals(0, hasil.ditolakKarenaBatas)
    }

    @Test
    fun nama_kosong_dilewati() {
        val hasil = GayaFavoritMerger.gabung(
            yangAda = emptyList(),
            masuk = listOf(gaya("   "), gaya("")),
            eventId = 1
        )
        assertEquals(0, hasil.jumlahTersimpan)
        assertEquals(2, hasil.dilewatiTanpaNama)
    }

    @Test
    fun nilai_berbahaya_dari_berkas_luar_dibersihkan() {
        val hasil = GayaFavoritMerger.gabung(
            yangAda = emptyList(),
            masuk = listOf(
                gaya(
                    "Gaya asing",
                    latar = "merah",
                    teks = "#12345",
                    opasitas = 5,
                    kecepatan = 99,
                    ukuran = 200,
                    posisi = "TENGAH",
                    jeda = 60
                )
            ),
            eventId = 1
        )
        val bersih = hasil.tersimpan.first()
        assertEquals("#000000", bersih.bgColor)
        assertEquals("#FFC24B", bersih.textColor)
        assertEquals(30, bersih.opacityPercent)
        assertEquals(5, bersih.speedLevel)
        assertEquals(40, bersih.textSizeSp)
        assertEquals(RunningTextPosition.BOTTOM, bersih.position)
        assertEquals(10, bersih.gapSeconds)
    }

    @Test
    fun nama_dipotong_dua_puluh_delapan_huruf() {
        val panjang = "Nama gaya yang sangat panjang sekali melebihi batas wajar"
        val hasil = GayaFavoritMerger.gabung(
            yangAda = emptyList(),
            masuk = listOf(gaya(panjang)),
            eventId = 1
        )
        assertEquals(28, hasil.tersimpan.first().name.length)
    }

    @Test
    fun warna_hex_sah_dibakukan_ke_huruf_besar() {
        val hasil = GayaFavoritMerger.gabung(
            yangAda = emptyList(),
            masuk = listOf(gaya("Huruf kecil", latar = "#0b1d3a")),
            eventId = 1
        )
        assertEquals("#0B1D3A", hasil.tersimpan.first().bgColor)
        assertTrue(hasil.tersimpan.first().bgColor.startsWith("#"))
    }
}
