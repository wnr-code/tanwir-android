package com.tanwir.majelisdisplay.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit test untuk hitungan voting & roda undian (dipakai permainan di layar). */
class GameMathTest {

    @Test
    fun vote_menambah_satu_suara_pada_pilihan() {
        assertEquals("3,6", VoteCodec.addVote("3,5", 1))
        assertEquals("1", VoteCodec.addVote("", 0))
        // Index baru otomatis mengisi nol di depannya.
        assertEquals("2,0,1", VoteCodec.addVote("2", 2))
    }

    @Test
    fun vote_mengabaikan_index_negatif() {
        assertEquals("3,5", VoteCodec.addVote("3,5", -1))
    }

    @Test
    fun vote_membaca_isian_kotor_dengan_aman() {
        assertEquals(emptyList<Int>(), VoteCodec.parse(""))
        // Isian tidak sah dibuang, bukan dianggap nol.
        assertEquals(listOf(2), VoteCodec.parse("2, x"))
        assertEquals(listOf(2, 0), VoteCodec.parse("2,-5"))
        assertEquals(2, VoteCodec.total("2,x,-5"))
        assertEquals(2, VoteCodec.totalFor("2,0,9", 2))
        // Daftar kosong disandikan sebagai teks kosong (bukan "[]").
        assertEquals("", VoteCodec.encode(emptyList()))
    }

    @Test
    fun vote_persentase_relatif_terhadap_total() {
        assertEquals(0.75f, VoteCodec.fraction("3,1", 0), 0.0001f)
        assertEquals(0.25f, VoteCodec.fraction("3,1", 1), 0.0001f)
        assertEquals(0f, VoteCodec.fraction("", 0), 0.0001f)
        assertEquals(0f, VoteCodec.fraction("0,0", 1), 0.0001f)
    }

    @Test
    fun roda_undian_menempatkan_penunjuk_di_tengah_segmen() {
        listOf(4, 6, 8, 12).forEach { jumlah ->
            (0 until jumlah).forEach { index ->
                val sudut = WheelMath.angleFor(index, jumlah)
                assertEquals(
                    "roda $jumlah segmen, indeks $index",
                    index,
                    WheelMath.indexAt(sudut, jumlah)
                )
            }
        }
    }

    @Test
    fun roda_undian_tahan_terhadap_sudut_aneh() {
        assertEquals(0, WheelMath.indexAt(0f, 0))
        assertTrue(WheelMath.indexAt(-725f, 4) in 0..3)
        assertTrue(WheelMath.indexAt(100000f, 6) in 0..5)
        assertEquals(WheelMath.indexAt(0f, 8), WheelMath.indexAt(720f, 8))
    }
}
