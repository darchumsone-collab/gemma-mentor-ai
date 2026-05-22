package com.gemma.mentorai.data.remote

import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Monitors the health and availability of the local Ollama server.
 * Note: Data models (OllamaTagsResponse, OllamaModel) are centralized in GemmaAiModels.kt.
 */
@Singleton
class GemmaHealthMonitor @Inject constructor(
    private val networkConfig: GemmaNetworkConfig
) {
    private val _status = MutableStateFlow(OllamaStatus.CHECKING)
    val status = _status.asStateFlow()

    private val _latency = MutableStateFlow(0L)
    val latency = _latency.asStateFlow()

    private val _availableModels = MutableStateFlow<List<String>>(emptyList())
    val availableModels = _availableModels.asStateFlow()

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private var monitorJob: Job? = null

    fun startMonitoring(scope: CoroutineScope) {
        if (monitorJob?.isActive == true) return
        monitorJob = scope.launch {
            while (isActive) {
                checkHealth()
                delay(15000) 
            }
        }
    }

    suspend fun checkHealth() {
        val startTime = System.currentTimeMillis()
        try {
            val request = Request.Builder()
                .url(networkConfig.getTagsEndpoint())
                .build()

            withContext(Dispatchers.IO) {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: ""
                        // OllamaTagsResponse is defined in GemmaAiModels.kt
                        val tags = json.decodeFromString<OllamaTagsResponse>(body)
                        val modelNames = tags.models?.map { it.name } ?: emptyList()
                        
                        _availableModels.value = modelNames
                        _status.value = OllamaStatus.CONNECTED
                        _latency.value = System.currentTimeMillis() - startTime
                    } else {
                        _status.value = OllamaStatus.DISCONNECTED
                    }
                }
            }
        } catch (e: Exception) {
            _status.value = OllamaStatus.UNAVAILABLE
        }
    }

    fun isModelAvailable(modelName: String): Boolean {
        return _availableModels.value.any { it.contains(modelName, ignoreCase = true) }
    }
}

enum class OllamaStatus {
    CONNECTED,
    DISCONNECTED,
    CHECKING,
    UNAVAILABLE
}
