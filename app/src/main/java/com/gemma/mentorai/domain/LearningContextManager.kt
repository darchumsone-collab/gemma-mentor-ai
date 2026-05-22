package com.gemma.mentorai.domain

import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.data.remote.AiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ELITE COGNITIVE CONTEXT ARCHITECT
 * 
 * Manages the pedagogical state and ensures long-term session continuity
 * through reactive distillation and adaptive metadata injection.
 */
@Singleton
class LearningContextManager @Inject constructor(
    private val memoryManager: GemmaMemoryManager,
    private val aiService: AiService
) {
    private val _currentMode = MutableStateFlow(GemmaCoreEngine.InteractionMode.GENERAL)
    val currentMode: StateFlow<GemmaCoreEngine.InteractionMode> = _currentMode.asStateFlow()

    private val _activeSessionContext = MutableStateFlow<String?>(null)
    val activeSessionContext: StateFlow<String?> = _activeSessionContext.asStateFlow()

    private val CONTEXT_THRESHOLD = 2000 // Character limit before triggering Cognitive Distillation

    fun setInteractionMode(mode: GemmaCoreEngine.InteractionMode) {
        _currentMode.value = mode
    }

    /**
     * Generates a high-fidelity cognitive payload for the AI Orchestrator.
     * Injects adaptive metrics: Weak Areas, Goals, and Focus Scores.
     */
    suspend fun getContextualPayload(): String {
        val progress = memoryManager.getUserProgress().first() ?: UserProgress()
        
        return """
            [LEARNING_CONTEXT]:
            - Interaction Mode: ${_currentMode.value}
            - Language: ${progress.preferredLanguage}
            - Cognitive Level: ${progress.level}
            - Active Module: ${progress.currentModule}
            - Primary Goals: ${progress.learningGoals.ifBlank { "Universal Mastery" }}
            - Focus Intensity: ${progress.focusScore}%
            - Identified Weaknesses: ${progress.weakAreas.ifBlank { "None detected" }}
            - Session Thread: ${_activeSessionContext.value ?: "Initiating new cognitive thread."}
            
            [NEURAL DIRECTIVE]: 
            Adjust pedagogical scaffolding to Level ${progress.level}. 
            If Weaknesses are present, prioritize reinforcing those concepts.
        """.trimIndent()
    }

    /**
     * Updates the session context. If the context becomes too long,
     * it initiates a "Cognitive Distillation" task to summarize history.
     */
    suspend fun updateSessionContext(newContext: String) {
        val current = _activeSessionContext.value ?: ""
        val updated = if (current.isEmpty()) newContext else "$current\n$newContext"
        
        if (updated.length > CONTEXT_THRESHOLD) {
            distillSessionHistory(updated)
        } else {
            _activeSessionContext.value = updated
        }
    }

    /**
     * Cognitive Distillation: Summarizes long session history into 
     * a dense pedagogical state to preserve focus and save tokens.
     */
    private suspend fun distillSessionHistory(rawHistory: String) {
        val distillationPrompt = """
            [MISSION: COGNITIVE DISTILLATION]
            The following session history is becoming too large for efficient processing. 
            Summarize the key learning milestones, concepts discussed, and unresolved questions into a dense, 3-paragraph summary.
            
            [RAW HISTORY]:
            $rawHistory
            
            [OUTPUT]: Return only the distilled summary.
        """.trimIndent()

        val summaryBuilder = StringBuilder()
        try {
            aiService.generateResponse(
                prompt = distillationPrompt,
                systemInstruction = "You are the Gemma Memory Optimizer. Distill learning history with high precision.",
                isHeavyTask = false
            ).collect { chunk ->
                summaryBuilder.append(chunk)
            }
            
            if (summaryBuilder.isNotEmpty()) {
                _activeSessionContext.value = "[DISTILLED HISTORY]: ${summaryBuilder.toString()}"
            }
        } catch (e: Exception) {
            // Fallback: If distillation fails, keep the raw history but truncate it
            _activeSessionContext.value = rawHistory.takeLast(CONTEXT_THRESHOLD)
        }
    }

    /**
     * Resets the active session while preserving long-term progress data.
     */
    fun resetSession() {
        _activeSessionContext.value = null
        _currentMode.value = GemmaCoreEngine.InteractionMode.GENERAL
    }
}
