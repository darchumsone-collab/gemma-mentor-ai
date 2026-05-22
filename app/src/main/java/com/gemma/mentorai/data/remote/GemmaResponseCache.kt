package com.gemma.mentorai.data.remote

import android.util.LruCache
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaResponseCache @Inject constructor() {
    // Cache for 100 recent AI responses to save local compute/latency
    private val cache = LruCache<String, String>(100)

    fun get(prompt: String): String? {
        return cache.get(prompt)
    }

    fun put(prompt: String, response: String) {
        cache.put(prompt, response)
    }

    fun clear() {
        cache.evictAll()
    }
}
