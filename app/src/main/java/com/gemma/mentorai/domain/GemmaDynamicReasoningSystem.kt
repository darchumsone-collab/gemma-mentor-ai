package com.gemma.mentorai.domain

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaDynamicReasoningSystem @Inject constructor() {

    private val recentResponseHashes = mutableSetOf<Int>()

    /**
     * Injects instructions to ensure response diversity and avoid repetition.
     */
    fun getDiversityInstructions(): String {
        return """
            [DYNAMIC REASONING PROTOCOL]:
            - Use varied sentence structures.
            - Avoid repeating motivational phrases used in previous turns.
            - Provide a fresh perspective or analogy for every explanation.
            - Ensure semantic uniqueness relative to the conversation history.
            - Vary your pedagogical style (Socratic, direct instruction, or inquiry-based).
        """.trimIndent()
    }

    /**
     * Checks if a response is too similar to recent outputs.
     * In a production app, this would use semantic similarity, but we'll use a basic hash/length check for now.
     */
    fun isRepetitive(response: String): Boolean {
        val hash = response.hashCode()
        if (recentResponseHashes.contains(hash)) return true
        
        recentResponseHashes.add(hash)
        if (recentResponseHashes.size > 20) {
            recentResponseHashes.remove(recentResponseHashes.first())
        }
        return false
    }
}
