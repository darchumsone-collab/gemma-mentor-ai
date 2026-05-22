package com.gemma.mentorai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.domain.GemmaCoreEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val memoryManager: GemmaMemoryManager,
    private val gemmaEngine: GemmaCoreEngine
) : ViewModel() {

    val userProgress: StateFlow<UserProgress?> = memoryManager.getUserProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _dynamicGreeting = MutableStateFlow("Initializing Neural Link...")
    val dynamicGreeting: StateFlow<String> = _dynamicGreeting.asStateFlow()

    init {
        generateGreeting()
    }

    private fun generateGreeting() {
        viewModelScope.launch {
            userProgress.filterNotNull().first().let { progress ->
                val greetingInput = "Generate a short, intelligent, warm greeting based on my profile. Do not repeat previous greetings."
                gemmaEngine.orchestrate(
                    sessionId = "home_greeting",
                    userInput = greetingInput,
                    mode = GemmaCoreEngine.InteractionMode.GENERAL
                ).collect { chunk ->
                    if (_dynamicGreeting.value == "Initializing Neural Link...") {
                        _dynamicGreeting.value = ""
                    }
                    _dynamicGreeting.value += chunk
                }
            }
        }
    }
}
