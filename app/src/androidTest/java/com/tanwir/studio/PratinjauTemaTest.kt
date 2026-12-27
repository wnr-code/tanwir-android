package com.tanwir.studio

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.tanwir.studio.data.local.entity.MediaCategory
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.util.MediaStorage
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
 * Uji nyata keluhan Iterasi 77/78: **galeri masih hitam walau tema terang**.
 *
 * Dialog pratinjau media dulu memakai `Color.Black` 94% + teks putih. Uji ini
 * membuktikannya lewat piksel layar, bukan lewat pembacaan kode:
 * 1. tema disetel ke "Modern Minimal" (latar hampir putih) + mode terang;
 * 2. satu berkas media disemai ke folder media + basis data;
 * 3. pratinjau dibuka dari tab Media, lalu piksel latar dialog dibandingkan —
 *    pada tema terang harus **terang**, pada mode gelap harus **gelap**.
 */
@RunWith(AndroidJUnit4::class)
class PratinjauTemaTest {

    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val konteks = InstrumentationRegistry.getInstrumentation().targetContext
    private val container: AppContainer
        get() = (konteks.applicationContext as TanwirStudioApp).container

    private var berkas: File? = null
    private var baris: MediaItemEntity? = null
    private var temaAwal: String? = null
    private var modeAwal: String? = null

    @Before
    fun siapkan() {
        runBlocking {
            val settings = container.settingsRepo.getSnapshot()
            temaAwal = settings?.appThemeId
            modeAwal = settings?.darkMode
            container.settingsRepo.setTheme("minimal")
            container.settingsRepo.setDarkMode("LIGHT")

            val folder = MediaStorage.mediaDir(konteks)
            val file = File(folder, "foto_uji_pratinjau.png")
            // PNG 1×1 piksel (putih) yang sah, cukup untuk memicu AsyncImage.
            if (!file.exists()) {
                file.writeBytes(
                    byteArrayOf(
                        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                        0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                        0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
                        0x08, 0x02, 0x00, 0x00, 0x00, 0x90.toByte(), 0x77, 0x53, 0xDE.toByte(),
                        0x00, 0x00, 0x00, 0x0C, 0x49, 0x44, 0x41, 0x54,
                        0x08, 0xD7.toByte(), 0x63, 0xF8.toByte(), 0xCF.toByte(), 0xC0.toByte(),
                        0x00, 0x00, 0x03, 0x01, 0x01, 0x00, 0x18, 0xDD.toByte(),
                        0x8D.toByte(), 0xB0.toByte(), 0x00, 0x00, 0x00, 0x00,
                        0x49, 0x45, 0x4E, 0x44, 0xAE.toByte(), 0x42, 0x60, 0x82.toByte()
                    )
                )
            }
            berkas = file
            val entri = MediaItemEntity(
                path = file.absolutePath,
                name = file.name,
                category = MediaCategory.FOTO,
                sizeBytes = file.length(),
                addedAt = System.currentTimeMillis()
            )
            container.mediaRepo.upsert(entri)
            baris = entri
        }
        bukaAplikasi()
    }

    @After
    fun bersihkan() {
        runBlocking {
            baris?.let { container.mediaRepo.delete(it) }
            berkas?.delete()
            temaAwal?.let { container.settingsRepo.setTheme(it) }
            modeAwal?.let { container.settingsRepo.setDarkMode(it) }
        }
        device.pressBack()
    }

