package com.tanwir.studio.remote

/**
 * Papan status sambungan remote (Iterasi 83).
 *
 * Keluhan lapangan: "di remote tertulis siap dikendalikan, layar menjawab — tetapi
 * tombol tidak berpengaruh sama sekali". Penyebabnya bukan cuma bug sambungan,
 * tetapi juga **banner yang berbohong**: status "siap" dihitung dari data yang
 * mungkin sudah lama (mis. dari sambungan sebelumnya), jadi operator tidak tahu
 * tombolnya tidak akan sampai.
 *
 * Semua aturan di berkas ini murni Kotlin (tanpa Android) supaya bisa diuji JVM:
 * satu fungsi [PapanSambungan.pesan] menentukan warna + kalimat yang tampil,
 * dan UI tidak boleh menghitung sendiri.
 */
object TingkatSambungan {
    /** Hijau: tombol akan sampai ke layar. */
    const val AMAN = "AMAN"

    /** Kuning: masih proses, tunggu sebentar. */
    const val TUNGGU = "TUNGGU"

    /** Merah: tombol tidak akan sampai; ada langkah yang harus dilakukan. */
    const val MASALAH = "MASALAH"
}

/** Satu kalimat status + tingkatnya. */
data class PesanSambungan(val tingkat: String, val teks: String) {
    val aman: Boolean get() = tingkat == TingkatSambungan.AMAN
    val masalah: Boolean get() = tingkat == TingkatSambungan.MASALAH
}

/** Potret keadaan satu sambungan layar (diisi dari `LayarSession`). */
data class KeadaanSambungan(
    val host: String = "",
    val status: String = "disconnected",
    val kodeSalah: Boolean = false,
    val terhubung: Boolean = false,
    val siap: Boolean = false,
    val segar: Boolean = false,
    val ackHilang: Boolean = false,
    val ackCmd: String = "",
    val ackMs: Long = -1L,
    val galat: String = ""
)

object PapanSambungan {

    /**
     * Kalimat status untuk banner remote. Urutan pemeriksaan sengaja dibuat:
     * hal yang paling menghalangi operator disebut lebih dulu.
     */
    fun pesan(keadaan: KeadaanSambungan): PesanSambungan {
        val k = keadaan
        return when {
            k.host.isBlank() -> PesanSambungan(
                TingkatSambungan.TUNGGU,
                "Alamat layar belum diisi — tambahkan layar"
            )
            k.kodeSalah -> PesanSambungan(
                TingkatSambungan.MASALAH,
                "Kode pairing salah — pindai QR di layar atau tekan \"Kode baru\" di layar"
            )
            k.status == "connecting" -> PesanSambungan(
                TingkatSambungan.TUNGGU,
                "Menyambungkan ke ${k.host}…"
            )
            !k.terhubung -> PesanSambungan(
                TingkatSambungan.MASALAH,
                k.galat.ifBlank { "Belum tersambung ke layar" } + " — tekan Sambung"
            )
            !k.siap -> PesanSambungan(
                TingkatSambungan.TUNGGU,
                "Tersambung — menunggu data layar…"
            )
            !k.segar -> PesanSambungan(
                TingkatSambungan.MASALAH,
                "Layar berhenti menjawab — tekan Sambung ulang"
            )
            k.ackHilang -> PesanSambungan(
                TingkatSambungan.TUNGGU,
                "Perintah terakhir belum dijawab layar"
            )
            k.ackCmd.isNotBlank() && k.ackMs >= 0L -> PesanSambungan(
                TingkatSambungan.AMAN,
                "${k.ackCmd} ✓ diterima layar · ${k.ackMs} ms"
            )
            else -> PesanSambungan(TingkatSambungan.AMAN, "Siap dikendalikan · layar menjawab")
        }
    }

    /**
     * Alasan tombol tidak terkirim (dipakai saat `send` gagal). Berbeda dengan
     * [pesan] yang menjelaskan keadaan, ini menjawab "kenapa ketukan saya tadi
     * tidak terjadi apa-apa".
     */
    fun alasanTidakTerkirim(keadaan: KeadaanSambungan): String {
        val k = keadaan
        return when {
            k.host.isBlank() -> "Alamat layar belum diisi"
            k.kodeSalah -> "Kode pairing salah — perbaiki kode lalu sambung ulang"
            k.status == "connecting" -> "Masih menyambung ke layar"
            k.status == "denied" -> "Layar menolak sambungan ini"
            !k.terhubung -> k.galat.ifBlank { "Belum tersambung ke layar" }
            !k.segar -> "Layar berhenti menjawab — tekan Sambung ulang"
            else -> "Perintah gagal terkirim — tekan Sambung ulang"
        }
    }

    /**
     * True bila data terakhir dianggap masih segar. Batas 8 detik dipilih karena
     * layar mengirim denyut keadaan tiap 3 detik: bila tiga denyut terlewat,
     * sambungan memang sedang bermasalah.
     */
    fun masihSegar(sekarang: Long, terakhirDataMs: Long, batasMs: Long = 8_000L): Boolean =
        // Data dari "masa depan" (jam perangkat bergeser) tetap dianggap segar:
        // lebih baik tidak memberi alarm palsu daripada menyalahkan operator.
        terakhirDataMs > 0L && sekarang - terakhirDataMs <= batasMs
}
