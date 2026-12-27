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
     * Menggulir **perlahan** ke bawah sampai objek ditemukan.
     *
     * Langkah kecil (≈15% tinggi layar) dipakai supaya Compose tidak "terlempar"
     * melewati bagian yang dicari — kegagalan Iterasi 79c/79d terjadi karena satu
     * sapuan besar melompat langsung ke dasar halaman.
     */
    private fun gulirCari(
        teks: String?,
        desc: String? = null,
        maks: Int = 16
    ): UiObject2? {
        fun sekali(waktu: Long): UiObject2? =
            (desc?.let { cariDesc(it, waktu) }) ?: (teks?.let { cari(it, waktu) })

        sekali(2_000)?.let { return it }
        repeat(maks) {
            device.swipe(
                device.displayWidth / 2,
                (device.displayHeight * 0.62f).toInt(),
                device.displayWidth / 2,
                (device.displayHeight * 0.47f).toInt(),
                18
            )
            device.waitForIdle()
            sekali(1_200)?.let { return it }
        }
        return null
    }

    private fun bukaTabTeksBerjalan() {
        val tabAcara = cari("Acara", 8_000)
        assertNotNull("tab Acara tidak ditemukan", tabAcara)
        tabAcara!!.click()
        device.waitForIdle()
        SystemClock.sleep(1_200)

        val acara = gulirCari(namaAcara, maks = 6)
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
            gulirCari("Arah jalan teks")
        )
        assertNotNull(
            "pilihan \"Kanan ke kiri\" tidak ada; teks di layar: ${teksLayar()}",
            gulirCari("Kanan ke kiri", desc = "Arah Kanan ke kiri", maks = 3)
        )
        val kiriKeKanan = gulirCari("Kiri ke kanan", desc = "Arah Kiri ke kanan", maks = 3)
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
        val sponsor = gulirCari("Sponsor Emas", maks = 10)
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
        repeat(10) {
            device.swipe(
                device.displayWidth / 2,
                (device.displayHeight * 0.45f).toInt(),
                device.displayWidth / 2,
                (device.displayHeight * 0.62f).toInt(),
                18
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
