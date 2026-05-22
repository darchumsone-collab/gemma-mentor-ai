package com.gemma.mentorai.data.remote

import com.gemma.mentorai.data.local.ChatDao
import com.gemma.mentorai.data.model.ChatMessage
import com.gemma.mentorai.data.model.MessageRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaOfflineManager @Inject constructor(
    private val chatDao: ChatDao
) {
    suspend fun queuePrompt(prompt: String, sessionId: String) {
        val pendingMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            role = MessageRole.USER,
            content = prompt,
            timestamp = System.currentTimeMillis(),
            isSynced = false
        )
        chatDao.insertMessage(pendingMessage)
    }

    fun getOfflineFallbackResponse(): Flow<String> = flow {
        emit("<thought>System offline. Activating localized education cache.</thought>\n\n")
        emit("I've saved your request. While we're disconnected from the local AI server, I can still help you review your previous notes or guide you through offline exercises. Would you like to see your recent progress?")
    }
}
