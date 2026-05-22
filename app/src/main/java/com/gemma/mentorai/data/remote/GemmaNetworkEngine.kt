package com.gemma.mentorai.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaNetworkEngine @Inject constructor(
    private val config: GemmaNetworkConfig,
    private val retryManager: GemmaRetryManager,
    private val requestManager: GemmaRequestManager
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            try {
                chain.proceed(request)
            } catch (e: Exception) {
                Log.e("GemmaNetwork", "Neural Link interrupted: ${e.message}")
                throw e
            }
        }
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Executes a streaming AI request targeting local Gemma 3:1B architecture.
     * Optimized for low-latency native inference.
     */
    fun generateStream(
        model: String,
        prompt: String,
        system: String? = null
    ): Flow<GemmaResponse> = flow {
        val uniqueExecution: Result<Flow<GemmaResponse>> = requestManager.trackUnique(prompt) {
            performStreamingRequest(model, prompt, system)
        }

        uniqueExecution.fold(
            onSuccess = { stream -> emitAll(stream) },
            onFailure = { error ->
                emit(GemmaResponse.Error("Neural Engine Busy: ${error.message}"))
            }
        )
    }.catch { e ->
        emit(GemmaResponse.Error("Inference Engine Fault: ${e.localizedMessage}"))
    }.flowOn(Dispatchers.IO)

    private fun performStreamingRequest(
        model: String,
        prompt: String,
        system: String?
    ): Flow<GemmaResponse> = flow {
        val requestBody = buildJsonObject {
            put("model", model)
            put("prompt", prompt)
            if (system != null) put("system", system)
            put("stream", true)
            put("options", buildJsonObject {
                put("num_predict", 512)
                put("temperature", 0.7)
                put("repeat_penalty", 1.1)
            })
        }

        val request = Request.Builder()
            .url(config.getGenerateEndpoint())
            .post(requestBody.toString().toRequestBody(mediaType))
            .build()

        retryManager.withRetry(maxAttempts = 2) {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Inference Error: ${response.code}")
                }

                val source = response.body?.source() ?: throw IOException("Empty Response Path")
                
                while (!source.exhausted()) {
                    val line = source.readUtf8Line()
                    if (!line.isNullOrBlank()) {
                        try {
                            val chunk = json.parseToJsonElement(line).jsonObject
                            val content = chunk["response"]?.jsonPrimitive?.content
                            if (!content.isNullOrEmpty()) {
                                emit(GemmaResponse.Success(content))
                            }
                            if (chunk["done"]?.jsonPrimitive?.boolean == true) return@use
                        } catch (e: Exception) {
                            Log.e("GemmaNetwork", "Neural Fragment Parse Error: ${e.message}")
                        }
                    }
                }
            }
        }
    }

    /**
     * Auto-detects native Gemma models installed on the hardware.
     */
    suspend fun getAvailableModels(): List<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(config.getTagsEndpoint()).build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: return@withContext emptyList()
                    val modelsJson = json.parseToJsonElement(body).jsonObject["models"]?.jsonArray
                    return@withContext modelsJson?.mapNotNull { 
                        it.jsonObject["name"]?.jsonPrimitive?.content 
                    } ?: emptyList()
                }
            }
        } catch (e: Exception) {
            Log.e("GemmaNetwork", "Hardware Cognition Detection Failed: ${e.message}")
        }
        emptyList()
    }
}

sealed class GemmaResponse {
    data class Success(val content: String) : GemmaResponse()
    data class Error(val message: String) : GemmaResponse()
    object Loading : GemmaResponse()
}
