package com.gemma.mentorai.ui.learning

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.SkillProgress
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.ui.theme.CyanAccent
import com.gemma.mentorai.ui.theme.ElectricBlue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    val userProgress: StateFlow<UserProgress?> = memoryManager.getUserProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _experiencePoints = MutableStateFlow<Int>(8420)
    val experiencePoints: StateFlow<Int> = _experiencePoints.asStateFlow()

    private val _level = MutableStateFlow<Int>(14)
    val level: StateFlow<Int> = _level.asStateFlow()

    private val _skills = MutableStateFlow<List<SkillProgress>>(
        listOf<SkillProgress>(
            SkillProgress("Swahili Fluency", 0.85f, CyanAccent),
            SkillProgress("AI Engineering", 0.62f, ElectricBlue),
            SkillProgress("Neural Productivity", 0.94f, Color.Magenta),
            SkillProgress("Creative Synthesis", 0.45f, Color.Yellow)
        )
    )
    val skills: StateFlow<List<SkillProgress>> = _skills.asStateFlow()

    fun addExperience(points: Int) {
        viewModelScope.launch {
            _experiencePoints.value += points
            if (_experiencePoints.value % 1000 < points) {
                _level.value += 1
            }
        }
    }
}
