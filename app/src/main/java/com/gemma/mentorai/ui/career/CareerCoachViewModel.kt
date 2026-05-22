package com.gemma.mentorai.ui.career

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.domain.GemmaCoreEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CareerCoachViewModel @Inject constructor(
    private val gemmaEngine: GemmaCoreEngine,
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    private val sessionId = "career_${UUID.randomUUID()}"

    private val _matchPercentage = MutableStateFlow(85)
    val matchPercentage: StateFlow<Int> = _matchPercentage.asStateFlow()

    private val _careerInsight = MutableStateFlow("Architecting your professional path...")
    val careerInsight: StateFlow<String> = _careerInsight.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    init {
        refreshCareerStrategy()
        observeProgress()
    }

    private fun observeProgress() {
        memoryManager.getUserProgress()
            .onEach { progress ->
                progress?.let {
                    // Logic to calculate match based on AI proficiency and learning tier
                    val match = (it.aiEngineeringProficiency * 100).toInt().coerceAtLeast(65)
                    _matchPercentage.value = match
                }
            }
            .launchIn(viewModelScope)
    }

    fun refreshCareerStrategy() {
        viewModelScope.launch {
            _isGenerating.value = true
            val prompt = """
                As a Strategic Career Architect, analyze my current progress and provide a deep, 3-line tactical insight for my career growth in the AI sector. 
                Identify one specific certification or skill gap I should address next.
            """.trimIndent()

            val insightBuilder = StringBuilder()
            gemmaEngine.orchestrate(
                sessionId = sessionId,
                userInput = prompt,
                mode = GemmaCoreEngine.InteractionMode.CAREER
            ).collect { chunk ->
                insightBuilder.append(chunk)
                _careerInsight.value = insightBuilder.toString()
            }
            _isGenerating.value = false
        }
    }

    fun conductMockInterview() {
        // Implementation for mock interview session
    }

    fun generateStrategicResume() {
        viewModelScope.launch {
            _isGenerating.value = true
            val prompt = "Generate a high-impact, AI-optimized professional summary and skill roadmap based on my current level and learning history."
            
            val resultBuilder = StringBuilder()
            gemmaEngine.orchestrate(
                sessionId = sessionId,
                userInput = prompt,
                mode = GemmaCoreEngine.InteractionMode.CAREER
            ).collect { chunk ->
                resultBuilder.append(chunk)
            }
            _isGenerating.value = false
        }
    }
}
