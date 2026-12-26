package com.tanwir.majelisdisplay.ui.remote

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.remote.DEFAULT_REMOTE_PORT
import com.tanwir.majelisdisplay.remote.DiscoveryInfo
import com.tanwir.majelisdisplay.remote.DiscoveryListener
import com.tanwir.majelisdisplay.remote.RemoteCameraStreamer
import com.tanwir.majelisdisplay.remote.RemoteClient
import com.tanwir.majelisdisplay.remote.RemoteCommand
import com.tanwir.majelisdisplay.remote.RemoteCommands
import com.tanwir.majelisdisplay.remote.RemoteState
import com.tanwir.majelisdisplay.ui.onboarding.StepFlags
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
    operator: String = ""
) {
    var nama by mutableStateOf(nama)
    var host by mutableStateOf(host)
    var kode by mutableStateOf(kode)
    var operator by mutableStateOf(operator)

    val client = RemoteClient()

    var status by mutableStateOf("disconnected")
    var state by mutableStateOf<RemoteState?>(null)

    init {
        client.onStatus = { baru -> status = baru }
        client.onState = { baru -> state = baru }
    }

    /** True bila layar ini sedang tersambung. */
    val terhubung: Boolean get() = status == "connected"

    /** Ringkasan tampilan layar: "Slide 3/12 · Judul". */
    fun ringkas(): String {
        val s = state ?: return if (terhubung) "Menunggu data layar…" else "Belum tersambung"
        val judul = s.slides.getOrNull(s.index)?.title?.ifBlank { s.title } ?: s.title
        return "Slide ${s.index + 1}/${s.total} · ${judul.ifBlank { "—" }}"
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
    init {
        // Progres panduan memulai: layar remote pernah dibuka.
        StepFlags.mark(container.appContext, StepFlags.REMOTE)
    }

    companion object {
        const val REMOTE_PORT = DEFAULT_REMOTE_PORT
        private const val PREFS = "remote_prefs"
        private const val KEY_HOST = "host"
        private const val KEY_CODE = "code"
        private const val KEY_WHO = "who"
        private const val KEY_LAYAR = "daftar_layar"
        private const val KEY_KAMERA = "daftar_kamera"
        private const val KEY_KAMERA_AKTIF = "kamera_aktif"
        private const val KEY_PILIHAN = "layar_pilihan"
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

    /** Ukuran jendela kamera di layar: "S", "M", atau "L". */
    var cameraSize by mutableStateOf("M")
        private set

    private var cameraStreamer: RemoteCameraStreamer? = null
    private val stempelFrame = ArrayDeque<Long>()

    init {
        muatDaftar()
    }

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
                        operator = bagian.getOrElse(4) { "" }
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
        semuaMode = pilihan.isBlank()
        activeId = if (pilihan.isNotBlank()) pilihan else ""
    }

    private fun simpanLayar() {
        val teks = layarList.joinToString("\n") { l ->
            listOf(l.id, l.nama, l.host, l.kode, l.operator).joinToString(SEP)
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
        if (port > 0) prefs.edit().putString(KEY_HOST, ip).apply()
    }

    // ---------------------------------------------------------- tambah & pilih
    /** Menambah perangkat layar baru; mengembalikan id layar tersebut. */
    fun tambahLayar(
        nama: String,
        host: String,
        kode: String = pairCode,
        operator: String = operatorName
    ): String {
        val nomor = layarList.size + 1
        val id = "layar-" + System.currentTimeMillis().toString().takeLast(6)
        layarList.add(
            LayarSession(
                id = id,
                nama = nama.ifBlank { NAMA_LAYAR.getOrElse(nomor - 1) { "Layar $nomor" } },
                host = host.trim(),
                kode = kode,
                operator = operator
            )
        )
        simpanLayar()
        pilihLayar(id)
        return id
    }

    fun ubahLayar(id: String, nama: String, host: String, kode: String) {
        val layar = layarList.firstOrNull { it.id == id } ?: return
        layar.nama = nama.ifBlank { layar.nama }
        layar.host = host.trim()
        layar.kode = kode
        simpanLayar()
    }

    fun hapusLayar(id: String) {
        val layar = layarList.firstOrNull { it.id == id } ?: return
        layar.client.stop()
        layarList.remove(layar)
        if (layarList.isEmpty()) {
            layarList.add(LayarSession("layar-1", "Layar 1", ""))
        }
        if (activeId == id) activeId = layarList.first().id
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
        layar.client.connect(
            host = layar.host,
            port = REMOTE_PORT,
            code = layar.kode.ifBlank { pairCode },
            operator = layar.operator.ifBlank { operatorName }
        )
    }

    fun sambungSemua() {
        layarList.forEach { layar -> if (layar.host.isNotBlank()) sambung(layar.id) }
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
    /** Kirim perintah ke layar yang sedang dipilih (atau semua layar). */
    fun send(command: RemoteCommand) {
        sasaran().forEach { it.client.send(command) }
    }

    /** Kirim perintah hanya ke satu layar tertentu. */
    fun sendKe(id: String, command: RemoteCommand) {
        layarList.firstOrNull { it.id == id }?.client?.send(command)
    }

    /** Kirim perintah ke semua layar yang pernah ditambahkan. */
    fun sendSemua(command: RemoteCommand) {
        layarList.forEach { it.client.send(command) }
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
        if (kameraAktifId == id) stopKamera()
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
     * Hanya satu kamera mengalir pada satu waktu (kamera HP dibagi ke satu
     * aplikasi), tetapi daftar kamera dapat diisi beberapa untuk berganti cepat.
     */
    fun startKamera(slotId: String, lifecycleOwner: LifecycleOwner) {
        val slot = kameraList.firstOrNull { it.id == slotId } ?: return
        if (cameraStreaming) stopKamera()
        cameraStreamError = null
        val streamer = RemoteCameraStreamer(container.appContext)
        streamer.onError = { pesan ->
            cameraStreamError = pesan
            cameraStreaming = false
            kameraAktifId = null
            cameraFps = 0
            sendSemua(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = 0))
        }
        streamer.onFrame = { bytes ->
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            catatFrame()
            sendSemua(RemoteCommand(cmd = RemoteCommands.CAMERA_FRAME, text = encoded))
        }
        cameraStreamer = streamer
        kameraAktifId = slot.id
        cameraStreaming = true
        cameraFps = 0
        prefs.edit().putString(KEY_KAMERA_AKTIF, slot.id).apply()
        sendSemua(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = 1))
        sendSemua(
            RemoteCommand(
                cmd = RemoteCommands.CAMERA_LAYOUT,
                value = cameraCorner,
                text = cameraSize
            )
        )
        streamer.start(lifecycleOwner, slot.depan)
    }

    fun stopKamera() {
        cameraStreamer?.stop()
        cameraStreamer = null
        kameraAktifId = null
        cameraFps = 0
        if (cameraStreaming) {
            cameraStreaming = false
            sendSemua(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = 0))
        }
    }

    /** Atur letak & ukuran jendela kamera di layar TV. */
    fun aturJendelaKamera(corner: Int, size: String) {
        cameraCorner = corner.coerceIn(0, 3)
        cameraSize = size.uppercase().take(1)
        if (cameraSize !in listOf("S", "M", "L")) cameraSize = "M"
        sendSemua(
            RemoteCommand(
                cmd = RemoteCommands.CAMERA_LAYOUT,
                value = cameraCorner,
                text = cameraSize
            )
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

    fun setLayarHitam(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.BLACK, value = if (on) 1 else 0))

    fun setAuto(on: Boolean) = send(RemoteCommand(cmd = RemoteCommands.AUTO))

    fun setTeksBerjalan(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.RUNNING, value = if (on) 1 else 0))

    fun setJam(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.CLOCK, value = if (on) 1 else 0))

    fun setDaftarSlide(on: Boolean) =
        send(RemoteCommand(cmd = RemoteCommands.FILMSTRIP, value = if (on) 1 else 0))

    override fun onCleared() {
        stopKamera()
        layarList.forEach { it.client.stop() }
        discovery.stop()
    }
}
