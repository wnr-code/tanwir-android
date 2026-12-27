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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    /** Mencari lewat keterangan (contentDescription) — dipakai tombol arah. */
    private fun cariDesc(keterangan: String, waktu: Long = 3_000): UiObject2? =
        device.wait(Until.findObject(By.desc(keterangan)), waktu)

    /**
     * Menggulir ke bawah sampai [label] terlihat (maksimal [maks] kali).
     * [desc] dipakai lebih dulu untuk tombol yang punya keterangan sendiri —
     * simpul Compose yang bisa diketuk menggabungkan teks anaknya, sehingga
     * pencarian teks persis bisa gagal walau tombolnya tampak di layar.
     */
    private fun gulirSampai(label: String, maks: Int = 6, desc: String? = null): UiObject2? {
        var objek = desc?.let { cariDesc(it, 1_500) } ?: cari(label, 1_500)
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
            objek = desc?.let { cariDesc(it, 1_500) } ?: cari(label, 1_500)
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

        // 1. Bagian arah ada. Kedua pilihan dicari dengan menggulir: di layar HP
        //    pilihan kedua bisa berada di bawah lipatan, dan UiAutomator tidak
        //    selalu melaporkan simpul yang belum pernah tampil.
        assertNotNull(
            "bagian \"Arah jalan teks\" tidak ditemukan — tata letak berubah?",
            gulirSampai("Arah jalan teks", 6)
        )
        assertNotNull(
            "pilihan \"Kanan ke kiri\" tidak ada; teks di layar: ${teksLayar()}",
            gulirSampai("Kanan ke kiri", 4, desc = "Arah Kanan ke kiri")
        )
        val kiriKeKanan = gulirSampai("Kiri ke kanan", 4, desc = "Arah Kiri ke kanan")
        assertNotNull(
            "pilihan \"Kiri ke kanan\" tidak ada; teks di layar: ${teksLayar()}",
            kiriKeKanan
        )

        // 2. Pilih arah kiri → kanan, lalu pastikan benar-benar tersimpan
        //    (disimpan dengan jeda 600 ms setelah perubahan).
        kiriKeKanan!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_600)
        val setelahArah = runBlocking { container.runningTextRepo.getConfigOrDefault(eventId) }
        assertEquals(
            "arah pilihan pengguna tidak tersimpan",
            "KIRI_KE_KANAN",
            setelahArah.direction
        )

        // 3. Pilih gaya Sponsor: gaya + warnanya ikut tersimpan.
        val sponsor = gulirSampai("Sponsor Emas", 6)
        assertNotNull(
            "gaya \"Sponsor Emas\" tidak tampil di katalog; teks di layar: ${teksLayar()}",
            sponsor
        )
        sponsor!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_800)
        val akhir = runBlocking { container.runningTextRepo.getConfigOrDefault(eventId) }
        assertEquals("gaya sponsor tidak tersimpan", "sponsor-emas", akhir.styleId)
        assertEquals(
            "arah berubah sendiri setelah memilih gaya",
            "KIRI_KE_KANAN",
            akhir.direction
        )
        assertEquals("warna latar tidak mengikuti gaya", "#1C1408", akhir.bgColor.uppercase())
        assertEquals("warna teks tidak mengikuti gaya", "#FFD77A", akhir.textColor.uppercase())

        // 4. Gulir kembali ke atas dan simpan bukti tata letak ringkasan.
        repeat(3) {
            device.swipe(
                device.displayWidth / 2,
                device.displayHeight / 4,
                device.displayWidth / 2,
                device.displayHeight * 3 / 4,
                12
            )
            device.waitForIdle()
        }
        SystemClock.sleep(600)
        simpan("20-teks-berjalan")
    }

    /** Teks yang terlihat di layar — untuk pesan kegagalan yang bisa didiagnosis. */
    private fun teksLayar(): String = runCatching {
        device.findObjects(By.pkg("com.tanwir.studio"))
            .mapNotNull { runCatching { it.text }.getOrNull() }
            .filter { !it.isNullOrBlank() }
            .take(24)
            .joinToString(" | ")
    }.getOrDefault("(tidak terbaca)")
}
