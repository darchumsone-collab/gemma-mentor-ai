package com.gemma.mentorai.data.model

import androidx.compose.ui.graphics.Color

data class SkillProgress(
    val name: String,
    val progress: Float,
    val color: Color
)

data class QuizQuestion(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)
