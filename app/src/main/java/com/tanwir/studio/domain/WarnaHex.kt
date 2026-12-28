package com.tanwir.studio.domain

/**
 * Pemeriksaan warna heksadesimal dari remote (Iterasi 86).
 *
 * Warna diketik operator di HP, jadi harus diperiksa sebelum disimpan: warna
 * yang salah ketik tidak boleh mengubah warna merek di layar menjadi putih
 * (perilaku `toColor()` bawaan untuk nilai tak dikenal).
 *
 * Murni (tanpa Android) supaya bisa diuji di JVM.
 */
object WarnaHex {

    private val pola = Regex("^#[0-9A-Fa-f]{6}$")

    /** "#RRGGBB" sah? */
    fun sah(teks: String): Boolean = pola.matches(teks.trim())

    /**
     * Rapikan ketikan operator: buang spasi, tambahkan "#" bila belum ada,
     * ubah ke huruf besar. Mengembalikan "" bila tetap tidak sah.
     */
    fun rapikan(teks: String): String {
        val bersih = teks.trim().removePrefix("#").trim()
        val kandidat = "#" + bersih.uppercase()
        return if (sah(kandidat)) kandidat else ""
    }
}
