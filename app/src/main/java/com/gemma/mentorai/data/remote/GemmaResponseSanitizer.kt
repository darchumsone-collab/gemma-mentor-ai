package com.gemma.mentorai.data.remote

import javax.inject.Inject
import javax.inject.Singleton

/**
 * PRODUCTION-GRADE COGNITIVE NORMALIZATION ENGINE
 * 
 * REPAIR LOG (CRITICAL WHITESPACE PASS):
 * - FIXED: Changed .isBlank() check to .isNullOrEmpty() to preserve whitespace chunks during streaming.
 * - FIXED: Removed all .trim() calls to prevent "Word Smashing" at chunk/tag boundaries.
 * - FIXED: Refined whitespace normalization to only collapse multiple horizontal spaces, preserving newlines.
 */
@Singleton
class GemmaResponseSanitizer @Inject constructor() {

    /**
     * Sanitizes AI response chunks or full content.
     * Guaranteed to preserve whitespace boundaries for natural, readable streaming.
     */
    fun sanitize(input: String?): String {
        // CRITICAL: We MUST NOT use isBlank() here. isBlank() returns true for " ", 
        // which would cause whitespace-only chunks to be discarded during streaming.
        if (input.isNullOrEmpty()) return ""

        var normalized = input
        
        // 1. SILENT REASONING EXTRACTION (Internal cognitive blocks)
        normalized = normalized.replace(Regex("<thought>.*?</thought>", RegexOption.DOT_MATCHES_ALL), "")
        normalized = normalized.replace(Regex("<reasoning_analysis>.*?</reasoning_analysis>", RegexOption.DOT_MATCHES_ALL), "")

        // 2. SPACING RESTORATION (Corrects joined tokens from quantization/streaming faults)
        normalized = normalized
            // Fix CamelCase joining (e.g. "StrategicCareer" -> "Strategic Career")
            .replace(Regex("""([a-z])([A-Z])"""), "$1 $2")
            // Fix Number-Word joining (e.g. "128Kcontext" -> "128K context")
            .replace(Regex("""(\d+)([A-Za-z])"""), "$1 $2")
            // Fix Word-Number joining (e.g. "Gemma3" -> "Gemma 3")
            .replace(Regex("""([A-Za-z])(\d)"""), "$1 $2")
            // Ensure space after punctuation if followed by a letter
            .replace(Regex("""([.!?])([A-Za-z])"""), "$1 $2")

        // 3. WHITESPACE NORMALIZATION (Allowed: Collapse multiple horizontal spaces)
        // PRESERVES newlines. PRESERVES single leading/trailing spaces of tokens.
        normalized = normalized.replace(Regex("""[ \t]{2,}"""), " ")

        // 4. SYSTEM LOG & DELIMITER PURGE
        normalized = normalized.replace(Regex("""\[(Switching|System|Academy|Notice|Recovery|Tutor|Status).*?\]""", RegexOption.IGNORE_CASE), "")
        
        // 5. LEGACY MARKER REMOVAL
        normalized = normalized
            .replace(Regex("""\d+\.\s*TOPIC\s*INTRODUCTION:""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""MISSION\s*CONTINUUM:""", RegexOption.IGNORE_CASE), "")

        // 6. TAG BOUNDARY PADDING
        // Ensures tags are separated from text for the parser without breaking word boundaries.
        normalized = normalized.replace(Regex("""([^\s])(<[a-z_]+>)"""), "$1 $2")
        normalized = normalized.replace(Regex("""(</[a-z_]+>)([^\s])"""), "$1 $2")

        // CRITICAL: NO .trim() here. We return the string exactly as processed.
        return normalized
    }
}
