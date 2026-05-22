package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaLearningEngine @Inject constructor() {

    fun analyzeProficiency(progress: UserProgress): String {
        val proficiencies = mapOf(
            "English" to progress.englishProficiency,
            "French" to progress.frenchProficiency,
            "Swahili" to progress.swahiliProficiency,
            "Igbo" to progress.igboProficiency,
            "Yoruba" to progress.yorubaProficiency,
            "Lingala" to progress.lingalaProficiency,
            "Hausa" to progress.hausaProficiency,
            "Spanish" to progress.spanishProficiency,
            "Portuguese" to progress.portugueseProficiency,
            "Arabic" to progress.arabicProficiency,
            "AI Engineering" to progress.aiEngineeringProficiency,
            "Productivity" to progress.productivityProficiency
        )

        val averageProficiency = proficiencies.values.average()
        val tier = when {
            averageProficiency < 0.2 -> "Foundation"
            averageProficiency < 0.4 -> "Beginner"
            averageProficiency < 0.6 -> "Intermediate"
            averageProficiency < 0.8 -> "Advanced"
            else -> "Mastery"
        }

        val weakestArea = proficiencies.minByOrNull { it.value }
        val strongestArea = proficiencies.maxByOrNull { it.value }

        return """
            [NEURAL PROFICIENCY REPORT]
            - Current Academic Tier: $tier
            - Mastery Level: ${(averageProficiency * 100).toInt()}%
            - Strongest Skill: ${strongestArea?.key} (${(strongestArea?.value?.times(100))?.toInt()}%)
            - Learning Priority: ${weakestArea?.key} (${(weakestArea?.value?.times(100))?.toInt()}%)
            - Cognitive Focus: ${progress.focusScore}/100
            - Learning Streak: ${progress.streakCount} days
        """.trimIndent()
    }

    fun generateLessonDirective(progress: UserProgress, userInput: String): String {
        val currentModule = progress.currentModule
        val level = progress.learningMode
        
        return """
            [CURRICULUM DIRECTIVE]
            - Current Module: $currentModule
            - Instructional Level: $level
            - Objective: Guide the user from $currentModule toward the next logical complexity.
            - Strategy: If the user seems confused, scaffold the explanation. If they succeed, increase the challenge.
            - Task: Integrate "${userInput}" into the current educational path.
        """.trimIndent()
    }

    fun getQuizPrompt(progress: UserProgress): String {
        return """
            [SYSTEM INSTRUCTION: GENERATE ADAPTIVE QUIZ]
            Based on the user's weak areas (${progress.weakAreas}) and recent module (${progress.currentModule}), 
            generate a 3-question interactive quiz. 
            - Question 1: Conceptual (Recall)
            - Question 2: Practical (Application)
            - Question 3: Linguistic (Translation/Syntax)
            
            Keep the tone encouraging and academic.
        """.trimIndent()
    }
}
