package com.gemma.mentorai.data.remote

import android.graphics.Bitmap
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiService @Inject constructor(
    private val orchestrator: AiOrchestrator,
    private val healthMonitor: GemmaHealthMonitor
) {
    
    /**
     * Primary entry point for AI inference.
     * Delegates to the hybrid Orchestrator which handles:
     * Local Gemma -> Gemini 2.5 Flash -> Offline Recovery.
     */
    fun generateResponse(
        prompt: String,
        systemInstruction: String?,
        image: Bitmap? = null,
        isHeavyTask: Boolean = false
    ): Flow<String> {
        return orchestrator.orchestrateResponse(
            prompt = prompt,
            systemInstruction = systemInstruction,
            isHeavyTask = isHeavyTask
        )
    }

    /**
     * Recovery/Offline response gateway.
     */
    fun generateLocalResponse(prompt: String): Flow<String> {
        return orchestrator.orchestrateResponse(
            prompt = prompt, 
            systemInstruction = "You are a helpful educational assistant focused on localized tutoring.", 
            isHeavyTask = false
        )
    }

    suspend fun checkLocalAiHealth(): Boolean {
        return healthMonitor.status.value == OllamaStatus.CONNECTED
    }
}
