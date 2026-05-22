package com.gemma.mentorai.domain

import android.graphics.Bitmap
import com.gemma.mentorai.data.memory.GemmaMemoryManager
import com.gemma.mentorai.data.model.UserProgress
import com.gemma.mentorai.data.remote.AiService
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaCoreEngine @Inject constructor(
    private val aiService: AiService,
    private val memoryManager: GemmaMemoryManager,
    private val personalitySystem: UnifiedGemmaPersonalitySystem,
    private val englishTutor: GemmaEnglishMasteryTutor,
    private val codingTutor: AdaptiveCodingTutorEngine,
    private val adaptiveLearning: AdaptiveLearningEngine,
    private val contextManager: LearningContextManager
) {
    fun orchestrate(
        sessionId: String,
        userInput: String,
        image: Bitmap? = null,
        mode: InteractionMode = InteractionMode.GENERAL
    ): Flow<String> = flow {
        val fullResponse = StringBuilder()
        try {
            val progress = memoryManager.getUserProgress().first() ?: UserProgress()
            val personalityCore = personalitySystem.getPersonalityCore(progress)
            
            contextManager.setInteractionMode(mode)

            val isProgrammingTopic = codingTutor.classifyProgrammingIntent(userInput)
            val codingInstructions = if (isProgrammingTopic) codingTutor.getCodingTutorInstructions(progress) else ""

            val moduleSpecificInstructions = when(mode) {
                InteractionMode.ENGLISH_MASTERY -> englishTutor.getTutorInstructions(progress)
                InteractionMode.DOCUMENT_ANALYSIS -> """
                    [MISSION: DOC INTEL] 
                    Analyze the provided data/image with extreme precision. 
                    Extract concepts, generate summaries, and identify learning gaps.
                    Use <summary>, <key_insight>, and <task_item> tags.
                """.trimIndent()
                InteractionMode.CAREER -> "[MISSION: CAREER ARCHITECT] Provide strategic career guidance, resume analysis, and industry-specific skill roadmaps."
                InteractionMode.VOICE -> "[MISSION: VOCAL SYNC] Provide concise, spoken-optimized instruction. Ensure phonetic clarity."
                InteractionMode.TUTORING -> """
                    [MISSION: ADAPTIVE ASSESSMENT]
                    Generate high-quality educational challenges using the <quiz> tag.
                    Ensure questions are relevant to the user's current module: ${progress.currentModule}.
                """.trimIndent()
                else -> ""
            }

            val systemInstructions = """
                $personalityCore
                
                [IDENTITY]: You are GEMMA MENTOR, the primary native adaptive cognitive intelligence.
                [MISSION]: Generate modular SEMANTIC TEACHING OBJECTS.
                
                $moduleSpecificInstructions
                $codingInstructions

                [MANDATORY SEMANTIC SCHEMA]:
                Every instructional block MUST be wrapped in its corresponding semantic tag. 
                NEVER output raw markdown or text outside of these tags if you are providing structured insights.

                <topic_intro>Title | Subtitle</topic_intro>
                <concept_explanation>Detailed explanation</concept_explanation>
                <key_insight>Critical realization</key_insight>
                <example>Real-world application</example>
                <reflection>Probing question for the learner</reflection>
                <challenge>Question | Option 1 | Option 2 | Option 3 | Option 4 | CorrectIndex(0-3)</challenge>
                <quiz>Advanced Question | Option A | Option B | Option C | Option D | CorrectIndex(0-3)</quiz>
                <task_item>Time | Task Name | Cognitive Load</task_item>
                <adaptive_feedback>Analysis of learner performance</adaptive_feedback>
                <vocab>Term | Phonetic | Meaning</vocab>
                <thought>Your internal reasoning process (Internal Only)</thought>
                <summary>Session recap</summary>

                [CODING TUTOR SCHEMA]:
                When teaching code, use these specific tags:
                <code_intro>Title | Description</code_intro>
                <code_example>language | code | Optional Title</code_example>
                <syntax_explanation>snippet | explanation</syntax_explanation>
                <line_breakdown>Line code | Explanation || Line code | Explanation</line_breakdown>
                <expected_output>The exact text output of the code</expected_output>
                <debugging_analysis>Common Bug | Fix | Why it happened</debugging_analysis>
                <coding_challenge>Task | Optional Starter Code | Hint</coding_challenge>
                <optimization_tip>What to optimize | Improved Code</optimization_tip>

                [CRITICAL RENDERING RULES]:
                1. PRESERVE SPACES: Use standard human spacing. Never join words.
                2. NO RAW LOGS: Never output system-level messages like "Switching providers".
                3. TAG INTEGRITY: Always close your tags properly.
                4. HYBRID FLOW: Use <thought> blocks between semantic shifts to maintain "Neural Pacing".
                5. MULTILINGUAL: Respond in the user's preferred language (${progress.preferredLanguage}) unless the module is English Mastery.
            """.trimIndent()

            val contextualPayload = contextManager.getContextualPayload()

            val finalPrompt = """
                $contextualPayload
                [LEARNER INPUT]: "$userInput"
                [COGNITIVE RANK]: ${progress.level}
                [SESSION MODE]: $mode
                
                Evolve the session using the Mandatory Semantic Schema. Ensure premium formatting.
            """.trimIndent()

            aiService.generateResponse(
                prompt = finalPrompt,
                systemInstruction = systemInstructions,
                image = image,
                isHeavyTask = mode == InteractionMode.DOCUMENT_ANALYSIS || mode == InteractionMode.CAREER
            ).onEach { chunk -> 
                fullResponse.append(chunk) 
            }.collect { emit(it) }

            // Post-Inference: Update the learning context with the interaction
            if (mode != InteractionMode.TUTORING) {
                val sessionUpdate = "User: $userInput\nGemma: ${fullResponse.toString().take(500)}..."
                contextManager.updateSessionContext(sessionUpdate)
            }

        } catch (e: Exception) {
            emit("<adaptive_feedback>Neural Link Stabilizing. Continuing session evolution...</adaptive_feedback>")
        }
    }

    enum class InteractionMode {
        GENERAL, TUTORING, PRODUCTIVITY, DOCUMENT_ANALYSIS, VOICE, ENGLISH_MASTERY, CAREER
    }
}
