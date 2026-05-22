package com.gemma.mentorai.ui.career

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.ui.components.*
import com.gemma.mentorai.ui.theme.*
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerCoachScreen(
    onBack: () -> Unit,
    viewModel: CareerCoachViewModel = hiltViewModel()
) {
    val matchPercentage by viewModel.matchPercentage.collectAsState()
    val careerInsight by viewModel.careerInsight.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        // --- 1. NEURAL WAVE ATMOSPHERE ---
        NeuralAtmosphereEffect()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "STRATEGIC CAREER COACH",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 4.sp,
                                    color = CyanAccent
                                )
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isGenerating) Color.Yellow else Color.Green))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isGenerating) "NEURAL LINK STREAMING" else "SESSION SECURE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = TextWhite.copy(alpha = 0.6f))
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
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // --- 2. HOLOGRAPHIC RANK MODULE ---
                item {
                    NeuralHolographicRank(matchPercentage)
                }

                // --- 3. VOCAL SYNTHESIS MISSION CONTROL ---
                item {
                    VocalMissionControl(isStreaming = isGenerating)
                }

                // --- 4. SEMANTIC ADAPTIVE FEED ---
                item {
                    NeuralIntelligenceFeed(
                        content = careerInsight,
                        isStreaming = isGenerating
                    )
                }

                // --- 5. INITIALIZE ACTION ---
                item {
                    Button(
                        onClick = { viewModel.refreshCareerStrategy() },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = DeepBlack, strokeWidth = 3.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Terminal, contentDescription = null, tint = DeepBlack)
                                Spacer(Modifier.width(12.dp))
                                Text("INITIALIZE EVOLUTION PROTOCOL", color = DeepBlack, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(40.dp)) }
            }
        }
    }
}

@Composable
fun NeuralAtmosphereEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.15f)) {
            val width = size.width
            val height = size.height
            val path = Path()
            path.moveTo(0f, height / 2f)
            for (x in 0..width.toInt() step 20) {
                val y = (sin(x.toFloat() * 0.005f + phase) * 60f) + (height / 2f)
                path.lineTo(x.toFloat(), y)
            }
            drawPath(path = path, color = CyanAccent, style = Stroke(width = 2.dp.toPx()))
        }
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(DeepBlack, DarkPurple.copy(alpha = 0.4f), DeepBlack))
        ))
    }
}

@Composable
fun VocalMissionControl(isStreaming: Boolean) {
    var isPaused by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1.0f) }

    Surface(
        color = GlassWhite,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("VOCAL SYNTHESIS", color = TextWhite, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(if (isStreaming) "Streaming Insight..." else "Engine Ready", color = if (isStreaming) CyanAccent else SoftGray, fontSize = 11.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { isPaused = !isPaused }) {
                    Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, null, tint = CyanAccent)
                }
                TextButton(onClick = { speed = if (speed >= 2.0f) 1.0f else speed + 0.5f }) {
                    Text("${speed}x", color = SoftGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
