package com.tanwir.studio.ui.player

import android.content.Context
import android.media.AudioManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.GameActionEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import com.tanwir.studio.data.local.entity.SlideLayout
import com.tanwir.studio.data.local.entity.AgendaStatus
import com.tanwir.studio.data.repository.BingkaiStore
import com.tanwir.studio.domain.KameraJendela
import com.tanwir.studio.domain.SaklarLayar
import com.tanwir.studio.domain.WarnaHex
import com.tanwir.studio.domain.BingkaiSiaran
import com.tanwir.studio.domain.GameActionRow
import com.tanwir.studio.domain.GameRecap
import com.tanwir.studio.domain.GameStats
import com.tanwir.studio.domain.KatalogBingkai
import com.tanwir.studio.domain.RecapRow
import com.tanwir.studio.domain.VoteCodec
import com.tanwir.studio.domain.WheelMath
import com.tanwir.studio.ui.onboarding.StepFlags
import com.tanwir.studio.di.AppContainer
import com.tanwir.studio.remote.DEFAULT_REMOTE_PORT
import com.tanwir.studio.remote.DiscoveryBroadcaster
import com.tanwir.studio.remote.RemoteCommand
import com.tanwir.studio.remote.RemoteCommands
import com.tanwir.studio.remote.RemoteLabels
import com.tanwir.studio.remote.VoteServer
import com.tanwir.studio.remote.PublicVotePayload
import com.tanwir.studio.remote.VoteSubmitResult
import com.tanwir.studio.remote.DEFAULT_VOTE_PORT
import com.tanwir.studio.remote.RemoteServer
import com.tanwir.studio.remote.RemoteSlide
import com.tanwir.studio.remote.RemoteState
import com.tanwir.studio.util.NetworkUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class PlayerViewModel(
    private val container: AppContainer,
    val eventId: Long
) : ViewModel() {

    val event: StateFlow<EventEntity?> = container.eventRepo.observeById(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val slides: StateFlow<List<SlideEntity>> = container.slideRepo.observeByEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Jejak aksi permainan (undian, voting, skor) untuk rekap & CSV. */
    val actions: StateFlow<List<GameActionEntity>> =
        container.gameActionRepo.observeByEvent(eventId)
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val agenda: StateFlow<List<AgendaItemEntity>> = container.agendaRepo.observeByEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val runningConfig: StateFlow<RunningTextConfigEntity> =
        container.runningTextRepo.observeConfig(eventId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                RunningTextConfigEntity(eventId = eventId)
            )

    val messages: StateFlow<List<RunningTextMessageEntity>> =
        container.runningTextRepo.observeMessages(eventId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val sessionPrefs =
        container.appContext.getSharedPreferences("player_session", Context.MODE_PRIVATE)

    /**
     * Kode pairing 6 digit untuk **perangkat layar ini** (Iterasi 83).
     *
     * Dulu kode dibuat acak setiap aplikasi dibuka. Remote yang sudah dipasangkan
     * tetap menyimpan kode lama, jadi setelah layar ditutup & dibuka lagi semua
     * perintahnya ditolak — operator melihat "siap dikendalikan" (karena
     * sambungan soketnya hidup) tetapi tombol tidak berpengaruh. Sekarang kode
     * disimpan di perangkat dan hanya berganti saat pengguna menekan
     * "Kode baru" (lihat [kodePairingBaru]).
     */
    var pairCode by mutableStateOf(
        sessionPrefs.getString("pair_code", "")?.takeIf { it.length == 6 }
            ?: Random.nextInt(1_000_000).toString().padStart(6, '0')
    )
        private set

    private val broadcaster = DiscoveryBroadcaster(
        port = DEFAULT_REMOTE_PORT,
        deviceName = com.tanwir.studio.domain.Brand.NAME + " (" + android.os.Build.MODEL + ")"
    )

    var index by mutableIntStateOf(0)
        private set
    var autoMode by mutableStateOf(false)
        private set
    var blackScreen by mutableStateOf(false)
        private set
    var emergencyText by mutableStateOf<String?>(null)
        private set

    // -------------------------------------------------- lapisan info/iklan live
    /** Judul kecil kartu info/iklan yang tampil di atas slide (boleh kosong). */
    var overlayTitle by mutableStateOf("")
        private set

    /** Isi kartu info/iklan; kosong = tidak ada kartu. */
    var overlayText by mutableStateOf("")
        private set

    var overlayPosition by mutableStateOf(OverlayPosition.BAWAH)
        private set

    private var overlayHideJob: Job? = null

    // --------------------------------------------------- jendela kamera (PiP)
    /** True bila jendela kamera penceramah ditampilkan di atas slide. */
    var cameraVisible by mutableStateOf(false)
        private set

    /** Pilih kamera depan (selfie) alih-alih belakang. */
    var cameraFront by mutableStateOf(false)
        private set

    // ------------------------------- kamera HP operator yang dikirim ke layar (PiP)
    /**
     * Gambar terakhir dari tiap kamera HP operator, dipisah per **slot jendela**
     * (1 dan 2). Dengan begitu dua HP operator dapat mengirim kamera masing-masing
     * dan keduanya tampil bersamaan di layar.
     */
    val remoteCameraFrames =
        androidx.compose.runtime.mutableStateMapOf<Int, android.graphics.Bitmap>()

    /** True bila ada kamera HP operator yang sedang mengirim gambar. */
    val remoteCameraActive: Boolean get() = remoteCameraFrames.isNotEmpty()

    /**
     * True bila HP operator sudah mengumumkan kamera aktif tetapi gambar
     * pertamanya belum tiba (Iterasi 82). Dipakai layar untuk menampilkan
     * "menunggu kamera HP" — bukan layar kosong tanpa penjelasan.
     */
    var remoteCameraMenunggu by mutableStateOf(false)
        private set

    /**
     * Penjaga tiap slot: jendela ditutup sendiri bila gambar berhenti 6 detik.
     *
     * (Iterasi 88) Perintah remote diproses di thread pembaca sambungan, jadi peta
     * ini ditulis dari thread itu **dan** dari coroutine Main. Sebelumnya memakai
     * `mutableMapOf` biasa → rawan `ConcurrentModificationException` tepat saat
     * operator mengirim gambar kamera.
     */
    private val watchdogKamera =
        java.util.concurrent.ConcurrentHashMap<Int, Job>()

    /**
     * Slot yang gambarnya sedang didekode (Iterasi 88). Gambar dikirim ±5×/detik;
     * bila dekode lebih lambat dari itu, tanpa penjaga ini tugas menumpuk dan
     * tayangan makin berat (persis keluhan "live jadi delay").
     */
    private val kameraSibuk: MutableSet<Int> =
        java.util.concurrent.ConcurrentHashMap.newKeySet()

    /** Sudut jendela kamera HP operator: 0 kanan atas, 1 kiri atas, 2 kiri bawah, 3 kanan bawah. */
    var remoteCameraCorner by mutableStateOf(2)
        private set

    /** Ukuran jendela kamera HP operator: "S", "M", atau "L". */
    var remoteCameraSize by mutableStateOf("M")
        private set

    /** True bila jendela kamera HP operator dicerminkan (mode selfie). */
    var remoteCameraMirror by mutableStateOf(false)
        private set

    /** Volume tayangan 0..100 (-1 = belum diketahui). */
    var audioVolume by mutableStateOf(-1)
        private set

    /** True bila suara tayangan sedang dibisukan dari remote. */
    var audioMuted by mutableStateOf(false)
        private set

    var controlsVisible by mutableStateOf(true)
        private set
    var filmstripVisible by mutableStateOf(true)
        private set
    var clockVisible by mutableStateOf(true)
        private set
    var runningVisible by mutableStateOf(true)
        private set

    /**
     * Iterasi 80: teks sponsor yang dipaksa tampil dari remote (null = tidak ada).
     * Dipisah dari daftar pesan acara supaya panitia bisa menayangkan ucapan
     * sponsor seketika tanpa mengubah daftar pesan, lalu menghentikannya lagi.
     */
    var sponsorText by mutableStateOf<String?>(null)
        private set

    // ---------------------------------------------------------------- bingkai siaran (Iterasi 81)
    private val bingkaiStore = BingkaiStore(container.appContext)

    /** Id paket bingkai yang sedang dipakai (bawaan atau buatan pengguna). */
    var bingkaiId by mutableStateOf(bingkaiStore.idTerpilih())
        private set

    /** Bingkai buatan/unggahan pengguna yang tersimpan di perangkat. */
    var bingkaiKustom by mutableStateOf(bingkaiStore.muatKustom())
        private set

    /** Bingkai aktif, siap dipakai renderer kamera. */
    val bingkai: BingkaiSiaran
        get() = bingkaiKustom.firstOrNull { it.id == bingkaiId }
            ?: KatalogBingkai.cari(bingkaiId)

    /** Pelat nama yang diketik operator dari remote (null = pakai agenda). */
    var plateNama by mutableStateOf<String?>(null)
        private set
    var plateJabatan by mutableStateOf<String?>(null)
        private set

    /**
     * Memakai paket bingkai tertentu. [manual] = false dipakai saat bingkai hanya
     * diusulkan dari tema aplikasi, supaya usulan itu tidak dianggap pilihan pengguna.
     */
    fun pilihBingkai(id: String, manual: Boolean = true) {
        val ada = bingkaiKustom.any { it.id == id } || KatalogBingkai.semua.any { it.id == id }
        if (!ada) return
        bingkaiId = id
        bingkaiStore.pilih(id, manual)
    }

    /** Menambah bingkai buatan pengguna; false = batas jumlah tercapai / id kembar. */
    fun tambahBingkai(bingkai: BingkaiSiaran): Boolean {
        val hasil = bingkaiStore.tambah(bingkai) ?: return false
        bingkaiKustom = hasil
        return true
    }

    fun hapusBingkai(id: String) {
        bingkaiKustom = bingkaiStore.hapus(id)
        if (bingkaiId == id) bingkaiId = bingkaiStore.idTerpilih()
    }

    /** Menyalin gambar bingkai pilihan pengguna ke penyimpanan aplikasi. */
    fun salinGambarBingkai(uri: android.net.Uri, id: String, namaAsli: String): String? =
        bingkaiStore.salinGambar(uri, id, namaAsli)
    // ------------------------------------------------------- streaming URL (Iterasi 82)
    // Permintaan pengguna: "streaming video dengan menempelkan URL, autoplay,
    // multi fungsi — bisa menggantikan Anicase, bisa buat nobar."
    // Satu sumber siaran untuk seluruh tayangan: bisa penuh layar (nobar) atau
    // jendela kecil di sudut, dan bisa diganti dari remote saat live.

    /** Tautan siaran yang sedang tampil (kosong = tidak ada siaran). */
    var streamUrl by mutableStateOf("")
        private set

    /** ModeStream PENUH atau JENDELA. */
    var streamMode by mutableStateOf(com.tanwir.studio.domain.ModeStream.PENUH)
        private set

    /** Suara siaran dibisukan (suara slide lain tidak terpengaruh). */
    var streamMuted by mutableStateOf(false)
        private set

    /** Putar ulang otomatis saat siaran berakhir. */
    var streamLoop by mutableStateOf(true)
        private set

    /** Sudut jendela siaran saat mode JENDELA. */
    var streamCorner by mutableStateOf(com.tanwir.studio.domain.SudutLayar.KANAN_ATAS)
        private set

    var streamSize by mutableStateOf("M")
        private set

    /** Pesan galat tautan (berbahasa manusia) untuk layar & remote. */
    var streamError by mutableStateOf("")
        private set

    val streamAktif: Boolean get() = streamUrl.isNotBlank()

    /**
     * Memulai siaran dari tautan. Hasil pemeriksaan dikembalikan supaya
     * pemanggil (dialog layar atau remote) bisa menampilkan alasan penolakan.
     */
    fun putarStream(url: String, mode: String? = null): com.tanwir.studio.domain.HasilStream {
        val hasil = com.tanwir.studio.domain.SumberStream.periksa(url)
        if (!hasil.sah) {
            streamError = hasil.galat
            notifyState()
            return hasil
        }
        streamUrl = hasil.url
        streamError = ""
        if (mode != null && com.tanwir.studio.domain.ModeStream.sah(mode)) {
            streamMode = mode.uppercase()
        }
        notifyState()
        return hasil
    }

    /** Menghentikan siaran; slide & kamera tidak ikut berhenti. */
    fun hentikanStream() {
        if (streamUrl.isBlank() && streamError.isBlank()) return
        streamUrl = ""
        streamError = ""
        notifyState()
    }

    fun aturModeStream(mode: String) {
        if (!com.tanwir.studio.domain.ModeStream.sah(mode)) return
        streamMode = mode.uppercase()
        notifyState()
    }

    fun aturSuaraStream(bisu: Boolean) {
        streamMuted = bisu
        notifyState()
    }

    fun aturJendelaStream(sudut: Int, ukuran: String) {
        if (com.tanwir.studio.domain.SudutLayar.sah(sudut)) streamCorner = sudut
        val size = ukuran.uppercase().take(1)
        if (com.tanwir.studio.domain.TataLetakLive.ukuranSah(size)) streamSize = size
        notifyState()
    }

    var remoteEnabled by mutableStateOf(true)
        private set
    var exitRequested by mutableStateOf(false)
        private set

    // Timer pemateri / sesi (Tahap 13).
    var timerVisible by mutableStateOf(false)
        private set
    var timerRunning by mutableStateOf(false)
        private set

    /**
     * Timer yang sedang berjalan dalam milidetik, diperbarui tiap 0,5 detik
     * (Iterasi 86). Dulu layar memanggil `timerElapsed()` langsung saat
     * menggambar, sehingga angkanya **tidak pernah bergerak** — tampilan mentok
     * di 00:00 walau timer sudah mulai (keluhan lapangan).
     */
    var timerNow by mutableLongStateOf(0L)
        private set
    private var timerAccumulated = 0L
    private var timerStartedAt = 0L

    // Scene Scheduler: ikuti agenda aktif → slide tertaut otomatis tampil.
    var autoFollowAgenda by mutableStateOf(true)
        private set

    // Brand Kit di layar presentasi.
    var brandVisible by mutableStateOf(true)
        private set

    /** Nama operator yang berhasil pairing (ditampilkan di HUD). */
    var operators by mutableStateOf<List<String>>(emptyList())
        private set

    /** Nomor urut perintah remote terakhir yang sudah dijalankan layar ini. */
    private var seqPerintah = 0
    /** Nama perintah remote terakhir (bahasa awam) — ikut dikirim ke operator. */
    private var perintahTerakhir = ""
    private var perintahDari = ""
    /**
     * Pemberitahuan singkat di layar setiap ada perintah remote masuk
     * (mis. "Remote: Slide berikutnya"). Inilah bukti visual bahwa tombol di HP
     * operator benar-benar bekerja — keluhan isu #12: "tombol terasa palsu".
     */
    var remoteNotice by mutableStateOf("")
        private set
    private var noticeJob: Job? = null

    /**
     * Peringatan di layar bila ada remote mencoba memakai kode pairing lama /
     * belum dipasangkan (Iterasi 83). Tanpa ini operator hanya melihat tombol
     * yang tidak bereaksi, tanpa petunjuk apa pun di layar.
     */
    var pairPeringatan by mutableStateOf("")
        private set
    private var peringatanTerakhirMs = 0L

    private val settings: StateFlow<com.tanwir.studio.data.local.entity.SettingsEntity?> =
        container.settingsRepo.observe()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val brandSettings: StateFlow<com.tanwir.studio.data.local.entity.SettingsEntity?> = settings

    private val audio =
        container.appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val server = RemoteServer(DEFAULT_REMOTE_PORT, pairCode)

    private var resumeIndex = -1


    private fun persistIndex() {
        sessionPrefs.edit().putInt("resume_$eventId", index).apply()
    }

    fun toggleAutoFollow() {
        autoFollowAgenda = !autoFollowAgenda
        notifyState()
    }

    fun toggleBrand() {
        brandVisible = !brandVisible
        notifyState()
    }

    // ---------------------------------------------------------------- navigasi

    fun next() {
        val last = slides.value.lastIndex
        if (last < 0) return
        if (index < last) index++ else autoMode = false
        syncWheelAngle()
        persistIndex()
        notifyState()
    }

    fun prev() {
        if (index > 0) index--
        syncWheelAngle()
        persistIndex()
        notifyState()
    }

    /** Lompat ke slide dengan label scene berbeda berikutnya (pergantian bagian acara). */
    fun jumpToNextScene() {
        val list = slides.value
        if (list.isEmpty()) return
        val currentScene = list.getOrNull(index)?.sceneLabel ?: ""
        val target = list.indices
            .firstOrNull { it > index && list[it].sceneLabel != currentScene }
            ?: list.indices.firstOrNull { list[it].sceneLabel != currentScene }
            ?: return
        jump(target)
    }

    fun jump(target: Int) {
        val last = slides.value.lastIndex
        if (last < 0) return
        index = target.coerceIn(0, last)
        syncWheelAngle()
        persistIndex()
        notifyState()
    }

    fun toggleAuto() {
        autoMode = !autoMode
        notifyState()
    }

    // ------------------------------------------------------------- tampilan UI

    fun toggleControls() {
        controlsVisible = !controlsVisible
    }


    fun toggleClock() {
        clockVisible = !clockVisible
        notifyState()
    }

    fun toggleFilmstrip() {
        filmstripVisible = !filmstripVisible
        // Wajib disiarkan: tanpa ini saklar "Daftar" di HP operator tidak pernah
        // berubah walau layar sudah mengikuti (keluhan isu #12).
        notifyState()
    }

    fun toggleRunning() {
        runningVisible = !runningVisible
        notifyState()
    }

    fun toggleBlack() {
        blackScreen = !blackScreen
        notifyState()
    }

    fun showEmergency(text: String) {
        emergencyText = text.trim().ifBlank { null }
        notifyState()
    }

    fun clearEmergency() {
        emergencyText = null
        notifyState()
    }

    /**
     * Tampilkan kartu info/iklan di atas tayangan. [autoHideSeconds] > 0 membuat
     * kartu hilang sendiri; tayangan tidak pernah berhenti karenanya.
     */
    fun showLiveOverlay(
        title: String,
        text: String,
        position: OverlayPosition = overlayPosition,
        autoHideSeconds: Int = 0
    ) {
        overlayTitle = title.trim()
        overlayText = text.trim()
        overlayPosition = position
        overlayHideJob?.cancel()
        if (autoHideSeconds > 0) {
            overlayHideJob = viewModelScope.launch {
                delay(autoHideSeconds * 1000L)
                overlayText = ""
                overlayTitle = ""
            }
        }
        notifyState()
    }

    /** Nyalakan/matikan jendela kamera penceramah (tayangan tetap berjalan). */
    fun setCameraPiP(on: Boolean) {
        cameraVisible = on
        notifyState()
    }

    fun toggleCameraPiP() = setCameraPiP(!cameraVisible)

    fun switchCamera() {
        cameraFront = !cameraFront
    }

    /**
     * Penanda "putar/jeda media slide" (Iterasi 85). Bertambah setiap operator
     * menekan tombol di remote; [VideoLayer] menyimaknya untuk menjeda atau
     * memutar lagi — sama seperti mengetuk gambar video di HP layar.
     */
    var mediaTick by mutableIntStateOf(0)
        private set

    fun hideLiveOverlay() {
        overlayHideJob?.cancel()
        overlayTitle = ""
        overlayText = ""
        notifyState()
    }

    /**
     * Sunting judul/subjudul slide yang SEDANG tampil tanpa menghentikan
     * presentasi: data disimpan ke Room, lalu alur `slides` langsung
     * menyegarkan layar (tidak ada perubahan urutan slide).
     */
    fun quickEditSlide(slideId: Long, newTitle: String, newSubtitle: String) {
        viewModelScope.launch {
            val current = slides.value.firstOrNull { it.id == slideId } ?: return@launch
            if (current.title == newTitle && current.subtitle == newSubtitle) return@launch
            container.slideRepo.save(
                current.copy(
                    title = newTitle,
                    subtitle = newSubtitle,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleRemote() {
        remoteEnabled = !remoteEnabled
        if (remoteEnabled) {
            server.start()
            broadcaster.start(NetworkUtils.localIpv4())
        } else {
            server.stop()
            broadcaster.stop()
        }
    }

    fun requestExit() {
        exitRequested = true
    }

    // --------------------------------------------------------- timer pemateri

    /**
     * Durasi timer sesi dalam milidetik.
     *
     * (Iterasi 88) Memakai `SystemClock.elapsedRealtime()` — jam **monotonik**.
     * Dulu memakai `System.currentTimeMillis()`: begitu HP menyelaraskan jam
     * dengan jaringan (atau zona waktunya berubah) di tengah acara, angka timer
     * bisa melompat atau bahkan mundur ke negatif.
     */
    fun timerElapsed(): Long =
        if (timerRunning) {
            timerAccumulated + (android.os.SystemClock.elapsedRealtime() - timerStartedAt)
        } else {
            timerAccumulated
        }

    /**
     * Bisukan / nyalakan lagi suara tayangan. Dipakai tombol M di keyboard
     * eksternal dan remote (perintah AUDIO_MUTE memakai jalur yang sama).
     */
    fun toggleMute() {
        val bisu = !audioMuted
        runCatching {
            audio?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                if (bisu) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE,
                0
            )
        }
        audioMuted = bisu
        notifyState()
    }

    fun toggleTimer() {
        if (timerRunning) {
            timerAccumulated += android.os.SystemClock.elapsedRealtime() - timerStartedAt
            timerRunning = false
        } else {
            timerStartedAt = android.os.SystemClock.elapsedRealtime()
            timerRunning = true
        }
        notifyState()
    }

    fun resetTimer() {
        timerRunning = false
        timerAccumulated = 0
        notifyState()
    }

    fun toggleTimerVisible() {
        timerVisible = !timerVisible
        notifyState()
    }

    /** Slide papan skor yang sedang tampil (null bila bukan SCOREBOARD). */
    fun currentScoreSlide(): SlideEntity? {
        val slide = slides.value.getOrNull(index) ?: return null
        return if (slide.layout == SlideLayout.SCOREBOARD) slide else null
    }

    // ------------------------------------------------------------ game: undian
    /** Hitungan suara terbaru di memori (slide id → CSV) agar tampil seketika. */
    private val voteOverrides = mutableStateMapOf<Long, String>()

    /** Kunci untuk perubahan hitungan suara (tombol layar, remote, dan web penonton). */
    private val voteLock = Any()

    /**
     * Mode latihan (gladi bersih): semua hasil permainan hanya hidup di memori —
     * tidak menulis ke basis data dan tidak masuk jejak aksi, sehingga data acara
     * asli tidak berubah saat panitia berlatih.
     */
    var practiceMode by mutableStateOf(false)
        private set

    fun togglePracticeMode() {
        practiceMode = !practiceMode
        notifyState()
    }

    /**
     * Menutup mode latihan: nilai latihan dibuang, kembali ke slide pertama, dan
     * penyimpanan normal diaktifkan lagi — data acara tetap tidak pernah tersentuh.
     */
    fun endPractice() {
        scoreOverrides.clear()
        winnerOverrides.clear()
        practiceMode = false
        if (slides.value.isNotEmpty()) {
            index = 0
            persistIndex()
        }
        notifyState()
    }

    private val scoreOverrides = mutableStateMapOf<Long, Pair<Int, Int>>()
    private val winnerOverrides = mutableStateMapOf<Long, String>()

    /** Slide versi tampilan: memakai nilai latihan bila mode latihan aktif. */
    fun displaySlide(slide: SlideEntity): SlideEntity {
        if (!practiceMode) return slide
        val scores = scoreOverrides[slide.id]
        val winner = winnerOverrides[slide.id]
        return slide.copy(
            scoreA = scores?.first ?: slide.scoreA,
            scoreB = scores?.second ?: slide.scoreB,
            source = winner ?: slide.source
        )
    }

    /** Server halaman voting penonton (HTTP lokal, tanpa internet). */
    private var voteServer: VoteServer? = null

    /** True bila halaman voting berhasil dibuka di jaringan lokal. */
    var voteServerReady by mutableStateOf(false)
        private set

    /** Pengaturan: halaman voting aktif & port yang dipakai (bisa diubah di Pengaturan). */
    var voteServerEnabled by mutableStateOf(true)
        private set
    var votePort by mutableIntStateOf(DEFAULT_VOTE_PORT)
        private set

    private var voteConfigured = false
    /** Terapkan pengaturan server voting; server dijalankan ulang hanya bila berubah. */
    private fun configureVoteServer(enabled: Boolean, port: Int) {
        val safePort = port.coerceIn(1024, 65535)
        if (voteConfigured && enabled == voteServerEnabled && safePort == votePort) return
        voteConfigured = true
        voteServerEnabled = enabled
        votePort = safePort
        voteServer?.stop()
        voteServer = null
        voteServerReady = false
        if (enabled) openVoteServer()
    }

    /** Mencoba membuka kembali halaman voting (mis. port sempat dipakai aplikasi lain). */
    fun ensureVoteServer() {
        if (voteServerEnabled && voteServer?.isRunning != true) openVoteServer()
    }

    private fun openVoteServer() {
        val server = VoteServer(
            port = votePort,
            stateProvider = { publicVoteState() },
            onSubmit = { index, _ ->
                if (currentSlideOf(SlideLayout.VOTE) == null) {
                    VoteSubmitResult(false, "Belum ada sesi voting yang dibuka.")
                } else {
                    addVote(index, actor = "Halaman penonton")
                    VoteSubmitResult(true)
                }
            }
        )
        voteServer = server
        server.start { ok ->
            // Hasil datang dari thread latar; state hanya diubah di thread utama.
            viewModelScope.launch { voteServerReady = ok }
        }
    }

    /** Alamat yang dibuka penonton di browser HP (hanya berarti di Wi-Fi yang sama). */
    val publicVoteUrl: String
        get() = NetworkUtils.localIpv4()?.let { ip -> "http://$ip:$votePort" } ?: "" 

    /** Data voting untuk halaman penonton. */
    private fun publicVoteState(): PublicVotePayload {
        val slide = currentSlideOf(SlideLayout.VOTE)
            ?: return PublicVotePayload(active = false)
        val options = slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }
        val raw = VoteCodec.parse(voteOverrides[slide.id] ?: slide.voteCounts)
        val counts = List(options.size) { index -> raw.getOrNull(index) ?: 0 }
        return PublicVotePayload(
            active = options.isNotEmpty(),
            title = slide.title.ifBlank { "Pilih salah satu" },
            subtitle = slide.subtitle,
            labels = options,
            counts = counts,
            total = counts.sum()
        )
    }

    /** Sudut roda undian untuk slide WHEEL yang sedang tampil. */
    var wheelAngle by mutableFloatStateOf(0f)
        private set
    var wheelSpinning by mutableStateOf(false)
        private set

    /** Slide dengan [layout] tertentu yang sedang tampil (null bila berbeda). */
    fun currentSlideOf(layout: String): SlideEntity? {
        val slide = slides.value.getOrNull(index) ?: return null
        return if (slide.layout == layout) slide else null
    }

    /** Mencatat aksi permainan (pelaku + waktu) untuk rekap dan CSV. */
    private fun logAction(action: String, detail: String, actor: String) {
        if (practiceMode) return
        // Progres panduan: undian/voting/skor benar-benar dipakai.
        StepFlags.mark(container.appContext, StepFlags.GAME)
        val slideNo = index + 1
        viewModelScope.launch {
            runCatching {
                container.gameActionRepo.record(
                    GameActionEntity(
                        eventId = eventId,
                        actor = actor,
                        action = action,
                        detail = detail,
                        slideNumber = slideNo
                    )
                )
            }
        }
    }

    /** Daftar peserta roda undian pada sebuah slide (satu nama per baris). */
    fun wheelNames(slide: SlideEntity): List<String> =
        slide.body.split('\n').map { it.trim() }.filter { it.isNotBlank() }

    /**
     * Menaruh roda pada posisi pemenang yang tersimpan, supaya gambar roda dan
     * nama pemenang tidak pernah bertentangan saat slide dibuka kembali.
     */
    private fun syncWheelAngle() {
        if (wheelSpinning) return
        val slide = slides.value.getOrNull(index)
        if (slide == null || slide.layout != SlideLayout.WHEEL) {
            wheelAngle = 0f
            return
        }
        val names = wheelNames(slide)
        val winner = names.indexOfFirst { it == slide.source.trim() }
        wheelAngle = if (winner >= 0) WheelMath.angleFor(winner, names.size) else 0f
    }

    /** Memutar roda undian lalu menyimpan nama pemenang ke slide (tampil di TV). */
    fun spinWheel(actor: String = "Layar presentasi") {
        if (wheelSpinning) return
        val slide = currentSlideOf(SlideLayout.WHEEL) ?: return
        val names = wheelNames(slide)
        if (names.isEmpty()) return
        wheelSpinning = true
        viewModelScope.launch {
            val start = wheelAngle
            val turns = 4 + kotlin.random.Random.nextInt(3)
            val extra = kotlin.random.Random.nextInt(360).toFloat()
            val total = 360f * turns + extra
            val duration = 2600f
            val begin = System.currentTimeMillis()
            var frame = 0
            while (true) {
                val t = ((System.currentTimeMillis() - begin) / duration).coerceIn(0f, 1f)
                // Ease-out kubik: cepat di awal, melambat di akhir.
                val eased = 1f - (1f - t) * (1f - t) * (1f - t)
                wheelAngle = start + total * eased
                if (t >= 1f) break
                // Kirim sudut ke remote sesekali (bukan setiap frame) agar hemat.
                if (frame % 8 == 0) notifyState()
                frame++
                delay(16)
            }
            val winnerIndex = WheelMath.indexAt(wheelAngle, names.size)
            // Roda "dikunci" ke tengah segmen pemenang agar penunjuk & nama cocok.
            wheelAngle = WheelMath.angleFor(winnerIndex, names.size)
            if (practiceMode) {
                winnerOverrides[slide.id] = names[winnerIndex]
            } else {
                container.slideRepo.save(slide.copy(source = names[winnerIndex]))
                logAction("Putar roda undian", "Pemenang: " + names[winnerIndex], actor)
            }
            wheelSpinning = false
            notifyState()
        }
    }

    /** Membersihkan pemenang sebelumnya lalu memutar roda lagi (satu ketukan). */
    fun respinWheel(actor: String = "Layar presentasi") {
        if (wheelSpinning) return
        val slide = currentSlideOf(SlideLayout.WHEEL) ?: return
        if (wheelNames(slide).isEmpty()) return
        if (practiceMode) {
            winnerOverrides[slide.id] = ""
        } else if (slide.source.isNotBlank()) {
            viewModelScope.launch { container.slideRepo.save(slide.copy(source = "")) }
            logAction("Ulangi undian", "Pemenang sebelumnya dihapus", actor)
        }
        spinWheel(actor)
    }

    // ------------------------------------------------------------- game: voting
    /** Menambah satu suara pilihan ke-[optionIndex] pada slide VOTE. */
    fun addVote(optionIndex: Int, actor: String = "Layar presentasi") {
        val slide = currentSlideOf(SlideLayout.VOTE) ?: return
        if (optionIndex < 0) return
        val options = wheelNames(slide)
        val label = ('A' + optionIndex).toString() + ": " + (options.getOrNull(optionIndex) ?: "-")
        // Nilai terbaru di memori dipakai agar ketukan cepat (atau suara dari web
        // penonton yang datang bersamaan) tidak saling menimpa.
        val counts = synchronized(voteLock) {
            val base = voteOverrides[slide.id] ?: slide.voteCounts
            VoteCodec.addVote(base, optionIndex).also { voteOverrides[slide.id] = it }
        }
        if (counts.isBlank()) return
        logAction("Tambah suara", label, actor)
        notifyState()
        if (!practiceMode) {
            viewModelScope.launch { container.slideRepo.save(slide.copy(voteCounts = counts)) }
        }
    }

    /** Mengosongkan suara (mulai sesi voting baru). */
    fun resetVotes(actor: String = "Layar presentasi") {
        val slide = currentSlideOf(SlideLayout.VOTE) ?: return
        voteServer?.clearVotes()
        voteOverrides[slide.id] = ""
        logAction("Reset suara", slide.title.ifBlank { "Voting" }, actor)
        notifyState()
        if (!practiceMode) {
            viewModelScope.launch { container.slideRepo.save(slide.copy(voteCounts = "")) }
        }
    }

    /** Hitungan suara terbaru (memori) untuk slide tertentu. */
    fun voteCountsOf(slide: SlideEntity): String = voteOverrides[slide.id] ?: slide.voteCounts


    /**
     * Menambah/mengurangi skor tim pada slide papan skor yang sedang tampil.
     * Perubahan langsung tersimpan sehingga ikut terlihat di layar eksternal.
     */
    fun adjustScore(teamA: Boolean, delta: Int, actor: String = "Layar presentasi") {
        val slide = currentScoreSlide() ?: return
        if (practiceMode) {
            val base = scoreOverrides[slide.id] ?: (slide.scoreA to slide.scoreB)
            scoreOverrides[slide.id] = if (teamA) {
                (base.first + delta).coerceAtLeast(0) to base.second
            } else {
                base.first to (base.second + delta).coerceAtLeast(0)
            }
            notifyState()
            return
        }
        val updated = if (teamA) {
            slide.copy(scoreA = (slide.scoreA + delta).coerceAtLeast(0))
        } else {
            slide.copy(scoreB = (slide.scoreB + delta).coerceAtLeast(0))
        }
        val teamName = (if (teamA) updated.teamA else updated.teamB).ifBlank { if (teamA) "Tim A" else "Tim B" }
        val score = if (teamA) updated.scoreA else updated.scoreB
        logAction("Ubah skor", teamName + " → " + score, actor)
        viewModelScope.launch { container.slideRepo.save(updated) }
    }

    // -------------------------------------------------------- kendali jarak jauh

    private fun currentState(): RemoteState {
        val list = slides.value
        val current = list.getOrNull(index)
        return RemoteState(
            index = index,
            total = list.size,
            title = current?.title?.ifBlank { "Slide ${index + 1}" } ?: "Tidak ada slide",
            layout = current?.layout ?: "",
            black = blackScreen,
            auto = autoMode,
            running = runningVisible,
            clock = clockVisible,
            emergency = emergencyText ?: "",
            timerMillis = timerElapsed(),
            timerRunning = timerRunning,
            practice = practiceMode,
            autoFollow = autoFollowAgenda,
            voteUrl = if (voteServerReady) publicVoteUrl else "",
            voteTotal = current?.let { VoteCodec.total(voteOverrides[it.id] ?: it.voteCounts) } ?: 0,
            overlay = overlayText,
            camera = cameraVisible,
            cameraDepan = cameraFront,
            cameraFeed = remoteCameraActive,
            cameraCorner = remoteCameraCorner,
            cameraSize = remoteCameraSize,
            cameraMirror = remoteCameraMirror,
            brand = brandVisible,
            brandNama = settings.value?.brandName.orEmpty(),
            brandTagline = settings.value?.brandTagline.orEmpty(),
            brandWarna = settings.value?.brandColor.orEmpty(),
            timerVisible = timerVisible,
            sponsor = sponsorText.orEmpty(),
            frame = bingkaiId,
            plateName = plateNama.orEmpty(),
            plateRole = plateJabatan.orEmpty(),
            stream = streamUrl,
            streamMode = streamMode,
            streamMuted = streamMuted,
            streamJudul = com.tanwir.studio.domain.SumberStream.namaTampil(streamUrl),
            streamError = streamError,
            volume = audioVolume,
            muted = audioMuted,
            filmstrip = filmstripVisible,
            seq = seqPerintah,
            // Penanda sesi server layar: bukti bagi operator apakah ia sedang
            // tersambung ke aplikasi layar yang sama (Iterasi 84).
            sesi = server.sesi,
            lastCmd = perintahTerakhir,
            lastWho = perintahDari,
            operators = operators.size,
            slides = list.mapIndexed { i, s ->
                RemoteSlide(
                    id = s.id,
                    index = i,
                    title = s.title.ifBlank { "Slide ${i + 1}" },
                    layout = s.layout,
                    subtitle = s.subtitle.take(120),
                    body = s.body.take(220),
                    arabic = s.arabic.take(160),
                    bg = s.bgColor,
                    text = s.textColor,
                    accent = s.accentColor,
                    scoreA = scoreOverrides[s.id]?.first ?: s.scoreA,
                    scoreB = scoreOverrides[s.id]?.second ?: s.scoreB,
                    teamA = s.teamA,
                    teamB = s.teamB,
                    voteCounts = voteOverrides[s.id] ?: s.voteCounts,
                    winner = winnerOverrides[s.id] ?: s.source,
                    wheelAngle = if (s.id == slides.value.getOrNull(index)?.id) wheelAngle else 0f,
                    wheelSpinning = wheelSpinning,
                    scene = s.sceneLabel
                )
            }
        )
    }

    /**
     * Simpan identitas merek (Brand Kit) dari remote (Iterasi 86).
     *
     * Remote mengirim "nama|tagline|#warna". Bagian kosong dibiarkan seperti
     * sebelumnya, kecuali operator memang mengosongkan nama/tagline.
     */
    private fun simpanBrand(nama: String, tagline: String, warna: String) {
        if (nama.isBlank() && tagline.isBlank() && warna.isBlank()) return
        val warnaSah = WarnaHex.rapikan(warna)
        viewModelScope.launch {
            container.settingsRepo.update { lama ->
                lama.copy(
                    brandName = nama.ifBlank { lama.brandName },
                    brandTagline = tagline,
                    brandColor = warnaSah.ifBlank { lama.brandColor }
                )
            }
            tampilkanNotice("Brand Kit diperbarui")
            notifyState()
        }
    }

    private fun notifyState() {
        // Isi volume awal supaya remote tidak menampilkan "—" saat pertama dibuka.
        if (audioVolume < 0) audioVolume = bacaVolumePersen()
        if (remoteEnabled) server.broadcast(currentState())
    }

    private fun handleCommand(command: RemoteCommand) {
        // Bukti terima: simpan nomor urut & nama perintah, lalu tampilkan
        // pemberitahuan singkat di layar supaya operator melihat reaksinya.
        // (Iterasi 86) Layar WAJIB memantulkan nomor urut milik operator, apa pun
        // nilai penghitung layar sendiri. Dulu hanya dipakai bila lebih besar,
        // sehingga setelah layar melayani banyak perintah (atau operator lain),
        // angka layar selalu lebih tinggi → semua jawaban dianggap "tidak
        // dijawab" di remote (jejak: `jawaban layar: menunggu`, padahal perintah
        // sudah jalan).
        seqPerintah = if (command.seq > 0) command.seq else seqPerintah + 1
        // Perintah internal (denyut keadaan tiap 4 dtk, pairing, gambar kamera)
        // tidak diumumkan: dulu "Minta data layar" muncul berulang di HP layar
        // sehingga tayangan tertutup notifikasi yang tidak perlu.
        if (command.cmd !in RemoteCommands.tanpaNotice) {
            perintahTerakhir = RemoteLabels.nama(command.cmd)
            perintahDari = command.who.trim().ifBlank { "Operator" }
            tampilkanNotice("${perintahDari}: $perintahTerakhir")
        }
        when (command.cmd) {
            RemoteCommands.NEXT -> next()
            RemoteCommands.PREV -> prev()
            RemoteCommands.JUMP -> jump(command.value)
            RemoteCommands.AUTO -> toggleAuto()
            RemoteCommands.BLACK ->
                if (SaklarLayar.perluUbah(command.value, blackScreen)) toggleBlack()
            RemoteCommands.RUNNING ->
                if (SaklarLayar.perluUbah(command.value, runningVisible)) toggleRunning()
            RemoteCommands.BRAND ->
                if (SaklarLayar.perluUbah(command.value, brandVisible)) toggleBrand()
            RemoteCommands.BRAND_SET -> {
                // Format: "nama|tagline|#warna" (bagian boleh kosong).
                val bagian = command.text.split("|")
                val nama = bagian.getOrNull(0)?.trim().orEmpty()
                val tagline = bagian.getOrNull(1)?.trim().orEmpty()
                val warna = bagian.getOrNull(2)?.trim().orEmpty()
                simpanBrand(nama, tagline, warna)
            }
            RemoteCommands.FRAME -> if (command.text.isNotBlank()) pilihBingkai(command.text.trim())
            RemoteCommands.PLATE -> {
                // Format: "nama\njabatan"; kosong = kembali memakai data agenda.
                val (nama, jabatan) = com.tanwir.studio.domain.BingkaiKustom.uraiPelat(command.text)
                plateNama = nama.takeIf { it.isNotBlank() }
                plateJabatan = jabatan
            }
            RemoteCommands.STREAM -> {
                // Teks kosong = hentikan siaran (tombol "Hentikan" di remote).
                if (command.text.isBlank()) hentikanStream() else putarStream(command.text)
            }
            RemoteCommands.STREAM_MODE -> aturModeStream(
                if (command.value == 1) com.tanwir.studio.domain.ModeStream.JENDELA
                else com.tanwir.studio.domain.ModeStream.PENUH
            )
            RemoteCommands.STREAM_MUTE -> aturSuaraStream(command.value > 0)
            RemoteCommands.STREAM_LAYOUT -> aturJendelaStream(command.value, command.text)
            RemoteCommands.SPONSOR -> {
                val isi = command.text.trim().take(200)
                sponsorText = if (isi.isBlank()) null else isi
                // Sponsor hanya berguna bila teks berjalan memang ditampilkan.
                if (sponsorText != null && !runningVisible) toggleRunning()
            }
            RemoteCommands.CLOCK ->
                if (SaklarLayar.perluUbah(command.value, clockVisible)) toggleClock()
            RemoteCommands.FILMSTRIP ->
                if (SaklarLayar.perluUbah(command.value, filmstripVisible)) toggleFilmstrip()
            RemoteCommands.EMERGENCY -> {
                if (command.text.isBlank()) clearEmergency() else showEmergency(command.text)
            }
            RemoteCommands.OVERLAY -> {
                // Format: "judul\nisi" — judul boleh tidak ada.
                val lines = command.text.trim().split("\n", limit = 2)
                val judul = if (lines.size > 1) lines[0] else ""
                val isi = if (lines.size > 1) lines[1] else lines[0]
                val posisi = OverlayPosition.entries.getOrElse(command.value) { OverlayPosition.BAWAH }
                if (isi.isBlank()) hideLiveOverlay() else showLiveOverlay(judul, isi, posisi)
            }
            RemoteCommands.OVERLAY_HIDE -> hideLiveOverlay()
            RemoteCommands.CAMERA_FEED -> {
                // value = slot jendela (1/2); nilai 0 atau text "off" = matikan.
                val slot = slotKamera(command.value)
                val mati = command.value <= 0 || command.text.trim() == "off"
                if (mati) {
                    remoteCameraFrames.remove(slot)
                    watchdogKamera.remove(slot)?.cancel()
                    remoteCameraMenunggu = false
                } else {
                    remoteCameraMenunggu = remoteCameraFrames[slot] == null
                    jagaJendelaKamera(slot)
                }
                notifyState()
            }
            RemoteCommands.CAMERA_FRAME -> {
                // Frame dikirim ±5x/detik; jadwal tutup diperpanjang tiap frame.
                val slot = slotKamera(command.value)
                jagaJendelaKamera(slot)
                // (Iterasi 88) Satu dekode per slot pada satu waktu. Frame yang tiba
                // saat slot masih sibuk dilewati — frame berikutnya (200 ms lagi)
                // sudah menggantikannya, jadi tidak ada gambar yang "tertinggal".
                if (kameraSibuk.add(slot)) viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                    try {
                        val bytes = runCatching {
                            android.util.Base64.decode(command.text, android.util.Base64.NO_WRAP)
                        }.getOrNull()
                        val bitmap = bytes?.let {
                            android.graphics.BitmapFactory.decodeByteArray(it, 0, it.size)
                        }
                        if (bitmap != null) {
                            remoteCameraFrames[slot] = bitmap
                            remoteCameraMenunggu = false
                        }
                    } finally {
                        kameraSibuk.remove(slot)
                    }
                }
            }
            RemoteCommands.CAMERA -> {
                val target = SaklarLayar.target(command.value)
                if (target == null) {
                    setCameraPiP(!cameraVisible)
                } else if (cameraVisible != target) {
                    setCameraPiP(target)
                }
            }
            RemoteCommands.EXIT -> requestExit()
            RemoteCommands.CAMERA_LAYOUT -> {
                if (command.value in 0..3) remoteCameraCorner = command.value
                if (command.text.isNotBlank()) {
                    // Iterasi 85: ukuran kini bisa "SETENGAH"/"PENUH" — jangan
                    // dipotong satu huruf seperti versi sebelumnya.
                    remoteCameraSize = KameraJendela.normalisasi(command.text)
                }
            }
            RemoteCommands.AUTO_FOLLOW -> {
                val target = command.valueSafe(1) > 0
                if (autoFollowAgenda != target) toggleAutoFollow()
            }
            RemoteCommands.PRACTICE -> {
                val target = command.valueSafe(1) > 0
                if (practiceMode != target) {
                    if (target) togglePracticeMode() else endPractice()
                }
            }
            RemoteCommands.CAMERA_SWITCH -> switchCamera()
            RemoteCommands.MEDIA_TOGGLE -> mediaTick++
            RemoteCommands.CAMERA_MIRROR -> {
                remoteCameraMirror = command.valueSafe(1) > 0
            }
            RemoteCommands.VOLUME_SET -> {
                val persen = command.value.coerceIn(0, 100)
                runCatching {
                    val maks = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 0
                    if (maks > 0) {
                        audio?.setStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            (maks * persen) / 100,
                            0
                        )
                    }
                }
                audioVolume = persen
                if (persen > 0) audioMuted = false
            }
            RemoteCommands.AUDIO_MUTE -> {
                val bisu = command.valueSafe(1) > 0
                runCatching {
                    audio?.adjustStreamVolume(
                        AudioManager.STREAM_MUSIC,
                        if (bisu) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE,
                        0
                    )
                }
                audioMuted = bisu
            }
            RemoteCommands.VOLUME_UP -> {
                audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0)
                audioVolume = bacaVolumePersen()
            }
            RemoteCommands.VOLUME_DOWN -> {
                audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0)
                audioVolume = bacaVolumePersen()
            }
            RemoteCommands.TIMER_TOGGLE -> toggleTimer()
            RemoteCommands.TIMER_RESET -> resetTimer()
            RemoteCommands.TIMER_SHOW ->
                if (SaklarLayar.perluUbah(command.value, timerVisible)) toggleTimerVisible()
            RemoteCommands.SCENE_NEXT -> jumpToNextScene()
            RemoteCommands.WHEEL_SPIN -> spinWheel(remoteActor(command))
            RemoteCommands.WHEEL_RESET -> respinWheel(remoteActor(command))
            RemoteCommands.VOTE -> addVote(command.value - 1, remoteActor(command))
            RemoteCommands.VOTE_RESET -> resetVotes(remoteActor(command))
            RemoteCommands.SCORE -> {
                val delta = if (command.valueSafe(1) > 0) 1 else -1
                adjustScore(
                    teamA = command.text.equals("A", ignoreCase = true),
                    delta = delta,
                    actor = remoteActor(command)
                )
            }
            RemoteCommands.GET_STATE -> {
                // Denyut operator: cukup jawab keadaan terbaru sekali.
                notifyState()
                return
            }
        }
        notifyState()
    }

    /**
     * Membuat kode pairing baru untuk perangkat ini (Iterasi 83).
     *
     * Dipakai bila HP operator lama tidak lagi dipakai: kode lama langsung tidak
     * berlaku, sehingga HP yang tidak dikenal tidak bisa mengendalikan tayangan.
     */
    fun kodePairingBaru(): String {
        val baru = Random.nextInt(1_000_000).toString().padStart(6, '0')
        pairCode = baru
        sessionPrefs.edit().putString("pair_code", baru).apply()
        server.ubahKode(baru)
        tampilkanNotice("Kode pairing baru: $baru")
        notifyState()
        return baru
    }

    /**
     * Catat penolakan remote dengan pembatasan waktu.
     *
     * Remote yang memakai kode lama akan mencoba berulang; tanpa pembatasan,
     * layar menampilkan peringatan terus-menerus dan mengganggu tayangan.
     */
    private fun peringatkanPenolakan(alasan: String) {
        val sekarang = android.os.SystemClock.elapsedRealtime()
        if (sekarang - peringatanTerakhirMs < 15_000L) return
        peringatanTerakhirMs = sekarang
        pairPeringatan = "$alasan — tekan \"Kode baru\" lalu pindai QR lagi"
        viewModelScope.launch {
            delay(12_000)
            if (pairPeringatan.startsWith(alasan)) pairPeringatan = ""
        }
    }

    /** Tampilkan pemberitahuan singkat (2,5 detik) lalu bersihkan sendiri. */
    private fun tampilkanNotice(teks: String) {
        noticeJob?.cancel()
        remoteNotice = teks
        noticeJob = viewModelScope.launch {
            delay(2500)
            remoteNotice = ""
        }
    }

    /** Nomor slot jendela kamera (1 atau 2); nilai 0/tak dikenal dianggap slot 1. */
    private fun slotKamera(nilai: Int): Int = if (nilai in 1..2) nilai else 1

    /** Perpanjang umur jendela kamera slot tertentu; tutup sendiri bila gambar berhenti. */
    private fun jagaJendelaKamera(slot: Int) {
        watchdogKamera[slot]?.cancel()
        watchdogKamera[slot] = viewModelScope.launch {
            delay(6000)
            remoteCameraFrames.remove(slot)
            remoteCameraMenunggu = false
            watchdogKamera.remove(slot)
            notifyState()
        }
    }

    /** Volume tayangan saat ini dalam persen (0..100, -1 bila tidak terbaca). */
    private fun bacaVolumePersen(): Int = runCatching {
        val maks = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 0
        val kini = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        if (maks > 0) (kini * 100) / maks else -1
    }.getOrDefault(-1)

    /** Nama pelaku untuk jejak aksi: operator remote atau sebutan umum. */
    private fun remoteActor(command: RemoteCommand): String =
        command.who.trim().ifBlank { "Remote operator" }

    // ------------------------------------------------------ ringkasan sesi acara

    /** Waktu Layar Presentasi mulai dibuka (untuk menghitung durasi tayang). */
    // Jam monotonik: durasi sesi tidak ikut melompat bila jam HP diselaraskan.
    private val sessionStartedAt = android.os.SystemClock.elapsedRealtime()

    /** Lama tayang sesi ini dalam milidetik. */
    fun sessionDurationMillis(): Long =
        (android.os.SystemClock.elapsedRealtime() - sessionStartedAt).coerceAtLeast(0L)

    /** Ringkasan hasil permainan pada acara ini (dipakai dialog setelah presentasi). */
    private fun actionRows(): List<GameActionRow> = actions.value.map { action ->
        GameActionRow(action.atMillis, action.actor, action.action, action.detail, action.slideNumber)
    }

    fun recapRows(): List<RecapRow> = GameRecap.build(slides.value, actionRows())

    /** Statistik ringkas: partisipasi penonton web, jumlah putaran, reset, ubah skor. */
    fun stats(): GameStats = GameRecap.stats(actionRows())

    /** Irama partisipasi: jumlah suara per menit untuk [minutes] menit terakhir. */
    fun votesPerMinute(minutes: Int = 30): List<Int> =
        GameRecap.votesPerMinute(actionRows(), minutes)

    /** True bila rekap sudah pernah diekspor pada sesi ini (untuk pengingat keluar). */
    var recapExported by mutableStateOf(false)
        private set

    /** Ekspor rekap hasil ke CSV dari layar presentasi (tanpa keluar ke halaman acara). */
    fun exportRecap(uri: android.net.Uri, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val rows = recapRows()
        val ok = runCatching {
            val name = event.value?.name ?: "Acara"
            container.appContext.contentResolver.openOutputStream(uri)
                ?.bufferedWriter()?.use { writer ->
                    writer.write(GameRecap.toCsv(name, rows, stats = stats()))
                }
                ?: error("gagal membuka berkas keluaran")
            true
        }.getOrDefault(false)
        if (ok) {
            recapExported = true
            StepFlags.mark(container.appContext, StepFlags.RECAP)
        }
        onResult(ok)
    }

    override fun onCleared() {
        voteServer?.stop()
        server.stop()
        broadcaster.stop()
    }
    // --- Inisialisasi dipindah ke akhir kelas (perbaikan crash) ---
    // Alasan: coroutine di blok init langsung mengumpulkan `slides` dan memanggil
    // syncWheelAngle() yang membaca state (`wheelSpinning`). Bila blok init berada
    // SEBELUM deklarasi state tersebut, field delegasi masih null dan aplikasi
    // melempar NullPointerException (laporan relay: PlayerViewModel.kt:865).
    // Dengan init di akhir, seluruh properti pasti sudah terinisialisasi.
    // --- Inisialisasi dipindah ke akhir kelas (perbaikan kerusakan) ---
    // Seluruh properti state Compose WAJIB sudah terbentuk sebelum blok init
    // berjalan. Bila init berada di atas deklarasi, penulisan state mengenai
    // delegasi yang masih null -> NullPointerException, aplikasi tertutup.
    init {
        viewModelScope.launch {
            runningVisible = container.runningTextRepo.getConfigOrDefault(eventId).visible
        }
        server.onCommand = { command -> handleCommand(command) }
        server.onTolakPair = { alasan -> peringatkanPenolakan(alasan) }
        // Kode pairing disimpan supaya remote yang sudah dipasangkan tetap
        // berwenang setelah aplikasi layar ditutup & dibuka lagi.
        sessionPrefs.edit().putString("pair_code", pairCode).apply()
        server.onPair = { operator ->
            if (operator.isNotBlank() && operator !in operators) {
                operators = operators + operator
            } else if (operator.isBlank()) {
                operators = if ("Operator" in operators) operators else operators + "Operator"
            }
            notifyState()
        }
        // Progres panduan memulai: layar presentasi pernah dibuka.
        StepFlags.mark(container.appContext, StepFlags.PLAYER)
        server.stateProvider = { currentState() }
        if (remoteEnabled) {
            server.start()
            broadcaster.start(NetworkUtils.localIpv4())
        }
        // Pemulihan sesi: kembali ke slide terakhir saat aplikasi tertutup.
        resumeIndex = sessionPrefs.getInt("resume_$eventId", -1)
        viewModelScope.launch {
            slides.collect { list ->
                if (resumeIndex in 1..list.lastIndex && index == 0) {
                    index = resumeIndex
                }
                // Slide bisa dihapus dari layar lain saat presentasi berjalan;
                // indeks dijepit agar tidak menunjuk slide yang sudah tidak ada.
                val lastIndex = list.lastIndex.coerceAtLeast(0)
                if (index > lastIndex) index = lastIndex
                // Slide mana pun yang aktif, posisi roda selalu diselaraskan
                // dengan pemenang tersimpan (mis. setelah aplikasi dibuka ulang).
                syncWheelAngle()
                resumeIndex = -1
                notifyState()
            }
        }
        // Scene Scheduler: mengikuti agenda aktif.
        viewModelScope.launch {
            agenda.collect { list ->
                val active = list.firstOrNull { it.status == AgendaStatus.ACTIVE }
                val target = active?.slideLinkIndex ?: -1
                if (autoFollowAgenda && target in slides.value.indices && target != index) {
                    index = target
                    persistIndex()
                    notifyState()
                }
            }
        }
        // Menjaga jam timer tetap segar: layar berdetak sendiri (timerNow) dan
        // remote menerima keadaan tiap detik selama timer berjalan.
        viewModelScope.launch {
            var detik = 0
            while (true) {
                delay(500)
                // Layar berdetak 2×/detik supaya angka timer terlihat berjalan…
                timerNow = timerElapsed()
                detik++
                // …tetapi keadaan hanya disiarkan 1×/detik agar Wi-Fi tidak sesak.
                if (timerRunning && detik % 2 == 0) notifyState()
            }
        }
    }

    // --- Inisialisasi dipindah ke akhir kelas (perbaikan kerusakan) ---
    // Seluruh properti state Compose WAJIB sudah terbentuk sebelum blok init
    // berjalan. Bila init berada di atas deklarasi, penulisan state mengenai
    // delegasi yang masih null -> NullPointerException, aplikasi tertutup.
    init {
        // Ikuti pengaturan: port & sakelar halaman voting.
        viewModelScope.launch {
            container.settingsRepo.observe().collect { settings ->
                configureVoteServer(settings.voteServerEnabled, settings.votePort)
                // Iterasi 81: selama pengguna belum memilih bingkai sendiri, bingkai
                // mengikuti tema aplikasi (mis. Luxury Gold → Emas Klasik).
                if (!bingkaiStore.sudahPilihSendiri()) {
                    val usul = KatalogBingkai.untukTema(settings.appThemeId).id
                    if (bingkaiId != usul) pilihBingkai(usul, manual = false)
                }
            }
        }
    }

}

private fun RemoteCommand.valueSafe(default: Int): Int = if (value in 0..1) value else default
