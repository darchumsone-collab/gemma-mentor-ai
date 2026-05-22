package com.gemma.mentorai.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.ui.theme.TextWhite
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

/**
 * THE UNIFIED NEURAL RENDERING ENGINE
 * This is the exclusive gateway for all AI content rendering.
 */
@Composable
fun NeuralIntelligenceFeed(
    content: String,
    isStreaming: Boolean,
    modifier: Modifier = Modifier
) {
    val response = remember(content, isStreaming) {
        NeuralParser.parse(content, isStreaming)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        response.sections.forEachIndexed { index, section ->
            RenderSection(section, index, response.sections.size)
        }
        
        if (isStreaming) {
            NeuralStreamingCursor()
        }
    }
}

@Composable
private fun RenderSection(section: NeuralSection, index: Int, total: Int) {
    when (section) {
        is NeuralSection.TopicIntro -> {
            Column {
                EliteLessonHeader(title = section.title, currentStep = index + 1, totalSteps = total)
                EliteMotivationCard(content = section.subtitle)
            }
        }
        
        is NeuralSection.ConceptExplanation -> EliteConceptDeepDive(section.markdown)
        is NeuralSection.KeyInsight -> EliteKeyInsightCallout(section.content)
        is NeuralSection.ChoiceChips -> EliteChoiceChips(options = section.options) { }
        is NeuralSection.Example -> NeuralInsightCard("EXAMPLE", section.content)
        is NeuralSection.Recommendation -> NeuralRecommendationCard(section.title, section.rationale)
        is NeuralSection.Reflection -> NeuralReflectionPanel(section.question)
        
        is NeuralSection.Challenge -> NeuralChallengeCard(section.question, section.options) {}
        is NeuralSection.Quiz -> NeuralChallengeCard(section.question, section.options) {}
        
        is NeuralSection.AdaptiveFeedback -> NeuralFeedbackModule(section.feedback)
        is NeuralSection.Scenario -> NeuralSimulationPanel(section.scenario, section.context)
        is NeuralSection.Pronunciation -> NeuralPronunciationModule(section.word, section.meaning)
        is NeuralSection.Vocab -> NeuralVocabCard(section.word, section.phonetic, section.meaning)
        is NeuralSection.Thought -> NeuralReasoningPanel(section.thought)
        
        is NeuralSection.GrowthPath -> NeuralGrowthPathModule(section.steps)
        is NeuralSection.CognitiveAnalysis -> NeuralFeedbackModule(section.feedback)
        is NeuralSection.MentorPrompt -> NeuralReflectionPanel(section.question)
        is NeuralSection.TaskItem -> NeuralTaskItemBlock(section.time, section.taskName, section.load)
        
        // --- CODING TUTOR RENDERING ---
        is NeuralSection.CodeIntro -> NeuralCodeIntro(section.title, section.description)
        is NeuralSection.CodeExample -> NeuralCodeExample(section.language, section.code, section.title)
        is NeuralSection.SyntaxExplanation -> NeuralInsightCard("SYNTAX", section.explanation) // Reusing card for syntax
        is NeuralSection.LineBreakdown -> NeuralLineBreakdown(section.lines)
        is NeuralSection.ExpectedOutput -> NeuralExpectedOutput(section.output)
        is NeuralSection.DebuggingAnalysis -> NeuralDebuggingAnalysis(section.bug, section.fix, section.reasoning)
        is NeuralSection.CodingChallenge -> NeuralCodingChallenge(section.task, section.starterCode, section.hint)
        is NeuralSection.OptimizationTip -> NeuralOptimizationTip(section.target, section.improvedCode)
        
        is NeuralSection.RawText -> {
            if (section.content.isNotBlank()) {
                NeuralAdaptivePanel {
                    MarkdownText(section.content, alpha = 0.9f)
                }
            }
        }
        is NeuralSection.Summary -> NeuralSummaryModule(section.content)
    }
}

@Composable
private fun MarkdownText(content: String, alpha: Float = 1f) {
    Markdown(
        content = content,
        colors = markdownColor(text = TextWhite.copy(alpha = alpha)),
        typography = markdownTypography(
            paragraph = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 32.sp,
                letterSpacing = 0.4.sp
            )
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
