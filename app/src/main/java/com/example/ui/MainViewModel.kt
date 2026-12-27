package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.NetworkTestResult
import com.example.data.local.SensitivityProfile
import com.example.data.local.UserPreferences
import com.example.system.DeviceTelemetrySnapshot
import com.example.system.LiveNetworkTestSummary
import com.example.system.NetworkEndpoint
import com.example.system.NetworkMonitor
import com.example.system.NetworkStatusInfo
import com.example.system.PingSamplePoint
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.SurfaceTone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SmoothScanState(
    val isScanning: Boolean = false,
    val progress: Float = 0f,
    val stageLabel: String = "System Ready",
    val lastScanAtMs: Long? = null,
    val recommendations: List<String> = emptyList()
)

data class NetworkTestUiState(
    val selectedEndpoint: NetworkEndpoint = NetworkMonitor.PUBLIC_ENDPOINTS.first(),
    val isTesting: Boolean = false,
    val samples: List<PingSamplePoint> = emptyList(),
    val lastSummary: LiveNetworkTestSummary? = null,
    val errorMessage: String? = null
)

class MainViewModel(private val container: AppContainer) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = container.preferences.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val profiles: StateFlow<List<SensitivityProfile>> = container.repository.profiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val networkHistory: StateFlow<List<NetworkTestResult>> = container.repository.networkHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val networkStatus: StateFlow<NetworkStatusInfo> = container.networkMonitor.status

    val currentFps: StateFlow<Int> = container.frameRateMonitor.currentFps
    val fpsSamples: StateFlow<List<Int>> = container.frameRateMonitor.frameSamples
    val isFpsRunning: StateFlow<Boolean> = container.frameRateMonitor.isRunning

    private val _telemetry = MutableStateFlow(container.telemetry.capture())
    val telemetry: StateFlow<DeviceTelemetrySnapshot> = _telemetry.asStateFlow()

    private val _scanState = MutableStateFlow(SmoothScanState())
    val scanState: StateFlow<SmoothScanState> = _scanState.asStateFlow()

    private val _networkTest = MutableStateFlow(NetworkTestUiState())
    val networkTest: StateFlow<NetworkTestUiState> = _networkTest.asStateFlow()

    private var telemetryJob: Job? = null
    private var scanJob: Job? = null
    private var pingJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            container.repository.ensureDefaultPresets()
        }
        container.networkMonitor.startObserving()
        startTelemetryPolling()
    }

    private fun startTelemetryPolling() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (isActive) {
                val snap = withContext(Dispatchers.Default) { container.telemetry.capture() }
                _telemetry.value = snap
                delay(3000L)
            }
        }
    }

    fun refreshTelemetryNow() {
        viewModelScope.launch {
            val snap = withContext(Dispatchers.Default) { container.telemetry.capture() }
            _telemetry.value = snap
        }
    }

    fun runSmoothCheck() {
        if (_scanState.value.isScanning) return
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            val stages = listOf(
                0.22f to "Reading live RAM pressure…",
                0.48f to "Checking storage headroom…",
                0.72f to "Inspecting battery & thermal state…",
                0.92f to "Evaluating animation & network readiness…"
            )
            _scanState.value = SmoothScanState(isScanning = true, progress = 0.08f, stageLabel = "Initializing telemetry…")
            for ((prog, label) in stages) {
                delay(380L)
                _scanState.update { it.copy(progress = prog, stageLabel = label) }
            }
            val snap = withContext(Dispatchers.Default) { container.telemetry.capture() }
            _telemetry.value = snap
            val net = container.networkMonitor.readCurrentStatus()
            val tips = buildRecommendations(snap, net)
            delay(280L)
            _scanState.value = SmoothScanState(
                isScanning = false,
                progress = 1f,
                stageLabel = "Readiness: ${snap.readinessScore}/100 (${snap.readinessLabel})",
                lastScanAtMs = System.currentTimeMillis(),
                recommendations = tips
            )
        }
    }

    private fun buildRecommendations(
        snap: DeviceTelemetrySnapshot,
        net: NetworkStatusInfo
    ): List<String> {
        val tips = mutableListOf<String>()
        if (snap.ramUsedPct > 0.78f) {
            tips.add("Memory usage is high (${(snap.ramUsedPct * 100).toInt()}%). Close heavy apps from Android Recents before playing.")
        } else {
            tips.add("RAM headroom looks healthy (${snap.ramAvailableMb} MB available).")
        }
        if (snap.storageAvailableGb in 0.1f..5f) {
            tips.add("Free storage is below 5 GB (${String.format("%.1f", snap.storageAvailableGb)} GB left). Clearing media/cache keeps frame loading smooth.")
        }
        if (snap.batteryTempC >= 39f) {
            tips.add("Battery temperature is elevated (${String.format("%.1f", snap.batteryTempC)}°C). Remove thick cases and avoid charging while playing.")
        }
        if (snap.isPowerSaveMode) {
            tips.add("Battery Saver is ON. It limits CPU clock and refresh rate—disable it during ranked matches.")
        }
        if (snap.windowAnimationScale != null && snap.windowAnimationScale > 0.5f) {
            tips.add("Window animations are at ${snap.windowAnimationScale}x. Switching to 0.5x in Developer Options makes UI transitions snappier.")
        }
        if (!net.isConnected) {
            tips.add("No active network connection detected. Connect to Wi-Fi or mobile data before running a ping test.")
        } else if (net.isMetered) {
            tips.add("Playing on metered mobile data. Keep background downloads paused for steadier ping.")
        }
        return tips
    }

    fun toggleFpsMonitor(enable: Boolean) {
        if (enable) container.frameRateMonitor.start() else container.frameRateMonitor.stop()
        viewModelScope.launch { container.preferences.setFpsOverlayActive(enable) }
    }

    fun toggleChecklist(id: String) {
        viewModelScope.launch { container.preferences.toggleChecklistItem(id) }
    }

    fun selectActiveProfile(profileId: Int) {
        viewModelScope.launch { container.preferences.setActiveProfileId(profileId) }
    }

    fun saveSensitivityProfile(profile: SensitivityProfile, isUpdate: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (isUpdate && !profile.isBuiltIn) {
                container.repository.updateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
            } else {
                val id = container.repository.saveProfile(
                    profile.copy(
                        id = if (isUpdate) profile.id else 0,
                        isBuiltIn = false,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                container.preferences.setActiveProfileId(id.toInt())
            }
        }
    }

    fun deleteSensitivityProfile(profile: SensitivityProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            container.repository.deleteProfile(profile)
        }
    }

    fun recordAimDrill(score: Int, avgReactionMs: Int) {
        viewModelScope.launch {
            container.preferences.recordAimDrillResult(score, avgReactionMs)
        }
    }

    fun saveFireButtonPct(pct: Int) {
        viewModelScope.launch {
            container.preferences.setFireButtonPct(pct)
        }
    }

    fun selectNetworkEndpoint(endpoint: NetworkEndpoint) {
        _networkTest.update { it.copy(selectedEndpoint = endpoint, errorMessage = null) }
    }

    fun runNetworkTest() {
        if (_networkTest.value.isTesting) return
        val statusNow = container.networkMonitor.readCurrentStatus()
        if (!statusNow.isConnected) {
            _networkTest.update {
                it.copy(errorMessage = "No active internet connection. Connect to Wi-Fi or mobile data and try again.")
            }
            return
        }
        val endpoint = _networkTest.value.selectedEndpoint
        pingJob?.cancel()
        pingJob = viewModelScope.launch {
            _networkTest.update {
                it.copy(isTesting = true, samples = emptyList(), errorMessage = null)
            }
            val summary = container.networkMonitor.runPingTest(
                endpoint = endpoint,
                sampleCount = 10,
                onSample = { pt ->
                    _networkTest.update { state -> state.copy(samples = state.samples + pt) }
                }
            )
            _networkTest.update {
                it.copy(
                    isTesting = false,
                    lastSummary = summary,
                    errorMessage = if (summary.packetLossPercent == 100) {
                        "Endpoint unreachable. Your network may block TCP port ${endpoint.port}."
                    } else null
                )
            }
            withContext(Dispatchers.IO) {
                container.repository.saveNetworkResult(
                    NetworkTestResult(
                        endpointLabel = summary.endpointLabel,
                        host = summary.host,
                        transportType = statusNow.transportType,
                        minPingMs = summary.minPingMs,
                        avgPingMs = summary.avgPingMs,
                        maxPingMs = summary.maxPingMs,
                        jitterMs = summary.jitterMs,
                        packetLossPercent = summary.packetLossPercent,
                        samplesSent = summary.samplesSent,
                        stabilityGrade = summary.stabilityGrade
                    )
                )
            }
        }
    }

    fun deleteNetworkHistoryItem(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            container.repository.deleteNetworkResult(id)
        }
    }

    fun clearNetworkHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            container.repository.clearNetworkHistory()
        }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { container.preferences.setAccentPreset(preset) }
    }

    fun setSurfaceTone(tone: SurfaceTone) {
        viewModelScope.launch { container.preferences.setSurfaceTone(tone) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setHapticsEnabled(enabled) }
    }

    fun resetAllSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            container.preferences.resetAll()
            container.repository.clearCustomProfiles()
            container.repository.clearNetworkHistory()
            container.repository.ensureDefaultPresets()
        }
    }

    override fun onCleared() {
        super.onCleared()
        container.networkMonitor.stopObserving()
        container.frameRateMonitor.stop()
        telemetryJob?.cancel()
        scanJob?.cancel()
        pingJob?.cancel()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
