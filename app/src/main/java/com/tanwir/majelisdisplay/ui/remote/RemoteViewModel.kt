package com.tanwir.majelisdisplay.ui.remote

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.LifecycleOwner
import com.tanwir.majelisdisplay.remote.RemoteCameraStreamer
import com.tanwir.majelisdisplay.ui.onboarding.StepFlags
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.remote.DEFAULT_REMOTE_PORT
import com.tanwir.majelisdisplay.remote.DiscoveryListener
import com.tanwir.majelisdisplay.remote.RemoteClient
import com.tanwir.majelisdisplay.remote.RemoteCommand
import com.tanwir.majelisdisplay.remote.RemoteCommands
import com.tanwir.majelisdisplay.remote.RemoteState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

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
    }

    private val prefs =
        container.appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var host by mutableStateOf(prefs.getString(KEY_HOST, "") ?: "")
        private set

    var pairCode by mutableStateOf(prefs.getString(KEY_CODE, "") ?: "")
        private set

    var operatorName by mutableStateOf(prefs.getString(KEY_WHO, "") ?: "")
        private set

    private val _status = MutableStateFlow("disconnected")
    val status: StateFlow<String> = _status

    private val _state = MutableStateFlow<RemoteState?>(null)
    val state: StateFlow<RemoteState?> = _state

    private val client = RemoteClient()

    private val discovery = DiscoveryListener()
    val devices: StateFlow<List<com.tanwir.majelisdisplay.remote.DiscoveryInfo>> = discovery.devices

    var searching by mutableStateOf(false)
        private set

    /** True bila kamera HP ini sedang dikirim ke layar TV. */
    var cameraStreaming by mutableStateOf(false)
        private set

    var cameraStreamError by mutableStateOf<String?>(null)
        private set

    private var cameraStreamer: RemoteCameraStreamer? = null

    init {
        client.onStatus = { status -> _status.value = status }
        client.onState = { remoteState -> _state.value = remoteState }
    }

    fun editHost(value: String) {
        host = value
    }

    fun editPairCode(value: String) {
        pairCode = value.filter { it.isDigit() }.take(6)
    }

    fun editOperatorName(value: String) {
        operatorName = value
    }

    /** Terapkan hasil pemindaian QR / hasil discovery. */
    fun applyDiscovered(ip: String, port: Int) {
        host = ip
        if (port > 0) prefs.edit().putString(KEY_HOST, ip).apply()
    }

    fun connect() {
        val target = host.trim()
        if (target.isBlank()) return
        prefs.edit().putString(KEY_HOST, target).apply()
        prefs.edit().putString(KEY_CODE, pairCode).apply()
        prefs.edit().putString(KEY_WHO, operatorName).apply()
        client.connect(target, REMOTE_PORT, pairCode, operatorName)
    }

    fun disconnect() {
        client.stop()
        _status.value = "disconnected"
    }

    /** Mulai mencari perangkat layar di jaringan lokal (auto discovery). */
    fun startSearch() {
        searching = true
        discovery.start()
    }

    fun stopSearch() {
        searching = false
        discovery.stop()
    }

    fun send(command: RemoteCommand) {
        client.send(command)
    }

    /**
     * Mulai mengirim gambar kamera HP ini ke perangkat layar (HP 1) lewat
     * sambungan Remote. Gambar tampil sebagai jendela kecil di atas slide.
     */
    fun startCameraFeed(lifecycleOwner: LifecycleOwner, useFrontCamera: Boolean = false) {
        if (cameraStreaming) return
        cameraStreamError = null
        val streamer = RemoteCameraStreamer(container.appContext)
        streamer.onError = { pesan ->
            cameraStreamError = pesan
            cameraStreaming = false
            send(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = 0))
        }
        streamer.onFrame = { bytes ->
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            send(RemoteCommand(cmd = RemoteCommands.CAMERA_FRAME, text = encoded))
        }
        cameraStreamer = streamer
        cameraStreaming = true
        send(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = 1))
        streamer.start(lifecycleOwner, useFrontCamera)
    }

    fun stopCameraFeed() {
        cameraStreamer?.stop()
        cameraStreamer = null
        if (cameraStreaming) {
            cameraStreaming = false
            send(RemoteCommand(cmd = RemoteCommands.CAMERA_FEED, value = 0))
        }
    }

    /** Tampilkan kartu info/iklan di layar TV (acara tetap berjalan). */
    fun showOverlay(title: String, body: String, position: Int = 0) {
        val payload = if (title.isBlank()) body else title + "\n" + body
        send(RemoteCommand(cmd = RemoteCommands.OVERLAY, value = position, text = payload))
    }

    fun hideOverlay() = send(RemoteCommand(cmd = RemoteCommands.OVERLAY_HIDE))

    /** Nyalakan/matikan jendela kamera penceramah di perangkat layar. */
    fun setCamera(on: Boolean) = send(RemoteCommand(cmd = RemoteCommands.CAMERA, value = if (on) 1 else 0))

    override fun onCleared() {
        stopCameraFeed()
        client.stop()
        discovery.stop()
    }
}
