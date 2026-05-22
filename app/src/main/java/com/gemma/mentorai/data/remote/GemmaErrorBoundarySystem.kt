package com.gemma.mentorai.data.remote

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

sealed class GemmaError : Exception() {
    object NetworkUnavailable : GemmaError()
    object OllamaOffline : GemmaError()
    object ModelNotFound : GemmaError()
    object RequestTimeout : GemmaError()
    object MalformedResponse : GemmaError()
    data class Unknown(val originalMessage: String?) : GemmaError()
}

/**
 * Local-First Error Handling System.
 * Removes cloud-specific error states and focuses on Ollama/Local stability.
 */
@Singleton
class GemmaErrorBoundarySystem @Inject constructor() {

    fun handleError(throwable: Throwable): GemmaError {
        Log.e("GemmaError", "Intercepted local AI error: ${throwable.message}", throwable)
        
        val message = throwable.message ?: ""
        
        return when {
            throwable is java.net.ConnectException -> GemmaError.OllamaOffline
            throwable is java.net.SocketTimeoutException -> GemmaError.RequestTimeout
            throwable is java.io.IOException -> GemmaError.NetworkUnavailable
            throwable is kotlinx.serialization.SerializationException -> GemmaError.MalformedResponse
            else -> GemmaError.Unknown(throwable.localizedMessage)
        }
    }

    fun getUserFriendlyMessage(error: GemmaError): String {
        return when (error) {
            GemmaError.NetworkUnavailable -> "Neural link interrupted. Please check your connection to the Ollama server."
            GemmaError.OllamaOffline -> "Local AI Engine (Ollama) is offline. Ensure it's running on your machine (http://10.0.2.2:11434)."
            GemmaError.ModelNotFound -> "Local model 'Gemma 3' not found. Please run 'ollama run gemma3:7b'."
            GemmaError.RequestTimeout -> "Inference timed out. Local hardware might be under heavy load."
            GemmaError.MalformedResponse -> "Neural decoding failed. The engine sent an invalid response."
            is GemmaError.Unknown -> "Unexpected neural glitch: ${error.originalMessage}"
        }
    }
}
