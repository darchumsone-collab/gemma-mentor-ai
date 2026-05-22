package com.gemma.mentorai.ui.components

import androidx.compose.runtime.Immutable

/**
 * PRODUCTION-READY NEURAL DATA MODELS
 * Unified across the entire OS rendering pipeline.
 */
@Immutable
data class NeuralResponse(
    val sections: List<NeuralSection> = emptyList(),
    val isStreaming: Boolean = false,
    val rawContent: String = ""
)

@Immutable
sealed class NeuralSection {
    data class TopicIntro(val title: String, val subtitle: String) : NeuralSection()
    data class ConceptExplanation(val markdown: String) : NeuralSection()
    data class KeyInsight(val content: String) : NeuralSection()
    data class Example(val content: String) : NeuralSection()
    data class Recommendation(val title: String, val rationale: String) : NeuralSection()
    data class Reflection(val question: String) : NeuralSection()
    data class Challenge(
        val question: String, 
        val options: List<String>, 
        val correctIndex: Int? = null
    ) : NeuralSection()
    data class Quiz(
        val question: String, 
        val options: List<String>, 
        val correctIndex: Int? = null
    ) : NeuralSection()
    data class AdaptiveFeedback(val feedback: String) : NeuralSection()
    data class Scenario(val scenario: String, val context: String) : NeuralSection()
    data class Pronunciation(val word: String, val meaning: String) : NeuralSection()
    data class Vocab(val word: String, val phonetic: String, val meaning: String) : NeuralSection()
    data class Summary(val content: String) : NeuralSection()
    data class GrowthPath(val steps: List<String>) : NeuralSection()
    data class CognitiveAnalysis(val feedback: String) : NeuralSection()
    data class Thought(val thought: String) : NeuralSection()
    data class MentorPrompt(val question: String) : NeuralSection()
    data class TaskItem(val time: String, val taskName: String, val load: String) : NeuralSection()
    data class ChoiceChips(val options: List<String>) : NeuralSection()
    data class RawText(val content: String) : NeuralSection()

    // --- ADAPTIVE CODING SECTIONS ---
    data class CodeIntro(val title: String, val description: String) : NeuralSection()
    data class CodeExample(val language: String, val code: String, val title: String? = null) : NeuralSection()
    data class SyntaxExplanation(val code: String, val explanation: String) : NeuralSection()
    data class LineBreakdown(val lines: List<Pair<String, String>>) : NeuralSection()
    data class ExpectedOutput(val output: String) : NeuralSection()
    data class DebuggingAnalysis(val bug: String, val fix: String, val reasoning: String) : NeuralSection()
    data class CodingChallenge(val task: String, val starterCode: String?, val hint: String?) : NeuralSection()
    data class OptimizationTip(val target: String, val improvedCode: String) : NeuralSection()
}
