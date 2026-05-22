package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineLearningMode @Inject constructor() {

    /**
     * Provides high-quality educational fallback when AI is unavailable.
     * Ensures the learner stays engaged with revision and goal-setting.
     */
    fun getOfflineTutorResponse(progress: UserProgress): Flow<String> = flow {
        val greeting = when (progress.preferredLanguage.lowercase()) {
            "yoruba" -> "Ẹ káàárọ̀ ${progress.name}, mo wà ní mọ́de àìlórí ayélujára (offline)."
            "igbo" -> "Ụtụtụ ọma ${progress.name}, anọ m n'ụdị offline."
            "swahili" -> "Habari ${progress.name}, niko katika hali ya nje ya mtandao."
            "lingala" -> "Mbote ${progress.name}, nazali na mọ́de ya offline."
            "french" -> "Bonjour ${progress.name}, je suis en mode hors-ligne."
            "spanish" -> "Hola ${progress.name}, estoy en modo fuera de línea."
            else -> "Hello ${progress.name}, I am currently working in localized recovery mode."
        }

        emit("\n[ACADEMY RECOVERY ACTIVE]\n\n")
        emit("$greeting\n\n")
        emit("I'm temporarily disconnected from my neural core, but your learning journey doesn't stop here. ")
        emit("Since we are offline, let's focus on **Revision and Mastery** of what you've already learned.\n\n")
        
        emit("### Today's Offline Focus: ${progress.currentModule}\n")
        emit("- **Goal:** Maintain your ${progress.streakCount}-day learning streak!\n")
        emit("- **Review:** ${progress.masteredSkills.ifBlank { "Foundational Vocabulary" }}\n\n")
        
        emit("Try to recall three new words you learned this week and use them in a sentence. I'll analyze them for you as soon as I'm back online!")
    }
}
