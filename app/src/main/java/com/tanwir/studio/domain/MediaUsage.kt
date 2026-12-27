package com.tanwir.studio.domain

/**
 * Menentukan media mana yang **tidak terpakai** (Iterasi 77).
 *
 * Fitur "Hapus Media Tidak Terpakai" mengambil keputusan yang berisiko: berkas
 * yang salah dianggap tidak terpakai akan dihapus dari HP pengguna. Logikanya
 * dulu menempel di dalam `MediaLibraryViewModel` (butuh coroutine + basis data),
 * sehingga tidak bisa diuji cepat. Sekarang keputusan "terpakai atau tidak"
 * dipisah ke sini sebagai fungsi murni dan diuji unit di JVM.
 *
 * Aturan:
 * - Path yang tercatat di acara/slide/brand selalu **dilindungi**.
 * - Path kosong pada data media tidak pernah dianggap kandidat.
 * - Path yang tidak dikenal tetap dianggap tidak terpakai (memang tujuannya).
 */
object MediaUsage {

    fun tidakTerpakai(terpakai: Set<String>, pathMedia: List<String>): List<String> =
        pathMedia.filter { it.isNotBlank() && it !in terpakai }

    /** Berapa banyak yang akan dibersihkan (untuk teks konfirmasi). */
    fun jumlahTidakTerpakai(terpakai: Set<String>, pathMedia: List<String>): Int =
        tidakTerpakai(terpakai, pathMedia).size
}
