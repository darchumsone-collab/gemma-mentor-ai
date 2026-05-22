package com.gemma.mentorai.data.remote

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaRequestManager @Inject constructor() {
    private val mutex = Mutex()
    private val activeRequests = mutableSetOf<String>()

    /**
     * Prevents duplicate simultaneous requests with the same prompt hash.
     * Wraps a flow to track its active state during collection.
     */
    suspend fun <T> trackUnique(prompt: String, flowProvider: suspend () -> Flow<T>): Result<Flow<T>> {
        val promptHash = hashPrompt(prompt)
        
        mutex.withLock {
            if (activeRequests.contains(promptHash)) {
                return Result.failure(Exception("Duplicate request in progress"))
            }
            // We don't add it here yet because the flow hasn't started collecting.
            // Or we could add it and remove it if the provider fails.
        }

        return try {
            val flow = flowProvider()
            Result.success(
                flow.onStart {
                    mutex.withLock {
                        activeRequests.add(promptHash)
                    }
                }.onCompletion {
                    mutex.withLock {
                        activeRequests.remove(promptHash)
                    }
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun hashPrompt(prompt: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(prompt.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
