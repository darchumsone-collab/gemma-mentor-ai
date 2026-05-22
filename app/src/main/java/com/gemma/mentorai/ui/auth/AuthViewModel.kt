package com.gemma.mentorai.ui.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.data.remote.FirebaseSyncManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val syncManager: FirebaseSyncManager,
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    /**
     * Authenticates the user with Firebase.
     * Ensures local database consistency by always using "current_user" ID locally.
     */
    fun authenticate(email: String, pass: String, isLogin: Boolean, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                // 1. Firebase Auth
                val authResult = if (isLogin) {
                    auth.signInWithEmailAndPassword(email.trim(), pass.trim()).await()
                } else {
                    auth.createUserWithEmailAndPassword(email.trim(), pass.trim()).await()
                }
                
                val user = authResult.user
                if (user == null) {
                    onResult(false, "Authentication succeeded but session is null.")
                    return@launch
                }

                // 2. Profile Syncing & Normalization
                try {
                    val cloudProgress = syncManager.fetchFromCloud()
                    if (cloudProgress != null) {
                        // Restore cloud data into the local "current_user" slot
                        memoryManager.updateUserProgress { 
                            cloudProgress.copy(userId = "current_user") 
                        }
                    } else {
                        // New cloud user: Sync existing local onboarding data to cloud
                        val currentLocal = memoryManager.getUserProgress().first() ?: UserProgress()
                        val updatedLocal = currentLocal.copy(
                            userId = "current_user",
                            name = if (currentLocal.name == "Learner") email.substringBefore("@") else currentLocal.name
                        )
                        memoryManager.updateUserProgress { updatedLocal }
                        syncManager.syncToCloud(updatedLocal)
                    }
                } catch (syncError: Exception) {
                    Log.e("AuthViewModel", "Sync warning (non-fatal): ${syncError.message}")
                    // Don't block the user if cloud sync fails (e.g. offline)
                }
                
                onResult(true, null)
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Auth Critical Failure: ${e.message}")
                onResult(false, e.localizedMessage ?: "Authentication failed. Please check your connection.")
            }
        }
    }

    fun isUserSignedIn(): Boolean = auth.currentUser != null

    fun logout() {
        auth.signOut()
    }
}
