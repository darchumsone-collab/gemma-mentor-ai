package com.gemma.mentorai.data.remote

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseStorageManager @Inject constructor(
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth
) {
    /**
     * Uploads a document to Firebase Storage for AI analysis.
     * Uses bucket: darchums-one-76c1b.firebasestorage.app
     */
    suspend fun uploadDocument(uri: Uri, fileName: String): String? {
        val userId = auth.currentUser?.uid ?: "anonymous"
        val storageRef = storage.reference.child("users/$userId/documents/$fileName")
        
        return try {
            storageRef.putFile(uri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Log.d("FirebaseStorage", "Document uploaded: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            Log.e("FirebaseStorage", "Upload failed: ${e.message}")
            null
        }
    }
}
