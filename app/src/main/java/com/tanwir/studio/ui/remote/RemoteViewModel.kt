package com.tanwir.studio.ui.remote

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.domain.KameraJendela
import com.tanwir.studio.remote.DEFAULT_REMOTE_PORT
import com.tanwir.studio.remote.DiscoveryInfo
import com.tanwir.studio.remote.DiscoveryListener
import com.tanwir.studio.remote.RemoteCameraStreamer
import com.tanwir.studio.remote.AckTracker
import com.tanwir.studio.data.report.BugReportRelay
import com.tanwir.studio.remote.DiagnosaRemote
import com.tanwir.studio.remote.IsiDiagnosa
import com.tanwir.studio.remote.KeadaanSambungan
import com.tanwir.studio.remote.PapanSambungan
import com.tanwir.studio.remote.RemoteClient
import com.tanwir.studio.remote.RemoteCommand
import com.tanwir.studio.remote.RemoteCommands
import com.tanwir.studio.remote.RemoteLabels
import com.tanwir.studio.remote.RemoteJson
import com.tanwir.studio.remote.RemoteState
import com.tanwir.studio.ui.onboarding.StepFlags
import com.tanwir.studio.util.NetworkUtils
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Satu perangkat layar (TV/proyektor/HP presentasi) yang dikendalikan HP ini.
 * Tiap layar punya sambungan sendiri, jadi satu HP dapat mengendalikan
 * beberapa layar sekaligus — mis. proyektor utama, TV selasar, dan layar
 * ruang panitia pada acara besar.
 */
