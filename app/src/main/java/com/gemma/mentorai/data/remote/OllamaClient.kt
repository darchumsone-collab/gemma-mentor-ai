package com.gemma.mentorai.data.remote

import javax.inject.Inject
import javax.inject.Singleton

/**
 * DEPRECATED: Use GemmaNetworkEngine for all local AI communications.
 * This class is maintained for legacy compatibility during migration.
 */
@Singleton
class OllamaClient @Inject constructor(
    private val networkEngine: GemmaNetworkEngine
) {
    fun generateStream(model: String, prompt: String, system: String? = null) = 
        networkEngine.generateStream(model, prompt, system)
}
