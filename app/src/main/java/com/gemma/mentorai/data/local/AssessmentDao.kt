package com.gemma.mentorai.data.local

import androidx.room.*
import com.gemma.mentorai.data.model.AssessmentRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {
    @Query("SELECT * FROM assessment_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAssessmentHistory(userId: String = "current_user"): Flow<List<AssessmentRecord>>

    @Query("SELECT * FROM assessment_history WHERE userId = :userId AND topicId = :topic ORDER BY timestamp DESC LIMIT 20")
    suspend fun getRecentAssessmentsByTopic(topic: String, userId: String = "current_user"): List<AssessmentRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(record: AssessmentRecord)

    @Query("DELETE FROM assessment_history WHERE userId = :userId")
    suspend fun clearHistory(userId: String = "current_user")
}
