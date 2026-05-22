package com.gemma.mentorai.data.remote

import android.util.Log
import com.gemma.mentorai.data.model.UserProgress
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseSyncManager @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val userCollection = firestore.collection("users")

    /**
     * Synchronizes local progress to the cloud.
     * Uses the project_id: darchums-one-76c1b from google-services.json
     */
    suspend fun syncToCloud(progress: UserProgress) {
        val user = auth.currentUser ?: return
        try {
            userCollection.document(user.uid)
                .set(progress, SetOptions.merge())
                .await()
            Log.d("FirebaseSync", "Progress successfully synced for ${user.uid}")
        } catch (e: Exception) {
            Log.e("FirebaseSync", "Failed to sync to cloud: ${e.message}")
        }
    }

    /**
     * Fetches the latest progress from the cloud.
     */
    suspend fun fetchFromCloud(): UserProgress? {
        val user = auth.currentUser ?: return null
        return try {
            val snapshot = userCollection.document(user.uid).get().await()
            snapshot.toObject(UserProgress::class.java)
        } catch (e: Exception) {
            Log.e("FirebaseSync", "Failed to fetch from cloud: ${e.message}")
            null
        }
    }

    fun isUserSignedIn(): Boolean = auth.currentUser != null
}
