package com.tanwir.studio

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.domain.KunciNav
import com.tanwir.studio.ui.common.PanelPrefs
import com.tanwir.studio.ui.nav.NavDockPrefs
import com.tanwir.studio.ui.nav.PosisiNav
import com.tanwir.studio.util.RingkasanCadangan
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uji ujung-ke-ujung pengaturan tampilan di perangkat (Iterasi 71).
 *
 * Yang dijaga di sini bukan potongan kode, melainkan **rantai utuh** yang dipakai
 * pengguna saat pindah HP:
 *
 * 1. atur posisi navigasi + sembunyikan panel,
 * 2. ekspor cadangan (`BackupManager.exportAll`, Room + SharedPreferences),
 * 3. ubah tampilan ke keadaan lain,
 * 4. pulihkan cadangan (`importAll`) lalu baca ulang preferensi,
 * 5. tampilan langkah 1 harus kembali — tanpa menutup aplikasi.
 *
 * Diuji juga bahwa teks pratinjau berkas memuat baris "Tampilan: …" sehingga
 * pengguna melihat akibatnya sebelum menekan Pulihkan.
 */
@RunWith(AndroidJUnit4::class)
class CadanganTampilanTest {

    private lateinit var konteks: Context
    private lateinit var container: AppContainer

    @Before
    fun siapkan() {
        val instrumentasi = InstrumentationRegistry.getInstrumentation()
        konteks = instrumentasi.targetContext
        container = (konteks.applicationContext as TanwirStudioApp).container
    }

    /** Mengembalikan tampilan ke keadaan bawaan agar uji lain tidak terpengaruh. */
    @After
    fun bersihkan() {
        runCatching {
            PanelPrefs.kembalikanBawaan(konteks)
            NavDockPrefs.setPosisi(konteks, PosisiNav.KANAN)
            NavDockPrefs.setDockTerbuka(konteks, true)
            PanelPrefs.muatUlang(konteks)
            NavDockPrefs.muatUlang(konteks)
        }
    }