class LayarSession(
    val id: String,
    nama: String,
    host: String,
    kode: String = "",
    operator: String = "",
    port: Int = DEFAULT_REMOTE_PORT
) {
    var nama by mutableStateOf(nama)
    var host by mutableStateOf(host)
    var kode by mutableStateOf(kode)
    var operator by mutableStateOf(operator)
    var port by mutableStateOf(port)

    val client = RemoteClient()

    var status by mutableStateOf("disconnected")
    var state by mutableStateOf<RemoteState?>(null)

    /** Pesan bila layar menolak sambungan (mis. "rejected" = kode pairing salah). */
    var pesanAuth by mutableStateOf("")
        private set
    /** Alasan gagal sambungan terakhir (kosong bila tidak ada). */
    var galat by mutableStateOf("")

    /** True bila layar ini sedang tersambung DAN berwenang mengirim perintah. */
    val terhubung: Boolean get() = status == "connected" && pesanAuth.isBlank()

    /**
     * True bila layar sudah benar-benar mengirim datanya setelah pairing.
     * Dulu [terhubung] langsung bernilai true begitu soket tersambung, sehingga
     * panel remote menampilkan angka bawaan seolah "data palsu" walau layar
     * belum/tidak pernah menjawab (keluhan isu #12).
     */
    var siap by mutableStateOf(false)
        private set

    /** Pencatat bukti terima perintah (nomor urut ↔ jawaban layar). */
    private val ack = AckTracker()

    /** Nama perintah terakhir yang dikirim operator. */
    var ackCmd by mutableStateOf("")
        private set
    /** Waktu jawaban layar untuk perintah terakhir (ms), -1 = belum dijawab. */
    var ackMs by mutableStateOf(-1L)
        private set
    /** True bila perintah terakhir tidak dijawab layar sampai batas waktu. */
    var ackHilang by mutableStateOf(false)
        private set

    /**
     * Waktu (elapsedRealtime) data terakhir diterima dari layar. Dipakai untuk
     * memastikan banner "siap" tidak bertahan walau layar sudah diam
     * (Iterasi 83 — status tidak boleh menyesatkan).
     */
    var terakhirDataMs by mutableStateOf(0L)
        private set

    /**
     * True bila data layar masih segar (denyut tiap 3 detik, batas 8 detik).
     * Nilainya diperbarui oleh [periksaAck] (dipanggil tiap 400 ms oleh layar
     * Remote) supaya banner ikut berubah sendiri saat layar diam — bukan hanya
     * saat ada data baru masuk.
     */
    var segar by mutableStateOf(false)
        private set

    /** Potret keadaan untuk [PapanSambungan] — satu sumber kebenaran untuk UI. */
    fun keadaan(): KeadaanSambungan = KeadaanSambungan(
        host = host,
        status = status,
        kodeSalah = kodeSalah,
        terhubung = terhubung,
        siap = siap,
        segar = segar,
        ackHilang = ackHilang,
        ackCmd = ackCmd,
        ackMs = ackMs,
        galat = galat
    )

    /** Kalimat + warna status untuk banner (dihitung di [PapanSambungan]). */
    fun pesanStatus(): com.tanwir.studio.remote.PesanSambungan =
        PapanSambungan.pesan(keadaan())

    /**
     * Jejak sambungan ber-arah (Iterasi 84). Dulu jejak hanya berisi baris
     * mentah data dari layar, sehingga operator menyimpulkan "layar malah
     * mengirim data ke remote". Sekarang arahnya tertulis (→ / ←) dan perintah
     * operator tidak tenggelam.
     */
    private val jejakSambungan = com.tanwir.studio.remote.JejakSambungan()

    /** Salinan jejak untuk UI (terlama → terbaru) — diganti utuh, aman dari thread lain. */
    var jejak by mutableStateOf<List<String>>(emptyList())
        private set

    /** Ringkasan arah data: "perintah terkirim N · dijawab M · data dari layar K". */
    fun ringkasanArah(): String = jejakSambungan.ringkasan()

    /** Penanda sesi aplikasi layar terakhir yang pernah menjawab. */
    var sesiLayar by mutableStateOf("")
        private set

    /** True bila layar menjawab dari sesi yang berbeda (aplikasi layar dibuka ulang). */
    var sesiBerganti by mutableStateOf(false)
        private set

    /** True bila kode pairing ditolak layar. */
    val kodeSalah: Boolean get() = pesanAuth == "rejected"

    /**
     * Menghapus tanda "kode pairing ditolak" setelah operator memperbaiki kodenya
     * (Iterasi 83). Tanpa ini banner tetap merah sampai data pertama masuk, sehingga
     * operator mengira kode barunya juga salah.
     */
    fun bersihkanPenolakan() {
        pesanAuth = ""
        galat = ""
    }

    /**
     * Kirim satu perintah dengan nomor urut sendiri, lalu catat sebagai
     * "menunggu jawaban layar" sehingga UI bisa menampilkan bukti terima.
     */
    fun kirim(command: RemoteCommand) {
        // Perintah internal (denyut, pairing, gambar kamera) tidak diberi nomor
        // bukti terima: kalau diberi, banner berubah puluhan kali per detik.
        val perluAck = command.cmd !in RemoteCommands.tanpaNotice
        val bernomor = if (command.seq > 0 || !perluAck) command else {
            ackCmd = RemoteLabels.nama(command.cmd)
            ackMs = -1L
            ackHilang = false
            command.copy(seq = ack.berikut(command.cmd, android.os.SystemClock.elapsedRealtime()))
        }
        // Iterasi 83: hasil kirim diperiksa. Dulu `send` mengembalikan Unit,
        // sehingga perintah yang tidak pernah terkirim tetap tampak normal.
        if (!client.send(bernomor)) {
            ackHilang = true
            galat = PapanSambungan.alasanTidakTerkirim(keadaan())
            // Baris jejak "tidak terkirim" ditulis oleh client.onGagalKirim, jadi
            // tidak diulang di sini (dulu jejak penuh pesan kembar).
        } else if (galat.isNotBlank() && status == "connected") {
            galat = ""
        }
    }

    /** Periksa batas waktu jawaban (dipanggil berkala oleh layar Remote). */
    fun periksaAck(sekarang: Long = android.os.SystemClock.elapsedRealtime()) {
        if (ack.periksa(sekarang)) ackHilang = true
        val baru = PapanSambungan.masihSegar(sekarang, terakhirDataMs)
        if (baru != segar) segar = baru
    }

    /**
     * Dipanggil saat operator menekan tombol tetapi sambungan belum siap.
     * Menuliskan alasan yang bisa dibaca manusia, jadi tombol tidak pernah
     * "diam saja" tanpa penjelasan.
     */
    fun catatAlasanTidakTerkirim() {
        galat = PapanSambungan.alasanTidakTerkirim(keadaan())
        catatJejak("tombol ditekan tanpa sambungan: $galat")
    }

    private fun catatJejak(teks: String) {
        jejakSambungan.catatan(teks)
        segarkanJejak()
    }

    /** Salin isi jejak ber-arah ke state UI (satu penugasan utuh). */
    private fun segarkanJejak() {
        jejak = jejakSambungan.hasil()
    }

    /** Ringkasan tampilan layar: "Slide 3/12 · Judul". */
    fun ringkas(): String {
        if (kodeSalah) return "Kode pairing salah — perbaiki di tombol ⚙"
        if (galat.isNotBlank() && status != "connected") return "$galat — coba lagi"
        val s = state ?: return if (status == "connected") "Tersambung, menunggu data layar…" else "Belum tersambung"
        val judul = s.slides.getOrNull(s.index)?.title?.ifBlank { s.title } ?: s.title
        return "Slide ${s.index + 1}/${s.total} · ${judul.ifBlank { "—" }}"
    }
    // --- Inisialisasi dipindah ke akhir kelas (perbaikan kerusakan) ---
    // Seluruh properti state Compose WAJIB sudah terbentuk sebelum blok init
    // berjalan. Bila init berada di atas deklarasi, penulisan state mengenai
    // delegasi yang masih null -> NullPointerException, aplikasi tertutup.
    init {
        client.onStatus = { baru ->
            status = baru
            if (baru != "connected") {
                siap = false
                terakhirDataMs = 0L
                segar = false
                ack.reset()
                ackMs = -1L
                ackHilang = false
            }
        }
        client.onState = { baru ->
            state = baru
            terakhirDataMs = android.os.SystemClock.elapsedRealtime()
            segar = true
            // Data pertama yang masuk setelah pairing = layar benar-benar siap.
            siap = true
            // Data tayangan hanya dikirim layar bila operator berwenang.
            if (pesanAuth.isNotBlank()) pesanAuth = ""
            // Jejak: sebutkan isinya (slide ke berapa), bukan JSON mentah.
            val isi = if (baru.total > 0) "keadaan #${baru.seq} · slide ${baru.index + 1}/${baru.total}"
            else "keadaan #${baru.seq} · layar tanpa acara"
            jejakSambungan.dariLayar(isi)
            // Sesi layar: penanda aplikasi layar saat ini. Berganti = layar
            // dibuka ulang, sehingga sambungan lama bisa jadi "hidup tapi tuli".
            if (baru.sesi.isNotBlank()) {
                if (sesiLayar.isNotBlank() && sesiLayar != baru.sesi) {
                    sesiBerganti = true
                    jejakSambungan.catatan("sesi layar berganti ($sesiLayar → ${baru.sesi})")
                }
                sesiLayar = baru.sesi
            }
            segarkanJejak()
            if (ack.jawab(baru.seq, android.os.SystemClock.elapsedRealtime())) {
                ackMs = ack.jawabMs
                ackHilang = false
                jejakSambungan.jawaban(ackMs)
                segarkanJejak()
            }
        }
        client.onEvent = { teks -> catatJejak(teks) }
        // Bukti arah: baris ini hanya muncul bila tulisan benar-benar sampai ke
        // soket — inilah yang membedakan "tombol tidak mengirim" dari
        // "perintah terkirim tetapi layar tidak menjawab".
        client.onKirim = { cmd, denyut ->
            when {
                denyut || cmd == com.tanwir.studio.remote.RemoteCommands.GET_STATE ->
                    jejakSambungan.denyut(true)
                cmd == com.tanwir.studio.remote.RemoteCommands.PAIR ->
                    jejakSambungan.catatan("mengirim kode pairing")
                // Gambar kamera ±5/detik: kalau dihitung, jejak dan angka
                // "perintah terkirim" jadi menyesatkan.
                cmd == com.tanwir.studio.remote.RemoteCommands.CAMERA_FRAME -> Unit
                else -> jejakSambungan.keLayar(RemoteLabels.nama(cmd))
            }
            segarkanJejak()
        }
        client.onGagalKirim = { cmd, denyut, alasan ->
            when {
                denyut || cmd == com.tanwir.studio.remote.RemoteCommands.GET_STATE ->
                    jejakSambungan.denyut(false)
                cmd == com.tanwir.studio.remote.RemoteCommands.CAMERA_FRAME -> Unit
                else -> jejakSambungan.gagal(RemoteLabels.nama(cmd), alasan)
            }
            segarkanJejak()
        }
        client.onAuth = { kode ->
            pesanAuth = kode
            status = "denied"
        }
        // Alasan gagal terakhir — ditampilkan dalam bahasa awam pada ringkasan layar.
        client.onError = { alasan -> galat = alasan }
    }

}

