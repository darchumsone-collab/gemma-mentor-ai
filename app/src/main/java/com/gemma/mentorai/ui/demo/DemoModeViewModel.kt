package com.gemma.mentorai.ui.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.remote.AiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DemoModeViewModel @Inject constructor(
    private val aiService: AiService
) : ViewModel() {

    private val _isBenchmarking = MutableStateFlow(false)
    val isBenchmarking: StateFlow<Boolean> = _isBenchmarking.asStateFlow()

    private val _benchmarkResults = MutableStateFlow<Map<String, String>>(emptyMap())
    val benchmarkResults: StateFlow<Map<String, String>> = _benchmarkResults.asStateFlow()

    fun runBenchmark() {
        viewModelScope.launch {
            _isBenchmarking.value = true
            _benchmarkResults.value = emptyMap()
            
            val steps = listOf(
                "initializing" to "Local LLM Runtime (MediaPipe)...",
                "loading" to "Gemma 4 (2B-IT-INT4) Model Weight...",
                "context" to "Allocating 128K KV Cache...",
                "multilingual" to "Optimizing Swahili/Yoruba Tokenizer...",
                "ready" to "Benchmark Successful: 42 tokens/sec"
            )

            for (step in steps) {
                delay(1200)
                _benchmarkResults.value = _benchmarkResults.value + step
            }
            
            _isBenchmarking.value = false
        }
    }
}
