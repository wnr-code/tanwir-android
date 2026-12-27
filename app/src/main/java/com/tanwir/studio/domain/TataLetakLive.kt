package com.tanwir.studio.domain

/**
 * Penataan jendela di atas tayangan (Iterasi 82).
 *
 * Keluhan pengguna: "penempatan harus disesuaikan agar tidak tercampur aduk".
 * Sebelumnya setiap jendela memilih sudutnya sendiri, jadi kamera HP operator,
 * kamera HP layar, dan jendela siaran bisa saling menimpa.
 *
 * Aturan di sini murni Kotlin (bisa diuji JVM tanpa Android):
 *  - sudut layar bernomor sama dengan penomoran kamera (0 kanan atas, 1 kiri
 *    atas, 2 kiri bawah, 3 kanan bawah),
 *  - setiap jendela **memesan** sudutnya; jendela berikutnya mengambil sudut
 *    bebas terdekat, jadi tidak ada dua jendela di satu sudut,
 *  - ukuran jendela S/M/L memakai pecahan lebar layar yang sama di semua tempat.
 */
object SudutLayar {
    const val KANAN_ATAS = 0
    const val KIRI_ATAS = 1
    const val KIRI_BAWAH = 2
    const val KANAN_BAWAH = 3

    val semua = listOf(KANAN_ATAS, KIRI_ATAS, KIRI_BAWAH, KANAN_BAWAH)

    fun sah(nilai: Int): Boolean = nilai in semua

    fun label(nilai: Int): String = when (nilai) {
        KANAN_ATAS -> "Kanan atas"
        KIRI_ATAS -> "Kiri atas"
        KIRI_BAWAH -> "Kiri bawah"
        else -> "Kanan bawah"
    }

    /** Sudut seberang — dipakai untuk kamera kedua agar tidak menumpuk. */
    fun seberang(nilai: Int): Int = (nilai + 2) % 4
}

object TataLetakLive {

    /**
     * Memilih sudut untuk jendela baru: usul dipakai bila belum dipesan,
     * selain itu sudut bebas terdekat searah jarum jam. Bila keempatnya sudah
     * dipakai (jarang), usul tetap dipakai supaya jendela tidak hilang.
     */
    fun sudutBebas(dipakai: Collection<Int>, usul: Int): Int {
        val awal = if (SudutLayar.sah(usul)) usul else SudutLayar.KANAN_BAWAH
        val terpakai = dipakai.filter { SudutLayar.sah(it) }.toSet()
        if (awal !in terpakai) return awal
        for (langkah in 1..3) {
            val calon = (awal + langkah) % 4
            if (calon !in terpakai) return calon
        }
        return awal
    }

    /** Buruk bila ada sudut yang dipakai dua jendela atau lebih. */
    fun bertumpuk(dipakai: Collection<Int>): Boolean =
        dipakai.groupingBy { it }.eachCount().any { it.value > 1 }

    /** Pecahan lebar layar untuk jendela S / M / L (sama seperti jendela kamera). */
    fun ukuranJendela(jenis: String): Float = when (jenis.uppercase()) {
        "S" -> 0.34f
        "L" -> 0.62f
        else -> 0.46f
    }

    fun ukuranSah(jenis: String): Boolean = jenis.uppercase() in listOf("S", "M", "L")

    /**
     * Jarak aman bawah: saat kartu info berada di bawah, semua jendela digeser
     * ke atas agar tidak menutupi kartu. Nilainya pecahan tinggi layar.
     */
    fun ruangBawah(kartuInfoDiBawah: Boolean): Float = if (kartuInfoDiBawah) 0.28f else 0f
}