    private fun bukaAplikasi() {
        val intent = Intent(konteks, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        konteks.startActivity(intent)
        device.wait(Until.hasObject(By.pkg("com.tanwir.studio").depth(0)), 20_000)
        device.waitForIdle()
        SystemClock.sleep(2_500)
    }

    private fun bukaPratinjau() {
        val tab = device.wait(Until.findObject(By.text("Media")), 8_000)
            ?: device.wait(Until.findObject(By.desc("Media")), 6_000)
        assertNotNull("tab Media tidak ditemukan", tab)
        tab!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_500)

        var item = device.wait(Until.findObject(By.textContains("foto_uji_pratinjau")), 5_000)
        var percobaan = 0
        while (item == null && percobaan < 2) {
            device.swipe(
                device.displayWidth / 2,
                device.displayHeight * 2 / 3,
                device.displayWidth / 2,
                device.displayHeight / 4,
                12
            )
            device.waitForIdle()
            item = device.wait(Until.findObject(By.textContains("foto_uji_pratinjau")), 4_000)
            percobaan++
        }
        assertNotNull("berkas uji tidak tampil di galeri", item)
        item!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_500)
        assertNotNull(
            "dialog pratinjau tidak terbuka",
            device.wait(Until.findObject(By.desc("Tutup")), 6_000)
                ?: device.wait(Until.findObject(By.text("Tutup")), 4_000)
        )
    }

    /**
     * Tangkapan layar lewat `uiAutomation` — `UiDevice.takeScreenshot()` sudah
     * dihapus pada UiAutomator 2.3.0 (yang dipakai proyek ini).
     */
    private fun tangkap(): Bitmap =
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: throw AssertionError("tangkapan layar gagal diambil")

    /** Luminans rata-rata beberapa titik di tepi atas layar (latar dialog). */
    private fun luminansLatar(): Double {
        val gambar: Bitmap = tangkap()
        val titik = listOf(
            0.02 to 0.03, 0.5 to 0.03, 0.98 to 0.03,
            0.02 to 0.08, 0.98 to 0.08
        )
        val nilai = titik.map { (fx, fy) ->
            val x = (gambar.width * fx).toInt().coerceIn(0, gambar.width - 1)
            val y = (gambar.height * fy).toInt().coerceIn(0, gambar.height - 1)
            val piksel = gambar.getPixel(x, y)
            val r = (piksel shr 16 and 0xFF) / 255.0
            val g = (piksel shr 8 and 0xFF) / 255.0
            val b = (piksel and 0xFF) / 255.0
            0.2126 * r + 0.7152 * g + 0.0722 * b
        }
        return nilai.average()
    }

    private fun simpan(nama: String) {
        val gambar = tangkap()
        // Penyimpanan internal lebih dulu: bisa diambil CI lewat `run-as`.
        val dir = File(konteks.filesDir, "tangkapan").apply { mkdirs() }
        val berkas = File(dir, "$nama.png")
        val ok = berkas.outputStream().use { keluar ->
            gambar.compress(Bitmap.CompressFormat.PNG, 100, keluar)
        }
        if (!ok) throw AssertionError("tangkapan layar \"$nama\" gagal disimpan")
    }

    @Test
    fun pratinjau_media_mengikuti_tema_terang_pengguna() {
        bukaPratinjau()
        val terang = luminansLatar()
        simpan("18-pratinjau-tema-terang")
        assertTrue(
            "latar pratinjau masih gelap (luminans %.2f) padahal tema terang".format(terang),
            terang > 0.5
        )
    }

    @Test
    fun pratinjau_media_ikut_gelap_saat_mode_gelap_dipilih() {
        runBlocking {
            container.settingsRepo.setDarkMode("DARK")
            container.settingsRepo.setTheme("luxury")
        }
        device.waitForIdle()
        SystemClock.sleep(1_500)
        bukaPratinjau()
        val gelap = luminansLatar()
        simpan("18b-pratinjau-tema-gelap")
        assertTrue(
            "latar pratinjau terang (luminans %.2f) padahal mode gelap".format(gelap),
            gelap < 0.35
        )
    }

    @Test
    fun tab_media_terbuka_dan_berkas_uji_terdaftar() {
        assertEquals("com.tanwir.studio", device.currentPackageName)
        val terdaftar = runBlocking { container.mediaRepo.allPaths() }
        assertTrue(
            "berkas uji tidak terdaftar di basis data",
            terdaftar.any { it.endsWith("foto_uji_pratinjau.png") }
        )
    }
}
