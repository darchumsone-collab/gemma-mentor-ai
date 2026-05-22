package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdaptiveLearningEngine @Inject constructor() {

    /**
     * Analyzes user proficiency based on current progress data.
     * Identifies strengths, weaknesses, and adjusts difficulty dynamically.
     */
    fun analyzeProficiency(progress: UserProgress): String {
        val level = progress.level
        val xp = progress.experiencePoints
        val focusScore = progress.focusScore
        
        val fluencyAnalysis = analyzeFluency(progress)
        val weaknessDetection = detectWeaknesses(progress)
        
        return """
            [ADAPTIVE ANALYSIS]:
            - Current Level: $level (XP: $xp)
            - Focus Intensity: $focusScore%
            - Knowledge Depth: ${calculateDepth(xp)}
            - Fluency Status: $fluencyAnalysis
            - Weakness Detection: $weaknessDetection
            - Dynamic Difficulty: ${calculateDifficulty(level, focusScore)}
        """.trimIndent()
    }

    private fun analyzeFluency(progress: UserProgress): String {
        val proficiencies = listOf(
            progress.englishProficiency,
            progress.frenchProficiency,
            progress.swahiliProficiency,
            progress.igboProficiency,
            progress.yorubaProficiency,
            progress.lingalaProficiency,
            progress.hausaProficiency,
            progress.spanishProficiency,
            progress.portugueseProficiency,
            progress.arabicProficiency
        )
        val avgProficiency = proficiencies.average().toFloat()
        
        return when {
            avgProficiency > 0.8f -> "Near-Native / Mastery"
            avgProficiency > 0.6f -> "Advanced Fluency"
            avgProficiency > 0.4f -> "Functional / Intermediate"
            avgProficiency > 0.2f -> "Emergent / Beginner"
            else -> "Foundational / Explorer"
        }
    }

    private fun detectWeaknesses(progress: UserProgress): String {
        if (progress.weakAreas.isNotBlank()) {
            return "Focusing on ${progress.weakAreas}. Reinforcing vocabulary retention."
        }
        return "Monitoring initial performance to identify cognitive gaps."
    }

    private fun calculateDepth(xp: Int): String {
        return when {
            xp < 1000 -> "Foundational"
            xp < 5000 -> "Developing"
            xp < 15000 -> "Deepening"
            else -> "Advanced Mastery"
        }
    }

    private fun calculateDifficulty(level: Int, focusScore: Int): String {
        return when {
            level > 10 && focusScore > 90 -> "Elite / High-Pressure"
            level > 5 -> "Challenging / Immersion"
            else -> "Supportive / Scaffolded"
        }
    }

    /**
     * Tracks vocabulary mastery and identifies "struggle words".
     */
    fun trackVocabulary(word: String, success: Boolean) {
        // In a real implementation, this would update a local database
        // for "Spaced Repetition System" (SRS) logic.
    }

    /**
     * Personalizes the lesson based on the user's mastered skills and goals.
     */
    fun getPersonalizationDirectives(progress: UserProgress): String {
        return """
            [PERSONALIZATION]:
            - Pace: ${progress.learningPace}
            - Goals: ${progress.learningGoals.ifBlank { "General Fluency" }}
            - Mastered: ${progress.masteredSkills.ifBlank { "None yet" }}
            - Module: ${progress.currentModule}
        """.trimIndent()
    }
}
