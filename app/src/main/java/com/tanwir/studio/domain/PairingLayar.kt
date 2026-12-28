package com.tanwir.studio.domain

/**
 * Keadaan **QR pairing** layar (Iterasi 92).
 *
 * Keluhan pengguna (dengan tangkapan layar): "Apakah ini normal? QR-nya tidak
 * muncul?" — dialog pairing menampilkan `IP - • Port 57823` tanpa QR, dan hanya
 * tulisan merah "belum terhubung ke Wi-Fi". Ada dua masalah:
 *
 *  1. pesannya tidak menjelaskan apa yang harus dilakukan, dan alamat yang
 *     dilaporkan bisa kosong **padahal jaringannya sehat** (filter alamat dulu
 *     terlalu sempit — lihat `NetworkUtils.alamatLokalSah`);
 *  2. QR hanya diperiksa **sekali** saat dialog dibuka, jadi kalau Wi-Fi baru
 *     tersambung sesudahnya QR tidak pernah muncul sampai dialog ditutup-buka.
 *
 * Berkas ini murni Kotlin supaya bisa diuji JVM: menentukan status, mengurai
 * keadaan, menyusun langkah perbaikan, dan memformat kode agar mudah dibaca.
 */
object PairingLayar {

    /** Alamat layar terbaca — QR bisa dibuat & dipindai operator. */
    const val SIAP = "SIAP"

    /** Belum ada alamat lokal: QR tidak berguna, jadi diganti petunjuk. */
    const val BELUM_JARINGAN = "BELUM_JARINGAN"

    fun status(ip: String?): String =
        if (ip.isNullOrBlank()) BELUM_JARINGAN else SIAP

    /** Bisa membuat QR? Hanya bila alamatnya benar-benar ada. */
    fun bisaQr(ip: String?): Boolean = status(ip) == SIAP

    fun judul(status: String): String = when (status.uppercase()) {
        SIAP -> "Pindai QR ini dengan HP operator"
        else -> "QR belum bisa dibuat"
    }

    /**
     * Penjelasan jujur + tindakan. Bukan "belum terhubung" tanpa kelanjutan:
     * operator harus tahu langkah berikutnya, dan tahu bahwa kode pairing di
     * bawah tetap berguna begitu jaringan tersambung.
     */
    fun penjelasan(status: String): String = when (status.uppercase()) {
        SIAP ->
            "HP operator cukup memindai QR di atas. Bila kamera sulit, ketik alamat " +
                "dan kode pairing di bawah secara manual."
        else ->
            "Layar ini belum punya alamat di jaringan lokal, jadi QR belum bisa dibuat " +
                "— bukan karena aplikasi rusak. Nyalakan Wi-Fi atau hotspot lewat tombol " +
                "di bawah; begitu alamat terbaca, QR muncul sendiri di sini tanpa perlu " +
                "menutup dialog. Selama itu, kode pairing di bawah tetap bisa diketik " +
                "manual oleh operator setelah alamat layar diketahui."
    }

    /** Langkah perbaikan, urut dari yang paling sering berhasil. */
    fun langkah(status: String): List<String> = when (status.uppercase()) {
        SIAP -> listOf(
            "Di HP operator: Remote Control → \"Pindai QR\".",
            "Tidak bisa memindai? Ketik IP & kode pairing secara manual.",
            "Kode baru membuat HP operator yang lama tidak bisa lagi mengendalikan layar."
        )
        else -> listOf(
            "Tekan tombol \"Wi-Fi\" di bawah untuk menyalakan Wi-Fi HP layar ini.",
            "Tidak ada Wi-Fi di lokasi? Tekan \"Hotspot\" — bila HP ini yang menjadi " +
                "hotspot, operator menyambungkan HP-nya ke jaringan HP ini.",
            "Bila hotspot berasal dari HP operator, sambungkan HP layar ke hotspot itu.",
            "Sudah tersambung? QR muncul sendiri di sini; tombol \"Periksa ulang\" " +
                "memaksa pemeriksaan segera."
        )
    }

    /**
     * Baris alamat untuk ditampilkan. Alamat kosong **tidak** ditampilkan
     * sebagai "IP -" (terlihat seperti kerusakan); cukup port-nya.
     */
    fun barisAlamat(ip: String?, port: Int): String =
        if (ip.isNullOrBlank()) "Port $port" else "IP $ip • Port $port"

    /**
     * Kode pairing yang mudah dibaca & diketik: `230729` → `230 729`.
     * Hanya mengelompokkan; angkanya tidak berubah (pembandingan di remote
     * memakai [tanpaSpasi]).
     */
    fun kodeTampil(kode: String): String {
        val bersih = kode.filter { it.isDigit() }
        if (bersih.length < 5) return kode
        val tengah = bersih.length / 2
        return bersih.substring(0, tengah) + " " + bersih.substring(tengah)
    }

    /** Kode apa adanya (tanpa spasi) — yang dikirim & dibandingkan remote. */
    fun tanpaSpasi(kode: String): String = kode.filter { it.isDigit() }

    /**
     * Ringkasan kecil untuk keterangan tersembunyi: antarmuka apa saja yang
     * terlihat aplikasi. Membantu mendiagnosa lewat laporan tanpa harus
     * menebak-nebak.
     */
    fun ringkasJaringan(daftar: List<Pair<String, String>>): String =
        if (daftar.isEmpty()) "tidak ada jaringan lokal terdeteksi"
        else daftar.joinToString(", ") { (nama, alamat) -> "$nama $alamat" }
}