/** Satu kamera yang dapat dipakai operator (kamera HP ini atau kamera layar). */
class KameraSlot(
    val id: String,
    nama: String,
    depan: Boolean
) {
    var nama by mutableStateOf(nama)
    var depan by mutableStateOf(depan)
}

class RemoteViewModel(private val container: AppContainer) : ViewModel() {
    companion object {
        const val REMOTE_PORT = DEFAULT_REMOTE_PORT
        private const val PREFS = "remote_prefs"
        private const val KEY_HOST = "host"
        private const val KEY_CODE = "code"
        private const val KEY_WHO = "who"
        private const val KEY_PORT = "port"
        private const val KEY_LAYAR = "daftar_layar"
        private const val KEY_KAMERA = "daftar_kamera"
        private const val KEY_KAMERA_AKTIF = "kamera_aktif"
        private const val KEY_PILIHAN = "layar_pilihan"
        private const val KEY_KUALITAS = "kualitas_kamera"
        private const val KEY_CERMIN = "cermin_kamera"
        private const val KEY_SLOT = "slot_kamera"
        private const val SEP = "\u001F"
        private val NAMA_LAYAR = listOf(
            "Layar 1", "Layar 2", "Layar 3", "Layar 4", "Layar 5", "Layar 6"
        )
    }

    private val prefs =
        container.appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ------------------------------------------------------- isian draf tambah
    var host by mutableStateOf(prefs.getString(KEY_HOST, "") ?: "")
        private set

    var pairCode by mutableStateOf(prefs.getString(KEY_CODE, "") ?: "")
        private set

    var operatorName by mutableStateOf(prefs.getString(KEY_WHO, "") ?: "")
        private set

    /** Port draf untuk layar yang baru ditambahkan (dari QR/pencarian). */
    var portDraf by mutableStateOf(prefs.getInt(KEY_PORT, DEFAULT_REMOTE_PORT))
        private set

    // ------------------------------------------------------ uji sambungan
    /** Langkah hasil "Uji sambungan": (keterangan awam, berhasil?). */
    var ujiHasil by mutableStateOf<List<Pair<String, Boolean>>?>(null)
        private set

    var ujiJalan by mutableStateOf(false)
        private set

    fun bersihkanUji() {
        ujiHasil = null
    }

    // ------------------------------------------------------------ daftar layar
    val layarList = mutableStateListOf<LayarSession>()

    /** Layar yang sedang dibuka halamannya ("" = tampilan semua layar). */
    var activeId by mutableStateOf("")
        private set

    /** True bila perintah dikirim ke semua layar sekaligus. */
    var semuaMode by mutableStateOf(true)
        private set

    private val discovery = DiscoveryListener()
    val devices: StateFlow<List<DiscoveryInfo>> = discovery.devices

    var searching by mutableStateOf(false)
        private set

    // ----------------------------------------------------------- daftar kamera
    val kameraList = mutableStateListOf<KameraSlot>()

    var kameraAktifId by mutableStateOf<String?>(null)
        private set

    var cameraStreaming by mutableStateOf(false)
        private set

    /** Gambar kamera yang terkirim per detik (indikator mutu sambungan). */
    var cameraFps by mutableStateOf(0)
        private set

    var cameraStreamError by mutableStateOf<String?>(null)
        private set

    /** Letak jendela kamera di layar: 0 kanan atas, 1 kiri atas, 2 kiri bawah, 3 kanan bawah. */
    var cameraCorner by mutableStateOf(2)
        private set

    /**
     * Ukuran jendela kamera di layar (Iterasi 85):
     * "S" kecil, "M" sedang, "L" besar, "T" setengah layar, "P" penuh layar.
     */
    var cameraSize by mutableStateOf("M")
        private set

    /** Mutu gambar kamera ke layar: "HEMAT", "NORMAL", atau "TAJAM". */
    var kualitasKamera by mutableStateOf(prefs.getString(KEY_KUALITAS, "NORMAL") ?: "NORMAL")
        private set

    /** True bila jendela kamera di layar dibalik seperti cermin. */
    var cerminKamera by mutableStateOf(prefs.getBoolean(KEY_CERMIN, false))
        private set

    /**
     * Slot jendela kamera di layar (1 atau 2). Dua HP operator dapat memakai slot
     * berbeda sehingga dua gambar kamera tampil bersamaan di layar yang sama.
     */
    var slotKamera by mutableStateOf(prefs.getInt(KEY_SLOT, 1).coerceIn(1, 2))
        private set

    /**
     * Pengirim gambar per jendela layar (Iterasi 85).
     *
     * Dulu hanya ada satu pengirim, jadi "satu layar dua gambar" mustahil dari
     * satu HP. Sekarang jendela 1 dan 2 punya pengirim sendiri: operator bisa
     * mengirim kamera belakang ke jendela 1 dan kamera depan ke jendela 2,
     * atau membiarkan HP operator lain mengisi jendela seberang.
     */
    private val cameraStreamers = mutableMapOf<Int, RemoteCameraStreamer>()

    /** Kamera mana yang mengisi tiap jendela (1/2). */
    val kameraPerJendela = mutableStateMapOf<Int, String>()

    /** True bila kamera [id] sedang mengalir ke layar (jendela berapa pun). */
    fun jendelaKamera(id: String): Int? =
        kameraPerJendela.entries.firstOrNull { it.value == id }?.key

