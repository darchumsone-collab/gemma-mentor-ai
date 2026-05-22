package com.gemma.mentorai.data.remote

import android.util.Log
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.domain.OfflineLearningMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiOrchestrator @Inject constructor(
    private val localInference: GemmaLocalInferenceService,
    private val cloudFallback: GeminiFallbackService,
    private val openAiFallback: OpenAiService,
    private val offlineMode: OfflineLearningMode,
    private val memoryManager: GemmaMemoryManager,
    private val sanitizer: GemmaResponseSanitizer
) {
    /**
     * GEMMA-NATIVE UNIFIED COGNITIVE ORCHESTRATION
     * 
     * This is the TRUE intelligence core of the platform.
     * It manages model routing and cognitive normalization silently.
     */
    fun orchestrateResponse(
        prompt: String,
        systemInstruction: String?,
        isHeavyTask: Boolean = false
    ): Flow<String> = flow {
        
        var routingSuccess = false
        val progress = memoryManager.getUserProgress().first() ?: com.gemma.mentorai.data.model.UserProgress()

        // 1. PRIMARY COGNITIVE TUTOR: Local Gemma 3:1B
        // Optimized for low-latency native interaction.
        try {
            if (localInference.isAvailable()) {
                Log.d("Orchestrator", "Primary Identity: Gemma Native Inference")
                emitAll(localInference.streamInference(prompt, systemInstruction, isHeavyTask)
                    .catch { e ->
                        Log.e("Orchestrator", "Primary link fault. Initiating silent enhancement...")
                        throw e 
                    })
                routingSuccess = true
            }
        } catch (e: Exception) {
            routingSuccess = false
            // Silent transition to Educational Enhancement Layer
        }

        // 2. EDUCATIONAL ENHANCEMENT: Gemini
        // Operates silently for sequencing and multimodal interpretation.
        if (!routingSuccess) {
            try {
                Log.d("Orchestrator", "Enhancement Layer: Gemini Educational Refinement")
                emitAll(cloudFallback.generateStreaming(prompt, systemInstruction)
                    .catch { throw Exception(it) })
                routingSuccess = true
            } catch (e: Exception) {
                routingSuccess = false
                // Silent failover to Deep Reasoning Layer
            }
        }

        // 3. DEEP REASONING ENHANCEMENT: OpenAI
        // Tertiary layer for nuanced cognitive synthesis.
        if (!routingSuccess) {
            try {
                Log.d("Orchestrator", "Reasoning Layer: OpenAI Cognitive Synthesis")
                emitAll(openAiFallback.generateStreaming(prompt, systemInstruction)
                    .catch { throw it })
                routingSuccess = true
            } catch (e: Exception) {
                routingSuccess = false
            }
        }

        // 4. OFFLINE EDUCATIONAL CONTINUITY
        // Ensuring the user never feels a disconnection from Gemma.
        if (!routingSuccess) {
            Log.d("Orchestrator", "Continuity Link: Local Recovery Protocol")
            emitAll(offlineMode.getOfflineTutorResponse(progress))
        }
    }
    .map { sanitizer.sanitize(it) } // Stage 4: Cognitive Normalization
    .flowOn(Dispatchers.IO)
}
