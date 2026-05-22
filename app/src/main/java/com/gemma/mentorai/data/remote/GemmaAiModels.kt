package com.gemma.mentorai.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class OllamaRequest(
    val model: String,
    val prompt: String,
    val stream: Boolean = true,
    val system: String? = null,
    val template: String? = null,
    val options: Map<String, Double>? = null
)

@Serializable
data class OllamaResponse(
    val model: String? = null,
    val created_at: String? = null,
    val response: String? = null,
    val done: Boolean = false
)

@Serializable
data class OllamaTagsResponse(
    val models: List<OllamaModel>? = null
)

@Serializable
data class OllamaModel(
    val name: String,
    val model: String? = null,
    val details: OllamaModelDetails? = null
)

@Serializable
data class OllamaModelDetails(
    val format: String? = null,
    val family: String? = null,
    val parameter_size: String? = null,
    val quantization_level: String? = null
)
