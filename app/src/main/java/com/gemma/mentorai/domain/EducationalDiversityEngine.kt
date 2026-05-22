package com.gemma.mentorai.domain

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class EducationalDiversityEngine @Inject constructor() {

    private val assessmentTypes = listOf(
        "SITUATIONAL_REASONING",
        "CONVERSATIONAL_SIMULATION",
        "STORYTELLING_APPLICATION",
        "ERROR_ANALYSIS",
        "CONTEXTUAL_TRANSLATION",
        "ROLE_PLAY",
        "CONCEPTUAL_MAPPING",
        "PRACTICAL_SCENARIO"
    )

    private val contexts = listOf(
        "Ordering coffee in a busy urban cafe.",
        "A high-stakes job interview for an AI company.",
        "Explaining a technical concept to a non-technical friend.",
        "Negotiating a project deadline with a colleague.",
        "Asking for directions in a foreign city.",
        "Presenting a summary of a recent book read.",
        "Resolving a misunderstanding during a social gathering.",
        "Writing a professional email to a potential mentor."
    )

    private val pedagogies = listOf(
        "Socratic Questioning (Guide logic through inquiry)",
        "Active Recall (Direct application of concepts)",
        "Scaffolded Learning (Supportive steps toward complexity)",
        "Immersive Simulation (Real-world role-play)",
        "Contrastive Analysis (Compare correct vs incorrect usage)",
        "Spaced Reinforcement (Linking back to previous modules)"
    )

    fun selectDiverseType(usedTypes: List<String>): String {
        val available = assessmentTypes.filter { it !in usedTypes.takeLast(3) }
        return if (available.isNotEmpty()) available.random() else assessmentTypes.random()
    }

    fun getRandomContext(): String = contexts.random()

    fun getRandomPedagogy(): String = pedagogies.random()

    fun getMotivationalVariety(progressName: String): String {
        val options = listOf(
            "Impressive progress, $progressName! Your cognitive focus is sharpening.",
            "I'm seeing a real breakthrough in your reasoning patterns today.",
            "You're navigating these complex concepts with growing confidence.",
            "A masterfully executed session. Your linguistic adaptability is evolving.",
            "Stay focused—you're on the verge of mastering this module."
        )
        return options.random()
    }
}
