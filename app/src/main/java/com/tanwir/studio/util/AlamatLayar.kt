package com.tanwir.studio.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Sumber alamat layar presentasi (Iterasi 97 — isu #28 "QR tidak muncul").
 *
 * Laporan lapangan: di HP Xiaomi (Android 13) dialog QR pairing hanya berbunyi
 * "QR belum bisa dibuat" walau Wi-Fi/hotspot menyala, sehingga operator tidak
 * bisa memindai apa pun.
 *
 * Sebab yang paling mungkin: `NetworkInterface` tidak selalu menampilkan
 * antarmuka Wi-Fi — beberapa produsen menyembunyikannya saat "Wi-Fi ganda",
 * hotspot pintar, atau Wi-Fi assist aktif. Kelas ini menambahkan dua sumber
 * cadangan resmi Android:
 *
 *  1. [ConnectivityManager] → `LinkProperties` setiap jaringan aktif;
 *  2. `WifiManager.connectionInfo.ipAddress` (dipakai bila dua sumber lain
 *     kosong; API ini usang tetapi masih satu-satunya jalan di sebagian HP).
 *
 * Semua alamat tetap disaring oleh [NetworkUtils.alamatLokalSah] dan dipilih
 * dengan aturan yang sama seperti Wi-Fi biasa, jadi hasilnya bisa diuji tanpa
 * perangkat (lihat [NetworkUtils.pilihAlamatDariSumber]).
 */
object AlamatLayar {

    /** Alamat yang dipakai untuk QR pairing & pengumuman layar. */
    fun terbaik(context: Context): String? =
        NetworkUtils.alamatTerbaik()
            ?: NetworkUtils.pilihAlamatDariSumber(utama = emptyList(), cadangan = cadanganSistem(context))

    /**
     * Semua alamat yang terlihat aplikasi, untuk keterangan tersembunyi di
     * dialog QR (operator bisa melaporkan isinya bila QR tetap tidak muncul).
     */
    fun daftar(context: Context): List<Pair<String, String>> = runCatching {
        (NetworkUtils.daftarAlamat() + cadanganSistem(context)).distinct()
    }.getOrDefault(emptyList())

    /**
     * Alamat dari layanan sistem. Berkas ini menyentuh API Android, jadi tidak
     * diuji di JVM; bagian pemilihan alamatnya ada di [NetworkUtils] (murni).
     */
    @Suppress("DEPRECATION")
    private fun cadanganSistem(context: Context): List<Pair<String, String>> = runCatching {
        val hasil = mutableListOf<Pair<String, String>>()
        val manajer = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (manajer != null) {
            manajer.allNetworks.forEach { jaringan ->
                val jenis = jenisJaringan(manajer.getNetworkCapabilities(jaringan))
                manajer.getLinkProperties(jaringan)?.linkAddresses?.forEach { alamat ->
                    // `%wlan0` / `%ap0` di belakang alamat harus dibuang.
                    val ip = alamat.address?.hostAddress?.substringBefore('%').orEmpty()
                    if (NetworkUtils.alamatLokalSah(ip)) {
                        hasil.add("sistem/$jenis" to ip)
                    }
                }
            }
        }
        val wifi = context.applicationContext
            .getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
        val mentah = runCatching { wifi?.connectionInfo?.ipAddress ?: 0 }.getOrDefault(0)
        if (mentah != 0) {
            val ip = NetworkUtils.ipv4DariInt(mentah)
            if (NetworkUtils.alamatLokalSah(ip)) hasil.add("wifi" to ip)
        }
        hasil.distinct()
    }.getOrDefault(emptyList())

    /** Nama jenis jaringan untuk keterangan: "wifi", "seluler", "kabel", … */
    private fun jenisJaringan(kapabilitas: NetworkCapabilities?): String = when {
        kapabilitas == null -> "jaringan"
        kapabilitas.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
        kapabilitas.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "seluler"
        kapabilitas.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "kabel"
        kapabilitas.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "vpn"
        else -> "jaringan"
    }
}
