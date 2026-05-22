package com.gemma.mentorai.ui.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.SkillProgress
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.domain.GemmaLearningAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class LearningTrackerViewModel @Inject constructor(
    private val memoryManager: GemmaMemoryManager,
    private val analytics: GemmaLearningAnalytics
) : ViewModel() {

    val userProgress: StateFlow<UserProgress> = memoryManager.getUserProgress()
        .map { it ?: UserProgress() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProgress()
        )

    val skills: StateFlow<List<SkillProgress>> = userProgress.map { progress ->
        analytics.calculateSkillMatrix(progress)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cognitiveStatus: StateFlow<String> = userProgress.map { progress ->
        analytics.getCognitiveStatus(progress)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Calibrating Neural Link..."
    )
}
