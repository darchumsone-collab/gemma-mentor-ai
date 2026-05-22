package com.gemma.mentorai.ui.chat.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.data.model.ChatMessage
import com.gemma.mentorai.ui.theme.*
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

@Composable
fun DualLanguageMessage(message: ChatMessage) {
    val content = message.content
    val parts = content.split("English Translation:", ignoreCase = true)
    val targetText = parts.getOrNull(0)?.trim() ?: content
    val englishText = parts.getOrNull(1)?.trim()

    // Neural Aesthetic Config
    val mColor = markdownColor(text = TextWhite)
    val mTypography = markdownTypography(
        paragraph = MaterialTheme.typography.bodyLarge.copy(
            lineHeight = 28.sp,
            letterSpacing = 0.5.sp
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // --- Neural Header ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = CyanAccent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "NEURAL SYNTHESIS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = CyanAccent.copy(alpha = 0.8f)
                )
            )
        }

        // --- Target Language Content (Cinematic Rendering) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Markdown(
                content = targetText.replace(Regex("<thought>.*?</thought>", RegexOption.DOT_MATCHES_ALL), "").trim(),
                colors = mColor,
                typography = mTypography
            )
        }

        // --- Intelligent Translation Module ---
        if (!englishText.isNullOrEmpty()) {
            Surface(
                color = Color.White.copy(alpha = 0.03f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(ElectricBlue.copy(alpha = 0.2f), Color.Transparent)),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Translate,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "LINGUISTIC ADAPTATION",
                            color = ElectricBlue,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Markdown(
                        content = englishText,
                        colors = markdownColor(text = SoftGray),
                        typography = markdownTypography(
                            paragraph = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp)
                        )
                    )
                }
            }
        }
    }
}
