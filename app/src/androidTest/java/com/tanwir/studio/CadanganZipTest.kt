package com.tanwir.studio

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tanwir.studio.data.repository.FullBackup
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.domain.NavigasiBackup
import com.tanwir.studio.domain.RingkasanTema
import com.tanwir.studio.ui.common.PanelPrefs
import com.tanwir.studio.ui.nav.NavDockPrefs
import com.tanwir.studio.ui.nav.PosisiNav
import com.tanwir.studio.util.ArchiveBackup
import com.tanwir.studio.util.MediaStorage
import com.tanwir.studio.util.RingkasanCadangan
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uji ujung-ke-ujung berkas ZIP (Iterasi 75).
 *
 * `CadanganTampilanTest` menguji bagian JSON (Room + preferensi). Di sini yang
 * diuji adalah **berkas ZIP yang benar-benar ditulis dan dibaca lagi** — jalur
 * yang dipakai pengguna saat menekan "Ekspor ZIP" lalu "Pulihkan":
 *
 * 1. atur tampilan (navigasi kiri, dock tersembunyi, panel Media ditutup) + tema,
 * 2. `BackupManager.exportAll` → JSON → `ArchiveBackup.exportToZip` ke berkas nyata,
 * 3. `ArchiveBackup.previewZip` membaca ulang ZIP itu (jalur yang sama dengan
 *    dialog pratinjau, termasuk menghitung media),
 * 4. JSON hasil baca di-parse kembali dan disusun menjadi ringkasan seperti yang
 *    dilihat pengguna: baris "Tampilan:" dan "Tema:" harus muncul dengan nilai benar.
 */
@RunWith(AndroidJUnit4::class)
class CadanganZipTest {

    private lateinit var konteks: Context
    private lateinit var container: AppContainer
    private var temaAwal: String? = null
    private var modeAwal: String? = null

    @Before
    fun siapkan() {
        val instrumentasi = InstrumentationRegistry.getInstrumentation()
        konteks = instrumentasi.targetContext
        container = (konteks.applicationContext as TanwirStudioApp).container
    }

    @After
    fun bersihkan() = runBlocking {
        runCatching {
            temaAwal?.let { container.settingsRepo.setTheme(it) }
            modeAwal?.let { container.settingsRepo.setDarkMode(it) }
            PanelPrefs.kembalikanBawaan(konteks)
            NavDockPrefs.setPosisi(konteks, PosisiNav.KANAN)
            NavDockPrefs.setDockTerbuka(konteks, true)
            PanelPrefs.muatUlang(konteks)
            NavDockPrefs.muatUlang(konteks)
        }
        Unit
    }

    @Test
    fun zip_bolak_balik_membawa_tampilan_dan_tema() = runBlocking {
        val awal = container.settingsRepo.getSnapshot()
        temaAwal = awal?.appThemeId
        modeAwal = awal?.darkMode

        // 1. Tampilan & tema yang khas, mudah dikenali di ringkasan.
        NavDockPrefs.setPosisi(konteks, PosisiNav.KIRI)
        NavDockPrefs.setDockTerbuka(konteks, false)
        PanelPrefs.ubah(konteks, "media_detail", false)
        container.settingsRepo.setTheme("luxury")
        container.settingsRepo.setDarkMode("DARK")

        // 2. Ekspor ke ZIP nyata di folder cache.
        val cadangan = container.backupManager.exportAll()
        val json = container.json.encodeToString(FullBackup.serializer(), cadangan)
        val berkas = File(konteks.cacheDir, "uji-cadangan.zip")
        val jumlahMedia = berkas.outputStream().use { keluaran ->
            ArchiveBackup.exportToZip(json, MediaStorage.mediaDir(konteks), keluaran)
        }
        assertTrue("ZIP uji terlalu kecil (${berkas.length()} B)", berkas.length() > 200)

        // 3. Baca ulang lewat jalur pratinjau yang sama dengan dialog pemulihan.
        val pratinjau = berkas.inputStream().use { ArchiveBackup.previewZip(it) }
        assertNotNull("ZIP tidak terbaca sebagai cadangan Tanwir", pratinjau)
        assertEquals("jumlah berkas media di ZIP berubah", jumlahMedia, pratinjau!!.mediaCount)

        val dibaca = container.json.decodeFromString(FullBackup.serializer(), pratinjau.json)
        assertEquals("jumlah acara tidak sama setelah bolak-balik", cadangan.events.size, dibaca.events.size)
        assertEquals(
            "bagian navigasi hilang setelah bolak-balik",
            "KIRI",
            dibaca.navigasi?.posisi
        )

        // 4. Ringkasan seperti yang dilihat pengguna di dialog.
        val ringkas = RingkasanCadangan.teks(
            RingkasanCadangan.Isi(
                acara = dibaca.events.size,
                slide = dibaca.slides.size,
                agenda = dibaca.agenda.size,
                media = dibaca.media.size,
                berkasZip = pratinjau.mediaCount,
                byteZip = pratinjau.mediaBytes,
                tampilan = NavigasiBackup.ringkasAtauLama(dibaca.navigasi),
                tema = RingkasanTema.teks(dibaca.settings?.appThemeId, dibaca.settings?.darkMode)
            )
        )
        assertTrue("ringkasan tanpa baris Tampilan: $ringkas", ringkas.contains("\nTampilan: "))
        assertTrue("ringkasan tidak menyebut navigasi kiri: $ringkas", ringkas.contains("Navigasi kiri"))
        assertTrue("ringkasan tidak menyebut dock tersembunyi: $ringkas", ringkas.contains("dock tersembunyi"))
        assertTrue("ringkasan tidak menyebut panel Media tertutup: $ringkas", ringkas.contains("(Media ✕)"))
        assertTrue("ringkasan tanpa baris Tema: $ringkas", ringkas.contains("\nTema: "))
        assertTrue("ringkasan tidak menyebut tema Luxury Gold: $ringkas", ringkas.contains("Luxury Gold"))
        assertTrue("ringkasan tidak menyebut mode gelap: $ringkas", ringkas.contains("mode gelap"))

        berkas.delete()
        // JUnit menolak metode @Test yang mengembalikan nilai; `delete()`
        // mengembalikan Boolean, jadi hasil runBlocking harus dipaksa Unit.
        Unit
    }
}
