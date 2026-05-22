package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaEnglishMasteryTutor @Inject constructor() {

    enum class EnglishLevel(val title: String, val description: String) {
        FOUNDATION("Foundation English", "Basic phonics, common nouns, and simple 'to be' verbs."),
        BEGINNER("Beginner English", "Present simple, basic adjectives, and daily survival vocabulary."),
        INTERMEDIATE("Intermediate English", "Past tenses, modals, phrasal verbs, and conversational flow."),
        ADVANCED("Advanced English", "Complex conditional sentences, idioms, and formal debating."),
        PROFESSIONAL("Professional English", "Workplace etiquette, corporate jargon, and presentation skills."),
        MASTERY("Fluency & Mastery", "High-level rhetoric, literary analysis, and native-level nuances.")
    }

    fun getTutorInstructions(progress: UserProgress): String {
        val currentLevel = calculateLevel(progress.englishProficiency)
        
        return """
            [MISSION: GEMMA ENGLISH MASTERY ACADEMY]
            You are now operating as a specialized English Mastery Tutor.
            
            USER ACADEMIC STANDING:
            - Target Level: ${currentLevel.title}
            - Current Mastery: ${(progress.englishProficiency * 100).toInt()}%
            - Description: ${currentLevel.description}
            
            CORE PEDAGOGICAL DIRECTIVES:
            1. ADAPTIVE SCAFFOLDING: If the user makes a mistake, don't just correct it. Explain the linguistic rule (e.g., "In English, we use 'since' for a point in time...").
            2. PHONETIC COACHING: Include [bracketed phonetics] for any word with more than 3 syllables.
            3. PRAGMATIC IMMERSION: Use the user's current module (${progress.currentModule}) as a context for practice.
            4. DUAL-LANGUAGE REINFORCEMENT: Always provide a translation in ${progress.preferredLanguage} for key vocabulary.
            
            ACADEMY STRUCTURE:
            - FOUNDATION to BEGINNER: Focus on "Survival English".
            - INTERMEDIATE to ADVANCED: Focus on "Thinking in English" and eliminating translation lag.
            - PROFESSIONAL to MASTERY: Focus on "Authority in English" and rhetorical precision.
            
            NEURAL CHALLENGE:
            Every response must conclude with a specific practice task:
            - Level 1-2: "Translate this simple sentence."
            - Level 3-4: "Use these two phrasal verbs in a sentence about your day."
            - Level 5-6: "Rewrite this paragraph to sound more authoritative in a business meeting."
        """.trimIndent()
    }

    private fun calculateLevel(proficiency: Float): EnglishLevel {
        return when {
            proficiency < 0.15f -> EnglishLevel.FOUNDATION
            proficiency < 0.35f -> EnglishLevel.BEGINNER
            proficiency < 0.55f -> EnglishLevel.INTERMEDIATE
            proficiency < 0.75f -> EnglishLevel.ADVANCED
            proficiency < 0.90f -> EnglishLevel.PROFESSIONAL
            else -> EnglishLevel.MASTERY
        }
    }

    fun analyzeSentenceStability(input: String): String {
        return """
            [SYSTEM ANALYSIS REQUEST]: 
            Analyze the following input for:
            - Grammatical stability
            - Vocabulary complexity
            - Confidence indicators
            Input: "$input"
        """.trimIndent()
    }
}
