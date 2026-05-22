package com.gemma.mentorai.data.remote

import android.util.Log
import com.gemma.mentorai.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenAiService @Inject constructor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val mediaType = "application/json; charset=utf-8".toMediaType()
    private val apiKey = BuildConfig.OPENAI_API_KEY

    /**
     * Executes advanced reasoning using OpenAI gpt-4o-mini.
     * Serves as the tertiary high-fidelity fallback.
     */
    fun generateStreaming(prompt: String, systemInstruction: String?): Flow<String> = flow {
        if (apiKey.isBlank()) {
            throw IllegalStateException("OpenAI API Key is missing.")
        }

        val messages = mutableListOf<OpenAiMessage>()
        if (systemInstruction != null) {
            messages.add(OpenAiMessage(role = "system", content = systemInstruction))
        }
        messages.add(OpenAiMessage(role = "user", content = prompt))

        val requestBody = OpenAiRequest(
            model = "gpt-4o-mini",
            messages = messages,
            stream = true
        )

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .post(json.encodeToString(OpenAiRequest.serializer(), requestBody).toRequestBody(mediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorBody = response.body?.string()
                Log.e("OpenAiService", "OpenAI Error: ${response.code} - $errorBody")
                throw IOException("OpenAI Error: ${response.code}")
            }

            val source = response.body?.source() ?: throw IOException("Empty OpenAI response body")
            
            while (!source.exhausted()) {
                val line = source.readUtf8Line()
                if (line != null && line.startsWith("data: ")) {
                    val data = line.removePrefix("data: ").trim()
                    if (data == "[DONE]") break
                    
                    try {
                        val chunk = json.decodeFromString<OpenAiStreamResponse>(data)
                        val content = chunk.choices.firstOrNull()?.delta?.content
                        if (content != null) {
                            emit(content)
                        }
                    } catch (e: Exception) {
                        // Skip malformed chunks
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    @Serializable
    data class OpenAiRequest(
        val model: String,
        val messages: List<OpenAiMessage>,
        val stream: Boolean = false
    )

    @Serializable
    data class OpenAiMessage(
        val role: String,
        val content: String
    )

    @Serializable
    data class OpenAiStreamResponse(
        val choices: List<OpenAiChoice>
    )

    @Serializable
    data class OpenAiChoice(
        val delta: OpenAiDelta
    )

    @Serializable
    data class OpenAiDelta(
        val content: String? = null
    )
}
