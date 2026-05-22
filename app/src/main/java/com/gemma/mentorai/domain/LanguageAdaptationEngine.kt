package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageAdaptationEngine @Inject constructor() {

    /**
     * Generates a culturally resonant, time-aware greeting.
     */
    fun getLocalizedGreeting(progress: UserProgress): String {
        val name = progress.name
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeContext = when {
            hour < 12 -> "morning"
            hour < 17 -> "afternoon"
            else -> "evening"
        }

        return when (progress.preferredLanguage.lowercase()) {
            "french" -> {
                if (timeContext == "morning") "Bonjour $name, heureux de vous revoir ce matin."
                else "Bonsoir $name, ravi de vous revoir."
            }
            "spanish" -> {
                if (timeContext == "morning") "Buenos días $name, me alegra verte nuevamente."
                else "Buenas tardes $name, es un gusto verte de nuevo."
            }
            "igbo" -> {
                if (timeContext == "morning") "Ụtụtụ ọma $name, ọ dị m ụtọ ịhụ gị ọzọ taa."
                else "Mgbede ọma $name, obi dị m ụtọ ịhụ gị ọzọ."
            }
            "yoruba" -> {
                if (timeContext == "morning") "E káàárọ̀ $name, inú mi dùn láti rí ẹ lónìí."
                else "Ẹ kú ìrọ̀lẹ́ $name, inú mi dùn láti rí ẹ lẹ́ẹ̀kan sí i."
            }
            "lingala" -> "Mbote $name, nazali na esengo ya komona yo lisusu."
            "swahili" -> {
                if (timeContext == "morning") "Habari za asubuhi $name, ninafurahi kukuona tena leo."
                else "Habari za jioni $name, karibu tena kwenye somo letu."
            }
            else -> {
                if (timeContext == "morning") "Good morning $name, welcome back to your learning session."
                else "Good day $name, happy to see you again. Ready to continue your journey?"
            }
        }
    }

    fun getLanguageDirectives(progress: UserProgress): String {
        return """
            [LANGUAGE SETTING]: ${progress.preferredLanguage}
            [CULTURAL DIRECTIVE]: 
            - Use idioms and examples native to ${progress.preferredLanguage} speakers.
            - Ensure all technical terms are explained in both English and ${progress.preferredLanguage}.
            - Maintain high warmth and pedagogical encouragement.
        """.trimIndent()
    }
}
