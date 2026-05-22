package com.gemma.mentorai.data.remote

import android.os.Build
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaNetworkConfig @Inject constructor() {
    
    private var customIp: String? = null

    val isEmulator: Boolean by lazy {
        Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.startsWith("unknown") ||
        Build.MODEL.contains("google_sdk") ||
        Build.MODEL.contains("Emulator") ||
        Build.MODEL.contains("Android SDK built for x86") ||
        Build.MANUFACTURER.contains("Genymotion") ||
        (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
        "google_sdk" == Build.PRODUCT
    }

    fun getBaseUrl(): String {
        return when {
            customIp != null -> "http://$customIp:${LocalInferenceConfig.OLLAMA_PORT}"
            isEmulator -> "http://${LocalInferenceConfig.EMULATOR_HOST_IP}:${LocalInferenceConfig.OLLAMA_PORT}"
            else -> LocalInferenceConfig.OLLAMA_ENDPOINT
        }
    }

    fun setCustomIp(ip: String) {
        customIp = ip
    }

    fun getGenerateEndpoint() = "${getBaseUrl()}/api/generate"
    fun getTagsEndpoint() = "${getBaseUrl()}/api/tags"
    fun getVersionEndpoint() = "${getBaseUrl()}/api/version"
}
