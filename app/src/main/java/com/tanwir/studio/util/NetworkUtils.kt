package com.tanwir.studio.util

import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Utilitas jaringan lokal (Wi-Fi/hotspot) untuk fitur remote control.
 *
 * Perbaikan Iterasi 52: dulu [localIpv4] mengambil **alamat site-local pertama**
 * dari semua antarmuka. Pada banyak HP, antarmuka data seluler (`rmnet*`)
 * muncul lebih dulu sehingga yang dilaporkan adalah alamat internet
 * (mis. `10.x.x.x`) — alamat itu **tidak bisa dihubungi** oleh HP operator di
 * Wi-Fi yang sama. Sekarang antarmuka Wi-Fi/hotspot diprioritaskan.
 */
object NetworkUtils {

    /** Awalan nama antarmuka yang dipakai jaringan acara (Wi-Fi, hotspot, kabel). */
    private val AWALAN_UTAMA = listOf("wlan", "ap", "swlan", "softap", "eth", "rndis", "usb")

    /** Awalan antarmuka yang justru menyesatkan (data seluler, VPN, loopback virtual). */
    private val AWALAN_ABAIKAN = listOf("rmnet", "ccmni", "clat", "ppp", "tun", "dummy", "p2p")

    /** Maksimum antarmuka yang diperiksa (jaga-jaga daftar panjang). */
    private const val MAKS_PERIKSA = 40

    /**
     * IPv4 pada antarmuka Wi-Fi/hotspot — alamat yang benar untuk ditampilkan
     * pada QR & pengumuman pencarian layar.
     */
    fun wifiIpv4(): String? = pilih { nama -> AWALAN_UTAMA.any { nama.startsWith(it) } }

    /** IPv4 lokal mana pun yang masuk akal (cadangan bila Wi-Fi tidak terbaca). */
    fun localIpv4(): String? = wifiIpv4() ?: pilih { nama ->
        AWALAN_ABAIKAN.none { nama.startsWith(it) }
    }

    /**
     * Alamat yang dipakai untuk QR pairing & pengumuman layar (Iterasi 92).
     *
     * Satu pintu supaya dialog QR, penemuan layar, dan uji sambungan tidak
     * memilih antarmuka yang berbeda untuk perangkat yang sama.
     */
    fun alamatTerbaik(): String? = wifiIpv4() ?: localIpv4()

    /**
     * True bila alamat IPv4 ini layak dipakai antar-HP di jaringan lokal.
     *
     * Iterasi 92 — akar masalah "QR tidak muncul": dulu hanya alamat
     * *site-local* (`10/8`, `172.16/12`, `192.168/16`) yang diterima. Padahal
     * banyak HP/hotspot memakai rentang lain yang tetap bisa dihubungi:
     * `192.0.0.x` (hotspot beberapa merek), `100.64/10` (CGNAT operator), dan
     * `172.x` di luar /12. Akibatnya layar melaporkan "belum terhubung ke
     * Wi-Fi" padahal jaringannya sehat, dan QR pairing tidak pernah dibuat.
     *
     * Yang tetap ditolak: `0.x` (belum dapat alamat), `127.x` (loopback),
     * `169.254.x` (link-local tanpa server), dan `224+` (multicast/khusus).
     */
    fun alamatLokalSah(alamat: String): Boolean {
        val bagian = alamat.trim().split('.')
        if (bagian.size != 4) return false
        val nilai = bagian.map { it.toIntOrNull() ?: return false }
        if (nilai.any { it !in 0..255 }) return false
        val a = nilai[0]
        val b = nilai[1]
        if (a == 0 || a == 127) return false
        if (a == 169 && b == 254) return false
        if (a >= 224) return false
        return true
    }

    /**
     * Seluruh antarmuka aktif beserta IPv4-nya (untuk keterangan di dialog QR).
     *
     * Dipakai hanya sebagai penjelas: operator bisa melihat "wlan0 192.168.43.1"
     * atau "tidak ada jaringan lokal" — bukan pesan kosong yang membuat ragu.
     */
    fun daftarAlamat(): List<Pair<String, String>> = runCatching {
        antarmuka().flatMap { (nama, kartu) ->
            alamatKartu(kartu).map { alamat -> nama to alamat }
        }
    }.getOrDefault(emptyList())

    /**
     * Daftar alamat broadcast untuk mengumumkan keberadaan layar: broadcast
     * jaringan (/24, pola paling umum di HP & router rumahan) ditambah
     * `255.255.255.255` sebagai cadangan.
     */
    fun broadcastAddresses(): List<String> {
        val hasil = linkedSetOf("255.255.255.255")
        siteLocalIpv4().forEach { ip ->
            broadcastDari(ip)?.let { hasil.add(it) }
        }
        return hasil.toList()
    }

    /** Seluruh IPv4 site-local pada antarmuka Wi-Fi/hotspot (bisa lebih dari satu). */
    fun siteLocalIpv4(): List<String> = runCatching {
        antarmuka()
            .filter { (nama, _) -> AWALAN_UTAMA.any { nama.startsWith(it) } }
            .flatMap { (_, kartu) -> alamatKartu(kartu) }
            .distinct()
    }.getOrDefault(emptyList())

