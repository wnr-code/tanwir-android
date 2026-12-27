package com.tanwir.studio

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.tanwir.studio.ui.onboarding.FirstRunGuide
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Menjalankan aplikasi sungguhan di emulator: buka aplikasi, lewati lima tab
 * utama, dan simpan tangkapan layar setiap tab.
 *
 * Kalau ada kerusakan (activity mati, layar putih, exception saat membuka tab),
 * tes ini gagal — dan tangkapan layar ikut diunggah sebagai artefak CI supaya
 * hasilnya bisa dilihat langsung, bukan hanya dibaca dari log.
 */
@RunWith(AndroidJUnit4::class)
class AplikasiSmokeTest {

    private companion object {
        const val PAKET = "com.tanwir.studio"
        const val TUNGGU = 20_000L
    }

    private val TERSIMPAN = java.util.Collections.synchronizedList(mutableListOf<String>())
    private lateinit var device: UiDevice
    private lateinit var konteks: Context

    @Before
    fun bukaAplikasi() {
        val instrumentasi = InstrumentationRegistry.getInstrumentation()
        device = UiDevice.getInstance(instrumentasi)
        konteks = instrumentasi.targetContext
        // Panduan memulai tampil sekali pada pemasangan pertama dan MENUTUPI
        // navigasi melayang — pada uji otomatis panduan itu dilewati, karena
        // yang diuji adalah layar utama, bukan panduannya.
        FirstRunGuide.markDone(konteks)
        // Lepaskan pembekuan rotasi bila uji sebelumnya meninggalkannya.
        runCatching { device.unfreezeRotation() }
        // Navigasi selalu mulai terbuka di sisi kanan agar label tab dapat ditemukan.
        runCatching {
            com.tanwir.studio.ui.nav.NavDockPrefs.setDockTerbuka(konteks, true)
            com.tanwir.studio.ui.nav.NavDockPrefs.setPosisi(
                konteks,
                com.tanwir.studio.ui.nav.PosisiNav.KANAN
            )
        }
        device.pressHome()
        SystemClock.sleep(500)

        val niat = konteks.packageManager.getLaunchIntentForPackage(PAKET)
        assertNotNull("aplikasi tidak punya activity pembuka", niat)
        niat!!.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        konteks.startActivity(niat)

        assertTrue(
            "aplikasi tidak tampil dalam ${TUNGGU / 1000} detik",
            device.wait(Until.hasObject(By.pkg(PAKET).depth(0)), TUNGGU)
        )
        device.waitForIdle()
        SystemClock.sleep(1500)
        lewatiIzin()
        simpan("01-beranda")
    }

