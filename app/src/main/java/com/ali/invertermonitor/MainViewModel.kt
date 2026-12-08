package com.ali.invertermonitor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class UiState(
    val loggedIn: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val devices: List<String> = emptyList(),
    val deviceSn: String = "",
    val data: JSONObject? = null,
    val updatedAt: String = "",
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val session = Session(app)
    private val api = CloudApi(session)
    private val _state = MutableStateFlow(UiState(loggedIn = session.isLoggedIn, deviceSn = session.deviceSn))
    val state: StateFlow<UiState> = _state
    private var poller: Job? = null

    init {
        if (session.isLoggedIn) startPolling()
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(busy = true, error = null)
            try {
                api.login(username.trim(), password)
                _state.value = _state.value.copy(loggedIn = true, busy = false)
                startPolling()
            } catch (e: Exception) {
                _state.value = _state.value.copy(busy = false, error = e.message ?: e.toString())
            }
        }
    }

    fun logout() {
        poller?.cancel()
        session.clear()
        _state.value = UiState()
    }

    fun selectDevice(sn: String) {
        session.deviceSn = sn
        _state.value = _state.value.copy(deviceSn = sn, data = null)
        refreshNow()
    }

    fun refreshNow() {
        viewModelScope.launch { refresh() }
    }

    private fun startPolling() {
        poller?.cancel()
        poller = viewModelScope.launch {
            while (isActive) {
                refresh()
                delay(30_000)
            }
        }
    }

    private suspend fun refresh() {
        _state.value = _state.value.copy(busy = true)
        try {
            var sn = _state.value.deviceSn
            if (_state.value.devices.isEmpty()) {
                val list = api.myDevices().mapNotNull { it.optString("deviceSn").ifEmpty { null } }
                if (sn.isEmpty() || sn !in list) sn = list.firstOrNull() ?: ""
                session.deviceSn = sn
                _state.value = _state.value.copy(devices = list, deviceSn = sn)
            }
            if (sn.isEmpty()) {
                _state.value = _state.value.copy(busy = false, error = "No inverter found on this i.Solar account.")
                return
            }
            val data = api.realData(sn)
            val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            _state.value = _state.value.copy(busy = false, error = null, data = data, updatedAt = now)
        } catch (e: Exception) {
            _state.value = _state.value.copy(busy = false, error = e.message ?: e.toString())
        }
    }
}
