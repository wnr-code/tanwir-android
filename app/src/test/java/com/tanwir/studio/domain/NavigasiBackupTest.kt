package com.tanwir.studio.domain

import com.tanwir.studio.data.repository.FullBackup
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM untuk bagian `navigasi` pada cadangan (Iterasi 67).
 *
 * Yang dijaga: berkas cadangan lama (tanpa bagian ini) tetap bisa dibaca,
 * nilai posisi yang asing/rusak tidak membuat aplikasi kehilangan navigasi,
 * kunci panel liar tidak ikut ditulis, dan berkas baru tetap kompatibel dengan
 * pembaca lama (`ignoreUnknownKeys`).
 */
class NavigasiBackupTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `berkas lama tanpa bagian navigasi tetap terbaca`() {
        val lama = """{"version":1,"events":[]}"""
        val cadangan = json.decodeFromString<NavigasiBackupCompat>(lama)
        assertNull(cadangan.navigasi)
    }

    @Test
    fun `posisi asing jatuh ke kanan`() {
        assertEquals("KANAN", NavigasiBackup(posisi = "MIRING").posisiSah())
        assertEquals("KANAN", NavigasiBackup(posisi = "  ").posisiSah())
        assertEquals("KIRI", NavigasiBackup(posisi = " kiri ").posisiSah())
        assertEquals("BAWAH", NavigasiBackup(posisi = "Bawah").posisiSah())
    }

    @Test
    fun `kunci panel asing dibuang`() {
        val nav = NavigasiBackup(
            panel = mapOf(
                "studio_daftar" to false,
                "kunci_liar" to true,
                "media_detail" to false
            )
        )
        assertEquals(
            mapOf("studio_daftar" to false, "media_detail" to false),
            nav.panelSah()
        )
    }

    @Test
    fun `ringkasan menyebut posisi dan jumlah panel terbuka`() {
        val nav = NavigasiBackup(
            posisi = "KIRI",
            dockTerbuka = false,
            panel = mapOf("studio_daftar" to true, "media_detail" to false)
        )
        val teks = nav.ringkas()
        assertTrue(teks, teks.contains("Navigasi kiri"))
        assertTrue(teks, teks.contains("tersembunyi"))
        // Iterasi 74: hanya Media yang ditutup → 3 dari 4 terbuka.
        assertTrue(teks, teks.contains("3/${KunciNav.PANEL_DIKENAL.size}"))
        // Iterasi 73: pratinjau menyebut panel mana yang tersembunyi.
        assertTrue(teks, teks.contains("(Media ✕)"))
    }

    @Test
    fun `serialisasi bolak balik mempertahankan nilai`() {
        val asli = NavigasiBackup(
            posisi = "BAWAH",
            dockTerbuka = false,
            panel = mapOf("beranda_ringkas" to false)
        )
        val teks = json.encodeToString(NavigasiBackup.serializer(), asli)
        val pulih = json.decodeFromString(NavigasiBackup.serializer(), teks)
        assertEquals(asli, pulih)
        assertTrue(teks, teks.contains("\"posisi\":\"BAWAH\""))
    }

    @Test
    fun `cadangan lama tanpa bagian navigasi masih bisa dipulihkan`() {
        val lama = """{"version":1,"events":[],"agenda":[],"slides":[]}"""
        val cadangan = json.decodeFromString<FullBackup>(lama)
        assertNull(cadangan.navigasi)
        assertTrue(cadangan.events.isEmpty())
    }

    @Test
    fun `cadangan baru membawa bagian navigasi`() {
        val baru = """{"version":1,"events":[],"navigasi":{"posisi":"KIRI","dockTerbuka":false,"panel":{"media_detail":false}}}"""
        val cadangan = json.decodeFromString<FullBackup>(baru)
        assertEquals("KIRI", cadangan.navigasi?.posisiSah())
        assertEquals(false, cadangan.navigasi?.dockTerbuka ?: true)
        assertEquals(mapOf("media_detail" to false), cadangan.navigasi?.panelSah())
    }

    /**
     * Pembungkus kecil untuk meniru `FullBackup` tanpa menyentuh kelas Room —
     * cukup untuk membuktikan bagian opsional `navigasi` aman bagi berkas lama.
     */
    @kotlinx.serialization.Serializable
    private data class NavigasiBackupCompat(
        val version: Int = 1,
        val navigasi: NavigasiBackup? = null
    )

    @Test
    fun panel_tanpa_keterangan_dianggap_terbuka() {
        // Perbaikan Iterasi 74: peta panel kosong bukan berarti "0/4", melainkan
        // tidak ada yang disembunyikan (bawaan aplikasi = terbuka).
        val nav = NavigasiBackup(posisi = "BAWAH", dockTerbuka = false, panel = emptyMap())
        assertEquals("Navigasi bawah • dock tersembunyi • 4/4 panel terbuka", nav.ringkas())
    }

    @Test
    fun ringkasan_kunci_liar_tidak_menambah_hitungan() {
        val nav = NavigasiBackup(
            posisi = "KIRI",
            dockTerbuka = true,
            panel = mapOf("beranda_ringkas" to true, "lying" to true, "media_detail" to false)
        )
        assertEquals(
            "Navigasi kiri • dock terbuka • 3/4 panel terbuka (Media ✕)",
            nav.ringkas()
        )
    }

    @Test
    fun berkas_lama_dinyatakan_tidak_tercatat() {
        assertEquals(
            "tidak tercatat (berkas lama)",
            NavigasiBackup.ringkasAtauLama(null)
        )
        val nav = NavigasiBackup(posisi = "KIRI", dockTerbuka = true)
        assertEquals(nav.ringkas(), NavigasiBackup.ringkasAtauLama(nav))
    }

    @Test
    fun panel_tersembunyi_disebut_urut_dan_lengkap() {
        val nav = NavigasiBackup(
            panel = mapOf(
                "remote_kanan" to false,
                "media_detail" to false,
                "beranda_ringkas" to true,
                "studio_daftar" to true
            )
        )
        assertEquals(listOf("Media", "Remote"), nav.panelTersembunyi())
        assertEquals(
            "Navigasi kanan • dock terbuka • 2/4 panel terbuka (Media, Remote ✕)",
            nav.ringkas()
        )
    }

    @Test
    fun tanpa_panel_tersembunyi_tidak_ada_kurung() {
        val nav = NavigasiBackup(panel = KunciNav.PANEL_DIKENAL.associateWith { true })
        assertTrue(nav.panelTersembunyi().isEmpty())
        assertEquals("Navigasi kanan • dock terbuka • 4/4 panel terbuka", nav.ringkas())
    }
}
