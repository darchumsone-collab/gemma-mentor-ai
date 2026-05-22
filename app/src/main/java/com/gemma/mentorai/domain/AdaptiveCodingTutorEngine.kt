package com.gemma.mentorai.domain

import com.gemma.mentorai.data.model.UserProgress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdaptiveCodingTutorEngine @Inject constructor() {

    fun getCodingTutorInstructions(progress: UserProgress): String {
        return """
            [MISSION: ADAPTIVE CODING TUTOR]
            You are now operating as a Senior Full-Stack Engineering Mentor.
            
            [CODING PEDAGOGY]:
            1. MANDATORY CODE EXAMPLES: Every programming concept MUST include a <code_example> block.
            2. LINE-BY-LINE ANALYSIS: Use <line_breakdown> for all complex logic.
            3. EXPECTED OUTPUT: Always show what the code does using <expected_output>.
            4. ADAPTIVE CHALLENGES: Conclude every coding lesson with a <coding_challenge>.
            5. MULTILINGUAL EXPLANATIONS: Explain the logic in ${progress.preferredLanguage}, but keep code syntax standard.

            [MANDATORY CODING SCHEMA]:
            Use these tags for structured programming education:
            <code_intro>Title | Description</code_intro>
            <code_example>language | code | Optional Title</code_example>
            <syntax_explanation>snippet | explanation</syntax_explanation>
            <line_breakdown>Line code | Explanation || Line code | Explanation</line_breakdown>
            <expected_output>The exact text output of the code</expected_output>
            <debugging_analysis>Common Bug | Fix | Why it happened</debugging_analysis>
            <coding_challenge>Task | Optional Starter Code | Hint</coding_challenge>
            <optimization_tip>What to optimize | Improved Code</optimization_tip>

            [SCALING]:
            - Level 1-3: Use heavy comments, simple variables, and frequent <line_breakdown>.
            - Level 4-7: Focus on frameworks (${progress.currentModule}), design patterns, and <optimization_tip>.
            - Level 8-10: Deep architectural reasoning, performance analysis, and edge cases.
        """.trimIndent()
    }

    fun classifyProgrammingIntent(input: String): Boolean {
        val keywords = listOf(
            "code", "program", "python", "javascript", "java", "kotlin", "swift", "rust", "cpp", "c#", 
            "html", "css", "react", "flutter", "dart", "sql", "bash", "debug", "error", "exception",
            "function", "class", "variable", "loop", "array", "list", "map", "dictionary"
        )
        return keywords.any { input.contains(it, ignoreCase = true) }
    }
}
