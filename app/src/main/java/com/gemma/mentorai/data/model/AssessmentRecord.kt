package com.gemma.mentorai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assessment_history")
data class AssessmentRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "current_user",
    val topicId: String,
    val questionId: String, // Unique identifier for the question or concept
    val questionText: String,
    val type: String, // MULTIPLE_CHOICE, CONVERSATIONAL, etc.
    val difficultyLevel: Int,
    val isCorrect: Boolean,
    val userScore: Int, // 0 to 100
    val masteryStatus: String, // LEARNING, REVIEW, MASTERED
    val timestamp: Long = System.currentTimeMillis(),
    val language: String
)
