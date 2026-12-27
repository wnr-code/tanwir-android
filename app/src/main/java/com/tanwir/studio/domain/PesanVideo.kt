package com.tanwir.studio.domain

/**
 * Alasan kegagalan pemutar video dalam bahasa pengguna (Iterasi 84).
 *
 * Keluhan lapangan: "di slide video tidak autoplay, bahkan diklik pun tidak bisa
 * diputar". Penyebab paling sering bukan tombol yang hilang, melainkan
 * **pemutar yang gagal dan diam saja**: berkasnya ada, formatnya tidak didukung
 * HP itu, lalu layar menampilkan hitam tanpa satu kata pun. Prinsip aplikasi ini
 * (lihat panduan): jangan pernah diam — sebutkan alasan dan jalan keluarnya.
 *
 * Nama kode diambil dari `PlaybackException.errorCodeName` Media3, jadi berkas
 * ini tetap murni (tanpa Android) dan bisa diuji di JVM.
 */
object PesanVideo {

    /** Berkas yang tercatat di slide sudah tidak ada di HP. */
    fun berkasHilang(nama: String): String {
        val tampil = nama.ifBlank { "berkas video" }
        return "Berkas video \"$tampil\" tidak ditemukan — pilih ulang di editor slide"
    }

    /** Alasan singkat + jalan keluar, dari nama kode galat Media3. */
    fun alasan(namaKode: String): String {
        val kode = namaKode.uppercase()
        return when {
            kode.isBlank() -> "Video gagal diputar — tekan untuk mencoba lagi"
            kode.contains("UNSUPPORTED") || kode.contains("PARSING_CONTAINER") ||
                kode.contains("DECODER_INIT") || kode.contains("DECODING") ||
                kode.contains("DECODER_QUERY") ->
                "Format video ini tidak didukung HP ini — ubah ke MP4 (H.264) lalu pilih lagi"
            kode.contains("FILE_NOT_FOUND") || kode.contains("IO_") ||
                kode.contains("CONTENT_NOT_FOUND") ->
                "Berkas video tidak bisa dibaca (terhapus atau dipindah) — pilih ulang berkasnya"
            kode.contains("NETWORK") || kode.contains("TIMEOUT") ->
                "Video dari tautan gagal dimuat — periksa jaringan, lalu tekan untuk mencoba lagi"
            kode.contains("DRM") ->
                "Video ini dilindungi layanan lain sehingga tidak bisa diputar di sini"
            kode.contains("LIVE") || kode.contains("BEHIND") ->
                "Siaran video sedang tidak tersedia — coba lagi beberapa saat"
            else -> "Video gagal diputar — tekan untuk mencoba lagi"
        }
    }

    /** Keterangan singkat saat pemutar sedang menyiapkan gambar pertama. */
    const val MEMUAT = "Menyiapkan video…"

    /** Petunjuk kecil saat video sedang diputar (bisa diketuk untuk menjeda). */
    const val KETUK_JEDA = "Ketuk video untuk jeda"
}
