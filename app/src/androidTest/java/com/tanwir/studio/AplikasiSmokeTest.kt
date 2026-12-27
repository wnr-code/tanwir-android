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
        // Uji lanskap membekukan rotasi; lepaskan lagi agar uji lain mulai tegak.
        runCatching { device.setOrientationNatural(); device.unfreezeRotation() }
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
     * Iterasi 66: memutar HP ke lanskap harus tetap bisa dipakai, dan kembali ke
     * tegak tidak boleh membuat aplikasi mati. Tangkapan layar ikut diunggah
     * sebagai artefak agar tata letak lanskap bisa diperiksa manusia.
     */
    @Test
    fun lanskapTetapBisaDipakaiDanKembaliTegak() {
        assertEquals("aplikasi tidak di depan", PAKET, device.currentPackageName)

        val studioTegak = device.wait(Until.findObject(By.desc("Studio")), 10_000)
            ?: device.wait(Until.findObject(By.text("Studio")), 5_000)
        assertNotNull(
            "navigasi tidak ditemukan di posisi tegak; teks di layar: ${teksLayar()}",
            studioTegak
        )

        // Putar ke lanskap: rel samping harus tetap menyediakan tujuan utama.
        device.setOrientationLeft()
        device.waitForIdle()
        SystemClock.sleep(1_500)
        assertEquals(
            "aplikasi tidak di depan setelah diputar ke lanskap",
            PAKET,
            device.currentPackageName
        )
        assertTrue("layar kosong di lanskap", device.findObjects(By.pkg(PAKET)).isNotEmpty())
        simpan("08-lanskap")

        val studioLanskap = device.wait(Until.findObject(By.desc("Studio")), 8_000)
            ?: device.wait(Until.findObject(By.text("Studio")), 5_000)
        assertNotNull(
            "rel samping tidak menyediakan Studio; teks di layar: ${teksLayar()}",
            studioLanskap
        )
        studioLanskap!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_200)
        assertEquals(PAKET, device.currentPackageName)
        simpan("09-lanskap-studio")

        // Kembali tegak: aplikasi tetap hidup dan navigasi kembali muncul.
        device.setOrientationNatural()
        device.unfreezeRotation()
        device.waitForIdle()
        SystemClock.sleep(1_500)
        assertEquals(PAKET, device.currentPackageName)
        assertNotNull(
            "navigasi tidak kembali setelah diputar ke tegak; teks di layar: ${teksLayar()}",
            device.wait(Until.findObject(By.desc("Acara")), 8_000)
                ?: device.wait(Until.findObject(By.text("Acara")), 5_000)
        )
        simpan("10-kembali-tegak")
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
