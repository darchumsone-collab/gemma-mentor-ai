package com.gemma.mentorai.ui.chat

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.local.ChatDao
import com.gemma.mentorai.data.model.ChatMessage
import com.gemma.mentorai.data.model.MessageRole
import com.gemma.mentorai.domain.GemmaCoreEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatDao: ChatDao,
    private val gemmaEngine: GemmaCoreEngine
) : ViewModel() {

    private val _sessionId = MutableStateFlow(UUID.randomUUID().toString())
    val messages: Flow<List<ChatMessage>> = _sessionId.flatMapLatest { id ->
        chatDao.getMessagesForSession(id)
    }

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    private val _selectedImage = MutableStateFlow<Bitmap?>(null)
    val selectedImage: StateFlow<Bitmap?> = _selectedImage.asStateFlow()

    fun onImageSelected(bitmap: Bitmap?) {
        _selectedImage.value = bitmap
    }

    fun sendMessage(content: String) {
        val sessionId = _sessionId.value
        val bitmap = _selectedImage.value
        
        // Stabilize input
        if (content.isBlank() && bitmap == null) return

        val userMessage = ChatMessage(
            sessionId = sessionId,
            role = MessageRole.USER,
            content = content
        )

        viewModelScope.launch {
            try {
                chatDao.insertMessage(userMessage)
                _selectedImage.value = null // Clear selection
                _isTyping.value = true
                
                val responseBuilder = StringBuilder()
                
                val modelMessageId = UUID.randomUUID().toString()
                val modelMessage = ChatMessage(
                    id = modelMessageId,
                    sessionId = sessionId,
                    role = MessageRole.MODEL,
                    content = ""
                )
                chatDao.insertMessage(modelMessage)

                gemmaEngine.orchestrate(
                    sessionId = sessionId,
                    userInput = content,
                    image = bitmap,
                    mode = GemmaCoreEngine.InteractionMode.GENERAL
                ).onCompletion { 
                    _isTyping.value = false 
                }.catch { e ->
                    _isTyping.value = false
                    chatDao.updateMessage(modelMessage.copy(content = "System Error: ${e.localizedMessage}"))
                }.collect { chunk ->
                    responseBuilder.append(chunk)
                    chatDao.updateMessage(modelMessage.copy(content = responseBuilder.toString()))
                }
            } catch (e: Exception) {
                _isTyping.value = false
                // Log or handle crash
            }
        }
    }
}
