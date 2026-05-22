package com.gemma.mentorai.data.remote

import android.content.Context
import android.util.Log
import androidx.work.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaModelManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val modelDir: File = File(context.filesDir, "models")
    
    private val _isGemma2BReady = MutableStateFlow(false)
    val isGemma2BReady: StateFlow<Boolean> = _isGemma2BReady.asStateFlow()

    init {
        if (!modelDir.exists()) modelDir.mkdirs()
        checkModelAvailability()
    }

    fun checkModelAvailability() {
        val modelFile = File(modelDir, "gemma2b.bin")
        _isGemma2BReady.value = modelFile.exists() && modelFile.length() > 0
    }

    fun downloadGemma2B() {
        val workRequest = OneTimeWorkRequestBuilder<ModelDownloadWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.UNMETERED)
                    .setRequiresStorageNotLow(true)
                    .build()
            )
            .setInputData(workDataOf("model_name" to "gemma2b"))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "download_gemma2b",
            ExistingWorkPolicy.KEEP,
            workRequest
        )
    }

    fun getModelPath(name: String): String? {
        val file = File(modelDir, "$name.bin")
        return if (file.exists()) file.absolutePath else null
    }
}

class ModelDownloadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val modelName = inputData.getString("model_name") ?: return Result.failure()
        val modelDir = File(applicationContext.filesDir, "models")
        if (!modelDir.exists()) modelDir.mkdirs()
        val destinationFile = File(modelDir, "$modelName.bin")

        Log.d("ModelDownload", "Starting download for $modelName")
        
        // Mocking download progress
        for (i in 0..100 step 10) {
            setProgress(workDataOf("progress" to i))
            kotlinx.coroutines.delay(1000)
        }

        return Result.success()
    }
}
