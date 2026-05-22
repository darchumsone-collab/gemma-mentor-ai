package com.gemma.mentorai.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaAIOrchestrator @Inject constructor(
    private val networkEngine: GemmaNetworkEngine,
    private val fallbackService: GeminiFallbackService,
    private val healthMonitor: GemmaHealthMonitor,
    private val offlineManager: GemmaOfflineManager,
    private val sanitizer: GemmaResponseSanitizer,
    private val errorParser: SafeGeminiErrorParser
) {
    /**
     * Orchestrates the AI response flow with strict priority:
     * 1. Local Gemma (Ollama) - Primary inference.
     * 2. Gemini Fallback (Cloud) - Active if Ollama is unavailable or fails.
     * 3. Offline Educational Mode - Final fallback if all AI routes fail.
     */
    fun streamInference(
        prompt: String,
        systemInstruction: String?,
        isHeavyTask: Boolean = false
    ): Flow<String> = flow {
        val status = healthMonitor.status.value
        
        // Attempt Primary Route: Local Gemma
        val localSuccess = if (status == OllamaStatus.CONNECTED) {
            try {
                val model = if (isHeavyTask) "gemma3:7b" else "gemma3:2b"
                Log.d("Orchestrator", "Routing to Local Gemma ($model)")
                
                emitAll(networkEngine.generateStream(model, prompt, systemInstruction)
                    .map { response ->
                        when (response) {
                            is GemmaResponse.Success -> response.content
                            is GemmaResponse.Error -> throw Exception(response.message)
                            else -> ""
                        }
                    })
                true // Local inference succeeded
            } catch (e: Exception) {
                Log.e("Orchestrator", "Local Gemma failed during execution: ${e.message}")
                false // Trigger fallback
            }
        } else {
            false // Ollama not connected, trigger fallback
        }

        // Attempt Secondary Route: Gemini Fallback
        if (!localSuccess) {
            try {
                Log.d("Orchestrator", "Activating Gemini Fallback Tutor...")
                emitAll(fallbackService.generateStreaming(prompt, systemInstruction))
            } catch (e: Exception) {
                val errorType = e.message ?: "GENERAL_FALLBACK_TRIGGER"
                Log.e("Orchestrator", "Gemini Fallback failed: $errorType")
                
                // Provide a friendly explanation for the transition
                emit(errorParser.getUserFriendlyFallbackMessage(errorType) + "\n\n")
                
                // Final Priority: Offline Mode
                Log.d("Orchestrator", "All AI routes exhausted. Activating Offline Mode.")
                emitAll(offlineManager.getOfflineFallbackResponse())
            }
        }
    }
    .map { sanitizer.sanitize(it) } // Step 6: Ensure users NEVER see <thought> blocks
    .flowOn(Dispatchers.IO)
}
