package com.gemma.mentorai.ui.trust

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.UserProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrustViewModel @Inject constructor(
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    val userProgress: StateFlow<UserProgress?> = memoryManager.getUserProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isComplianceAccepted: StateFlow<Boolean> = userProgress.map { 
        it?.hasAcceptedAllTerms ?: false 
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun acceptAllCompliance() {
        viewModelScope.launch {
            memoryManager.updateUserProgress { current ->
                current.copy(
                    hasAcceptedAllTerms = true,
                    hasAcceptedPrivacyPolicy = true,
                    hasAcceptedAiTransparency = true,
                    hasAcceptedVoiceConsent = true,
                    complianceVersion = 1 // Initial version
                )
            }
        }
    }
    
    fun updateVoiceConsent(accepted: Boolean) {
        viewModelScope.launch {
            memoryManager.updateUserProgress { current ->
                current.copy(hasAcceptedVoiceConsent = accepted)
            }
        }
    }
}
