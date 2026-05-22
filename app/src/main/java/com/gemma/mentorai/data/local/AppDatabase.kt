package com.gemma.mentorai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gemma.mentorai.data.model.AssessmentRecord
import com.gemma.mentorai.data.model.ChatMessage
import com.gemma.mentorai.data.model.UserProgress

@Database(
    entities = [
        ChatMessage::class, 
        UserProgress::class, 
        AssessmentRecord::class,
        VaultItem::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(VaultTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun progressDao(): ProgressDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun vaultDao(): VaultDao
}
