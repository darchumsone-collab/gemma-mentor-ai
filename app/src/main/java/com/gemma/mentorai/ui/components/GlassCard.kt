package com.gemma.mentorai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gemma.mentorai.ui.theme.GlassWhite

/**
 * Enhanced GlassCard with adaptive states and premium animations.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    borderColor: Color = Color.Transparent,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isSelected && borderColor == Color.Transparent) Color.White.copy(alpha = 0.3f) else borderColor,
        animationSpec = tween(durationMillis = 300),
        label = "BorderColorAnimation"
    )

    val animatedElevation by animateDpAsState(
        targetValue = elevation,
        animationSpec = tween(durationMillis = 300),
        label = "ElevationAnimation"
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = animatedElevation,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Cyan.copy(alpha = 0.2f),
                spotColor = Color.Cyan.copy(alpha = 0.2f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GlassWhite,
                        Color.White.copy(alpha = 0.02f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (animatedBorderColor != Color.Transparent) animatedBorderColor else Color.White.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        content()
    }
}
