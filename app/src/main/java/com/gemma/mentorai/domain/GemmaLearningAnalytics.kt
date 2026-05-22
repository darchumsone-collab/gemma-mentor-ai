package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.SkillProgress
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.ui.theme.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaLearningAnalytics @Inject constructor() {

    fun calculateSkillMatrix(progress: UserProgress): List<SkillProgress> {
        return listOf(
            SkillProgress("English Mastery", progress.englishProficiency, ElectricBlue),
            SkillProgress("French Fluency", progress.frenchProficiency, ElectricBlue),
            SkillProgress("Swahili Mastery", progress.swahiliProficiency, CyanAccent),
            SkillProgress("Igbo Language", progress.igboProficiency, SoftGray),
            SkillProgress("Yoruba Language", progress.yorubaProficiency, SoftGray),
            SkillProgress("Lingala Basics", progress.lingalaProficiency, SoftGray),
            SkillProgress("Hausa Communication", progress.hausaProficiency, SoftGray),
            SkillProgress("Spanish Fluency", progress.spanishProficiency, ElectricBlue),
            SkillProgress("Portuguese Mastery", progress.portugueseProficiency, CyanAccent),
            SkillProgress("Arabic Literacy", progress.arabicProficiency, CyanAccent),
            SkillProgress("AI Engineering", progress.aiEngineeringProficiency, CyanAccent),
            SkillProgress("Productivity Flow", progress.productivityProficiency, ElectricBlue)
        ).filter { it.progress > 0.05f || it.name.contains(progress.preferredLanguage, ignoreCase = true) }
    }

    fun getCognitiveStatus(progress: UserProgress): String {
        return when {
            progress.level > 20 -> "Neural Architect"
            progress.level > 10 -> "Advanced Learner"
            progress.level > 5 -> "Cognitive Explorer"
            else -> "Neural Novice"
        }
    }
}
