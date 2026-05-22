package com.gemma.mentorai.ui.productivity

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.data.model.ProductivityTask
import com.gemma.mentorai.ui.components.*
import com.gemma.mentorai.ui.theme.*
import kotlin.math.sin

/**
 * GEMMA-NATIVE PRODUCTIVITY OS
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductivityScreen(
    onBack: () -> Unit,
    viewModel: ProductivityViewModel = hiltViewModel()
) {
    val focusScore by viewModel.focusScore.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val aiInsight by viewModel.aiInsight.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        NeuralProductivityAtmosphere(isActive = isGenerating)

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "NEURAL PRODUCTIVITY OS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 4.sp,
                                    color = CyanAccent
                                )
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val pulseAlpha by rememberInfiniteTransition("pulse").animateFloat(
                                    initialValue = 0.3f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                                    label = "pulseAlpha"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .alpha(if (isGenerating) pulseAlpha else 1f)
                                        .background(if (isGenerating) Color.Yellow else Color.Green)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    if (isGenerating) "COGNITIVE SYNTHESIS ACTIVE" else "NEURAL LINK OPTIMAL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = TextWhite.copy(alpha = 0.5f))
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                item {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HolographicMetric("FOCUS INDEX", "$focusScore%", ElectricBlue, Modifier.weight(1f))
                        HolographicMetric("NEURAL LOAD", "OPTIMAL", Color.Green, Modifier.weight(1f))
                        HolographicMetric("SYNC", "98%", Color.Magenta, Modifier.weight(1f))
                    }
                }

                item {
                    VocalMissionControl(isStreaming = isGenerating)
                }

                item {
                    NeuralIntelligenceFeed(
                        content = aiInsight,
                        isStreaming = isGenerating
                    )
                }

                item {
                    Column {
                        Text(
                            "NEURAL PROTOCOL SCHEDULE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 3.sp,
                                color = TextWhite.copy(alpha = 0.4f)
                            )
                        )
                        Spacer(Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Brush.horizontalGradient(listOf(CyanAccent.copy(alpha = 0.5f), Color.Transparent)))
                        )
                    }
                }

                items(tasks) { task ->
                    NeuralTaskItem(
                        task = task,
                        onToggle = { viewModel.toggleTask(task.title) }
                    )
                }

                item {
                    Button(
                        onClick = { viewModel.refreshProductivityPlan() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanAccent,
                            disabledContainerColor = CyanAccent.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = DeepBlack, strokeWidth = 3.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = DeepBlack)
                                Spacer(Modifier.width(16.dp))
                                Text("INITIALIZE EVOLUTION PROTOCOL", color = DeepBlack, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(64.dp)) }
            }
        }
    }
}

@Composable
fun NeuralProductivityAtmosphere(isActive: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveDuration = if (isActive) 3000 else 8000
    val amplitude = if (isActive) 120f else 60f

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(waveDuration, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.1f)) {
            val width = size.width
            val height = size.height
            val path = Path()
            path.moveTo(0f, height / 2.5f)
            for (x in 0..width.toInt() step 20) {
                val y = (sin(x.toFloat() * 0.005f + phase) * amplitude) + (height / 2.5f)
                path.lineTo(x.toFloat(), y)
            }
            drawPath(path = path, color = CyanAccent, style = Stroke(width = 1.5.dp.toPx()))
        }
        
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(DeepBlack, DarkPurple.copy(alpha = 0.2f), DeepBlack))
        ))
    }
}

@Composable
fun HolographicMetric(label: String, value: String, accent: Color, modifier: Modifier) {
    NeuralEntrance {
        GlassCard(
            modifier = modifier,
            borderColor = accent.copy(alpha = 0.2f)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)) {
                Text(
                    label,
                    color = accent.copy(alpha = 0.8f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    value,
                    color = TextWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun NeuralTaskItem(task: ProductivityTask, onToggle: () -> Unit) {
    NeuralEntrance {
        Surface(
            onClick = onToggle,
            color = if (task.completed) ElectricBlue.copy(alpha = 0.08f) else GlassWhite,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (task.completed) ElectricBlue.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f),
                    RoundedCornerShape(24.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.time.uppercase(),
                        color = if (task.completed) ElectricBlue else CyanAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        task.title,
                        color = if (task.completed) SoftGray else TextWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        lineHeight = 24.sp
                    )
                }
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ElectricBlue,
                        uncheckedColor = Color.White.copy(alpha = 0.15f),
                        checkmarkColor = TextWhite
                    )
                )
            }
        }
    }
}
