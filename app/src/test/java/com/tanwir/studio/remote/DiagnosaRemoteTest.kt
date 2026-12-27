package com.tanwir.studio.remote

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji penyusun laporan diagnosa remote (Iterasi 84).
 *
 * Laporan ini dikirim otomatis ke jalur laporan (GitHub lewat relay), jadi
 * bentuknya harus tetap: arah data, sesi layar, dan jejak ikut terbawa —
 * supaya masalah di lapangan bisa ditelusuri tanpa menebak.
 */
class DiagnosaRemoteTest {

    private fun isi(
        keadaan: String = "siap dikendalikan",
        alamat: String = "10.210.107.188",
        jawaban: String = "menunggu",
        sesi: String = "7f3a",
        sesiBerganti: Boolean = false,
        hitungan: String = "perintah terkirim 3 · dijawab 1 · data dari layar 40",
        jejak: List<String> = listOf("→ Putar otomatis", "← keadaan #0 · slide 1/5 (×12)")
    ) = IsiDiagnosa(
        versi = "0.10.2",
        operator = "AEP",
        namaLayar = "AEP",
        alamat = alamat,
        port = 57823,
        keadaan = keadaan,
        perintahTerakhir = "Putar otomatis",
        jawabanLayar = jawaban,
        dataSlide = "slide 1 dari 5",
        sesiLayar = sesi,
        sesiBerganti = sesiBerganti,
        hitungan = hitungan,
        jejak = jejak
    )

    @Test
    fun laporan_memuat_identitas_keadaan_dan_arah_data() {
        val teks = DiagnosaRemote.teks(isi())
        assertTrue(teks.contains("Diagnosa remote Tanwir Studio 0.10.2"))
        assertTrue(teks.contains("Operator: AEP"))
        assertTrue(teks.contains("Layar: AEP"))
        assertTrue(teks.contains("Alamat: 10.210.107.188"))
        assertTrue(teks.contains("Port: 57823"))
        assertTrue(teks.contains("Keadaan: siap dikendalikan"))
        assertTrue(teks.contains("Arah data: perintah terkirim 3"))
        assertTrue(teks.contains("→ perintah ke layar"))
    }

    @Test
    fun jejak_ditulis_satu_per_baris_dengan_arahnya() {
        val teks = DiagnosaRemote.teks(isi())
        assertTrue(teks.contains("- → Putar otomatis"))
        assertTrue(teks.contains("- ← keadaan #0 · slide 1/5 (×12)"))
    }

    @Test
    fun sesi_layar_ditandai_bila_berganti() {
        val teks = DiagnosaRemote.teks(isi(sesiBerganti = true))
        assertTrue(teks.contains("Sesi layar: 7f3a (BERGANTI"))
    }

    @Test
    fun laporan_tetap_utuh_saat_jejak_masih_kosong() {
        val teks = DiagnosaRemote.teks(isi(jejak = emptyList(), hitungan = ""))
        assertTrue(teks.contains("- (kosong)"))
        assertTrue(teks.contains("Jejak (→ perintah ke layar, ← data dari layar)"))
    }

    @Test
    fun judul_menyebut_layar_dan_keadaan() {
        assertTrue(DiagnosaRemote.judul(isi()).equals("[Remote] AEP · siap dikendalikan"))
    }

    @Test
    fun saran_menunjuk_langkah_berikutnya_bukan_istilah_teknis() {
        assertTrue(DiagnosaRemote.saran(isi(alamat = "")).contains("alamat layar"))
        assertTrue(
            DiagnosaRemote.saran(isi(keadaan = "kode pairing salah")).contains("Kode pairing salah")
        )
        assertTrue(
            DiagnosaRemote.saran(isi(sesiBerganti = true)).contains("Sambung ulang")
        )
        assertTrue(
            DiagnosaRemote.saran(isi(jawaban = "menunggu")).contains("sudah dikirim")
        )
        assertTrue(
            DiagnosaRemote.saran(isi(keadaan = "belum tersambung")).contains("57823")
        )
    }
}