    @Test
    fun cadangan_membawa_dan_memulihkan_pengaturan_tampilan() = runBlocking {
        // 1. Tampilan "A": navigasi kiri, dock tersembunyi, dua panel ditutup.
        NavDockPrefs.setPosisi(konteks, PosisiNav.KIRI)
        NavDockPrefs.setDockTerbuka(konteks, false)
        PanelPrefs.ubah(konteks, "beranda_ringkas", true)
        PanelPrefs.ubah(konteks, "studio_daftar", false)
        PanelPrefs.ubah(konteks, "media_detail", false)

        // 2. Ekspor: bagian navigasi harus ikut terbawa.
        val berkas = container.backupManager.exportAll()
        val nav = berkas.navigasi
        assertNotNull("cadangan tidak membawa bagian navigasi", nav)
        assertEquals("posisi tidak tercadang", "KIRI", nav!!.posisi)
        assertFalse("keadaan dock tidak tercadang", nav.dockTerbuka)
        assertEquals("panel Studio tidak tercadang", false, nav.panel["studio_daftar"])
        assertEquals("panel Media tidak tercadang", false, nav.panel["media_detail"])

        // Pratinjau (Iterasi 68–69) menyebut pengaturan tampilan di baris kedua.
        val pratinjau = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = berkas.events.size,
                slide = berkas.slides.size,
                tampilan = nav.ringkas()
            )
        )
        assertTrue("pratinjau tanpa baris Tampilan: $pratinjau", pratinjau.contains("\nTampilan: "))
        assertTrue("pratinjau tidak menyebut navigasi kiri: $pratinjau", pratinjau.contains("Navigasi kiri"))
        assertTrue("pratinjau tidak menyebut dock tersembunyi: $pratinjau", pratinjau.contains("2/4 panel terbuka"))

        // 3. Tampilan "B": semua diubah.
        NavDockPrefs.setPosisi(konteks, PosisiNav.BAWAH)
        NavDockPrefs.setDockTerbuka(konteks, true)
        PanelPrefs.ubah(konteks, "studio_daftar", true)

        // 4. Pulihkan berkas tadi, lalu baca ulang seperti setelah restore di Pengaturan.
        val jumlahAcara = container.backupManager.importAll(berkas)
        NavDockPrefs.muatUlang(konteks)
        PanelPrefs.muatUlang(konteks)

        // 5. Tampilan "A" kembali tanpa menutup aplikasi.
        assertEquals("posisi tidak kembali ke KIRI", PosisiNav.KIRI, NavDockPrefs.posisi.value)
        assertFalse("dock tidak kembali tersembunyi", NavDockPrefs.dockTerbuka.value)
        assertFalse("panel Studio tidak kembali tertutup", PanelPrefs.terbuka("studio_daftar"))
        assertFalse("panel Media tidak kembali tertutup", PanelPrefs.terbuka("media_detail"))
        assertTrue("panel Beranda seharusnya tetap terbuka", PanelPrefs.terbuka("beranda_ringkas"))
        // Iterasi 72: baris keadaan di Pengaturan ikut menggambarkan hasil pemulihan.
        val barisPanel = PanelPrefs.ringkas()
        assertTrue("baris panel tidak menyebut Media ✕: $barisPanel", barisPanel.contains("Media ✕"))
        assertTrue("baris panel tidak menyebut Studio ✕: $barisPanel", barisPanel.contains("Studio ✕"))
        assertTrue("baris panel tidak menyebut Beranda ✓: $barisPanel", barisPanel.contains("Beranda ✓"))
        assertEquals("jumlah acara berubah setelah pemulihan", berkas.events.size, jumlahAcara)
    }

    /**
     * Setelah aplikasi ditutup dan dibuka lagi, panel yang disembunyikan harus
     * tetap tersembunyi — inilah yang dulu rusak sebelum `PanelPrefs` dibuat.
     */
    @Test
    fun panel_tersembunyi_bertahan_setelah_dibaca_ulang_dari_penyimpanan() {
        PanelPrefs.muat(konteks)
        PanelPrefs.ubah(konteks, "remote_kanan", false)

        // "Aplikasi ditutup lalu dibuka" = seluruh peta state dibuang & dibaca dari prefs.
        PanelPrefs.muatUlang(konteks)
        assertFalse(
            "panel Remote terbuka lagi setelah dibaca ulang dari penyimpanan",
            PanelPrefs.terbuka("remote_kanan")
        )
        assertTrue(
            "panel Beranda ikut berubah padahal tidak disentuh",
            PanelPrefs.terbuka("beranda_ringkas")
        )
        // Hanya empat kunci panel yang dikenal yang tersimpan.
        val tersimpan = konteks.getSharedPreferences(KunciNav.PREFS_PANEL, Context.MODE_PRIVATE)
            .all.keys
        assertTrue(
            "kunci panel asing ikut tersimpan: $tersimpan",
            tersimpan.all { it in KunciNav.PANEL_DIKENAL }
        )
    }

    /**
     * Iterasi 74 (perbaikan bug): berkas cadangan yang hanya menyebut SATU panel
     * dulu membuat tiga panel lain mempertahankan nilai lama HP — berbeda dari
     * ringkasan yang ditampilkan sebelum menekan Pulihkan. Sekarang semuanya
     * ditulis: panel yang tidak disebut kembali ke bawaan (terbuka).
     */
    @Test
    fun berkas_dengan_panel_sebagian_dipulihkan_menyeluruh() = runBlocking {
        // Keadaan awal: tiga panel ditutup (seolah-olah dari HP lama).
        PanelPrefs.ubah(konteks, "beranda_ringkas", false)
        PanelPrefs.ubah(konteks, "studio_daftar", false)
        PanelPrefs.ubah(konteks, "remote_kanan", false)

        // Simpan keadaan data sekarang; importAll MENGOSONGKAN basis data, jadi
        // data dikembalikan di akhir agar uji lain tidak kehilangan acaranya.
        val dataAwal = container.backupManager.exportAll()

        // Berkas hanya menyebut Media — dan Media memang ditutup.
        val sebagian = com.tanwir.studio.domain.NavigasiBackup(
            posisi = "KANAN",
            dockTerbuka = true,
            panel = mapOf("media_detail" to false)
        )
        assertEquals(
            "Navigasi kanan • dock terbuka • 3/4 panel terbuka (Media ✕)",
            sebagian.ringkas()
        )
        container.backupManager.importAll(
            com.tanwir.studio.data.repository.FullBackup(navigasi = sebagian)
        )
        PanelPrefs.muatUlang(konteks)

        assertFalse("Media seharusnya tertutup", PanelPrefs.terbuka("media_detail"))
        for (kunci in listOf("beranda_ringkas", "studio_daftar", "remote_kanan")) {
            assertTrue(
                "panel $kunci seharusnya kembali terbuka seperti tertulis di ringkasan",
                PanelPrefs.terbuka(kunci)
            )
        }

        // Kembalikan data seperti sebelum uji ini menimpa basis data.
        container.backupManager.importAll(dataAwal)
        PanelPrefs.muatUlang(konteks)
    }
}
