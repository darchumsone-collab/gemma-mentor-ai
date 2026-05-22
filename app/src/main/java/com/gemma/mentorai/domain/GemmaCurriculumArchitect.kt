package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaCurriculumArchitect @Inject constructor() {

    sealed class AcademyPath(val title: String, val modules: List<String>) {
        object EnglishMastery : AcademyPath(
            "English Mastery Academy",
            listOf("Foundation", "Conversational Basics", "Workplace Fluency", "Advanced Rhetoric", "Native Nuance")
        )
        object AiProductivity : AcademyPath(
            "AI & Productivity Suite",
            listOf("Deep Work Foundations", "Prompt Engineering", "AI-Workflow Integration", "Neural Strategy")
        )
        object MultilingualImmersion : AcademyPath(
            "Global Multilingual Academy",
            listOf("Phonetic Roots", "Cultural Context", "Grammar Scaffolding", "Full Immersion")
        )
    }

    fun getGuidedDirective(progress: UserProgress, mode: GemmaCoreEngine.InteractionMode): String {
        val path = when (mode) {
            GemmaCoreEngine.InteractionMode.ENGLISH_MASTERY -> AcademyPath.EnglishMastery
            GemmaCoreEngine.InteractionMode.PRODUCTIVITY -> AcademyPath.AiProductivity
            else -> AcademyPath.MultilingualImmersion
        }

        val currentModule = progress.currentModule
        val moduleIndex = path.modules.indexOf(currentModule).coerceAtLeast(0)
        val nextModule = if (moduleIndex < path.modules.size - 1) path.modules[moduleIndex + 1] else "Mastery"

        return """
            [ACADEMY GUIDE: ${path.title}]
            - Status: Guided Learning Active.
            - Current Module: $currentModule (Step ${moduleIndex + 1} of ${path.modules.size})
            - Progression Path: ${path.modules.joinToString(" -> ")}
            - Next Milestone: $nextModule
            
            [DIRECTIVE]: 
            Ensure the interaction bridges the gap between $currentModule and $nextModule. 
            Maintain instructional continuity. If the user masters the current concept, provide a "Module Graduation Challenge".
        """.trimIndent()
    }

    fun calculateProgressUpdate(progress: UserProgress, responseComplexity: Int): UserProgress {
        // Simple logic to advance module if experience is high enough
        val xpToNextLevel = progress.level * 1000
        var newXp = progress.experiencePoints + 25
        var newLevel = progress.level
        
        if (newXp >= xpToNextLevel) {
            newLevel++
            newXp -= xpToNextLevel
        }

        return progress.copy(
            experiencePoints = newXp,
            level = newLevel,
            completedLessons = progress.completedLessons + 1,
            lastActiveTimestamp = System.currentTimeMillis()
        )
    }
}