    /** Id kamera yang mengisi jendela [nomor] (null = jendela kosong). */
    fun kameraDiJendela(nomor: Int): String? = kameraPerJendela[nomor]
    private val stempelFrame = ArrayDeque<Long>()
    // ------------------------------------------------------------- penyimpanan
    private fun muatDaftar() {
        val barisLayar = (prefs.getString(KEY_LAYAR, "") ?: "")
            .split("\n")
            .filter { it.contains(SEP) }
        barisLayar.forEach { baris ->
            val bagian = baris.split(SEP)
            if (bagian.size >= 3 && bagian[0].isNotBlank()) {
                layarList.add(
                    LayarSession(
                        id = bagian[0],
                        nama = bagian[1].ifBlank { "Layar" },
                        host = bagian[2],
                        kode = bagian.getOrElse(3) { "" },
                        operator = bagian.getOrElse(4) { "" },
                        port = bagian.getOrElse(5) { "" }.toIntOrNull() ?: DEFAULT_REMOTE_PORT
                    )
                )
            }
        }
        // Pindahkan pengaturan lama (satu layar) menjadi Layar 1.
        if (layarList.isEmpty()) {
            layarList.add(
                LayarSession(
                    id = "layar-1",
                    nama = "Layar 1",
                    host = host,
                    kode = pairCode,
                    operator = operatorName
                )
            )
            simpanLayar()
        }

        val barisKamera = (prefs.getString(KEY_KAMERA, "") ?: "")
            .split("\n")
            .filter { it.contains(SEP) }
        barisKamera.forEach { baris ->
            val bagian = baris.split(SEP)
            if (bagian.size >= 2 && bagian[0].isNotBlank()) {
                kameraList.add(
                    KameraSlot(
                        id = bagian[0],
                        nama = bagian[1].ifBlank { "Kamera" },
                        depan = bagian.getOrElse(2) { "0" } == "1"
                    )
                )
            }
        }
        if (kameraList.isEmpty()) {
            kameraList.add(KameraSlot("kam-1", "Kamera HP operator", depan = false))
            kameraList.add(KameraSlot("kam-2", "Kamera depan (selfie)", depan = true))
            simpanKamera()
        }

        val pilihan = prefs.getString(KEY_PILIHAN, "") ?: ""
        val masihAda = layarList.any { it.id == pilihan }
        semuaMode = pilihan.isBlank() || !masihAda
        activeId = if (!semuaMode) pilihan else ""
    }

    private fun simpanLayar() {
        val teks = layarList.joinToString("\n") { l ->
            listOf(l.id, l.nama, l.host, l.kode, l.operator, l.port.toString())
                .joinToString(SEP)
        }
        prefs.edit().putString(KEY_LAYAR, teks).apply()
    }

    private fun simpanKamera() {
        val teks = kameraList.joinToString("\n") { k ->
            listOf(k.id, k.nama, if (k.depan) "1" else "0").joinToString(SEP)
        }
        prefs.edit().putString(KEY_KAMERA, teks).apply()
    }

    // -------------------------------------------------------------- draf isian
    fun editHost(value: String) {
        host = value
        prefs.edit().putString(KEY_HOST, value).apply()
    }

    fun editPairCode(value: String) {
        pairCode = value.filter { it.isDigit() }.take(6)
        prefs.edit().putString(KEY_CODE, pairCode).apply()
    }

    fun editOperatorName(value: String) {
        operatorName = value
        prefs.edit().putString(KEY_WHO, value).apply()
    }

    /** Terapkan hasil pemindaian QR / hasil pencarian otomatis ke isian draf. */
    fun applyDiscovered(ip: String, port: Int) {
        host = ip
        prefs.edit().putString(KEY_HOST, ip).apply()
        if (port > 0) {
            prefs.edit().putInt(KEY_PORT, port).apply()
            portDraf = port
        }
    }

    // ---------------------------------------------------------- tambah & pilih
    /** Menambah perangkat layar baru; mengembalikan id layar tersebut. */
    fun tambahLayar(
        nama: String,
        host: String,
        kode: String = pairCode,
        operator: String = operatorName,
        port: Int = DEFAULT_REMOTE_PORT
    ): String {
        val nomor = layarList.size + 1
        val id = "layar-" + nomor + "-" + System.currentTimeMillis().toString().takeLast(6)
        layarList.add(
            LayarSession(
                id = id,
                nama = nama.ifBlank { NAMA_LAYAR.getOrElse(nomor - 1) { "Layar $nomor" } },
                host = host.trim(),
                kode = kode,
                operator = operator,
                port = port
            )
        )
        simpanLayar()
        pilihLayar(id)
        return id
    }

    fun ubahLayar(id: String, nama: String, host: String, kode: String) {
        val layar = layarList.firstOrNull { it.id == id } ?: return
        val hostLama = layar.host
        val kodeLama = layar.kode
        layar.nama = nama.ifBlank { layar.nama }
        layar.host = host.trim()
        layar.kode = kode
        simpanLayar()
        // Iterasi 83: alamat atau kode yang diperbaiki langsung dipakai. Dulu
        // operator harus ingat menekan Sambung lagi, jadi layar tampak "mati"
        // padahal kodenya sudah dibetulkan.
        if (layar.host.isNotBlank() && (layar.host != hostLama || layar.kode != kodeLama)) {
            layar.bersihkanPenolakan()
            sambung(id)
        }
    }

    fun hapusLayar(id: String) {
        val layar = layarList.firstOrNull { it.id == id } ?: return
        layar.client.stop()
        layarList.remove(layar)
        if (layarList.isEmpty()) {
            layarList.add(LayarSession("layar-1", "Layar 1", ""))
        }
        if (activeId == id) {
            activeId = ""
            semuaMode = true
            prefs.edit().putString(KEY_PILIHAN, "").apply()
        }
        simpanLayar()
    }

