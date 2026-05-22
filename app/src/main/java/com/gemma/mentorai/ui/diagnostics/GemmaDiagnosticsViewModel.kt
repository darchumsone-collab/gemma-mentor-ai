package com.gemma.mentorai.ui.diagnostics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.remote.GemmaHealthMonitor
import com.gemma.mentorai.data.remote.GemmaNetworkConfig
import com.gemma.mentorai.data.remote.OllamaStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiagnosticsState(
    val status: OllamaStatus = OllamaStatus.CHECKING,
    val endpoint: String = "",
    val latency: Long = 0,
    val models: List<String> = emptyList(),
    val isEmulator: Boolean = false
)

@HiltViewModel
class GemmaDiagnosticsViewModel @Inject constructor(
    private val healthMonitor: GemmaHealthMonitor,
    private val networkConfig: GemmaNetworkConfig
) : ViewModel() {

    val uiState: StateFlow<DiagnosticsState> = combine(
        healthMonitor.status,
        healthMonitor.latency,
        healthMonitor.availableModels
    ) { status, latency, models ->
        DiagnosticsState(
            status = status,
            endpoint = networkConfig.getBaseUrl(),
            latency = latency,
            models = models,
            isEmulator = networkConfig.isEmulator
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DiagnosticsState()
    )

    fun refresh() {
        viewModelScope.launch {
            healthMonitor.checkHealth()
        }
    }
}
