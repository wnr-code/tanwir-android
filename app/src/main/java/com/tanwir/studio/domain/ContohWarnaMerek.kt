package com.tanwir.studio.domain

/**
 * Warna merek yang sering dipakai, sebagai pilihan cepat di remote
 * (Iterasi 86). Semuanya lolos [WarnaHex.sah] — dijaga oleh uji JVM.
 */
object ContohWarnaMerek {
    val semua: List<String> = listOf(
        "#F2C879", // emas klasik
        "#34B27B", // hijau zamrud
        "#2FE3F5", // cyan neon
        "#5B3AB8", // ungu majelis
        "#C6213A", // merah siaran
        "#F4F7FB"  // putih bersih
    )
}
