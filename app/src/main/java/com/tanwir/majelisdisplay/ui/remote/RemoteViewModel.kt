package com.tanwir.majelisdisplay.ui.remote

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanwir.majelisdisplay.di.AppContainer
import com.tanwir.majelisdisplay.remote.DEFAULT_REMOTE_PORT
import com.tanwir.majelisdisplay.remote.RemoteClient
import com.tanwir.majelisdisplay.remote.RemoteCommand
import com.tanwir.majelisdisplay.remote.RemoteState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RemoteViewModel(private val container: AppContainer) : ViewModel() {

    companion object {
        const val REMOTE_PORT = DEFAULT_REMOTE_PORT
        private const val PREFS = "remote_prefs"
        private const val KEY_HOST = "host"
        private const val KEY_CODE = "code"
    }

    private val prefs =
        container.appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var host by mutableStateOf(prefs.getString(KEY_HOST, "") ?: "")
        private set

    var pairCode by mutableStateOf(prefs.getString(KEY_CODE, "") ?: "")
        private set

    private val _status = MutableStateFlow("disconnected")
    val status: StateFlow<String> = _status

    private val _state = MutableStateFlow<RemoteState?>(null)
    val state: StateFlow<RemoteState?> = _state

    private val client = RemoteClient()

    init {
        client.onStatus = { status -> _status.value = status }
        client.onState = { remoteState -> _state.value = remoteState }
    }

    fun setHost(value: String) {
        host = value
    }

    fun setPairCode(value: String) {
        pairCode = value.filter { it.isDigit() }.take(6)
    }

    fun connect() {
        val target = host.trim()
        if (target.isBlank()) return
        prefs.edit().putString(KEY_HOST, target).apply()
        prefs.edit().putString(KEY_CODE, pairCode).apply()
        client.connect(target, REMOTE_PORT, pairCode)
    }

    fun disconnect() {
        client.stop()
        _status.value = "disconnected"
    }

    fun send(command: RemoteCommand) {
        client.send(command)
    }

    override fun onCleared() {
        client.stop()
    }
}