    @Test
    fun kelimaTabTerbukaTanpaKerusakan() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        val tab = listOf(
            "Studio" to "02-studio",
            "Media" to "03-media",
            "Remote" to "04-remote",
            "Atur" to "05-atur",
            "Acara" to "06-acara"
        )
        val tidakKetemu = mutableListOf<String>()
        // Jejakkan juga teks yang benar-benar terlihat, agar kegagalan di CI bisa
        // didiagnosis tanpa membuka artefak.
        val terlihat = mutableListOf<String>()
        for ((label, nama) in tab) {
            // Label tab bisa dibaca UiAutomator sebagai teks persis atau sebagai
            // keterangan (contentDescription) — coba keduanya sebelum menyerah.
            val tombol = device.wait(Until.findObject(By.text(label)), 5_000)
                ?: device.wait(Until.findObject(By.desc(label)), 5_000)
                ?: device.wait(Until.findObject(By.textContains(label)), 5_000)
            if (tombol == null) {
                tidakKetemu.add(label)
                terlihat.addAll(teksLayar())
                continue
            }
            tombol!!.click()
            device.waitForIdle()
            SystemClock.sleep(1200)
            assertEquals(
                "aplikasi tidak di depan setelah membuka tab $label",
                PAKET,
                device.currentPackageName
            )
            assertTrue("layar $label kosong", device.findObjects(By.pkg(PAKET)).isNotEmpty())
            simpan(nama)
        }
        assertTrue(
            "tab tidak ditemukan: $tidakKetemu; teks di layar: ${terlihat.distinct().take(25)}",
            tidakKetemu.isEmpty()
        )
    }

    @Test
    fun tombolTambahLayarRemoteTerbuka() {
        val remote = device.wait(Until.findObject(By.text("Remote")), 10_000)
            ?: device.wait(Until.findObject(By.desc("Remote")), 5_000)
        assertNotNull("tab Remote tidak ditemukan; teks di layar: ${teksLayar()}", remote)
        remote!!.click()
        device.waitForIdle()
        SystemClock.sleep(1200)

        // Lembar "Tambah layar" berisi tombol uji sambungan dari Iterasi 52.
        val tambah = device.wait(Until.findObject(By.textContains("Tambah")), 10_000)
        if (tambah != null) {
            tambah.click()
            device.waitForIdle()
            SystemClock.sleep(1200)
            simpan("07-remote-tambah-layar")
            assertEquals(PAKET, device.currentPackageName)
        }
    }

    /**
     * Iterasi 66: navigasi melayang harus bisa **disembunyikan** dan dibuka lagi.
     *
     * Catatan: memutar perangkat di emulator headless CI membuat system_server
     * macet (percobaan Iterasi 66 gagal: 3 uji tidak bisa membuka aplikasi lagi),
     * jadi uji ini sengaja tidak mengubah orientasi — yang diuji perilaku hide
     * pada dock, yang bekerja sama di tegak maupun lanskap.
     */
    @Test
    fun navigasiBisaDisembunyikanDanDibuka() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        val sembunyi = device.wait(Until.findObject(By.desc("Sembunyikan navigasi")), 10_000)
            ?: device.wait(Until.findObject(By.desc("Sembunyikan navigasi bawah")), 5_000)
        assertNotNull(
            "tombol sembunyikan navigasi tidak ada; teks di layar: ${teksLayar()}",
            sembunyi
        )
        sembunyi!!.click()
        device.waitForIdle()
        SystemClock.sleep(900)

        // Setelah disembunyikan, yang tersisa adalah pegangan "Buka navigasi".
        val buka = device.wait(Until.findObject(By.desc("Buka navigasi")), 8_000)
        assertNotNull(
            "pegangan navigasi tidak muncul setelah disembunyikan; teks di layar: ${teksLayar()}",
            buka
        )
        simpan("08-navigasi-tersembunyi")

        buka!!.click()
        device.waitForIdle()
        SystemClock.sleep(900)
        assertNotNull(
            "navigasi tidak terbuka lagi; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.desc("Studio")), 8_000)
                ?: device.wait(Until.findObject(By.text("Studio")), 5_000)
        )
        assertEquals(PAKET, device.currentPackageName)
        simpan("09-navigasi-terbuka")
    }

    /**
     * Iterasi 69: pegangan navigasi bisa **digeser** ke dalam layar, bukan hanya
     * diketuk. Geseran dibuat lewat UiAutomator (sentuhan sungguhan), jadi yang
     * diuji adalah perilaku nyata — termasuk apakah gestur sistem (kembali) tidak
     * lebih dulu menelan geseran itu berkat `systemGestureExclusion`.
     */
    @Test
    fun peganganNavigasiBisaDigeserUntukMembuka() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        // Sembunyikan dock seperti setelah memulihkan cadangan yang menyembunyikannya.
        com.tanwir.studio.ui.nav.NavDockPrefs.setDockTerbuka(konteks, false)
        device.waitForIdle()
        SystemClock.sleep(900)

        val pegangan = device.wait(Until.findObject(By.desc("Buka navigasi")), 8_000)
        assertNotNull(
            "pegangan tidak muncul setelah dock disembunyikan; teks di layar: ${teksLayar()}",
            pegangan
        )
        simpan("10-pegangan")

        val kotak = pegangan!!.visibleBounds
        // Geser ke dalam layar (dock ada di kanan, jadi ke kiri).
        device.swipe(kotak.centerX(), kotak.centerY(), kotak.centerX() - 220, kotak.centerY(), 30)
        device.waitForIdle()
        SystemClock.sleep(1200)

        assertTrue(
            "dock tetap tertutup setelah pegangan digeser",
            com.tanwir.studio.ui.nav.NavDockPrefs.dockTerbuka.value
        )
        assertNotNull(
            "navigasi tidak terlihat terbuka setelah digeser; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.desc("Sembunyikan navigasi")), 8_000)
        )
        assertEquals(PAKET, device.currentPackageName)
        simpan("11-digeser-terbuka")
    }

    /**
     * Iterasi 69: tombol "Kembalikan tampilan bawaan" di Pengaturan harus
     * mengembalikan dock ke kanan, menampilkan dock, dan membuka keempat panel.
     */
    @Test
    fun tombolKembalikanTampilanBawaanMemulihkanTataLetak() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        // Keadaan "berantakan": kapsul bawah, dock tersembunyi.
        com.tanwir.studio.ui.nav.NavDockPrefs.setPosisi(
            konteks,
            com.tanwir.studio.ui.nav.PosisiNav.BAWAH
        )
        com.tanwir.studio.ui.nav.NavDockPrefs.setDockTerbuka(konteks, false)
        device.waitForIdle()
        SystemClock.sleep(900)

        // Buka lewat pegangan dulu supaya tab "Atur" bisa ditekan.
        val pegangan = device.wait(Until.findObject(By.desc("Buka navigasi")), 8_000)
        assertNotNull("pegangan bawah tidak muncul; teks di layar: ${teksLayar()}", pegangan)
        pegangan!!.click()
        device.waitForIdle()
        SystemClock.sleep(900)

        val atur = device.wait(Until.findObject(By.text("Atur")), 8_000)
            ?: device.wait(Until.findObject(By.desc("Atur")), 5_000)
        assertNotNull("tab Atur tidak ditemukan; teks di layar: ${teksLayar()}", atur)
        atur!!.click()
        device.waitForIdle()
        SystemClock.sleep(1200)

        // Kartu "Posisi navigasi" makin panjang sejak chip panel (Iterasi 73) —
        // gulir sampai tiga layar sampai tombolnya terlihat.
        var tombol = device.wait(Until.findObject(By.text("Kembalikan tampilan bawaan")), 3_000)
        var percobaan = 0
        while (tombol == null && percobaan < 3) {
            gulirKeBawah()
            tombol = device.wait(Until.findObject(By.text("Kembalikan tampilan bawaan")), 4_000)
            percobaan++
        }
        assertNotNull(
            "tombol \"Kembalikan tampilan bawaan\" tidak ada; teks di layar: ${teksLayar()}",
            tombol
        )
        tombol!!.click()
        device.waitForIdle()
        SystemClock.sleep(900)

        assertEquals(
            "posisi navigasi tidak kembali ke kanan",
            com.tanwir.studio.ui.nav.PosisiNav.KANAN,
            com.tanwir.studio.ui.nav.NavDockPrefs.posisi.value
        )
        assertTrue(
            "dock tidak ditampilkan kembali",
            com.tanwir.studio.ui.nav.NavDockPrefs.dockTerbuka.value
        )
        for (kunci in listOf("beranda_ringkas", "studio_daftar", "media_detail", "remote_kanan")) {
            assertTrue(
                "panel $kunci tidak dibuka kembali",
                com.tanwir.studio.ui.common.PanelPrefs.terbuka(kunci)
            )
        }
        assertNotNull(
            "dock kanan tidak terlihat; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.desc("Sembunyikan navigasi")), 8_000)
        )
        assertEquals(PAKET, device.currentPackageName)
        simpan("12-tampilan-bawaan")
    }

    /**
     * Iterasi 72: pilihan posisi navigasi harus benar-benar memindahkan dock,
     * bukan hanya mengubah nilai di preferensi. Diperiksa lewat `visibleBounds`:
     * sisi kiri layar untuk KIRI, sisi kanan untuk KANAN.
     */
    @Test
    fun posisiNavigasiMenentukanSisiDock() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        com.tanwir.studio.ui.nav.NavDockPrefs.setDockTerbuka(konteks, true)
        com.tanwir.studio.ui.nav.NavDockPrefs.setPosisi(
            konteks,
            com.tanwir.studio.ui.nav.PosisiNav.KIRI
        )
        device.waitForIdle()
        SystemClock.sleep(1000)

        val dockKiri = device.wait(Until.findObject(By.desc("Sembunyikan navigasi")), 8_000)
        assertNotNull("dock tidak muncul saat posisi KIRI; teks di layar: ${teksLayar()}", dockKiri)
        assertTrue(
            "dock KIRI tidak berada di paruh kiri layar: ${dockKiri!!.visibleBounds}",
            dockKiri.visibleBounds.centerX() < device.displayWidth / 2
        )
        simpan("13-dock-kiri")

        com.tanwir.studio.ui.nav.NavDockPrefs.setPosisi(
            konteks,
            com.tanwir.studio.ui.nav.PosisiNav.KANAN
        )
        device.waitForIdle()
        SystemClock.sleep(1000)

        val dockKanan = device.wait(Until.findObject(By.desc("Sembunyikan navigasi")), 8_000)
        assertNotNull("dock tidak muncul saat posisi KANAN; teks di layar: ${teksLayar()}", dockKanan)
        assertTrue(
            "dock KANAN tidak berada di paruh kanan layar: ${dockKanan!!.visibleBounds}",
            dockKanan.visibleBounds.centerX() > device.displayWidth / 2
        )
        assertEquals(PAKET, device.currentPackageName)
        simpan("14-dock-kanan")
    }

    /**
     * Iterasi 73: chip panel di Pengaturan bukan hiasan — diketuk harus benar-benar
     * menyembunyikan panel (nilai preferensi + label chip berubah) dan bisa dibuka lagi.
     */
    @Test
    fun chipPanelDiPengaturanMenyembunyikanDanMenampilkan() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        com.tanwir.studio.ui.common.PanelPrefs.kembalikanBawaan(konteks)
        device.waitForIdle()
        SystemClock.sleep(700)

        val atur = device.wait(Until.findObject(By.text("Atur")), 8_000)
            ?: device.wait(Until.findObject(By.desc("Atur")), 5_000)
        assertNotNull("tab Atur tidak ditemukan; teks di layar: ${teksLayar()}", atur)
        atur!!.click()
        device.waitForIdle()
        SystemClock.sleep(1200)

        var chip = device.wait(Until.findObject(By.text("Media ✓")), 4_000)
        if (chip == null) {
            gulirKeBawah()
            chip = device.wait(Until.findObject(By.text("Media ✓")), 6_000)
        }
        assertNotNull(
            "chip \"Media ✓\" tidak ada di Pengaturan; teks di layar: ${teksLayar()}",
            chip
        )
        chip!!.click()
        device.waitForIdle()
        SystemClock.sleep(800)

        assertFalse(
            "panel Media masih terbuka menurut preferensi setelah chip diketuk",
            com.tanwir.studio.ui.common.PanelPrefs.terbuka("media_detail")
        )
        assertNotNull(
            "label chip tidak berubah menjadi \"Media ✕\"; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.text("Media ✕")), 6_000)
        )
        simpan("15-chip-panel-tutup")

        device.findObject(By.text("Media ✕"))!!.click()
        device.waitForIdle()
        SystemClock.sleep(800)
        assertTrue(
            "panel Media tidak kembali terbuka setelah chip diketuk kedua kali",
            com.tanwir.studio.ui.common.PanelPrefs.terbuka("media_detail")
        )
        assertEquals(PAKET, device.currentPackageName)
        simpan("16-chip-panel-buka")
    }

    /** Menggulir layar Pengaturan satu layar ke bawah (isi halaman panjang). */
    private fun gulirKeBawah() {
        device.swipe(
            device.displayWidth / 2,
            (device.displayHeight * 0.72f).toInt(),
            device.displayWidth / 2,
            (device.displayHeight * 0.32f).toInt(),
            20
        )
        device.waitForIdle()
        SystemClock.sleep(700)
    }

    /**
     * Iterasi 76: chip panel harus menampilkan hasil pemulihan cadangan, bukan hanya
     * perubahan yang dibuat dari chip itu sendiri. Preferensi ditulis seperti hasil
     * `importAll` (Studio & Remote tertutup), lalu layar Pengaturan diperiksa.
     */
    @Test
    fun chipPanelMenampilkanHasilPemulihanCadangan() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        com.tanwir.studio.ui.common.PanelPrefs.ubah(konteks, "studio_daftar", false)
        com.tanwir.studio.ui.common.PanelPrefs.ubah(konteks, "remote_kanan", false)
        device.waitForIdle()
        SystemClock.sleep(700)

        val atur = device.wait(Until.findObject(By.text("Atur")), 8_000)
            ?: device.wait(Until.findObject(By.desc("Atur")), 5_000)
        assertNotNull("tab Atur tidak ditemukan; teks di layar: ${teksLayar()}", atur)
        atur!!.click()
        device.waitForIdle()
        SystemClock.sleep(1200)

        var chip = device.wait(Until.findObject(By.text("Studio ✕")), 4_000)
        var percobaan = 0
        while (chip == null && percobaan < 3) {
            gulirKeBawah()
            chip = device.wait(Until.findObject(By.text("Studio ✕")), 4_000)
            percobaan++
        }
        assertNotNull(
            "chip \"Studio ✕\" tidak tampil setelah pemulihan; teks di layar: ${teksLayar()}",
            chip
        )
        assertNotNull(
            "chip \"Remote ✕\" tidak tampil setelah pemulihan; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.text("Remote ✕")), 4_000)
        )
        assertNotNull(
            "panel Beranda seharusnya tetap ✓; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.text("Beranda ✓")), 4_000)
        )
        simpan("19-chip-hasil-pulih")

        // Kembalikan keadaan supaya uji lain tidak terpengaruh.
        com.tanwir.studio.ui.common.PanelPrefs.kembalikanBawaan(konteks)
    }

    /** Teks & keterangan yang tampak di layar (dari hierarki UiAutomator). */
    private fun teksLayar(): List<String> {
        val keluaran = java.io.ByteArrayOutputStream()
        runCatching { device.dumpWindowHierarchy(keluaran) }
        val xml = keluaran.toString()
        val teks = Regex("text=\"([^\"]+)\"").findAll(xml).map { it.groupValues[1] }
        val keterangan = Regex("content-desc=\"([^\"]+)\"").findAll(xml).map { it.groupValues[1] }
        return (teks + keterangan).filter { it.isNotBlank() }.take(25).toList()
    }

    /** Menutup dialog izin sistem (bahasa Indonesia & Inggris) bila muncul. */
    private fun lewatiIzin() {
        for (label in listOf("Allow", "Izinkan", "While using the app", "Hanya saat aplikasi digunakan")) {
            val tombol = device.findObject(By.text(label))
            if (tombol != null) {
                tombol.click()
                device.waitForIdle()
                SystemClock.sleep(500)
            }
        }
    }

    private fun simpan(nama: String) {
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bitmap == null) {
            throw AssertionError("tangkapan layar \"$nama\" gagal diambil")
        }
        // Penyimpanan INTERNAL aplikasi: selalu bisa ditulis dan bisa diambil CI
        // lewat `adb exec-out run-as <paket> tar -cf -`. Folder Android/data tidak
        // bisa di-`adb pull` pada Android 11+ (penyimpanan terbatas).
        val kandidat = listOf(
            File(konteks.filesDir, "tangkapan"),
            File(konteks.getExternalFilesDir(null), "tangkapan")
        )
        var tersimpan = false
        for (folder in kandidat) {
            val jadi = runCatching {
                folder.mkdirs()
                File(folder, "$nama.png").outputStream().use { keluaran ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, keluaran)
                }
            }.isSuccess
            if (jadi) TERSIMPAN.add(File(folder, "$nama.png").absolutePath)
            tersimpan = tersimpan || jadi
        }
        if (!tersimpan) throw AssertionError("tangkapan layar \"$nama\" gagal disimpan")
    }
}
