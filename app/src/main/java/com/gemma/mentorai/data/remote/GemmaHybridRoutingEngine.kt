package com.gemma.mentorai.data.remote

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class AiRoute {
    LOCAL,
    OFFLINE_FALLBACK
}

/**
 * Simplified Routing Engine focused strictly on Local-First AI.
 * Cloud routes have been deprecated in favor of private, secure local inference.
 */
@Singleton
class GemmaHybridRoutingEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val healthMonitor: GemmaHealthMonitor
) {
    fun decideRoute(prompt: String, isHeavyTask: Boolean = false): AiRoute {
        val isOllamaConnected = healthMonitor.status.value == OllamaStatus.CONNECTED
        
        return if (isOllamaConnected) {
            AiRoute.LOCAL
        } else {
            AiRoute.OFFLINE_FALLBACK
        }
    }
}