    /** Membuka satu layar ("" atau null = tampilan gabungan semua layar). */
    fun pilihLayar(id: String?) {
        if (id.isNullOrBlank()) {
            semuaMode = true
            activeId = ""
        } else {
            semuaMode = false
            activeId = id
        }
        prefs.edit().putString(KEY_PILIHAN, if (semuaMode) "" else activeId).apply()
    }

    fun layarAktif(): LayarSession? = layarList.firstOrNull { it.id == activeId }

    /** Layar yang menerima perintah saat ini. */
    private fun sasaran(): List<LayarSession> =
        if (semuaMode) layarList.toList() else layarList.filter { it.id == activeId }

    // ------------------------------------------------------------- sambungan
    fun sambung(id: String) {
        val layar = layarList.firstOrNull { it.id == id } ?: return
        if (layar.host.isBlank()) return
        layar.galat = ""
        layar.client.connect(
            host = layar.host,
            port = layar.port,
            code = layar.kode.ifBlank { pairCode },
            operator = layar.operator.ifBlank { operatorName }
        )
    }

    fun sambungSemua() {
        layarList.forEach { layar -> if (layar.host.isNotBlank()) sambung(layar.id) }
    }

    /** Menyambung ulang semua layar yang sudah tersimpan (punya alamat). */
    fun sambungTersimpan() {
        layarList.forEach { layar ->
            // (Iterasi 88) "connecting" juga dilewati: dulu membuka kembali tab
            // Remote saat proses menyambung memicu `connect()` baru, yang
            // menghentikan sambungan setengah jalan lalu memulai dari nol —
            // operator melihat "menyambung ulang" terus tanpa sebab.
            if (layar.host.isNotBlank() && layar.status !in setOf("connected", "connecting")) {
                sambung(layar.id)
            }
        }
    }

