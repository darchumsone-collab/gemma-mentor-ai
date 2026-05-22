package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnglishMasteryAcademy @Inject constructor() {

    enum class EnglishLevel(val displayName: String, val technicalFocus: String) {
        FOUNDATION("Foundation English", "Phonetics, basic nouns, and simple present 'to be'."),
        BEGINNER("Beginner English", "Daily survival vocabulary, present simple/continuous, and basic adjectives."),
        ELEMENTARY("Elementary English", "Past simple, future 'going to', and common phrasal verbs."),
        INTERMEDIATE("Intermediate English", "Present perfect, modals of possibility, and conditional sentences."),
        ADVANCED("Advanced English", "Nuanced idioms, passive voice, and complex narrative tenses."),
        PROFESSIONAL("Professional English", "Workplace rhetoric, negotiation vocabulary, and technical jargon."),
        MASTERY("Fluency & Mastery", "Cultural nuance, literary analysis, and native-level rhetorical precision.")
    }

    /**
     * Generates pedagogical instructions for the current English level.
     */
    fun getAcademyCurriculum(progress: UserProgress): String {
        val level = determineLevel(progress)
        return """
            [MISSION: ENGLISH MASTERY ACADEMY]
            Active Level: ${level.displayName}
            Focus Area: ${level.technicalFocus}
            
            [LESSON ARCHITECTURE]:
            Every lesson you generate MUST follow this structure:
            1. Warm Greeting (Bilingual in English + ${progress.preferredLanguage}).
            2. Lesson Objective (Clear educational goal).
            3. Core Vocabulary (3-5 target words with phonetics).
            4. Grammar Focus (A specific rule from ${level.technicalFocus}).
            5. Storytelling/Immersion (A short paragraph putting vocabulary into context).
            6. Interactive Practice (A question requiring the user to apply the grammar/vocab).
            7. Pronunciation Tip (Guidance on syllable stress or common errors).
            8. Revision (Quick recap of a previous module: ${progress.currentModule}).
            
            [PEDAGOGICAL DIRECTIVE]:
            - Bridge ${progress.preferredLanguage} logic to English syntax.
            - If the user struggles, use "Scaffolded Tutoring" (simplify the prompt).
            - Always provide confidence reinforcement.
        """.trimIndent()
    }

    private fun determineLevel(progress: UserProgress): EnglishLevel {
        return when {
            progress.level < 5 -> EnglishLevel.FOUNDATION
            progress.level < 15 -> EnglishLevel.BEGINNER
            progress.level < 25 -> EnglishLevel.ELEMENTARY
            progress.level < 40 -> EnglishLevel.INTERMEDIATE
            progress.level < 60 -> EnglishLevel.ADVANCED
            progress.level < 80 -> EnglishLevel.PROFESSIONAL
            else -> EnglishLevel.MASTERY
        }
    }

    /**
     * Identifies if a specific topic is appropriate for the current level.
     */
    fun getLevelAppropriateTopics(progress: UserProgress): List<String> {
        val level = determineLevel(progress)
        return when (level) {
            EnglishLevel.FOUNDATION -> listOf("Greetings", "Colors", "Numbers", "Family")
            EnglishLevel.BEGINNER -> listOf("Daily Routine", "Shopping", "Food", "Hobbies")
            EnglishLevel.ELEMENTARY -> listOf("Travel", "Past Experiences", "Health", "Future Plans")
            EnglishLevel.INTERMEDIATE -> listOf("Opinions", "Environment", "Technology", "Work-life balance")
            EnglishLevel.ADVANCED -> listOf("Social Issues", "Psychology", "Abstract Concepts", "Formal Debates")
            EnglishLevel.PROFESSIONAL -> listOf("Leadership", "Strategic Planning", "Project Management", "Ethics")
            EnglishLevel.MASTERY -> listOf("Philosophy", "Advanced Rhetoric", "Cultural Anthropology", "Creative Writing")
        }
    }
}
