package com.gemma.mentorai.data.local

import androidx.room.*
import com.gemma.mentorai.data.model.UserProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE userId = :userId")
    fun getProgress(userId: String = "current_user"): Flow<UserProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: UserProgress)

    @Update
    suspend fun updateProgress(progress: UserProgress)
}
