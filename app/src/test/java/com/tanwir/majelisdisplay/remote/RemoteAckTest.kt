package com.tanwir.majelisdisplay.remote

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test bukti terima perintah remote (isu #12: "semua tombol remote tidak
 * berpungsi / seperti data palsu").
 *
 * Yang diuji: nomor urut perintah bertahan saat dikirim (JSON), layar
 * mengembalikan nomor yang sama, dan [AckTracker] mencatat jawaban itu sebagai
 * bukti — termasuk saat layar tidak menjawab sama sekali.
 */
class RemoteAckTest {

    @Test
    fun nomor_urut_perintah_selamat_lewat_json() {
        val perintah = RemoteCommand(cmd = RemoteCommands.NEXT, seq = 7, who = "Operator")
        val teks = RemoteJson.encodeToString(perintah)
        val lagi = RemoteJson.decodeFromString<RemoteCommand>(teks)
        assertEquals(RemoteCommands.NEXT, lagi.cmd)
        assertEquals(7, lagi.seq)
    }

    @Test
    fun jawaban_layar_membawa_nomor_urut_dan_nama_perintah() {
        val state = RemoteState(seq = 7, lastCmd = RemoteCommands.NEXT, lastWho = "Operator")
        val lagi = RemoteJson.decodeFromString<RemoteState>(RemoteJson.encodeToString(state))
        assertEquals(7, lagi.seq)
        assertEquals(RemoteCommands.NEXT, lagi.lastCmd)
        assertEquals("Operator", lagi.lastWho)
    }

    @Test
    fun tracker_mencatat_bukti_terima_dan_waktu_jawab() {
        val tracker = AckTracker()
        val nomor = tracker.berikut(RemoteCommands.NEXT, sekarang = 1_000L)
        assertEquals(1, nomor)
        assertFalse("belum dijawab, tidak boleh hilang", tracker.periksa(1_500L))
        assertTrue("jawaban layar harus tercatat", tracker.jawab(nomor, sekarang = 1_042L))
        assertEquals(42L, tracker.jawabMs)
        assertFalse("sudah dijawab, tidak boleh hilang", tracker.periksa(9_000L))
    }

    @Test
    fun tracker_menandai_hilang_bila_layar_diam() {
        val tracker = AckTracker(jedaHilangMs = 2_500L)
        tracker.berikut(RemoteCommands.BLACK, sekarang = 10_000L)
        assertFalse("batas waktu belum lewat", tracker.periksa(11_000L))
        assertTrue("harus ditandai hilang setelah 2,5 detik", tracker.periksa(12_600L))
        // Sekali ditandai, tidak berulang-ulang.
        assertFalse(tracker.periksa(20_000L))
    }

    @Test
    fun perintah_beruntun_dikonfirmasi_sekaligus() {
        val tracker = AckTracker()
        tracker.berikut(RemoteCommands.NEXT, sekarang = 0L)
        tracker.berikut(RemoteCommands.NEXT, sekarang = 100L)
        val ketiga = tracker.berikut(RemoteCommands.BLACK, sekarang = 200L)
        assertEquals(3, ketiga)
        assertTrue(tracker.jawab(ketiga, sekarang = 260L))
        assertEquals("semua perintah ≤ nomor jawaban dianggap sampai", 0, tracker.tertunda)
        assertEquals(60L, tracker.jawabMs)
    }

    @Test
    fun jawaban_tanpa_nomor_diabaikan_dan_nomor_dari_operator_lain_tetap_mengonfirmasi() {
        val tracker = AckTracker()
        tracker.berikut(RemoteCommands.NEXT, sekarang = 0L)
        // Nomor 0 = layar belum menjalankan perintah apa pun: bukan bukti.
        assertFalse("jawaban tanpa nomor tidak boleh dianggap bukti", tracker.jawab(0, 10L))
        // Nomor urut layar dipakai bersama semua operator. Bila operator lain
        // mengirim perintah lebih dulu, perintah kita yang lebih lama sudah pasti
        // diproses layar — jadi tetap dianggap terkonfirmasi.
        assertTrue("nomor lebih tinggi mengonfirmasi perintah kita", tracker.jawab(99, 20L))
        assertEquals(0, tracker.tertunda)
    }

    @Test
    fun label_perintah_dalam_bahasa_indonesia() {
        assertEquals("Slide berikutnya", RemoteLabels.nama(RemoteCommands.NEXT))
        assertEquals("Daya tayangan", RemoteLabels.nama(RemoteCommands.BLACK))
        assertEquals("Volume disetel", RemoteLabels.nama(RemoteCommands.VOLUME_SET))
        // Perintah tak dikenal tetap ditampilkan apa adanya, bukan kosong.
        assertEquals("perintah_baru", RemoteLabels.nama("perintah_baru"))
    }
}