    /**
     * "Uji sambungan" sekali jalan: memeriksa alamat, jaringan HP, keterjangkauan
     * layar, dan apakah kode pairing diterima. Hasilnya bahasa awam sehingga
     * pengguna tahu persis langkah mana yang gagal — tanpa harus menebak.
     */
    fun ujiSambungan() {
        if (ujiJalan) return
        val alamat = host.trim()
        val port = portDraf
        val kode = pairCode.trim()
        ujiJalan = true
        ujiHasil = null
        viewModelScope.launch(Dispatchers.IO) {
            val langkah = mutableListOf<Pair<String, Boolean>>()
            val ipSah = NetworkUtils.alamatLayarSah(alamat)
            langkah += if (ipSah) {
                "Alamat layar terisi ($alamat)" to true
            } else {
                "Alamat layar belum benar — contoh 192.168.1.10" to false
            }
            val ipLokal = NetworkUtils.wifiIpv4()
            langkah += if (ipLokal != null) {
                "HP ini terhubung ke Wi-Fi/hotspot (${ipLokal})" to true
            } else {
                "HP ini belum terhubung ke Wi-Fi/hotspot" to false
            }
            var terjangkau = false
            var kodeDiterima = false
            var adaData = false
            var pesanGagal = ""
            if (ipSah) {
                val socket = Socket()
                try {
                    socket.connect(InetSocketAddress(alamat, port), 3000)
                    socket.soTimeout = 4000
                    terjangkau = true
                    val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))
                    writer.write(
                        RemoteJson.encodeToString(
                            RemoteCommand(cmd = RemoteCommands.PAIR, text = kode, who = operatorName)
                        )
                    )
                    writer.write("\n")
                    writer.flush()
                    val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                    val baris = runCatching { reader.readLine() }.getOrNull()
                    val state = baris?.let {
                        runCatching { RemoteJson.decodeFromString<RemoteState>(it) }.getOrNull()
                    }
                    if (state == null) {
                        pesanGagal = "Layar tersambung tetapi tidak mengirim data"
                    } else if (state.auth.isNotBlank()) {
                        kodeDiterima = false
                        pesanGagal = "Kode pairing ditolak layar — cocokkan dengan kode di TV"
                    } else {
                        kodeDiterima = true
                        adaData = state.total >= 0
                    }
                } catch (gagal: Throwable) {
                    pesanGagal = when (gagal) {
                        is java.net.SocketTimeoutException ->
                            "Layar tidak menjawab — alamat benar tetapi sambungan tertahan"
                        is java.net.ConnectException ->
                            "Alamat menolak sambungan — pastikan layar presentasi sudah terbuka"
                        is java.net.NoRouteToHostException ->
                            "Alamat tidak terjangkau — HP dan layar harus di Wi-Fi yang sama"
                        else -> "Sambungan gagal: ${gagal.javaClass.simpleName}"
                    }
                } finally {
                    runCatching { socket.close() }
                }
            }
            langkah += if (terjangkau) {
                "Layar terjangkau di jaringan (${alamat}:$port)" to true
            } else {
                (pesanGagal.ifBlank { "Layar tidak terjangkau di jaringan" }) to false
            }
            if (terjangkau) {
                langkah += if (kodeDiterima) {
                    "Kode pairing diterima layar" to true
                } else {
                    pesanGagal.ifBlank { "Kode pairing tidak diterima" } to false
                }
                if (kodeDiterima) {
                    langkah += if (adaData) {
                        "Data tayangan diterima — remote siap dipakai" to true
                    } else {
                        "Layar belum mengirim data tayangan" to false
                    }
                }
            }
            withContext(Dispatchers.Main) {
                ujiHasil = langkah
                ujiJalan = false
            }
        }
    }

    fun putuskan(id: String) {
        layarList.firstOrNull { it.id == id }?.client?.stop()
    }

    fun putuskanSemua() {
        layarList.forEach { it.client.stop() }
    }

    fun startSearch() {
        searching = true
        discovery.start()
    }

    fun stopSearch() {
        searching = false
        discovery.stop()
    }

    // --------------------------------------------------------------- perintah
    // ------------------------------------------------- laporan diagnosa (i84)
    /** True saat laporan remote sedang dikirim (tombol dinonaktifkan). */
    var laporanBusy by mutableStateOf(false)
        private set

    /** Pesan apa adanya dari jalur pengiriman laporan (terkirim/diantrekan/belum aktif). */
    var laporanStatus by mutableStateOf("")
        private set

    /** Keadaan singkat layar — dipakai lembar diagnosa & isi laporan. */
    fun keadaanRingkas(layar: LayarSession?): String = when {
        layar == null -> "belum ada layar"
        layar.kodeSalah -> "kode pairing salah"
        layar.status == "connecting" -> "menyambung"
        !layar.terhubung -> "belum tersambung"
        !layar.siap -> "tersambung, menunggu data"
        !layar.segar -> "tersambung, layar diam"
        else -> "siap dikendalikan"
    }

    /**
     * Isi diagnosa yang bisa disalin **dan** dikirim (satu bentuk, dua tombol).
     *
     * Iterasi 84: pengguna meminta laporan remote memakai jalur lapor otomatis
     * yang sudah ada, jadi teksnya disusun di [DiagnosaRemote] (murni & teruji)
     * dan dikirim lewat [BugReportRelay] — jalur yang sama dengan halaman
     * "Laporkan", lengkap dengan antrean bila tidak ada internet.
     */
    fun isiDiagnosa(layar: LayarSession?, catatan: String = ""): IsiDiagnosa {
        val data = layar?.state
        return IsiDiagnosa(
            versi = runCatching {
                container.appContext.packageManager
                    .getPackageInfo(container.appContext.packageName, 0).versionName
            }.getOrNull() ?: "",
            operator = layar?.operator?.ifBlank { operatorName } ?: operatorName,
            namaLayar = layar?.nama.orEmpty(),
            alamat = layar?.host.orEmpty(),
            port = layar?.port ?: REMOTE_PORT,
            keadaan = keadaanRingkas(layar),
            perintahTerakhir = layar?.ackCmd.orEmpty(),
            jawabanLayar = when {
                layar == null -> "-"
                layar.ackMs >= 0L -> "${layar.ackMs} ms"
                layar.ackHilang -> "tidak dijawab (2,5 detik)"
                else -> "menunggu"
            },
            dataSlide = when {
                data == null -> "belum diterima"
                data.total > 0 -> "slide ${data.index + 1} dari ${data.total}"
                else -> "layar belum memuat acara"
            },
            sesiLayar = layar?.sesiLayar.orEmpty(),
            sesiBerganti = layar?.sesiBerganti == true,
            hitungan = layar?.ringkasanArah().orEmpty(),
            jejak = layar?.jejak.orEmpty(),
            catatanPengguna = catatan
        )
    }

    /** Teks laporan (untuk tombol Salin). */
    fun teksDiagnosa(layar: LayarSession?, catatan: String = ""): String =
        DiagnosaRemote.teks(isiDiagnosa(layar, catatan))

    /** Saran langkah berikutnya untuk operator (bukan istilah teknis). */
    fun saranDiagnosa(layar: LayarSession?): String = DiagnosaRemote.saran(isiDiagnosa(layar))

    /**
     * Kirim diagnosa remote ke jalur laporan otomatis (GitHub lewat relay).
     *
     * Bila tidak ada internet, laporan **diantrekan** oleh jalur yang sama —
     * jadi tidak ada laporan yang hilang, dan operator diberi tahu apa adanya.
     */
    fun laporkanDiagnosa(layar: LayarSession?, catatan: String = "") {
        if (laporanBusy) return
        laporanBusy = true
        laporanStatus = "Mengirim laporan…"
        viewModelScope.launch {
            val isi = isiDiagnosa(layar, catatan)
            val hasil = BugReportRelay.kirim(
                context = container.appContext,
                settings = container.settingsRepo.getSnapshot(),
                title = DiagnosaRemote.judul(isi),
                description = DiagnosaRemote.teks(isi),
                metadata = mapOf(
                    "source" to "remote-diagnosa",
                    "layar" to isi.namaLayar,
                    "keadaan" to isi.keadaan,
                    "port" to isi.port.toString(),
                    "sesi" to isi.sesiLayar
                )
            )
            laporanBusy = false
            laporanStatus = hasil.pesan
        }
    }

    /**
     * Periksa bukti terima + kesegaran data untuk SEMUA layar (Iterasi 83).
     *
     * Dulu hanya layar aktif yang diperiksa, sehingga layar lain di daftar
     * selamanya tampak "siap" walau sudah mati.
     */
    fun periksaSemuaAck() {
        layarList.forEach { it.periksaAck() }
    }

    /** Kirim perintah ke layar yang sedang dipilih (atau semua layar). */
    fun send(command: RemoteCommand) {
        sasaran().forEach { it.kirim(command) }
    }

    /** Kirim perintah hanya ke satu layar tertentu. */
    fun sendKe(id: String, command: RemoteCommand) {
        val layar = layarList.firstOrNull { it.id == id } ?: return
        if (!layar.terhubung) {
            // Jangan diam saja: tekan tombol saat belum tersambung harus terlihat
            // alasannya, bukan terasa seperti tombol palsu (isu #12).
            layar.catatAlasanTidakTerkirim()
            return
        }
        layar.kirim(command)
    }

    /** Kirim perintah ke semua layar yang pernah ditambahkan. */
    fun sendSemua(command: RemoteCommand) {
        layarList.forEach { it.kirim(command) }
    }

    // ------------------------------------------------------------------ kamera
    fun tambahKamera(nama: String, depan: Boolean) {
        val nomor = kameraList.size + 1
        kameraList.add(
            KameraSlot(
                id = "kam-" + System.currentTimeMillis().toString().takeLast(6),
                nama = nama.ifBlank { "Kamera $nomor" },
                depan = depan
            )
        )
        simpanKamera()
    }

    fun hapusKamera(id: String) {
        // Hanya jendela yang diisi kamera ini yang dilepas (Iterasi 85).
        jendelaKamera(id)?.let { hentikanJendela(it) }
        kameraList.firstOrNull { it.id == id }?.let { kameraList.remove(it) }
        if (kameraList.isEmpty()) {
            kameraList.add(KameraSlot("kam-1", "Kamera HP operator", depan = false))
        }
        simpanKamera()
    }

    fun ubahKamera(id: String, nama: String, depan: Boolean) {
        val slot = kameraList.firstOrNull { it.id == id } ?: return
        slot.nama = nama.ifBlank { slot.nama }
        slot.depan = depan
        simpanKamera()
    }

    /**
     * Mulai mengirim gambar kamera HP ini ke layar lewat sambungan Remote.
     *
     * [jendela] = 1 atau 2 (jendela tempat gambar muncul di layar). Nilai 0 =
     * pilih otomatis: jendela kosong pertama. Bila jendela itu sudah terisi
     * kamera lain, kamera lama dilepas lebih dulu karena satu jendela hanya
     * dapat menampilkan satu gambar.
     */
    fun startKamera(slotId: String, lifecycleOwner: LifecycleOwner, jendela: Int = 0) {
        val slot = kameraList.firstOrNull { it.id == slotId } ?: return
        cameraStreamError = null
        // Kamera yang sama tidak boleh mengalir ke dua jendela sekaligus.
        jendelaKamera(slot.id)?.let { hentikanJendela(it) }
        val nomor = when {
            jendela in 1..2 -> jendela
            !kameraPerJendela.containsKey(1) -> 1
            !kameraPerJendela.containsKey(2) -> 2
            else -> slotKamera
        }.coerceIn(1, 2)
        // Satu jendela = satu gambar; lepaskan pengisi lama bila ada.
        if (kameraPerJendela.containsKey(nomor)) hentikanJendela(nomor)
        // Mutu gambar dipilih operator: hemat kuota Wi-Fi atau lebih tajam.
        val (lebar, kualitas, jeda) = when (kualitasKamera) {
            "HEMAT" -> Triple(360, 35, 260L)
            "TAJAM" -> Triple(640, 60, 120L)
            else -> Triple(480, 45, 180L)
        }
        val streamer = RemoteCameraStreamer(
            context = container.appContext,
            lebarMaks = lebar,
            kualitasJpeg = kualitas,
            jedaAwalMs = jeda
        )
        streamer.onError = { pesan ->
            cameraStreamError = pesanKamera(pesan)
            hentikanJendela(nomor)
        }
        streamer.onFrame = { bytes ->
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            catatFrame()
            val mulai = System.currentTimeMillis()
            sendSemua(
                RemoteCommand(
                    cmd = RemoteCommands.CAMERA_FRAME,
                    value = nomor,
                    text = encoded
                )
            )
            // Kiriman gambar menyesuaikan diri (Iterasi 85 / isu #13): gambar
            // kamera besar, dan bila Wi-Fi lambat gambar bisa menahan perintah
            // lain di antrean soket. Saat kirim terasa lambat, jarak antar gambar
            // diperbesar; saat lapang, dikembalikan.
            val lama = System.currentTimeMillis() - mulai
            val baru = when {
                lama > 250 -> 420L
                lama > 120 -> 280L
                lama < 40 -> (jeda * 3 / 4).coerceAtLeast(90L)
                else -> jeda
            }
            if (baru != streamer.jedaMs) streamer.aturJeda(baru)
        }
        cameraStreamers[nomor] = streamer
        kameraPerJendela[nomor] = slot.id
        kameraAktifId = slot.id
        cameraStreaming = true
        cameraFps = 0
        prefs.edit().putString(KEY_KAMERA_AKTIF, slot.id).apply()
        sendSemua(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = nomor))
        sendSemua(
            RemoteCommand(
                cmd = RemoteCommands.CAMERA_MIRROR,
                value = if (cerminKamera) 1 else 0
            )
        )
        sendSemua(
            RemoteCommand(
                cmd = RemoteCommands.CAMERA_LAYOUT,
                value = cameraCorner,
                text = cameraSize
            )
        )
        streamer.start(lifecycleOwner, slot.depan)
    }

    /**
     * Pesan kamera yang bisa dimengerti operator (bukan pesan teknis CameraX).
     * Perangkat yang tidak mendukung dua kamera sekaligus akan menyebutnya
     * jelas, bukan sekadar "Kamera tidak bisa dibuka".
     */
    private fun pesanKamera(pesan: String): String {
        val kecil = pesan.lowercase()
        return when {
            kecil.contains("concurrent") || kecil.contains("already") ->
                "HP ini tidak bisa memakai dua kamera sekaligus. Matikan jendela lain " +
                    "atau pakai satu jendela kamera."
            kecil.contains("permission") || kecil.contains("denied") ->
                "Izin kamera ditolak. Beri izin Kamera untuk aplikasi ini."
            else -> pesan
        }
    }

    /** Hentikan satu jendela kamera (bila [nomor] 0 = semua jendela). */
    fun stopKamera(nomor: Int = 0) {
        if (nomor in 1..2) {
            hentikanJendela(nomor)
        } else {
            listOf(1, 2).forEach { hentikanJendela(it) }
            cameraStreaming = false
            kameraAktifId = null
            cameraFps = 0
        }
        if (kameraPerJendela.isEmpty()) {
            prefs.edit().remove(KEY_KAMERA_AKTIF).apply()
        }
    }

    /** Lepas pengirim satu jendela dan beri tahu layar bahwa jendela itu kosong. */
    private fun hentikanJendela(nomor: Int) {
        val ada = kameraPerJendela.containsKey(nomor)
        cameraStreamers.remove(nomor)?.stop()
        kameraPerJendela.remove(nomor)
        if (kameraPerJendela.isEmpty()) {
            cameraStreaming = false
            kameraAktifId = null
            cameraFps = 0
        } else {
            kameraAktifId = kameraPerJendela.values.lastOrNull()
            cameraStreaming = true
        }
        if (ada) {
            sendSemua(
                RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = nomor, text = "off")
            )
        }
    }

    /** Atur letak & ukuran jendela kamera di layar TV (Iterasi 85: 5 ukuran). */
    fun aturJendelaKamera(corner: Int, size: String) {
        cameraCorner = corner.coerceIn(0, 3)
        cameraSize = KameraJendela.normalisasi(size)
        sendSemua(
            RemoteCommand(
                cmd = RemoteCommands.CAMERA_LAYOUT,
                value = cameraCorner,
                text = cameraSize
            )
        )
    }

    /** Pilih jendela kamera di layar: 1 atau 2 (untuk dua HP operator sekaligus). */
    fun aturSlotKamera(nomor: Int) {
        slotKamera = nomor.coerceIn(1, 2)
        prefs.edit().putInt(KEY_SLOT, slotKamera).apply()
    }

    /** Atur mutu gambar kamera (berlaku saat kamera berikutnya dikirim). */
    fun aturKualitas(nama: String) {
        kualitasKamera = nama.uppercase()
        prefs.edit().putString(KEY_KUALITAS, kualitasKamera).apply()
    }

    /** Balik jendela kamera di layar seperti cermin (mode selfie). */
    fun aturCermin(aktif: Boolean) {
        cerminKamera = aktif
        prefs.edit().putBoolean(KEY_CERMIN, aktif).apply()
        sendSemua(
            RemoteCommand(cmd = RemoteCommands.CAMERA_MIRROR, value = if (aktif) 1 else 0)
        )
    }

    private fun catatFrame() {
        val sekarang = System.currentTimeMillis()
        synchronized(stempelFrame) {
            stempelFrame.addLast(sekarang)
            while (stempelFrame.isNotEmpty() && sekarang - stempelFrame.first() > 2000) {
                stempelFrame.removeFirst()
            }
            cameraFps = stempelFrame.size / 2
        }
    }

    // ------------------------------------------------------- audio & lapisan
    fun setVolume(persen: Int) {
        send(RemoteCommand(cmd = RemoteCommands.VOLUME_SET, value = persen.coerceIn(0, 100)))
    }

    fun volumeNaik() = send(RemoteCommand(cmd = RemoteCommands.VOLUME_UP))

    fun volumeTurun() = send(RemoteCommand(cmd = RemoteCommands.VOLUME_DOWN))

    fun setMute(bisu: Boolean) {
        send(RemoteCommand(cmd = RemoteCommands.AUDIO_MUTE, value = if (bisu) 1 else 0))
    }

    /** Nyalakan/matikan jendela kamera milik HP layar itu sendiri. */
    fun setKameraLayar(layarId: String, on: Boolean) {
        sendKe(layarId, RemoteCommand(cmd = RemoteCommands.CAMERA, value = if (on) 1 else 0))
    }

    /** Tampilkan kartu info/iklan di layar (acara tetap berjalan). */
    fun showOverlay(title: String, body: String, position: Int = 0) {
        val payload = if (title.isBlank()) body else title + "\n" + body
        send(RemoteCommand(cmd = RemoteCommands.OVERLAY, value = position, text = payload))
    }

    fun hideOverlay() = send(RemoteCommand(cmd = RemoteCommands.OVERLAY_HIDE))

    /** Nyalakan/matikan jendela kamera penceramah di perangkat layar. */
    fun setCamera(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.CAMERA, value = if (on) 1 else 0))

    fun setTeksBerjalan(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.RUNNING, value = if (on) 1 else 0))

    fun setLogo(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.BRAND, value = if (on) 1 else 0))

    /** Mengganti paket bingkai siaran kamera pada satu layar (Iterasi 81). */
    fun aturBingkai(layarId: String, idBingkai: String) =
        sendKe(layarId, RemoteCommand(cmd = RemoteCommands.FRAME, text = idBingkai))

    /** Mengubah pelat nama kamera: kosongkan [nama] untuk kembali ke data agenda. */
    fun aturPelat(layarId: String, nama: String, jabatan: String) =
        sendKe(
            layarId,
            RemoteCommand(
                cmd = RemoteCommands.PLATE,
                text = com.tanwir.studio.domain.BingkaiKustom.susunPelat(nama, jabatan)
            )
        )

    /** Menayangkan siaran video dari tautan (kosong = hentikan) — Iterasi 82. */
    fun putarStream(layarId: String, url: String) =
        sendKe(layarId, RemoteCommand(cmd = RemoteCommands.STREAM, text = url))

    /** Mode siaran: true = penuh layar (nobar), false = jendela kecil. */
    fun aturModeStream(layarId: String, penuh: Boolean) =
        sendKe(layarId, RemoteCommand(cmd = RemoteCommands.STREAM_MODE, value = if (penuh) 0 else 1))

    /** Suara siaran: true = bisu. */
    fun aturSuaraStream(layarId: String, bisu: Boolean) =
        sendKe(layarId, RemoteCommand(cmd = RemoteCommands.STREAM_MUTE, value = if (bisu) 1 else 0))

    /** Letak & ukuran jendela siaran di layar. */
    fun aturJendelaStream(layarId: String, sudut: Int, ukuran: String) =
        sendKe(layarId, RemoteCommand(cmd = RemoteCommands.STREAM_LAYOUT, value = sudut, text = ukuran))

    /** Menayangkan (atau menghentikan, bila kosong) teks sponsor berjalan. */
    fun setSponsor(text: String) =
        send(RemoteCommand(cmd = RemoteCommands.SPONSOR, text = text.trim().take(200)))

    fun setJam(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.CLOCK, value = if (on) 1 else 0))

    fun setDaftarSlide(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.FILMSTRIP, value = if (on) 1 else 0))

    override fun onCleared() {
        stopKamera()
        layarList.forEach { it.client.stop() }
        discovery.stop()
    }
    // --- Inisialisasi dipindah ke akhir kelas (perbaikan kerusakan) ---
    // Seluruh properti state Compose WAJIB sudah terbentuk sebelum blok init
    // berjalan. Bila init berada di atas deklarasi, penulisan state mengenai
    // delegasi yang masih null -> NullPointerException, aplikasi tertutup.
    init {
        muatDaftar()
    }

    // --- Inisialisasi dipindah ke akhir kelas (perbaikan kerusakan) ---
    // Seluruh properti state Compose WAJIB sudah terbentuk sebelum blok init
    // berjalan. Bila init berada di atas deklarasi, penulisan state mengenai
    // delegasi yang masih null -> NullPointerException, aplikasi tertutup.
    init {
        // Progres panduan memulai: layar remote pernah dibuka.
        StepFlags.mark(container.appContext, StepFlags.REMOTE)
    }

}
