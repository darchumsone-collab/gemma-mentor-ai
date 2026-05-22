package com.gemma.mentorai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey
    val userId: String = "current_user", // Local session always uses "current_user"
    val name: String = "Learner",
    val preferredLanguage: String = "English",
    val learningMode: String = "Intermediate",
    
    val experiencePoints: Int = 0,
    val level: Int = 1,
    val focusScore: Int = 85,
    val streakCount: Int = 0,
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    
    val englishProficiency: Float = 0.1f,
    val frenchProficiency: Float = 0.0f,
    val swahiliProficiency: Float = 0.0f,
    val igboProficiency: Float = 0.0f,
    val yorubaProficiency: Float = 0.0f,
    val lingalaProficiency: Float = 0.0f,
    val hausaProficiency: Float = 0.0f,
    val spanishProficiency: Float = 0.0f,
    val portugueseProficiency: Float = 0.0f,
    val arabicProficiency: Float = 0.0f,
    val zuluProficiency: Float = 0.0f,
    val chichewaProficiency: Float = 0.0f,
    
    val aiEngineeringProficiency: Float = 0.0f,
    val productivityProficiency: Float = 0.0f,
    
    val learningGoals: String = "",
    val weakAreas: String = "",
    val masteredSkills: String = "",
    val completedLessons: Int = 0,
    val learningPace: String = "Moderate",
    
    val currentModule: String = "Foundation", 
    val nextReviewDate: Long = System.currentTimeMillis(),
    val lastSyncTimestamp: Long = System.currentTimeMillis(),

    // AI Trust & Compliance Fields
    val hasAcceptedAllTerms: Boolean = false,
    val hasAcceptedPrivacyPolicy: Boolean = false,
    val hasAcceptedAiTransparency: Boolean = false,
    val hasAcceptedVoiceConsent: Boolean = false,
    val complianceVersion: Int = 0
)
