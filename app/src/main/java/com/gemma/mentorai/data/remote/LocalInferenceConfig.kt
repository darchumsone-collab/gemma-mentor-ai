package com.gemma.mentorai.data.remote

/**
 * CENTRALIZED INFERENCE CONFIGURATION
 * Responsibilities:
 * - Centralized endpoint management
 * - Runtime IP configuration
 * - Safe environment abstraction
 */
object LocalInferenceConfig {
    // The real network IP of the Windows host running Ollama
    const val OLLAMA_HOST_IP = "192.168.8.253"
    const val OLLAMA_PORT = "11434"
    const val OLLAMA_ENDPOINT = "http://$OLLAMA_HOST_IP:$OLLAMA_PORT"
    
    // Fallback constants
    const val EMULATOR_HOST_IP = "10.0.2.2"
}
