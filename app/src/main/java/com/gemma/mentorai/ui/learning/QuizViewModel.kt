package com.gemma.mentorai.ui.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.QuizQuestion
import com.gemma.mentorai.domain.AdaptiveAssessmentEngine
import com.gemma.mentorai.domain.GemmaCoreEngine
import com.gemma.mentorai.ui.components.NeuralParser
import com.gemma.mentorai.ui.components.NeuralSection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val gemmaEngine: GemmaCoreEngine,
    private val assessmentEngine: AdaptiveAssessmentEngine,
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    private val _questions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val questions: StateFlow<List<QuizQuestion>> = _questions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentTopicId = "general_ai"
    private var startTime: Long = 0

    init {
        generateDynamicQuiz()
    }

    fun generateDynamicQuiz() {
        viewModelScope.launch {
            _isLoading.value = true
            val progress = memoryManager.getUserProgress().first() ?: com.gemma.mentorai.data.model.UserProgress()
            currentTopicId = progress.currentModule
            
            // Get adaptive directives from the engine
            val directive = assessmentEngine.getAssessmentDirective(progress, currentTopicId)
            
            val prompt = """
                $directive
                
                [TASK]: Generate exactly 3 high-quality educational challenges using the <quiz> tag.
                Format: <quiz>Question | Option 1 | Option 2 | Option 3 | Option 4 | CorrectIndex(0-3)</quiz>
            """.trimIndent()

            val responseBuilder = StringBuilder()
            gemmaEngine.orchestrate(
                sessionId = "quiz_${UUID.randomUUID()}",
                userInput = prompt,
                mode = GemmaCoreEngine.InteractionMode.TUTORING
            ).collect { chunk ->
                responseBuilder.append(chunk)
            }
            
            val parsed = parseQuestionsFromNeuralSchema(responseBuilder.toString())
            _questions.value = parsed
            _isLoading.value = false
            startTime = System.currentTimeMillis()
        }
    }

    private fun parseQuestionsFromNeuralSchema(response: String): List<QuizQuestion> {
        val parsedResponse = NeuralParser.parse(response)
        return parsedResponse.sections
            .filterIsInstance<NeuralSection.Quiz>()
            .map { section ->
                QuizQuestion(
                    text = section.question,
                    options = section.options,
                    correctIndex = section.correctIndex ?: 0
                )
            }.ifEmpty { getFallbackQuestions() }
    }

    private fun getFallbackQuestions() = listOf(
        QuizQuestion("What is the primary role of a reasoning engine in our architecture?", listOf("Data Storage", "Logic processing", "UI Rendering", "Network Routing"), 1),
        QuizQuestion("Why does the AI Tutor maintain a persistent identity?", listOf("To save battery", "To ensure learning continuity", "To reduce API costs", "To look better"), 1)
    )

    fun onQuizComplete(score: Int, total: Int) {
        val duration = System.currentTimeMillis() - startTime
        val userScorePercentage = if (total > 0) (score.toFloat() / total * 100).toInt() else 0
        
        viewModelScope.launch {
            val progress = memoryManager.getUserProgress().first()
            val language = progress?.preferredLanguage ?: "English"

            // Log results to the persistent memory system
            _questions.value.forEachIndexed { index, q ->
                assessmentEngine.logAssessmentResult(
                    topicId = currentTopicId,
                    questionId = q.text.hashCode().toString(),
                    question = q.text,
                    type = "MULTIPLE_CHOICE",
                    difficulty = progress?.level ?: 1,
                    score = if (index < score) 100 else 0,
                    isCorrect = index < score, 
                    language = language
                )
            }

            // Update user progression and XP
            val xpGained = (userScorePercentage * 5).coerceAtLeast(50)
            memoryManager.updateUserProgress { current ->
                val newXp = current.experiencePoints + xpGained
                current.copy(
                    experiencePoints = newXp,
                    level = (newXp / 1000) + 1,
                    focusScore = (current.focusScore + (if (userScorePercentage > 70) 5 else -2)).coerceIn(0, 100),
                    completedLessons = current.completedLessons + 1
                )
            }
        }
    }
}
