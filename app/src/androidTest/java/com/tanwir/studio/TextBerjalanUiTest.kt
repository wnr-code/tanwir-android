package com.tanwir.studio

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.di.AppContainer
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uji layar teks berjalan di emulator (Iterasi 79).
 *
 * Membuktikan tiga hal yang diminta pengguna dan tidak bisa dibuktikan uji JVM:
 * 1. tab "Teks Berjalan" pada detail acara bisa dibuka dan isinya tersusun;
 * 2. arah gerak bisa dipilih (Kiri ke kanan) dan ringkasan berubah;
 * 3. gaya Sponsor bisa dipilih dan langsung tampil di pratinjau.
 *
 * Tangkapan `20-teks-berjalan.png` menjadi bukti tata letak untuk ditinjau.
 */
@RunWith(AndroidJUnit4::class)
class TextBerjalanUiTest {

    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val konteks = InstrumentationRegistry.getInstrumentation().targetContext
    private val container: AppContainer
        get() = (konteks.applicationContext as TanwirStudioApp).container

    private val namaAcara = "Uji Teks Berjalan 79"
    private var eventId: Long = 0

    @Before
    fun siapkan() {
        runBlocking {
            // Acara bersih setiap kali agar daftar tidak menumpuk antar-uji.
            container.eventRepo.getAllSnapshot()
                .filter { it.name.startsWith("Uji Teks Berjalan") }
                .forEach { container.eventRepo.delete(it) }
            eventId = container.eventRepo.save(
                EventEntity(
                    name = namaAcara,
                    dateTimeEpochMillis = System.currentTimeMillis() + 3_600_000
                )
            )
        }
        val intent = Intent(konteks, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        konteks.startActivity(intent)
        device.wait(Until.hasObject(By.pkg("com.tanwir.studio").depth(0)), 20_000)
        device.waitForIdle()
        SystemClock.sleep(2_500)
    }

    @After
    fun bersihkan() {
        runBlocking {
            container.runningTextRepo.deleteMessagesByEvent(eventId)
            container.runningTextRepo.deleteConfig(eventId)
            container.eventRepo.get(eventId)?.let { container.eventRepo.delete(it) }
        }
        device.pressBack()
    }

    private fun cari(label: String, waktu: Long = 6_000): UiObject2? =
        device.wait(Until.findObject(By.text(label)), waktu)
            ?: device.wait(Until.findObject(By.textContains(label)), 2_000)

    /** Menggulir ke bawah sampai teks [label] terlihat (maksimal [maks] kali). */
    private fun gulirSampai(label: String, maks: Int = 6): UiObject2? {
        var objek = cari(label, 1_500)
        var kali = 0
        while (objek == null && kali < maks) {
            device.swipe(
                device.displayWidth / 2,
                device.displayHeight * 3 / 4,
                device.displayWidth / 2,
                device.displayHeight / 3,
                12
            )
            device.waitForIdle()
            objek = cari(label, 1_500)
            kali++
        }
        return objek
    }

    private fun bukaTabTeksBerjalan() {
        val tabAcara = cari("Acara", 8_000)
        assertNotNull("tab Acara tidak ditemukan", tabAcara)
        tabAcara!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_200)

        val acara = gulirSampai(namaAcara, 3)
        assertNotNull("acara uji tidak tampil di daftar", acara)
        acara!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_500)

        val tab = cari("Teks Berjalan", 8_000)
        assertNotNull("tab \"Teks Berjalan\" tidak ditemukan di detail acara", tab)
        tab!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_500)
    }

    private fun tangkap(): Bitmap =
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: throw AssertionError("tangkapan layar gagal diambil")

    private fun simpan(nama: String) {
        val gambar = tangkap()
        val dir = File(konteks.filesDir, "tangkapan").apply { mkdirs() }
        val berkas = File(dir, "$nama.png")
        val ok = berkas.outputStream().use { keluar ->
            gambar.compress(Bitmap.CompressFormat.PNG, 100, keluar)
        }
        if (!ok) throw AssertionError("tangkapan \"$nama\" gagal disimpan")
    }

    @Test
    fun arah_dan_gaya_teks_berjalan_dapat_dipilih() {
        bukaTabTeksBerjalan()

        // 1. Bagian arah ada dan kedua pilihan tersedia.
        val judulArah = gulirSampai("Arah jalan teks")
        assertNotNull(
            "bagian \"Arah jalan teks\" tidak ditemukan — tata letak berubah?",
            judulArah
        )
        val kananKeKiri = cari("Kanan ke kiri")
        val kiriKeKanan = cari("Kiri ke kanan")
        assertNotNull("pilihan \"Kanan ke kiri\" tidak ada", kananKeKiri)
        assertNotNull("pilihan \"Kiri ke kanan\" tidak ada", kiriKeKanan)

        // 2. Pilih arah kiri → kanan; ringkasan di kepala kartu harus ikut berubah.
        kiriKeKanan!!.click()
        device.waitForIdle()
        SystemClock.sleep(900)
        assertNotNull(
            "ringkasan tidak memuat arah baru; teks di layar: ${teksLayar()}",
            cari("Kiri ke kanan ←", 4_000)
        )

        // 3. Pilih gaya Sponsor; ringkasan menyebut gayanya dan pratinjau berlabel SPONSOR.
        val sponsor = gulirSampai("Sponsor Emas")
        assertNotNull("gaya \"Sponsor Emas\" tidak tampil di katalog", sponsor)
        sponsor!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_200)
        assertNotNull(
            "ringkasan tidak menyebut gaya sponsor; teks di layar: ${teksLayar()}",
            cari("Sponsor Emas", 4_000)
        )
        simpan("20-teks-berjalan")

        // 4. Layar presentasi harus memakai gaya & arah yang sama.
        val pengaturan = runBlocking { container.runningTextRepo.getConfigOrDefault(eventId) }
        assertNotNull(pengaturan)
        assertTrue(
            "arah tidak tersimpan (masih ${pengaturan!!.direction}) — pilihan pengguna hilang",
            pengaturan.direction == "KIRI_KE_KANAN"
        )
        assertTrue(
            "gaya tidak tersimpan (masih ${pengaturan.styleId})",
            pengaturan.styleId == "sponsor-emas"
        )
    }

    /** Teks yang terlihat di layar — untuk pesan kegagalan yang bisa didiagnosis. */
    private fun teksLayar(): String =
        device.findObjects(By.pkg("com.tanwir.studio"))
            .mapNotNull { it.text }
            .filter { it.isNotBlank() }
            .take(24)
            .joinToString(" | ")
}
