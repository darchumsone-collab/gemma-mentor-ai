package com.gemma.mentorai.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.vertexai.vertexAI
import com.google.firebase.vertexai.type.content
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiFallbackService @Inject constructor(
    private val errorParser: SafeGeminiErrorParser
) {
    /**
     * Executes premium live tutoring using the unified Firebase Vertex AI backend.
     * Model: gemini-1.5-flash (optimized for speed and educational depth).
     */
    fun generateStreaming(prompt: String, systemInstruction: String?): Flow<String> = flow {
        try {
            val model = Firebase.vertexAI.generativeModel(
                modelName = "gemini-1.5-flash",
                systemInstruction = systemInstruction?.let { content { text(it) } }
            )
            
            emitAll(model.generateContentStream(prompt).map { it.text ?: "" })
            
        } catch (e: Exception) {
            val parsedError = errorParser.parse(e)
            Log.e("GeminiFallback", "Firebase Vertex AI failed: $parsedError")
            throw Exception(parsedError)
        }
    }
}
