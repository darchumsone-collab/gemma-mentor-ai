package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningSuggestionsEngine @Inject constructor() {

    data class Suggestion(
        val id: String,
        val title: String,
        val description: String,
        val category: String,
        val difficulty: String
    )

    fun generateSuggestions(progress: UserProgress): List<Suggestion> {
        val suggestions = mutableListOf<Suggestion>()

        // 1. Adaptive recommendations based on proficiency
        if (progress.englishProficiency < 0.3f) {
            suggestions.add(Suggestion(
                "en_foundations",
                "English Foundations",
                "Master basic sentence structures and greetings.",
                "Linguistics",
                "Foundational"
            ))
        }

        // 2. Logic for next learning path
        when (progress.currentModule) {
            "Foundation" -> suggestions.add(Suggestion(
                "logic_intro",
                "Computational Logic",
                "Understand the core principles of algorithmic thinking.",
                "Technology",
                "Beginner"
            ))
        }

        // 3. Skill-based recommendations
        if (progress.aiEngineeringProficiency < 0.5f) {
            suggestions.add(Suggestion(
                "prompt_engineering",
                "Neural Prompting",
                "Learn how to guide AI models with high precision.",
                "AI Engineering",
                "Intermediate"
            ))
        }

        // 4. Weak area reinforcement
        if (progress.weakAreas.contains("Grammar", ignoreCase = true)) {
            suggestions.add(Suggestion(
                "grammar_fix",
                "Tense Mastery",
                "Reinforce your use of past and future tenses.",
                "English Mastery",
                "Scaffolded"
            ))
        }

        return suggestions.take(3)
    }
}
