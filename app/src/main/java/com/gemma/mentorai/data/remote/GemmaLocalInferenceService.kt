package com.gemma.mentorai.data.remote

import android.util.Log
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaLocalInferenceService @Inject constructor(
    private val networkEngine: GemmaNetworkEngine,
    private val healthMonitor: GemmaHealthMonitor
) {
    /**
     * Executes streaming inference on the local Gemma model.
     * Auto-selects the strongest model: 7b -> 2b -> 1b.
     */
    fun streamInference(
        prompt: String,
        systemInstruction: String?,
        isHeavyTask: Boolean = false
    ): Flow<String> = flow {
        val availableModels = healthMonitor.availableModels.value
        
        val selectedModel = when {
            isHeavyTask && availableModels.any { it.contains("7b") } -> 
                availableModels.first { it.contains("7b") }
            availableModels.any { it.contains("2b") } -> 
                availableModels.first { it.contains("2b") }
            availableModels.any { it.contains("1b") } -> 
                availableModels.first { it.contains("1b") }
            availableModels.any { it.contains("gemma") } -> 
                availableModels.first { it.contains("gemma") }
            else -> "gemma3:2b" // Default assumed model
        }

        Log.d("LocalInference", "Routing to model: $selectedModel")

        networkEngine.generateStream(selectedModel, prompt, systemInstruction)
            .collect { response ->
                when (response) {
                    is GemmaResponse.Success -> emit(response.content)
                    is GemmaResponse.Error -> throw Exception(response.message)
                    else -> Unit
                }
            }
    }

    suspend fun isAvailable(): Boolean {
        healthMonitor.checkHealth()
        return healthMonitor.status.value == OllamaStatus.CONNECTED
    }
}
