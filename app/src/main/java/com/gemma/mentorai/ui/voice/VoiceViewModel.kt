package com.gemma.mentorai.ui.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.domain.GemmaCoreEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject

@HiltViewModel
class VoiceViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gemmaEngine: GemmaCoreEngine,
    private val memoryManager: GemmaMemoryManager
) : ViewModel(), TextToSpeech.OnInitListener {

    private val sessionId = "voice_${UUID.randomUUID()}"
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var inferenceJob: Job? = null
    private val pendingUtterances = AtomicInteger(0)

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _transcribedText = MutableStateFlow("")
    val transcribedText: StateFlow<String> = _transcribedText.asStateFlow()

    private val _aiResponse = MutableStateFlow("")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _systemMessage = MutableStateFlow<String?>(null)
    val systemMessage: StateFlow<String?> = _systemMessage.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _isHandsFree = MutableStateFlow(false)
    val isHandsFree: StateFlow<Boolean> = _isHandsFree.asStateFlow()

    private val _permissionRequired = MutableStateFlow(false)
    val permissionRequired: StateFlow<Boolean> = _permissionRequired.asStateFlow()

    private val sentenceBuffer = StringBuilder()

    init {
        tts = TextToSpeech(context, this)
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            setupSpeechRecognizer()
        } else {
            Log.e("VoiceViewModel", "Speech recognition not available on this device")
        }
    }

    private fun setupSpeechRecognizer() {
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    Log.d("VoiceViewModel", "Ready for speech")
                }
                override fun onBeginningOfSpeech() {
                    stopAiSpeaking()
                }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { 
                    _isListening.value = false 
                }
                override fun onError(error: Int) { 
                    Log.e("VoiceViewModel", "Speech recognition error: $error")
                    _isListening.value = false 
                    if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        _permissionRequired.value = true
                    }
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val text = matches[0]
                        _transcribedText.value = text
                        processVoiceInput(text)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        _transcribedText.value = matches[0]
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        } catch (e: Exception) {
            Log.e("VoiceViewModel", "Failed to setup SpeechRecognizer: ${e.message}")
        }
    }

    fun toggleHandsFree() {
        _isHandsFree.value = !_isHandsFree.value
    }

    fun startListening() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            _permissionRequired.value = true
            return
        }

        stopAll()
        
        _isListening.value = true
        _aiResponse.value = ""
        _transcribedText.value = ""
        _systemMessage.value = null
        
        viewModelScope.launch {
            val progress = memoryManager.getUserProgress().first()
            val language = progress?.preferredLanguage ?: "English"
            val locale = getLocaleForLanguage(language)
            
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            }
            
            if (speechRecognizer == null) setupSpeechRecognizer()
            speechRecognizer?.startListening(intent)
        }
    }

    fun resetPermissionRequired() {
        _permissionRequired.value = false
    }

    private fun getLocaleForLanguage(language: String): Locale {
        return when (language.lowercase()) {
            "french" -> Locale.FRENCH
            "spanish" -> Locale("es", "ES")
            "swahili" -> Locale("sw", "KE")
            "yoruba" -> Locale("yo", "NG")
            "igbo" -> Locale("ig", "NG")
            "lingala" -> Locale("ln", "CD")
            "hausa" -> Locale("ha", "NG")
            "portuguese" -> Locale("pt", "BR")
            "arabic" -> Locale("ar", "SA")
            "zulu" -> Locale("zu", "ZA")
            "chichewa" -> Locale("ny", "MW")
            else -> Locale.US
        }
    }

    fun stopListeningAndProcess(text: String) {
        speechRecognizer?.stopListening()
        _isListening.value = false
        if (text.isNotEmpty()) {
            _transcribedText.value = text
            processVoiceInput(text)
        }
    }

    fun stopAiSpeaking() {
        tts?.stop()
        pendingUtterances.set(0)
        _isSpeaking.value = false
        sentenceBuffer.setLength(0)
    }

    fun stopAll() {
        inferenceJob?.cancel()
        speechRecognizer?.stopListening()
        stopAiSpeaking()
        _isListening.value = false
        _isProcessing.value = false
    }

    private fun processVoiceInput(text: String) {
        inferenceJob?.cancel()
        inferenceJob = viewModelScope.launch {
            _isProcessing.value = true
            val fullResponseAccumulator = StringBuilder()
            sentenceBuffer.setLength(0)
            
            val progress = memoryManager.getUserProgress().first()
            val language = progress?.preferredLanguage ?: "English"
            val userLevel = progress?.level ?: 1
            
            val speechRate = when {
                userLevel < 3 -> 0.85f
                userLevel < 7 -> 1.0f
                else -> 1.12f
            }
            
            updateTtsSettings(language, speechRate)

            try {
                gemmaEngine.orchestrate(
                    sessionId = sessionId,
                    userInput = text,
                    mode = GemmaCoreEngine.InteractionMode.VOICE
                ).collect { chunk ->
                    if (chunk.contains("[") && chunk.contains("]")) {
                        _systemMessage.value = chunk.trim().removeSurrounding("[", "]")
                    } else {
                        fullResponseAccumulator.append(chunk)
                        _aiResponse.value = fullResponseAccumulator.toString()
                        
                        sentenceBuffer.append(chunk)
                        processBufferForSpeech()
                    }
                }
                
                if (sentenceBuffer.isNotEmpty()) {
                    speak(sentenceBuffer.toString())
                }
            } catch (e: Exception) {
                Log.e("VoiceViewModel", "Inference error: ${e.message}")
            } finally {
                _isProcessing.value = false
            }
        }
    }

    private fun updateTtsSettings(language: String, rate: Float) {
        val locale = getLocaleForLanguage(language)
        tts?.language = locale
        tts?.setSpeechRate(rate)
    }

    private fun processBufferForSpeech() {
        val content = sentenceBuffer.toString()
        val sentenceEndIndices = mutableListOf<Int>()
        val markers = listOf(".", "!", "?", "\n", ":")
        
        var searchIndex = 0
        while (searchIndex < content.length) {
            val nextMarker = markers.map { content.indexOf(it, searchIndex) }.filter { it != -1 }.minOrNull() ?: -1
            if (nextMarker != -1) {
                val openTag = content.lastIndexOf("<", nextMarker)
                val closeTag = content.lastIndexOf(">", nextMarker)
                
                if (openTag == -1 || closeTag > openTag) {
                    sentenceEndIndices.add(nextMarker)
                    searchIndex = nextMarker + 1
                } else {
                    searchIndex = nextMarker + 1
                }
            } else {
                break
            }
        }

        if (sentenceEndIndices.isNotEmpty()) {
            val lastEndIndex = sentenceEndIndices.last() + 1
            val textToSpeak = content.substring(0, lastEndIndex)
            val remainingText = content.substring(lastEndIndex)
            
            speak(textToSpeak)
            sentenceBuffer.setLength(0)
            sentenceBuffer.append(remainingText)
        }
    }

    private fun speak(text: String) {
        var processedText = text
        
        // --- CODING TUTOR SEMANTIC NARRATION ---
        if (text.contains("<code_intro>")) {
            processedText = processedText.replace("<code_intro>", "Let's examine the code for: ")
        }
        if (text.contains("<code_example>")) {
            processedText = processedText.replace(Regex("<code_example>(.*?)\\|(.*?)</code_example>"), "Observe the $1 implementation. I am rendering the code block now.")
            processedText = processedText.replace("<code_example>", "Behold the code implementation.")
        }
        if (text.contains("<line_breakdown>")) {
            processedText = "Analyzing the logic line by line. " + processedText
        }
        if (text.contains("<expected_output>")) {
            processedText = processedText.replace("<expected_output>", "The resulting output will be: ")
        }
        if (text.contains("<debugging_analysis>")) {
            processedText = "Initiating debugging protocol. " + processedText
        }
        if (text.contains("<coding_challenge>")) {
            processedText = "New coding challenge active. " + processedText
        }
        if (text.contains("<optimization_tip>")) {
            processedText = "Here is an optimization protocol. " + processedText
        }

        // --- LEGACY SEMANTIC NARRATION ---
        if (text.contains("<topic_intro>")) {
            processedText = processedText.replace("<topic_intro>", "Exploring new topic: ")
        }
        
        if (text.contains("<vocab>")) {
            val vocabMatch = Regex("<vocab>(.*?)</vocab>").find(text)
            vocabMatch?.let {
                val parts = it.groupValues[1].split("|").map { s -> s.trim() }
                if (parts.size >= 3) {
                    val vocalVocab = "New vocabulary word: ${parts[0]}. Pronounced ${parts[1]}. It means ${parts[2]}."
                    processedText = processedText.replace(it.value, vocalVocab)
                }
            }
        }

        if (text.contains("<challenge>") || text.contains("<quiz>")) {
            processedText = "Challenge active. " + processedText
        }
        
        if (text.contains("<key_insight>")) {
            processedText = "Crucial insight: " + processedText
        }

        if (text.contains("<example>")) {
            processedText = "For example: " + processedText
        }

        if (text.contains("<reflection>")) {
            processedText = "Consider this: " + processedText
        }

        val cleanText = processedText
            .replace(Regex("<thought>.*?</thought>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<[^>]*>"), "") 
            .replace(Regex("\\[.*?\\]"), "") 
            .replace(Regex("[*#_]"), "")
            .trim()
            
        if (cleanText.isNotEmpty()) {
            _isSpeaking.value = true
            pendingUtterances.incrementAndGet()
            tts?.speak(cleanText, TextToSpeech.QUEUE_ADD, null, "VOICE_SEG_${UUID.randomUUID()}")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setPitch(1.05f) 
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }
                override fun onDone(utteranceId: String?) {
                    if (pendingUtterances.decrementAndGet() <= 0) {
                        viewModelScope.launch {
                            _isSpeaking.value = false
                            if (_isHandsFree.value && !_isListening.value && !_isProcessing.value) {
                                 startListening()
                            }
                        }
                    }
                }
                override fun onError(utteranceId: String?) {
                    if (pendingUtterances.decrementAndGet() <= 0) {
                        _isSpeaking.value = false
                    }
                }
            })
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
        speechRecognizer?.destroy()
        inferenceJob?.cancel()
    }
}
