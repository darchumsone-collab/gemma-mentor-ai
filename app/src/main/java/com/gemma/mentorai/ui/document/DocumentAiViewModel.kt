package com.gemma.mentorai.ui.document

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.domain.GemmaCoreEngine
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.remote.FirebaseStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DocumentAiViewModel @Inject constructor(
    private val gemmaEngine: GemmaCoreEngine,
    private val memoryManager: GemmaMemoryManager,
    private val storageManager: FirebaseStorageManager
) : ViewModel() {

    private val sessionId = "doc_analysis_${UUID.randomUUID()}"
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisProgress = MutableStateFlow(0f)
    val analysisProgress: StateFlow<Float> = _analysisProgress.asStateFlow()

    private val _analysisResult = MutableStateFlow<String?>(null)
    val analysisResult: StateFlow<String?> = _analysisResult.asStateFlow()

    private val _selectedFileUri = MutableStateFlow<Uri?>(null)
    val selectedFileUri: StateFlow<Uri?> = _selectedFileUri.asStateFlow()

    private val _fileName = MutableStateFlow("")
    val fileName: StateFlow<String> = _fileName.asStateFlow()

    fun onFileSelected(uri: Uri?, name: String) {
        _selectedFileUri.value = uri
        _fileName.value = name
        _analysisResult.value = null
        _analysisProgress.value = 0f
    }

    fun analyzeDocument() {
        val uri = _selectedFileUri.value
        val fileName = _fileName.value
        if (uri == null || fileName.isEmpty()) return

        viewModelScope.launch {
            try {
                _isAnalyzing.value = true
                _analysisProgress.value = 0.1f
                
                // 1. Upload to Firebase Storage for record-keeping and processing
                val downloadUrl = storageManager.uploadDocument(uri, fileName)
                _analysisProgress.value = 0.4f
                
                val resultBuilder = StringBuilder()
                
                // 2. Orchestrate through GemmaCoreEngine
                // In a real scenario, we might pass the downloadUrl or local content
                gemmaEngine.orchestrate(
                    sessionId = sessionId,
                    userInput = "Please analyze this document: $fileName. Extract key educational concepts and productivity tips. Cloud Reference: ${downloadUrl ?: "Local only"}",
                    mode = GemmaCoreEngine.InteractionMode.DOCUMENT_ANALYSIS
                ).collect { chunk ->
                    resultBuilder.append(chunk)
                    _analysisResult.value = resultBuilder.toString()
                    if (_analysisProgress.value < 0.9f) {
                        _analysisProgress.value += 0.05f
                    }
                }
                
                _analysisProgress.value = 1.0f
                
                // 3. Update memory with document context
                memoryManager.updateUserProgress { 
                    it.copy(aiEngineeringProficiency = (it.aiEngineeringProficiency + 0.05f).coerceAtMost(1.0f)) 
                }
                
            } catch (e: Exception) {
                _analysisResult.value = "Failed to analyze document: ${e.localizedMessage}"
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun clearSelection() {
        _selectedFileUri.value = null
        _fileName.value = ""
        _analysisResult.value = null
        _analysisProgress.value = 0f
    }
}
