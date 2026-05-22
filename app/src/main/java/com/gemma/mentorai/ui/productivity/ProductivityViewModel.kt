package com.gemma.mentorai.ui.productivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.ProductivityTask
import com.gemma.mentorai.domain.GemmaCoreEngine
import com.gemma.mentorai.ui.components.NeuralParser
import com.gemma.mentorai.ui.components.NeuralSection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ProductivityViewModel @Inject constructor(
    private val gemmaEngine: GemmaCoreEngine,
    private val memoryManager: GemmaMemoryManager
) : ViewModel() {

    private val sessionId = "productivity_${UUID.randomUUID()}"

    private val _focusScore = MutableStateFlow(85)
    val focusScore: StateFlow<Int> = _focusScore.asStateFlow()

    private val _aiInsight = MutableStateFlow("")
    val aiInsight: StateFlow<String> = _aiInsight.asStateFlow()

    private val _tasks = MutableStateFlow<List<ProductivityTask>>(emptyList())
    val tasks: StateFlow<List<ProductivityTask>> = _tasks.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    init {
        observeProgress()
        refreshProductivityPlan()
    }

    private fun observeProgress() {
        memoryManager.getUserProgress()
            .onEach { progress ->
                progress?.let {
                    _focusScore.value = it.focusScore
                }
            }
            .launchIn(viewModelScope)
    }

    fun refreshProductivityPlan() {
        viewModelScope.launch {
            _isGenerating.value = true
            _aiInsight.value = ""
            
            val prompt = """
                Generate a strategic neural productivity schedule for today. 
                Use the <task_item>Time | Task Name | Cognitive Load</task_item> tag for each scheduled block.
                Include a <topic_intro> to set the focus and a <key_insight> for peak performance.
            """.trimIndent()

            val responseBuilder = StringBuilder()
            gemmaEngine.orchestrate(
                sessionId = sessionId,
                userInput = prompt,
                mode = GemmaCoreEngine.InteractionMode.PRODUCTIVITY
            ).collect { chunk ->
                responseBuilder.append(chunk)
                _aiInsight.value = responseBuilder.toString()
                
                // Real-time extraction of tasks for the interactive list
                syncTasksFromResponse(responseBuilder.toString())
            }
            
            _isGenerating.value = false
        }
    }

    private fun syncTasksFromResponse(response: String) {
        // Use the centralized NeuralParser to ensure consistency with UI rendering
        val neuralResponse = NeuralParser.parse(response, isStreaming = true)
        val taskSections = neuralResponse.sections.filterIsInstance<NeuralSection.TaskItem>()
        
        if (taskSections.isNotEmpty()) {
            val newTasks = taskSections.map { section ->
                ProductivityTask(
                    time = section.time,
                    title = section.taskName,
                    completed = false,
                    tag = section.load
                )
            }
            // Preserve completion status if titles match
            val currentTasks = _tasks.value
            _tasks.value = newTasks.map { newTask ->
                val existing = currentTasks.find { it.title == newTask.title }
                if (existing != null) newTask.copy(completed = existing.completed) else newTask
            }
        }
    }

    fun toggleTask(title: String) {
        _tasks.value = _tasks.value.map {
            if (it.title == title) it.copy(completed = !it.completed) else it
        }
        updateFocusScore()
    }

    private fun updateFocusScore() {
        val completedCount = _tasks.value.count { it.completed }
        val total = _tasks.value.size.coerceAtLeast(1)
        val progressPercent = (completedCount.toFloat() / total * 20).toInt()
        val newScore = (80 + progressPercent).coerceAtMost(100)
        
        viewModelScope.launch {
            memoryManager.updateUserProgress { it.copy(focusScore = newScore) }
        }
    }
}
