package com.gemma.mentorai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_items")
data class VaultItem(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val type: VaultType,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val metadata: String? = null // JSON for extra data like source doc or quiz stats
)

enum class VaultType {
    LESSON, DOCUMENT_SUMMARY, QUIZ, FLASHCARD, MEMORY_INSIGHT, SAVED_SESSION
}
