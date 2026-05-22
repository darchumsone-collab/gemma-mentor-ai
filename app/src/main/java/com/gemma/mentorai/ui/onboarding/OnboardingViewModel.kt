package com.gemma.mentorai.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    fun completeOnboarding(name: String, language: String, mode: String) {
        viewModelScope.launch {
            memoryManager.updateUserProgress { current ->
                current.copy(
                    name = name,
                    preferredLanguage = language,
                    learningMode = mode
                )
            }
        }
    }
}
