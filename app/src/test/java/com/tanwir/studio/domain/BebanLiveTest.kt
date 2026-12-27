package com.tanwir.studio.domain

import com.tanwir.studio.remote.RemoteCommand
import com.tanwir.studio.remote.RemoteCommands
import com.tanwir.studio.remote.RemoteJson
import com.tanwir.studio.remote.RemoteSlide
import com.tanwir.studio.remote.RemoteState
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Uji beban "live" tanpa emulator (Iterasi 81).
 *
 * Tujuan: membuktikan bahwa jalur yang dipakai **saat acara berlangsung** —
 * perintah remote masuk, layar melaporkan keadaan, operator mengganti bingkai
 * dan pelat nama — tetap jauh di bawah anggaran waktu, sehingga tidak ada
 * delay yang terasa di TV. Angka hasil ukur dicetak ke stdout dan ditulis ke
 * `build/laporan-beban.txt`, lalu dibaca oleh langkah CI "Angka uji beban live".
 *
 * Ambang sengaja longgar (p95 ≤ 2 ms) supaya tidak merah hanya karena runner CI
 * sedang ramai; angka sebenarnya biasanya puluhan mikrodetik.
 */
class BebanLiveTest {

    private data class Hasil(
        val nama: String,
        val ulang: Int,
        val totalNs: Long,
        val p50Ns: Long,
        val p95Ns: Long,
        val maxNs: Long
    ) {
        /** Perkiraan operasi/detik dari waktu total (bukan dari satu sampel). */
        val opsPerDetik: Long = if (totalNs <= 0) 0 else (ulang.toDouble() * 1_000_000_000.0 / totalNs).toLong()
        private fun ns(nilai: Long): String = nilai.toString().padStart(7)
        fun baris(): String =
            nama.padEnd(30) + " ulang=${ulang.toString().padStart(6)}" +
                " p50=${ns(p50Ns)}ns" +
                " p95=${ns(p95Ns)}ns" +
                " maks=${ns(maxNs)}ns" +
                " ≈${opsPerDetik.toString().padStart(9)} operasi/detik"
    }

    private fun ukur(nama: String, ulang: Int, blok: (Int) -> Unit): Hasil {
        // Pemanasan: JVM baru mencapai kecepatan penuh setelah beberapa ribu operasi.
        repeat(2000) { blok(it) }
        val sampel = LongArray(ulang)
        val totalMulai = System.nanoTime()
        for (i in 0 until ulang) {
            val mulai = System.nanoTime()
            blok(i)
            sampel[i] = System.nanoTime() - mulai
        }
        val totalNs = System.nanoTime() - totalMulai
        sampel.sort()
        return Hasil(
            nama = nama,
            ulang = ulang,
            totalNs = totalNs,
            p50Ns = sampel[ulang / 2],
            p95Ns = sampel[(ulang * 95) / 100],
            maxNs = sampel[ulang - 1]
        )
    }

    @Test
    fun angka_beban_live_di_bawah_anggaran() {
        val slide = RemoteSlide(id = 1, index = 0, title = "Pembukaan", layout = "TITLE", accent = "#FFC24B")
        val state = RemoteState(
            index = 0,
            total = 24,
            title = "Pembukaan",
            layout = "TITLE",
            slides = List(24) { slide.copy(id = it.toLong(), index = it) },
            frame = "emas-klasik",
            plateName = "Ust. Ahmad",
            plateRole = "Penceramah",
            sponsor = "Toko Berkah Jaya",
            cameraCorner = 2,
            cameraSize = "M",
            volume = 70,
            auth = "",
            seq = 1234,
            lastCmd = RemoteCommands.NEXT,
            operators = 2
        )

        val perintah = ukur("Perintah remote (JSON bolak-balik)", 20_000) { i ->
            val cmd = RemoteCommand(
                cmd = RemoteCommands.NEXT,
                value = i % 3,
                text = if (i % 5 == 0) "Ust. Ahmad\nPenceramah" else "",
                who = "Operator",
                seq = i
            )
            val teks = RemoteJson.encodeToString(cmd)
            val lagi = RemoteJson.decodeFromString<RemoteCommand>(teks)
            check(lagi.seq == i)
        }

        val laporan = ukur("Laporan keadaan layar", 5_000) { i ->
            val teks = RemoteJson.encodeToString(state.copy(seq = i))
            val lagi = RemoteJson.decodeFromString<RemoteState>(teks)
            check(lagi.slides.size == 24)
        }

        val bingkai = ukur("Ganti bingkai siaran", 50_000) { i ->
            val paket = KatalogBingkai.cepat[i % KatalogBingkai.cepat.size]
            val dipakai = KatalogBingkai.cari(paket.id) ?: KatalogBingkai.bawaan
            check(dipakai.id == paket.id)
            check(KatalogBingkai.untukTema(dipakai.id).id.isNotBlank())
        }

        val pelat = ukur("Pelat nama (ketik operator)", 50_000) { i ->
            val teks = BingkaiKustom.susunPelat("Nama Penceramah $i", "Penceramah")
            val (nama, jabatan) = BingkaiKustom.uraiPelat(teks)
            check(nama.startsWith("Nama Penceramah") && jabatan == "Penceramah")
        }

        val unggahan = ukur("Validasi unggahan bingkai", 20_000) { i ->
            val hasil = BingkaiKustom.validasi(
                "Bingkai $i", "#FFC24B", TepiBingkai.GANDA, 18, 3, "LIVE"
            )
            check(hasil.sah)
            check(BingkaiKustom.periksaUnggahan("bingkai$i.png", 900_000L) == null)
        }

        val semua = listOf(perintah, laporan, bingkai, pelat, unggahan)
        val laporanTeks = buildString {
            appendLine("ANGKA UJI BEBAN LIVE (Iterasi 81) — tanpa emulator, jalur data saat acara")
            semua.forEach { appendLine(it.baris()) }
            appendLine("Ambang: p95 tiap jalur ≤ 2.000.000 ns (2 ms) agar tidak terasa di TV.")
        }
        print(laporanTeks)

        val berkas = File("build/laporan-beban.txt")
        berkas.parentFile?.mkdirs()
        berkas.writeText(laporanTeks)

        semua.forEach { hasil ->
            assertTrue(
                "${hasil.nama}: p95 ${hasil.p95Ns}ns melebihi anggaran 2 ms",
                hasil.p95Ns <= 2_000_000
            )
        }
        // 30 perintah/detik (tekanan tombol tercepat manusia) harus sisa banyak.
        assertTrue("harus mampu ribuan perintah/detik", perintah.opsPerDetik > 500)
    }
}
