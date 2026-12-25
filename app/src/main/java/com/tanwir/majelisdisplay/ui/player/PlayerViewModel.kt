package com.tanwir.majelisdisplay.ui.player

import android.content.Context
import android.media.AudioManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.data.local.entity.AgendaItemEntity
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextConfigEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextMessageEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideLayout
import com.tanwir.majelisdisplay.data.local.entity.AgendaStatus
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.remote.DEFAULT_REMOTE_PORT
import com.tanwir.majelisdisplay.remote.DiscoveryBroadcaster
import com.tanwir.majelisdisplay.remote.RemoteCommand
import com.tanwir.majelisdisplay.remote.RemoteCommands
import com.tanwir.majelisdisplay.remote.RemoteServer
import com.tanwir.majelisdisplay.remote.RemoteSlide
import com.tanwir.majelisdisplay.remote.RemoteState
import com.tanwir.majelisdisplay.util.NetworkUtils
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

    /** Kode pairing 6 digit untuk sesi ini; ditampilkan di HUD operator. */
    val pairCode: String = Random.nextInt(1_000_000).toString().padStart(6, '0')

    private val sessionPrefs =
        container.appContext.getSharedPreferences("player_session", Context.MODE_PRIVATE)

    private val broadcaster = DiscoveryBroadcaster(
        port = DEFAULT_REMOTE_PORT,
        deviceName = "Majelis Display (" + android.os.Build.MODEL + ")"
    )

    var index by mutableIntStateOf(0)
        private set
    var autoMode by mutableStateOf(false)
        private set
    var blackScreen by mutableStateOf(false)
        private set
    var emergencyText by mutableStateOf<String?>(null)
        private set
    var controlsVisible by mutableStateOf(true)
        private set
    var filmstripVisible by mutableStateOf(true)
        private set
    var clockVisible by mutableStateOf(true)
        private set
    var runningVisible by mutableStateOf(true)
        private set
    var remoteEnabled by mutableStateOf(true)
        private set
    var exitRequested by mutableStateOf(false)
        private set

    // Timer pemateri / sesi (Tahap 13).
    var timerVisible by mutableStateOf(false)
        private set
    var timerRunning by mutableStateOf(false)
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

    private val settings: StateFlow<com.tanwir.majelisdisplay.data.local.entity.SettingsEntity?> =
        container.settingsRepo.observe()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val brandSettings: StateFlow<com.tanwir.majelisdisplay.data.local.entity.SettingsEntity?> = settings

    private val audio =
        container.appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val server = RemoteServer(DEFAULT_REMOTE_PORT, pairCode)

    private var resumeIndex = -1

    init {
        viewModelScope.launch {
            runningVisible = container.runningTextRepo.getConfigOrDefault(eventId).visible
        }
        server.onCommand = { command -> handleCommand(command) }
        server.onPair = { operator ->
            if (operator.isNotBlank() && operator !in operators) {
                operators = operators + operator
            } else if (operator.isBlank()) {
                operators = if ("Operator" in operators) operators else operators + "Operator"
            }
        }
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
        // Menjaga jam timer di perangkat operator tetap segar.
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (timerRunning) notifyState()
            }
        }
    }

    private fun persistIndex() {
        sessionPrefs.edit().putInt("resume_$eventId", index).apply()
    }

    fun toggleAutoFollow() {
        autoFollowAgenda = !autoFollowAgenda
    }

    fun toggleBrand() {
        brandVisible = !brandVisible
    }

    // ---------------------------------------------------------------- navigasi

    fun next() {
        val last = slides.value.lastIndex
        if (last < 0) return
        if (index < last) index++ else autoMode = false
        persistIndex()
        notifyState()
    }

    fun prev() {
        if (index > 0) index--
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

    fun timerElapsed(): Long =
        if (timerRunning) {
            timerAccumulated + (System.currentTimeMillis() - timerStartedAt)
        } else {
            timerAccumulated
        }

    fun toggleTimer() {
        if (timerRunning) {
            timerAccumulated += System.currentTimeMillis() - timerStartedAt
            timerRunning = false
        } else {
            timerStartedAt = System.currentTimeMillis()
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

    /**
     * Menambah/mengurangi skor tim pada slide papan skor yang sedang tampil.
     * Perubahan langsung tersimpan sehingga ikut terlihat di layar eksternal.
     */
    fun adjustScore(teamA: Boolean, delta: Int) {
        val slide = currentScoreSlide() ?: return
        val updated = if (teamA) {
            slide.copy(scoreA = (slide.scoreA + delta).coerceAtLeast(0))
        } else {
            slide.copy(scoreB = (slide.scoreB + delta).coerceAtLeast(0))
        }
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
                    scoreA = s.scoreA,
                    scoreB = s.scoreB,
                    teamA = s.teamA,
                    teamB = s.teamB,
                    scene = s.sceneLabel
                )
            }
        )
    }

    private fun notifyState() {
        if (remoteEnabled) server.broadcast(currentState())
    }

    private fun handleCommand(command: RemoteCommand) {
        when (command.cmd) {
            RemoteCommands.NEXT -> next()
            RemoteCommands.PREV -> prev()
            RemoteCommands.JUMP -> jump(command.value)
            RemoteCommands.AUTO -> toggleAuto()
            RemoteCommands.BLACK -> if (blackScreen != command.valueSafe(1) > 0) toggleBlack()
            RemoteCommands.RUNNING -> {
                val target = command.valueSafe(1) > 0
                if (runningVisible != target) toggleRunning()
            }
            RemoteCommands.CLOCK -> if (clockVisible != command.valueSafe(1) > 0) toggleClock()
            RemoteCommands.FILMSTRIP -> if (filmstripVisible != command.valueSafe(1) > 0) toggleFilmstrip()
            RemoteCommands.EMERGENCY -> {
                if (command.text.isBlank()) clearEmergency() else showEmergency(command.text)
            }
            RemoteCommands.EXIT -> requestExit()
            RemoteCommands.VOLUME_UP -> audio?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0
            )
            RemoteCommands.VOLUME_DOWN -> audio?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0
            )
            RemoteCommands.TIMER_TOGGLE -> toggleTimer()
            RemoteCommands.TIMER_RESET -> resetTimer()
            RemoteCommands.TIMER_SHOW -> toggleTimerVisible()
            RemoteCommands.SCENE_NEXT -> jumpToNextScene()
            RemoteCommands.SCORE -> {
                val delta = if (command.valueSafe(1) > 0) 1 else -1
                adjustScore(teamA = command.text.equals("A", ignoreCase = true), delta = delta)
            }
            RemoteCommands.GET_STATE -> notifyState()
        }
        notifyState()
    }

    override fun onCleared() {
        server.stop()
        broadcaster.stop()
    }
}

private fun RemoteCommand.valueSafe(default: Int): Int = if (value in 0..1) value else default
