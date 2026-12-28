package com.tanwir.studio.util

import org.junit.Assert.assertFalse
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
}
