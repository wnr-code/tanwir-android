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
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.remote.DEFAULT_REMOTE_PORT
import com.tanwir.majelisdisplay.remote.RemoteCommand
import com.tanwir.majelisdisplay.remote.RemoteCommands
import com.tanwir.majelisdisplay.remote.RemoteServer
import com.tanwir.majelisdisplay.remote.RemoteSlide
import com.tanwir.majelisdisplay.remote.RemoteState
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

    private val audio =
        container.appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val server = RemoteServer(DEFAULT_REMOTE_PORT, pairCode)

    init {
        viewModelScope.launch {
            runningVisible = container.runningTextRepo.getConfigOrDefault(eventId).visible
        }
        server.onCommand = { command -> handleCommand(command) }
        server.stateProvider = { currentState() }
        if (remoteEnabled) server.start()
        viewModelScope.launch { slides.collect { notifyState() } }
        // Menjaga jam timer di perangkat operator tetap segar.
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (timerRunning) notifyState()
            }
        }
    }

    // ---------------------------------------------------------------- navigasi

    fun next() {
        val last = slides.value.lastIndex
        if (last < 0) return
        if (index < last) index++ else autoMode = false
        notifyState()
    }

    fun prev() {
        if (index > 0) index--
        notifyState()
    }

    fun jump(target: Int) {
        val last = slides.value.lastIndex
        if (last < 0) return
        index = target.coerceIn(0, last)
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
        if (remoteEnabled) server.start() else server.stop()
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
                RemoteSlide(id = s.id, index = i, title = s.title.ifBlank { "Slide ${i + 1}" }, layout = s.layout)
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
            RemoteCommands.GET_STATE -> notifyState()
        }
        notifyState()
    }

    override fun onCleared() {
        server.stop()
    }
}

private fun RemoteCommand.valueSafe(default: Int): Int = if (value in 0..1) value else default
