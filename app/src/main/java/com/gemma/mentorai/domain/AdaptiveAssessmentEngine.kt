package com.gemma.mentorai.domain

import com.gemma.mentorai.data.local.AssessmentDao
import com.gemma.mentorai.data.model.AssessmentRecord
import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdaptiveAssessmentEngine @Inject constructor(
    private val assessmentDao: AssessmentDao,
    private val diversityEngine: EducationalDiversityEngine
) {

    /**
     * Generates a high-reasoning prompt directive to ensure non-repetitive assessments.
     * Implements ANTI-REPETITION and ADAPTIVE DIFFICULTY logic.
     */
    suspend fun getAssessmentDirective(progress: UserProgress, topic: String): String {
        val recentAssessments = assessmentDao.getRecentAssessmentsByTopic(topic)
        val usedQuestionTexts = recentAssessments.map { it.questionText }
        val usedTypes = recentAssessments.map { it.type }.distinct()

        val assessmentType = diversityEngine.selectDiverseType(usedTypes)
        val difficulty = calculateEvolvingDifficulty(progress, recentAssessments)
        
        // Anti-Repetition Logic: Check if we should allow a repeat for reinforcement
        val averageScore = if (recentAssessments.isEmpty()) 100 else recentAssessments.take(3).map { it.userScore }.average().toInt()
        val masteryThreshold = 75
        
        val repetitionDirective = if (averageScore < masteryThreshold && recentAssessments.isNotEmpty()) {
            "REINFORCEMENT MODE: The learner struggled recently (Avg Score: $averageScore%). Reintroduce core concepts from previous failed attempts with simplified scaffolding."
        } else {
            "EXPLORATION MODE: Mastery is sufficient. NEVER repeat recently used questions: ${usedQuestionTexts.take(10).joinToString(" | ")}. Generate NEW variations and rotate examples."
        }

        return """
            [ADAPTIVE ASSESSMENT ENGINE]
            - Topic: $topic
            - Difficulty Level: $difficulty/10
            - Learning Tier: ${progress.learningMode}
            - Format: $assessmentType
            
            [QUIZ VARIATION RULES]:
            1. $repetitionDirective
            2. VARIATION REQUIREMENT: If the concept was "LLM definitions", pivot to "LLM architecture" or "Ethical implications of LLMs".
            3. NO REPETITION: Use fresh real-world scenarios: ${diversityEngine.getRandomContext()}
            4. DIVERSITY: Do NOT rely on Multiple Choice. Use ${assessmentType} format.
            
            [PEDAGOGICAL OBJECTIVE]:
            ${diversityEngine.getRandomPedagogy()}
        """.trimIndent()
    }

    private fun calculateEvolvingDifficulty(progress: UserProgress, history: List<AssessmentRecord>): Int {
        val baseLevel = progress.level.coerceIn(1, 10)
        if (history.isEmpty()) return baseLevel

        val lastResults = history.take(5)
        val correctCount = lastResults.count { it.isCorrect }
        val avgScore = lastResults.map { it.userScore }.average()

        return when {
            avgScore > 85 && correctCount >= 4 -> (baseLevel + 1).coerceAtMost(10)
            avgScore < 50 -> (baseLevel - 1).coerceAtLeast(1)
            else -> baseLevel
        }
    }

    suspend fun logAssessmentResult(
        topicId: String,
        questionId: String,
        question: String,
        type: String,
        difficulty: Int,
        score: Int,
        isCorrect: Boolean,
        language: String
    ) {
        val masteryStatus = when {
            score >= 90 -> "MASTERED"
            score >= 60 -> "REVIEW"
            else -> "LEARNING"
        }

        val record = AssessmentRecord(
            topicId = topicId,
            questionId = questionId,
            questionText = question,
            type = type,
            difficultyLevel = difficulty,
            userScore = score,
            isCorrect = isCorrect,
            masteryStatus = masteryStatus,
            language = language
        )
        assessmentDao.insertAssessment(record)
    }
}
