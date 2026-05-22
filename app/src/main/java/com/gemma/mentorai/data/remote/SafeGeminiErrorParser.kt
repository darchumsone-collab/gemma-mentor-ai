package com.gemma.mentorai.data.remote

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SafeGeminiErrorParser @Inject constructor() {

    fun parse(throwable: Throwable): String {
        val errorMessage = throwable.message ?: "Unknown communication error"
        val causeMessage = throwable.cause?.message ?: ""
        val fullTrace = "$errorMessage $causeMessage".lowercase()
        
        Log.e("SafeGeminiErrorParser", "Intercepted AI Exception: $errorMessage")

        return when {
            fullTrace.contains("404") || fullTrace.contains("not found") -> "MODEL_NOT_FOUND"
            fullTrace.contains("429") || fullTrace.contains("quota") || fullTrace.contains("limit") -> "QUOTA_EXCEEDED"
            fullTrace.contains("403") || fullTrace.contains("api key") || fullTrace.contains("disabled") -> "API_KEY_INVALID"
            fullTrace.contains("safety") || fullTrace.contains("blocked") -> "SAFETY_BLOCK"
            else -> "GENERAL_FALLBACK_TRIGGER"
        }
    }

    /**
     * Wraps system notices in semantic tags to ensure they pass through the Neural Pipeline.
     */
    fun getUserFriendlyFallbackMessage(errorType: String): String {
        val message = when (errorType) {
            "QUOTA_EXCEEDED" -> "Our primary cloud neural core is currently at peak capacity. Switching to Local Knowledge Mode to ensure your learning remains uninterrupted."
            "MODEL_NOT_FOUND" -> "I'm currently recalibrating my advanced reasoning modules. Tutoring will continue using my localized educational engine."
            "API_KEY_INVALID" -> "Advanced cloud reasoning is currently restricted. Switching to native local intelligence."
            "SAFETY_BLOCK" -> "That specific topic is outside our current academic curriculum. Let's redirect our focus to your core learning goals."
            else -> "I'm temporarily optimizing my neural connection. Continuing in localized tutoring mode."
        }
        return "<adaptive_feedback>$message</adaptive_feedback>"
    }
}
