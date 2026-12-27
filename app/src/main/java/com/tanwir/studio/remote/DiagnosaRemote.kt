package com.tanwir.studio.remote

/**
 * Penyusun teks diagnosa remote (Iterasi 84) — satu sumber untuk tombol
 * **Salin** dan **Kirim laporan otomatis ke GitHub**.
 *
 * Kenapa dipisah & murni: laporan yang dikirim otomatis harus bisa diuji tanpa
 * HP, dan bentuknya harus sama setiap kali supaya laporan dari lapangan bisa
 * dibandingkan. Tidak ada istilah teknis mentah: setiap baris menjelaskan arah
 * data (HP operator ↔ layar) dan apa yang gagal.
 */
data class IsiDiagnosa(
    /** Versi aplikasi di HP operator, mis. "0.10.2". */
    val versi: String,
    val operator: String,
    val namaLayar: String,
    val alamat: String,
    val port: Int,
    /** Kalimat status yang sama dengan banner, mis. "siap dikendalikan". */
    val keadaan: String,
    val perintahTerakhir: String,
    val jawabanLayar: String,
    val dataSlide: String,
    /** Penanda sesi server layar; berganti = aplikasi layar dibuka ulang. */
    val sesiLayar: String = "",
    val sesiBerganti: Boolean = false,
    /** Ringkasan hitungan arah data dari [JejakSambungan.ringkasan]. */
    val hitungan: String = "",
    val jejak: List<String> = emptyList(),
    /** Catatan tambahan penulis laporan (opsional). */
    val catatanPengguna: String = ""
)

object DiagnosaRemote {

    /** Judul laporan singkat — dipakai relay/GitHub issue. */
    fun judul(d: IsiDiagnosa): String {
        val layar = d.namaLayar.ifBlank { "layar" }
        return "[Remote] $layar · ${d.keadaan}"
    }

    /**
     * Isi laporan. Urutan baris sengaja: identitas → keadaan → arah data →
     * jejak. Baris "Arah data" menjawab kebingungan paling sering: siapa
     * mengirim apa ke siapa.
     */
    fun teks(d: IsiDiagnosa): String = buildString {
        appendLine("Diagnosa remote Tanwir Studio ${d.versi}")
        appendLine("Operator: ${d.operator.ifBlank { "(belum diisi)" }}")
        appendLine("Layar: ${d.namaLayar.ifBlank { "(tanpa nama)" }}")
        appendLine("Alamat: ${d.alamat.ifBlank { "(kosong)" }}")
        appendLine("Port: ${d.port}")
        appendLine("Keadaan: ${d.keadaan}")
        if (d.sesiLayar.isNotBlank()) {
            appendLine(
                "Sesi layar: ${d.sesiLayar}" +
                    (if (d.sesiBerganti) " (BERGANTI — aplikasi layar dibuka ulang)" else "")
            )
        }
        appendLine("Perintah terakhir: ${d.perintahTerakhir.ifBlank { "(belum ada)" }}")
        appendLine("Jawaban layar: ${d.jawabanLayar.ifBlank { "menunggu" }}")
        appendLine("Data slide: ${d.dataSlide.ifBlank { "belum diterima" }}")
        if (d.hitungan.isNotBlank()) appendLine("Arah data: ${d.hitungan}")
        if (d.catatanPengguna.isNotBlank()) {
            appendLine("Catatan operator: ${d.catatanPengguna.trim()}")
        }
        appendLine("Jejak (→ perintah ke layar, ← data dari layar):")
        if (d.jejak.isEmpty()) {
            appendLine("- (kosong)")
        } else {
            d.jejak.forEach { appendLine("- $it") }
        }
    }

    /**
     * Kalimat bantuan yang ditampilkan di lembar diagnosa sesuai keadaan —
     * dipakai UI supaya operator tahu langkah berikutnya, bukan menebak.
     */
    fun saran(d: IsiDiagnosa): String = when {
        d.alamat.isBlank() -> "Isi alamat layar dulu (IP yang tampil di QR pairing layar)."
        d.keadaan.contains("kode pairing", ignoreCase = true) ->
            "Kode pairing salah: pindai QR di layar lagi, atau tekan \"Kode baru\" di layar lalu masukkan kodenya."
        d.keadaan.contains("belum tersambung", ignoreCase = true) ->
            "Kedua HP harus di Wi-Fi/hotspot yang sama dan port 57823 tidak diblokir jaringan."
        d.sesiBerganti ->
            "Aplikasi layar sempat dibuka ulang, jadi sambungan lama sudah tuli. Tekan Sambung ulang."
        d.jawabanLayar.contains("tidak dijawab", ignoreCase = true) ||
            d.jawabanLayar.contains("menunggu", ignoreCase = true) ->
            "Perintah sudah dikirim (lihat \"→\") tetapi layar belum menjawab. Pastikan aplikasi layar " +
                "masih terbuka dan tidak sedang memutar video besar, lalu tekan Sambung ulang."
        else -> "Kirim laporan ini bila ada tombol yang tidak bekerja — jejak di atas menunjukkan arah datanya."
    }
}
