package com.tanwir.majelisdisplay.remote

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uji sambungan remote **sungguhan** di perangkat: layar (`RemoteServer`) dan
 * operator (`RemoteClient`) dihubungkan lewat soket TCP 127.0.0.1.
 *
 * Ini jawaban atas isu #4–#9. Jejaknya `SocketException: Socket closed` dari
 * thread `remote-client`, dan exception itu dulu tidak tertangkap sehingga
 * Android menutup seluruh aplikasi. Kalau perbaikan Iterasi 52 bocor lagi, tes
 * di sini GAGAL karena exception di thread latar langsung mematikan proses uji.
 *
 * Tiap tes memakai port sendiri supaya soket yang baru ditutup (TIME_WAIT)
 * tidak membuat tes berikutnya gagal.
 */
@RunWith(AndroidJUnit4::class)
class RemoteLoopbackTest {

    private companion object {
        const val KODE = "123456"
        const val PORT_UTAMA = 58131
        const val PORT_KODE_SALAH = 58132
        const val PORT_PUTUS = 58133
        const val PORT_ULANG = 58134
        const val TUNGGU = 15L
    }

    /** Exception yang lolos dari thread latar (penyebab aplikasi mati). */
    private val bocor = AtomicReference<Throwable?>(null)
    private var penanganSemula: Thread.UncaughtExceptionHandler? = null
    private var server: RemoteServer? = null
    private var client: RemoteClient? = null

    @Before
    fun pasangPenjaga() {
        penanganSemula = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, galat ->
            // Hanya thread remote yang dinilai: itulah thread yang dulu mematikan
            // aplikasi. Thread lain tetap diteruskan ke penangan aslinya.
            if (thread.name.startsWith("remote-")) bocor.compareAndSet(null, galat)
            penanganSemula?.uncaughtException(thread, galat)
        }
    }

    @After
    fun bersihkan() {
        runCatching { client?.stop() }
        runCatching { server?.stop() }
        Thread.setDefaultUncaughtExceptionHandler(penanganSemula)
        Thread.sleep(300)
        assertNull("ada exception lolos dari thread remote: ${bocor.get()}", bocor.get())
    }

    @Test
    fun layarMengirimKondisiDanMenerimaPerintah() {
        val kondisi = AtomicReference<RemoteState?>(null)
        val sampai = CountDownLatch(1)
        val perintah = CopyOnWriteArrayList<RemoteCommand>()

        val layar = RemoteServer(port = PORT_UTAMA, pairCode = KODE).apply {
            stateProvider = { RemoteState(index = 2, total = 5, title = "Uji Loopback") }
            onCommand = { perintah.add(it) }
        }
        server = layar
        layar.start()

        val operator = RemoteClient().apply {
            onState = { kondisi.set(it); sampai.countDown() }
        }
        client = operator
        operator.connect("127.0.0.1", PORT_UTAMA, KODE, "Operator Uji")

        assertTrue("layar tidak mengirim kondisi awal", sampai.await(TUNGGU, TimeUnit.SECONDS))
        assertEquals(2, kondisi.get()?.index)
        assertEquals("Uji Loopback", kondisi.get()?.title)

        operator.send(RemoteCommand(cmd = RemoteCommands.NEXT, value = 3))

        val batas = System.currentTimeMillis() + TUNGGU * 1000
        while (perintah.isEmpty() && System.currentTimeMillis() < batas) Thread.sleep(50)
        assertEquals("perintah tidak sampai ke layar", 1, perintah.size)
        assertEquals(RemoteCommands.NEXT, perintah.first().cmd)
        assertEquals("nama operator tidak ikut tercatat", "Operator Uji", perintah.first().who)
    }

    @Test
    fun kodePairingSalahDiberitahu() {
        val tolak = AtomicReference<String?>(null)
        val sampai = CountDownLatch(1)

        val layar = RemoteServer(port = PORT_KODE_SALAH, pairCode = KODE).apply {
            stateProvider = { RemoteState(title = "Tidak boleh tampil") }
        }
        server = layar
        layar.start()

        val dataTerlarang = AtomicReference<RemoteState?>(null)
        val operator = RemoteClient().apply {
            onAuth = { tolak.set(it); sampai.countDown() }
            // Kode salah TIDAK boleh membawa data tayangan. Jangan melempar di
            // sini: callback berjalan di thread remote, dan exception di sana
            // justru mematikan proses uji (persis bug yang sedang diuji).
            onState = { dataTerlarang.set(it) }
        }
        client = operator
        operator.connect("127.0.0.1", PORT_KODE_SALAH, "000000", "Operator Salah")

        assertTrue("layar tidak menjawab kode salah", sampai.await(TUNGGU, TimeUnit.SECONDS))
        assertEquals("rejected", tolak.get())
        assertNull("kode salah tetapi data tayangan terkirim", dataTerlarang.get())
    }

    @Test
    fun putusSaatLayarSedangDibacaTidakMematikanAplikasi() {
        val tersambung = CountDownLatch(1)
        val terputus = CountDownLatch(1)
        val galat = AtomicReference<String?>(null)

        val layar = RemoteServer(port = PORT_PUTUS, pairCode = KODE).apply {
            stateProvider = { RemoteState(title = "Putus") }
        }
        server = layar
        layar.start()

        val operator = RemoteClient().apply {
            onStatus = { status ->
                if (status == "connected") tersambung.countDown()
                if (status == "disconnected") terputus.countDown()
            }
            onError = { galat.set(it) }
        }
        client = operator
        operator.connect("127.0.0.1", PORT_PUTUS, KODE, "Operator Putus")

        assertTrue("operator tidak pernah tersambung", tersambung.await(TUNGGU, TimeUnit.SECONDS))
        // Inilah kejadian nyata pada isu #4–#9: layar berhenti saat operator
        // sedang menunggu baris berikutnya (`readLine`).
        layar.stop()

        assertTrue("operator tidak melaporkan putus", terputus.await(TUNGGU, TimeUnit.SECONDS))
        assertNotNull("alasan gagal tidak dilaporkan ke pengguna", galat.get())
        assertTrue("alasan gagal kosong", galat.get()!!.isNotBlank())
    }

    @Test
    fun operatorDihentikanSaatMembacaLaluBisaDisambungUlang() {
        val tersambung = CountDownLatch(1)
        val kembali = CountDownLatch(1)
        val jumlahSambung = java.util.concurrent.atomic.AtomicInteger(0)

        val layar = RemoteServer(port = PORT_ULANG, pairCode = KODE).apply {
            stateProvider = { RemoteState(title = "Sambung Ulang") }
        }
        server = layar
        layar.start()

        val operator = RemoteClient().apply {
            onStatus = { status ->
                if (status == "connected") {
                    if (jumlahSambung.incrementAndGet() == 1) tersambung.countDown()
                    else kembali.countDown()
                }
            }
        }
        client = operator
        operator.connect("127.0.0.1", PORT_ULANG, KODE, "Operator Ulang")
        assertTrue("sambungan pertama gagal", tersambung.await(TUNGGU, TimeUnit.SECONDS))

        // Menekan "putus" saat klien menunggu data = soket ditutup di tengah
        // `readLine` (jalur yang dulu melempar SocketException ke atas).
        operator.stop()
        Thread.sleep(500)
        assertNull("exception lolos saat operator dihentikan", bocor.get())

        // Layar harus tetap hidup dan menerima operator baru.
        operator.connect("127.0.0.1", PORT_ULANG, KODE, "Operator Ulang")
        assertTrue("tidak bisa menyambung ulang", kembali.await(TUNGGU, TimeUnit.SECONDS))
    }
}
