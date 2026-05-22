package com.gemma.mentorai.domain

import com.gemma.mentorai.data.local.AssessmentDao
import com.gemma.mentorai.data.model.UserProgress
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EducationalMemoryEngine @Inject constructor(
    private val assessmentDao: AssessmentDao
) {
    /**
     * Analyzes previous interactions to provide deep educational context and prevent repetition.
     * Generates a detailed memory block for the AI tutor to ensure session continuity.
     */
    suspend fun getMemorySummary(progress: UserProgress): String {
        val history = assessmentDao.getAssessmentHistory().first().take(20)
        
        val assessmentsLog = if (history.isEmpty()) {
            "New learner journey. No previous assessment data."
        } else {
            history.joinToString("\n") { 
                "- [${it.type}] Topic: ${it.topicId} | Status: ${if (it.isCorrect) "Mastered" else "Needs Reinforcement"}" 
            }
        }

        val masteredTopics = history.filter { it.isCorrect }.map { it.topicId }.distinct()
        val struggleTopics = history.filter { !it.isCorrect }.map { it.topicId }.distinct()

        return """
            [DETAILED EDUCATIONAL MEMORY]
            - Learner Identity: ${progress.name}
            - Current Module: ${progress.currentModule}
            - Proficiency Tier: ${progress.learningMode}
            - English Proficiency: ${(progress.englishProficiency * 100).toInt()}%
            
            [SESSION HISTORY (ANTI-REPETITION LOG)]:
            $assessmentsLog
            
            [NEURAL MAP]:
            - Mastered Concepts: ${masteredTopics.joinToString(", ").ifBlank { "None yet" }}
            - Cognitive Gaps: ${struggleTopics.joinToString(", ").ifBlank { "None yet" }}
            
            [OPERATIONAL DIRECTIVE]:
            - DO NOT repeat exact quiz questions or storytelling scenarios from the Session History.
            - If a topic is in "Cognitive Gaps", use Socratic questioning to re-explain the concept.
            - Adapt vocabulary to the "Proficiency Tier" of the learner.
        """.trimIndent()
    }

    /**
     * Identifies concepts that require immediate review based on recent struggles.
     */
    suspend fun getReviewPriority(progress: UserProgress): List<String> {
        return assessmentDao.getAssessmentHistory().first()
            .take(10)
            .filter { !it.isCorrect }
            .map { it.topicId }
            .distinct()
    }
}
