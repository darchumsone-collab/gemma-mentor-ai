package com.gemma.mentorai.ui.components

import com.gemma.mentorai.data.remote.GemmaResponseSanitizer

/**
 * ELITE NEURAL PARSING ENGINE - CODING TUTOR UPGRADE
 */
object NeuralParser {

    private val sanitizer = GemmaResponseSanitizer()

    private val tagsMap = mapOf(
        "<topic_intro>" to "</topic_intro>",
        "<concept_explanation>" to "</concept_explanation>",
        "<key_insight>" to "</key_insight>",
        "<example>" to "</example>",
        "<recommendation>" to "</recommendation>",
        "<reflection>" to "</reflection>",
        "<challenge>" to "</challenge>",
        "<quiz>" to "</quiz>",
        "<adaptive_feedback>" to "</adaptive_feedback>",
        "<scenario>" to "</scenario>",
        "<pronunciation>" to "</pronunciation>",
        "<summary>" to "</summary>",
        "<vocab>" to "</vocab>",
        "<thought>" to "</thought>",
        "<reasoning_analysis>" to "</reasoning_analysis>",
        "<simulation>" to "</simulation>",
        "<growth_path>" to "</growth_path>",
        "<cognitive_state>" to "</cognitive_state>",
        "<mentor_prompt>" to "</mentor_prompt>",
        "<task_item>" to "</task_item>",
        "<learning_focus>" to "</learning_focus>",
        
        // --- CODING TUTOR TAGS ---
        "<code_intro>" to "</code_intro>",
        "<code_example>" to "</code_example>",
        "<syntax_explanation>" to "</syntax_explanation>",
        "<line_breakdown>" to "</line_breakdown>",
        "<expected_output>" to "</expected_output>",
        "<debugging_analysis>" to "</debugging_analysis>",
        "<coding_challenge>" to "</coding_challenge>",
        "<optimization_tip>" to "</optimization_tip>"
    )

    fun parse(rawContent: String, isStreaming: Boolean = false): NeuralResponse {
        val sanitized = sanitizer.sanitize(rawContent)
        val sections = mutableListOf<NeuralSection>()
        var remaining = sanitized

        while (remaining.isNotEmpty()) {
            val nextTagEntry = tagsMap.keys
                .map { it to remaining.indexOf(it) }
                .filter { it.second != -1 }
                .minByOrNull { it.second }

            if (nextTagEntry == null) {
                val finalClean = remaining.replace(Regex("<[^>]*>"), "")
                if (finalClean.isNotEmpty()) {
                    processTextSection(finalClean, sections)
                }
                break
            }

            val (tag, tagIndex) = nextTagEntry

            if (tagIndex > 0) {
                val textBefore = remaining.substring(0, tagIndex)
                val cleanedTextBefore = textBefore.replace(Regex("<[^>]*>?"), "")
                if (cleanedTextBefore.isNotEmpty()) {
                    processTextSection(cleanedTextBefore, sections)
                }
            }

            remaining = remaining.substring(tagIndex)
            val closingTag = tagsMap[tag]!!
            val endIndex = remaining.indexOf(closingTag)

            if (endIndex != -1) {
                val tagContent = remaining.substring(tag.length, endIndex)
                sections.add(createSectionFromTag(tag, tagContent))
                remaining = remaining.substring(endIndex + closingTag.length)
            } else {
                if (isStreaming) {
                    val partialContent = remaining.substring(tag.length)
                    val nestedTagIndex = tagsMap.keys.filter { it != tag }.map { partialContent.indexOf(it) }.filter { it != -1 }.minOrNull()
                    
                    val contentToUse = if (nestedTagIndex != null) {
                        partialContent.substring(0, nestedTagIndex)
                    } else {
                        partialContent
                    }
                    
                    if (contentToUse.isNotEmpty()) {
                        sections.add(createSectionFromTag(tag, contentToUse))
                    }
                    
                    if (nestedTagIndex != null) {
                        remaining = partialContent.substring(nestedTagIndex)
                    } else {
                        remaining = ""
                    }
                } else {
                    val cleaned = remaining.replace(tag, "").replace(Regex("<[^>]*>"), "")
                    if (cleaned.isNotEmpty()) {
                        processTextSection(cleaned, sections)
                    }
                    remaining = ""
                }
            }
        }
        return NeuralResponse(sections = sections, isStreaming = isStreaming, rawContent = sanitized)
    }

    private fun processTextSection(content: String, sections: MutableList<NeuralSection>) {
        if (content.contains("|")) {
            val parts = content.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.size > 1) {
                sections.add(NeuralSection.ChoiceChips(parts))
                return
            }
        }
        sections.add(NeuralSection.RawText(content))
    }

    private fun createSectionFromTag(tag: String, content: String): NeuralSection {
        val parts = content.split("|").map { it.trim() }
        return when (tag) {
            "<topic_intro>" -> NeuralSection.TopicIntro(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "")
            "<concept_explanation>", "<learning_focus>" -> NeuralSection.ConceptExplanation(content)
            "<key_insight>" -> NeuralSection.KeyInsight(content)
            "<example>" -> NeuralSection.Example(content)
            "<recommendation>" -> NeuralSection.Recommendation(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "")
            "<reflection>", "<mentor_prompt>" -> NeuralSection.Reflection(content)
            "<challenge>", "<quiz>" -> {
                val question = parts.getOrNull(0) ?: ""
                val options = if (parts.size > 1) {
                    val lastPart = parts.last()
                    if (lastPart.toIntOrNull() != null) parts.subList(1, parts.size - 1) else parts.subList(1, parts.size)
                } else emptyList()
                val correctIndex = parts.last().toIntOrNull()
                if (tag == "<quiz>") NeuralSection.Quiz(question, options, correctIndex)
                else NeuralSection.Challenge(question, options, correctIndex)
            }
            "<adaptive_feedback>" -> NeuralSection.AdaptiveFeedback(content)
            "<scenario>", "<simulation>" -> NeuralSection.Scenario(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: content)
            "<summary>" -> NeuralSection.Summary(content)
            "<vocab>" -> NeuralSection.Vocab(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(2) ?: "")
            "<thought>", "<reasoning_analysis>" -> NeuralSection.Thought(content)
            "<growth_path>" -> NeuralSection.GrowthPath(parts)
            "<cognitive_state>" -> NeuralSection.CognitiveAnalysis(content)
            "<task_item>" -> NeuralSection.TaskItem(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(2) ?: "")
            
            // --- CODING TUTOR MAPPINGS ---
            "<code_intro>" -> NeuralSection.CodeIntro(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "")
            "<code_example>" -> NeuralSection.CodeExample(parts.getOrNull(0) ?: "python", parts.getOrNull(1) ?: "", parts.getOrNull(2))
            "<syntax_explanation>" -> NeuralSection.SyntaxExplanation(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "")
            "<line_breakdown>" -> {
                val lines = content.split("||").mapNotNull { line ->
                    val pair = line.split("|")
                    if (pair.size >= 2) Pair(pair[0].trim(), pair[1].trim()) else null
                }
                NeuralSection.LineBreakdown(lines)
            }
            "<expected_output>" -> NeuralSection.ExpectedOutput(content)
            "<debugging_analysis>" -> NeuralSection.DebuggingAnalysis(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(2) ?: "")
            "<coding_challenge>" -> NeuralSection.CodingChallenge(parts.getOrNull(0) ?: "", parts.getOrNull(1), parts.getOrNull(2))
            "<optimization_tip>" -> NeuralSection.OptimizationTip(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "")
            
            else -> NeuralSection.RawText(content)
        }
    }
}
