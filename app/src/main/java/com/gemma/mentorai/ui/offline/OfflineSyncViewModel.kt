package com.gemma.mentorai.ui.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.remote.GemmaModelManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OfflineSyncViewModel @Inject constructor(
    private val memoryManager: GemmaMemoryManager,
    private val modelManager: GemmaModelManager
) : ViewModel() {

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncProgress = MutableStateFlow(0f)
    val syncProgress: StateFlow<Float> = _syncProgress.asStateFlow()
    
    val isGemma2BReady: StateFlow<Boolean> = modelManager.isGemma2BReady

    fun executeGlobalSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncProgress.value = 0.1f
            
            // Simulate differential knowledge sync
            delay(500)
            _syncProgress.value = 0.4f
            delay(800)
            _syncProgress.value = 0.7f
            delay(500)
            _syncProgress.value = 1.0f
            
            memoryManager.updateUserProgress { 
                it.copy(lastSyncTimestamp = System.currentTimeMillis()) 
            }
            
            _isSyncing.value = false
        }
    }

    fun downloadGemma2B() {
        modelManager.downloadGemma2B()
    }
}
