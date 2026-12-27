package com.tanwir.studio.domain

/**
 * Ukuran jendela kamera di layar (Iterasi 85).
 *
 * Permintaan lapangan (isu #14): "ukuran gambar kamera bisa disesuaikan dengan
 * layar, posisinya bisa dipindah-pindah, bisa penuh layar dan bisa setengah
 * layar". Sebelumnya hanya ada tiga ukuran (S/M/L) dan kode ukuran dipotong
 * satu huruf, jadi tidak mungkin menambah pilihan seperti "Setengah" atau
 * "Penuh".
 *
 * Semua aturan di sini murni (tanpa Android) supaya bisa diuji JVM, dan supaya
 * remote, layar, serta panduan memakai daftar pilihan yang sama.
 */
object KameraJendela {

    const val KECIL = "S"
    const val SEDANG = "M"
    const val BESAR = "L"
    const val SETENGAH = "T"
    const val PENUH = "P"

    /** Satu pilihan ukuran yang ditampilkan ke operator. */
    data class Pilihan(
        val kode: String,
        val label: String,
        val keterangan: String
    )

    val semua: List<Pilihan> = listOf(
        Pilihan(KECIL, "Kecil", "± sepertiga lebar layar — slide tetap lega"),
        Pilihan(SEDANG, "Sedang", "± setengah lebar layar — pilihan sehari-hari"),
        Pilihan(BESAR, "Besar", "± dua pertiga lebar layar — penceramah lebih jelas"),
        Pilihan(SETENGAH, "Setengah", "memenuhi separuh layar (atas atau bawah)"),
        Pilihan(PENUH, "Penuh", "satu kamera memenuhi seluruh tayangan")
    )

    /** Membaca kode ukuran dari remote/data lama; nilai asing jatuh ke Sedang. */
    fun normalisasi(kode: String): String = when (kode.trim().uppercase()) {
        "S", "SMALL", "KECIL" -> KECIL
        "M", "MEDIUM", "SEDANG" -> SEDANG
        "L", "LARGE", "BESAR" -> BESAR
        "T", "SETENGAH", "HALF" -> SETENGAH
        "P", "PENUH", "FULL" -> PENUH
        else -> SEDANG
    }

    fun label(kode: String): String =
        semua.firstOrNull { it.kode == normalisasi(kode) }?.label ?: "Sedang"

    /** Lebar jendela sebagai bagian dari lebar layar (untuk ukuran S/M/L). */
    fun pecahanLebar(kode: String): Float = when (normalisasi(kode)) {
        KECIL -> 0.34f
        BESAR -> 0.62f
        SETENGAH -> 0.96f
        PENUH -> 1f
        else -> 0.46f
    }

    /** True bila jendela memenuhi seluruh layar (sudut tidak lagi berpengaruh). */
    fun memenuhiLayar(kode: String): Boolean = normalisasi(kode) == PENUH

    /** True bila jendela memenuhi separuh layar (atas atau bawah). */
    fun separuhLayar(kode: String): Boolean = normalisasi(kode) == SETENGAH

    /**
     * True bila jendela kamera lain masih mungkin tampil di sampingnya.
     * Pada mode Penuh dan Setengah, jendela kedua tidak disejajarkan di sudut
     * seberang karena tidak ada ruang — operator perlu tahu itu.
     */
    fun muatDuaJendela(kode: String): Boolean = !memenuhiLayar(kode) && !separuhLayar(kode)

    /**
     * "Atas" atau "Bawah" untuk ukuran Setengah, mengikuti sudut yang dipilih
     * (0 kanan atas & 1 kiri atas = atas; 2 kiri bawah & 3 kanan bawah = bawah).
     */
    fun separuhAtas(corner: Int): Boolean =
        corner == SudutLayar.KANAN_ATAS || corner == SudutLayar.KIRI_ATAS

    /** Alasan singkat bila dua jendela diminta pada ukuran yang tidak memuatnya. */
    fun peringatanDuaJendela(kode: String): String = when {
        muatDuaJendela(kode) -> ""
        memenuhiLayar(kode) -> "Ukuran Penuh hanya untuk satu kamera — pilih ukuran lain untuk dua jendela."
        else -> "Ukuran Setengah hanya untuk satu kamera — pilih Kecil/Sedang/Besar untuk dua jendela."
    }
}
