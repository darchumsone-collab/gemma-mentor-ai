package com.gemma.mentorai.data.memory

import com.gemma.mentorai.data.local.AssessmentDao
import com.gemma.mentorai.data.local.ProgressDao
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.data.remote.FirebaseSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaMemoryManager @Inject constructor(
    private val progressDao: ProgressDao,
    private val assessmentDao: AssessmentDao,
    private val syncManager: FirebaseSyncManager
) {
    private val _userProgress: Flow<UserProgress?> = progressDao.getProgress("current_user")
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun getUserProgress(): Flow<UserProgress?> = _userProgress

    suspend fun getLanguage(): String {
        return _userProgress.first()?.preferredLanguage ?: "English"
    }

    /**
     * Updates local progress and triggers an asynchronous cloud sync.
     */
    suspend fun updateUserProgress(update: (UserProgress) -> UserProgress) {
        val current = _userProgress.first() ?: UserProgress()
        val updated = update(current)
        progressDao.saveProgress(updated)
        
        // Trigger Cloud Sync if authenticated
        if (syncManager.isUserSignedIn()) {
            serviceScope.launch {
                syncManager.syncToCloud(updated)
            }
        }
    }

    suspend fun getFullMemorySummary(): String {
        val p = _userProgress.first() ?: return "New user session initialized."
        val recentAssessments = assessmentDao.getAssessmentHistory().first().take(10)
        
        val historyLog = recentAssessments.joinToString("\n") { 
            "- [${it.type}] Topic: ${it.topicId} | Result: ${if (it.isCorrect) "Pass" else "Fail"}" 
        }

        return """
            [LEARNER IDENTITY]: ${p.name}
            [LEVEL]: ${p.level} | [FOCUS]: ${p.focusScore}%
            
            [RECENT ASSESSMENT LOG]:
            ${if (historyLog.isEmpty()) "No prior assessments." else historyLog}
            
            [PROFICIENCY MATRIX]: 
            - English: ${p.englishProficiency}
            - Swahili: ${p.swahiliProficiency}
            - French: ${p.frenchProficiency}
            - Hausa: ${p.hausaProficiency}
            - Yoruba: ${p.yorubaProficiency}
            - Igbo: ${p.igboProficiency}
            - Lingala: ${p.lingalaProficiency}
            - Spanish: ${p.spanishProficiency}
            - Portuguese: ${p.portugueseProficiency}
            - Arabic: ${p.arabicProficiency}
            - Zulu: ${p.zuluProficiency}
            - Chichewa: ${p.chichewaProficiency}
            - AI/Productivity: ${p.aiEngineeringProficiency}/${p.productivityProficiency}
            
            [PEDAGOGICAL CONTEXT]:
            - Preferred Language: ${p.preferredLanguage}
            - Current Module: ${p.currentModule}
            - Weak Areas: ${p.weakAreas}
            - Pace: ${p.learningPace}
        """.trimIndent()
    }

    suspend fun getRecentContext(sessionId: String): String {
        return "Session Context: $sessionId - Continuing previous educational thread."
    }
}
