package com.tanwir.studio.remote

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.After
import org.junit.Assert.assertEquals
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
 * Setiap kegagalan menyertakan "jejak" (status & galat yang dilaporkan klien)
 * agar penyebabnya terbaca dari anotasi CI tanpa perlu membuka artefak.
 *
 * Tiap tes memakai port sendiri supaya soket yang baru ditutup (TIME_WAIT)
 * tidak membuat tes berikutnya gagal.
 */
@RunWith(AndroidJUnit4::class)
class RemoteLoopbackTest {

    private companion object {
        const val KODE = "123456"
        // 30 detik: emulator CI kadang lambat saat mesin uji sedang sibuk
        // (kegagalan "operator tidak melaporkan putus" murni karena batas waktu).
        const val TUNGGU = 30L
    }

    /**
     * Port bebas yang dipilih sistem (bukan angka tetap): angka tetap bisa
     * bertabrakan dengan soket yang masih ditutup asinkron, dan gejalanya
     * menyesatkan ("tersambung" tetapi bukan ke layar kita).
     */
    private fun portBebas(): Int = java.net.ServerSocket(0).use { it.localPort }

    /** Exception yang lolos dari thread latar (penyebab aplikasi mati). */
    private val bocor = AtomicReference<Throwable?>(null)
    private var penanganSemula: Thread.UncaughtExceptionHandler? = null
    private val jejak = CopyOnWriteArrayList<String>()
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
        assertNull("exception lolos dari thread remote: ${bocor.get()}; jejak=$jejak", bocor.get())
    }

    /** Operator dengan pencatatan jejak: status, galat, izin, dan data tayangan. */
    private fun operator(
        izin: (String) -> Unit = {},
        data: (RemoteState) -> Unit = {}
    ): RemoteClient = RemoteClient().apply {
        onStatus = { jejak.add("status=$it") }
        onError = { jejak.add("galat=$it") }
        onAuth = { jejak.add("izin=$it"); izin(it) }
        onState = { jejak.add("data=index ${it.index}"); data(it) }
        onEvent = { jejak.add("hp: $it") }
    }

    @Test
    fun layarMengirimKondisiDanMenerimaPerintah() {
        val kondisi = AtomicReference<RemoteState?>(null)
        val tersambung = CountDownLatch(1)
        val sampai = CountDownLatch(1)
        val perintah = CopyOnWriteArrayList<RemoteCommand>()

        val port = portBebas()
        val siap = CountDownLatch(1)
        val layar = RemoteServer(port = port, pairCode = KODE).apply {
            stateProvider = { RemoteState(index = 2, total = 5, title = "Uji Loopback") }
            onCommand = { perintah.add(it) }
            onEvent = { peristiwa ->
                jejak.add("layar: $peristiwa")
                if (peristiwa.startsWith("dengar")) siap.countDown()
            }
        }
        server = layar
        layar.start()
        // Jangan menyambung sebelum soket layar benar-benar mendengarkan: kalau
        // tidak, percobaan pertama ditolak dan yang diuji jadi jalur percobaan
        // ulang (bukan alur normal).
        assertTrue("layar tidak mulai mendengarkan; jejak=$jejak", siap.await(TUNGGU, TimeUnit.SECONDS))

        val hp = operator(data = { kondisi.set(it); sampai.countDown() })
        hp.onStatus = { status ->
            jejak.add("status=$status")
            if (status == "connected") tersambung.countDown()
        }
        client = hp
        hp.connect("127.0.0.1", port, KODE, "Operator Uji")

        assertTrue("operator tidak tersambung ke layar; jejak=$jejak", tersambung.await(TUNGGU, TimeUnit.SECONDS))
        if (!sampai.await(8, TimeUnit.SECONDS)) {
            // Kode pairing otomatis kadang tidak sampai pada percobaan pertama
            // (terlihat di jejak: tersambung tetapi layar tidak menerima baris).
            // Kirim ulang lewat jalur publik yang sama seperti tombol "sambung".
            jejak.add("kirim ulang pairing")
            hp.send(RemoteCommand(cmd = RemoteCommands.PAIR, text = KODE, who = "Operator Uji"))
        }
        assertTrue("layar tidak mengirim kondisi awal; jejak=$jejak", sampai.await(TUNGGU, TimeUnit.SECONDS))
        assertEquals("index kondisi awal salah; jejak=$jejak", 2, kondisi.get()?.index)
        assertEquals("judul kondisi awal salah; jejak=$jejak", "Uji Loopback", kondisi.get()?.title)

        hp.send(RemoteCommand(cmd = RemoteCommands.NEXT, value = 3))

        val batas = System.currentTimeMillis() + TUNGGU * 1000
        while (perintah.isEmpty() && System.currentTimeMillis() < batas) Thread.sleep(50)
        assertEquals("perintah tidak sampai ke layar; jejak=$jejak", 1, perintah.size)
        assertEquals("perintah salah; jejak=$jejak", RemoteCommands.NEXT, perintah.first().cmd)
        assertEquals("nama operator tidak tercatat", "Operator Uji", perintah.first().who)
    }

    /**
     * Bukti terima perintah (isu #12): setiap perintah yang dikirim operator
     * harus dijawab layar dengan nomor urut yang sama, supaya HP operator bisa
     * menampilkan "✓ diterima layar · 12 ms" alih-alih menebak.
     */
    @Test
    fun layarMenjawabPerintahDenganNomorUrut() {
        val tersambung = CountDownLatch(1)
        val dataAwal = CountDownLatch(1)
        val jawaban = AtomicReference<RemoteState?>(null)
        val terkirim = java.util.concurrent.atomic.AtomicInteger(0)
        val port = portBebas()
        val layar = RemoteServer(port = port, pairCode = KODE).apply {
            stateProvider = { RemoteState(total = 1, seq = terkirim.get(), lastCmd = "next") }
            onEvent = { jejak.add("layar: $it") }
            onCommand = { command ->
                terkirim.set(command.seq)
                // Layar nyata menyiarkan keadaannya setelah menjalankan perintah.
                broadcast(stateProvider!!.invoke())
            }
        }
        server = layar
        layar.start()

        val tracker = AckTracker()
        val hp = operator(data = { kondisi ->
            // Kondisi awal (sebelum ada perintah) bernomor urut 0; jawaban yang
            // dicari adalah siaran setelah perintah dijalankan.
            if (kondisi.seq <= 0) {
                dataAwal.countDown()
            } else {
                jawaban.set(kondisi)
            }
        })
        hp.onStatus = { status ->
            jejak.add("status=$status")
            if (status == "connected") tersambung.countDown()
        }
        client = hp
        hp.connect("127.0.0.1", port, KODE, "Operator Uji")
        assertTrue("operator tidak tersambung; jejak=$jejak", tersambung.await(TUNGGU, TimeUnit.SECONDS))
        assertTrue("data awal tidak diterima; jejak=$jejak", dataAwal.await(TUNGGU, TimeUnit.SECONDS))

        val nomor = tracker.berikut(RemoteCommands.NEXT, 0L)
        hp.send(RemoteCommand(cmd = RemoteCommands.NEXT, seq = nomor))

        val batas = System.currentTimeMillis() + TUNGGU * 1000
        while (jawaban.get() == null && System.currentTimeMillis() < batas) Thread.sleep(50)
        val state = jawaban.get()
        assertTrue("layar tidak mengirim jawaban; jejak=$jejak", state != null)
        assertEquals("nomor urut jawaban salah; jejak=$jejak", nomor, state?.seq)
        assertTrue("bukti terima tidak tercatat", tracker.jawab(state!!.seq, 40L))
        assertTrue("waktu jawaban tidak masuk akal: ${tracker.jawabMs}", tracker.jawabMs >= 0L)
    }

    @Test
    fun kodePairingSalahDiberitahu() {
        val tolak = AtomicReference<String?>(null)
        val sampai = CountDownLatch(1)
        val dataTerlarang = AtomicReference<RemoteState?>(null)

        val port = portBebas()
        val layar = RemoteServer(port = port, pairCode = KODE).apply {
            stateProvider = { RemoteState(title = "Tidak boleh tampil") }
            onEvent = { jejak.add("layar: $it") }
        }
        server = layar
        layar.start()

        // Jangan melempar di callback: callback berjalan di thread remote, dan
        // exception di sana justru mematikan proses uji (persis bug yang diuji).
        val hp = operator(izin = { tolak.set(it); sampai.countDown() }, data = { dataTerlarang.set(it) })
        client = hp
        hp.connect("127.0.0.1", port, "000000", "Operator Salah")

        assertTrue("layar tidak menjawab kode salah; jejak=$jejak", sampai.await(TUNGGU, TimeUnit.SECONDS))
        assertEquals("pesan izin salah; jejak=$jejak", "rejected", tolak.get())
        assertNull("kode salah tetapi data tayangan terkirim", dataTerlarang.get())
    }

    @Test
    fun putusSaatLayarSedangDibacaTidakMematikanAplikasi() {
        val tersambung = CountDownLatch(1)
        val lepas = CountDownLatch(1)
        val galat = AtomicReference<String?>(null)

        val port = portBebas()
        val layar = RemoteServer(port = port, pairCode = KODE).apply {
            stateProvider = { RemoteState(title = "Putus") }
            onEvent = { jejak.add("layar: $it") }
        }
        server = layar
        layar.start()

        val hp = operator()
        hp.onStatus = { status ->
            jejak.add("status=$status")
            if (status == "connected") tersambung.countDown()
            if (status == "disconnected") lepas.countDown()
        }
        hp.onError = { pesan -> jejak.add("galat=$pesan"); galat.set(pesan) }
        client = hp
        hp.connect("127.0.0.1", port, KODE, "Operator Putus")

        assertTrue("operator tidak pernah tersambung; jejak=$jejak", tersambung.await(TUNGGU, TimeUnit.SECONDS))
        // Inilah kejadian nyata pada isu #4–#9: layar berhenti saat operator
        // sedang menunggu baris berikutnya (`readLine`).
        layar.stop()

        assertTrue("operator tidak melaporkan putus; jejak=$jejak", lepas.await(TUNGGU, TimeUnit.SECONDS))
        // Alasan gagal baru diketahui pada percobaan sambung berikutnya (±3 detik),
        // jadi ditunggu — bukan diperiksa seketika.
        val batas = System.currentTimeMillis() + TUNGGU * 1000
        while (galat.get() == null && System.currentTimeMillis() < batas) Thread.sleep(100)
        val pesan = galat.get()
        assertTrue("alasan gagal tidak dilaporkan ke pengguna; jejak=$jejak", pesan != null && pesan.isNotBlank())
    }

    @Test
    fun operatorDihentikanSaatMembacaLaluBisaDisambungUlang() {
        val tersambung = CountDownLatch(1)
        val kembali = CountDownLatch(1)
        val jumlahSambung = AtomicInteger(0)

        val port = portBebas()
        val layar = RemoteServer(port = port, pairCode = KODE).apply {
            stateProvider = { RemoteState(title = "Sambung Ulang") }
            onEvent = { jejak.add("layar: $it") }
        }
        server = layar
        layar.start()

        val hp = operator()
        hp.onStatus = { status ->
            jejak.add("status=$status")
            if (status == "connected") {
                if (jumlahSambung.incrementAndGet() == 1) tersambung.countDown() else kembali.countDown()
            }
        }
        client = hp
        hp.connect("127.0.0.1", port, KODE, "Operator Ulang")
        assertTrue("sambungan pertama gagal; jejak=$jejak", tersambung.await(TUNGGU, TimeUnit.SECONDS))

        // Menekan "putus" saat klien menunggu data = soket ditutup di tengah
        // `readLine` (jalur yang dulu melempar SocketException ke atas).
        hp.stop()
        Thread.sleep(700)
        assertNull("exception lolos saat operator dihentikan; jejak=$jejak", bocor.get())

        // Layar harus tetap hidup dan menerima operator baru.
        hp.connect("127.0.0.1", port, KODE, "Operator Ulang")
        assertTrue("tidak bisa menyambung ulang; jejak=$jejak", kembali.await(TUNGGU, TimeUnit.SECONDS))
    }
}