    /**
     * Menggabungkan alamat dari beberapa sumber lalu memilih yang terbaik
     * (Iterasi 97 — isu #28).
     *
     * `NetworkInterface` saja tidak cukup: sebagian HP (Xiaomi/Oppo/vivo dengan
     * "Wi-Fi ganda" atau hotspot pintar) tidak menampilkan antarmuka Wi-Fi di
     * sana, sehingga aplikasi menyimpulkan "belum tersambung" dan QR pairing
     * tidak pernah dibuat. Alamat dari layanan sistem dikirim sebagai
     * [cadangan] dan tetap melewati saringan [alamatLokalSah].
     */
    fun pilihAlamatDariSumber(
        utama: List<Pair<String, String>>,
        cadangan: List<Pair<String, String>> = emptyList()
    ): String? {
        val gabung = (utama + cadangan).filter { (_, alamat) ->
            alamat.isNotBlank() && alamatLokalSah(alamat)
        }
        return pilihIpWifi(gabung)
    }

    /**
     * Memilih alamat Wi-Fi dari daftar (nama antarmuka → IPv4). Murni supaya
     * bisa diuji: `wlan0` harus menang atas `rmnet0` (data seluler).
     */
    fun pilihIpWifi(kandidat: List<Pair<String, String>>): String? {
        val wifi = kandidat.firstOrNull { (nama, alamat) ->
            AWALAN_UTAMA.any { nama.lowercase().startsWith(it) } && alamat.isNotBlank()
        }
        if (wifi != null) return wifi.second
        return kandidat.firstOrNull { (nama, alamat) ->
            AWALAN_ABAIKAN.none { nama.lowercase().startsWith(it) } && alamat.isNotBlank()
        }?.second
    }

    /** Alamat broadcast /24 dari sebuah IPv4, mis. 192.168.43.10 → 192.168.43.255. */
    fun broadcastDari(ip: String): String? {
        val bagian = ip.trim().split('.')
        if (bagian.size != 4) return null
        if (bagian.any { it.toIntOrNull() !in 0..255 }) return null
        return bagian.take(3).joinToString(".") + ".255"
    }

    /**
     * IPv4 pertama dari antarmuka yang cocok.
     *
     * Memeriksa **semua** antarmuka yang cocok, bukan hanya yang pertama:
     * `wlan0` yang sedang menyambung (belum punya alamat) tidak boleh
     * menyembunyikan hotspot `ap0`/`swlan0` yang sudah siap dipakai.
     */
    private fun pilih(cocok: (String) -> Boolean): String? = runCatching {
        antarmuka()
            .filter { (nama, _) -> cocok(nama) }
            .firstNotNullOfOrNull { (_, kartu) -> alamatKartu(kartu).firstOrNull() }
    }.getOrNull()

    /** Pasangan (nama huruf kecil, antarmuka) yang aktif. */
    private fun antarmuka(): List<Pair<String, NetworkInterface>> = runCatching {
        NetworkInterface.getNetworkInterfaces().asSequence()
            .filter { it.isUp && !it.isLoopback }
            .take(MAKS_PERIKSA)
            .map { it.name.lowercase() to it }
            .toList()
    }.getOrDefault(emptyList())

    /** IPv4 lokal (bukan loopback/link-local) pada satu antarmuka. */
    private fun alamatKartu(kartu: NetworkInterface): List<String> = runCatching {
        kartu.inetAddresses.asSequence()
            .filterIsInstance<Inet4Address>()
            .mapNotNull { it.hostAddress }
            .filter { alamatLokalSah(it) }
            .toList()
    }.getOrDefault(emptyList())
    /**
     * `WifiManager.connectionInfo.ipAddress` menyimpan IPv4 sebagai bilangan
     * 32 bit urutan rendah-dulu: `192.168.43.1` = `0x0143A8C0`.
     *
     * Murni (tanpa Android) supaya bisa diuji di JVM.
     */
    fun ipv4DariInt(nilai: Int): String {
        val b0 = nilai and 0xFF
        val b1 = (nilai shr 8) and 0xFF
        val b2 = (nilai shr 16) and 0xFF
        val b3 = (nilai shr 24) and 0xFF
        return "$b0.$b1.$b2.$b3"
    }

    /**
     * Benar bila [alamat] layak dipakai sebagai tujuan sambungan (Iterasi 88).
     *
     * Dulu layar "Uji sambungan" hanya menerima IPv4 bertitik empat, sehingga
     * alamat yang sah seperti `tv-majelis.local` (mDNS) atau nama host di
     * jaringan acara langsung dinyatakan "belum benar" — padahal `Socket()`
     * bisa menyambunginya. Sekarang: IPv4 sah **atau** nama host
     * (`huruf/angka/titik/strip`, minimal satu huruf).
     */
    fun alamatLayarSah(alamat: String): Boolean {
        val bersih = alamat.trim()
        if (bersih.length !in 3..253) return false
        val bagian = bersih.split('.')
        val ipv4 = bagian.size == 4 && bagian.all { b ->
            b.isNotEmpty() && b.all { it.isDigit() } && (b.toIntOrNull() ?: 0) in 1..255
        }
        if (ipv4) return true
        val namaHost = bersih.matches(Regex("[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?(\\.[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?)*"))
        // Nama host wajib bertitik: mencegah salah ketik seperti "tv" atau "abc"
        // diterima sebagai alamat layar.
        return namaHost && bersih.any { it.isLetter() } && bersih.contains('.')
    }
}
