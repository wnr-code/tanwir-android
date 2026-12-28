package com.tanwir.studio.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji pengenalan alamat layar (Iterasi 88).
 *
 * Dulu layar "Uji sambungan" hanya menerima IPv4 bertitik empat, sehingga alamat
 * mDNS seperti `tv-majelis.local` dilaporkan "belum benar" padahal bisa
 * disambungi. Uji ini mengunci aturan barunya: IPv4 sah **atau** nama host
 * bertitik, dan salah ketik tetap ditolak.
 */
class NetworkUtilsTest {

    @Test
    fun ipv4_sah_diterima() {
        listOf("192.168.1.10", "10.210.107.188", "1.1.1.1", " 192.168.1.10 ").forEach {
            assertTrue("harus sah: '$it'", NetworkUtils.alamatLayarSah(it))
        }
    }

    @Test
    fun nama_host_bertitik_diterima() {
        listOf("tv-majelis.local", "layar.tanwir.id", "tv2.lan").forEach {
            assertTrue("harus sah: '$it'", NetworkUtils.alamatLayarSah(it))
        }
    }

    @Test
    fun alamat_salah_tetap_ditolak() {
        listOf(
            "", " ", "tv", "abc",            // tanpa titik
            "192.168.1", "192.168.1.300",     // oktaf kurang / lebih dari 255
            "192.168.1.10.5",                 // terlalu banyak oktaf + bukan nama host
            "tv..local", "-tv.local", "tv-.local",
            "http://tv.local", "tv local"
        ).forEach {
            assertFalse("harus ditolak: '$it'", NetworkUtils.alamatLayarSah(it))
        }
    }

    @Test
    fun alamat_lokal_yang_dulu_ditolak_sekarang_diterima() {
        // Iterasi 92: hotspot beberapa merek memakai 192.0.0.x, dan operator
        // seluler memakai 100.64/10 (CGNAT). Keduanya bisa dihubungi dari HP
        // operator, jadi harus diterima — dulu hanya *site-local* yang lolos
        // sehingga QR pairing tidak pernah muncul.
        listOf("192.0.0.1", "192.0.0.4", "100.64.12.7", "10.210.107.188", "172.20.10.1")
            .forEach { assertTrue("harus diterima: '$it'", NetworkUtils.alamatLokalSah(it)) }
    }

    @Test
    fun alamat_yang_tidak_bisa_dihubungi_tetap_ditolak() {
        listOf(
            "0.0.0.0",              // belum mendapat alamat
            "127.0.0.1",            // loopback
            "169.254.10.2",         // link-local tanpa server
            "224.0.0.1", "255.255.255.255",
            "192.168.1", "192.168.1.300", "abc", ""
        ).forEach { assertFalse("harus ditolak: '$it'", NetworkUtils.alamatLokalSah(it)) }
    }

    @Test
    fun alamat_kepanjangan_ditolak() {
        assertFalse(NetworkUtils.alamatLayarSah("a".repeat(260) + ".local"))
    }

    /**
     * Iterasi 97 — isu #28 "QR tidak muncul": alamat dari layanan sistem
     * (ConnectivityManager/WifiManager) harus dipakai bila antarmuka Wi-Fi
     * tidak terlihat, dan tetap melewati saringan alamat.
     */
    @Test
    fun alamat_cadangan_dipakai_bila_antarmuka_kosong() {
        val cadangan = listOf("sistem/wifi" to "192.168.43.1")
        assertEquals(
            "192.168.43.1",
            NetworkUtils.pilihAlamatDariSumber(utama = emptyList(), cadangan = cadangan)
        )
    }

    @Test
    fun alamat_utama_tetap_menang_atas_cadangan() {
        val utama = listOf("wlan0" to "192.168.1.7")
        val cadangan = listOf("sistem/seluler" to "10.20.30.40")
        assertEquals(
            "192.168.1.7",
            NetworkUtils.pilihAlamatDariSumber(utama = utama, cadangan = cadangan)
        )
    }

    @Test
    fun cadangan_yang_tidak_bisa_dihubungi_diabaikan() {
        // Loopback & data seluler tidak boleh dijadikan alamat QR pairing.
        val cadangan = listOf(
            "wifi" to "127.0.0.1",
            "sistem/seluler" to "169.254.3.4"
        )
        assertNull(NetworkUtils.pilihAlamatDariSumber(utama = emptyList(), cadangan = cadangan))
    }

    @Test
    fun ipv4_dari_bilangan_wifimanager() {
        // Android menyimpan alamat sebagai int dengan bita terendah = oktet
        // pertama: 192.168.43.1 → 0x012BA8C0 (sama seperti WifiManager).
        assertEquals("192.168.43.1", NetworkUtils.ipv4DariInt(0x012BA8C0))
        assertEquals("192.168.67.1", NetworkUtils.ipv4DariInt(0x0143A8C0))
        assertEquals("10.210.107.62", NetworkUtils.ipv4DariInt(0x3E6BD20A))
        assertEquals("0.0.0.0", NetworkUtils.ipv4DariInt(0))
    }
}
