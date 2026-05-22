package com.gemma.mentorai.ui.voice

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.R
import com.gemma.mentorai.ui.components.NeuralIntelligenceFeed
import com.gemma.mentorai.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * ELITE REAL-TIME ADAPTIVE COGNITIVE VOICE INTERFACE
 */
@Composable
fun VoiceScreen(
    onClose: () -> Unit,
    onNavigateToVoiceConsent: () -> Unit = {},
    viewModel: VoiceViewModel = hiltViewModel()
) {
    val isListening by viewModel.isListening.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val isHandsFree by viewModel.isHandsFree.collectAsState()
    val permissionRequired by viewModel.permissionRequired.collectAsState()
    
    val transcribedText by viewModel.transcribedText.collectAsState()
    val aiResponse by viewModel.aiResponse.collectAsState()
    val scrollState = rememberScrollState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.resetPermissionRequired()
        if (isGranted) {
            viewModel.startListening()
        }
    }

    LaunchedEffect(aiResponse) {
        if (aiResponse.isNotEmpty()) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple.copy(alpha = 0.5f), DeepBlack)))
    ) {
        AmbientNeuralAtmosphere(isListening, isSpeaking, isProcessing)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))
            VoiceTopBar(onClose, isHandsFree) { viewModel.toggleHandsFree() }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NeuralCognitiveCore(isListening, isSpeaking, isProcessing)
                Spacer(Modifier.height(32.dp))
                ConversationalStateIndicator(isListening, isSpeaking, isProcessing)
                Spacer(Modifier.height(40.dp))

                AnimatedVisibility(
                    visible = transcribedText.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    LiveTranscriptPanel(transcribedText)
                }

                if (transcribedText.isNotEmpty()) Spacer(Modifier.height(32.dp))

                if (aiResponse.isNotEmpty() || isProcessing) {
                    NeuralIntelligenceFeed(
                        content = if (isProcessing && aiResponse.isEmpty()) "<thought>Synthesizing neural context...</thought>" else aiResponse,
                        isStreaming = isProcessing
                    )
                } else {
                    IdleCognitiveHint()
                }

                Spacer(Modifier.height(160.dp))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
        ) {
            InteractionButton(
                isListening = isListening,
                isSpeaking = isSpeaking,
                isProcessing = isProcessing,
                onAction = {
                    if (isListening) viewModel.stopListeningAndProcess(transcribedText)
                    else viewModel.startListening()
                }
            )
        }

        if (permissionRequired) {
            PermissionPanel(
                onDismiss = { viewModel.resetPermissionRequired() },
                onGrant = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                onViewConsent = onNavigateToVoiceConsent
            )
        }
    }
}

@Composable
private fun PermissionPanel(onDismiss: () -> Unit, onGrant: () -> Unit, onViewConsent: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack.copy(alpha = 0.9f))
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(ElectricBlue.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, ElectricBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, null, tint = ElectricBlue, modifier = Modifier.size(48.dp))
                }
                Spacer(Modifier.height(32.dp))
                Text(
                    "INITIALIZE VOCAL LINK",
                    color = TextWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Gemma requires microphone access to process your vocal mission commands and provide real-time adaptive mentoring.",
                    color = SoftGray,
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp,
                    lineHeight = 24.sp
                )
                Spacer(Modifier.height(24.dp))
                TextButton(onClick = onViewConsent) {
                    Text("LEARN ABOUT VOICE PRIVACY", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onGrant,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("AUTHORIZE ACCESS", fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onDismiss) {
                    Text("CANCEL LINK", color = SoftGray)
                }
            }
        }
    }
}

@Composable
private fun VoiceTopBar(onClose: () -> Unit, isHandsFree: Boolean, onToggleHandsFree: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(), 
        horizontalArrangement = Arrangement.SpaceBetween, 
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.gemma_icon), 
            contentDescription = null, 
            modifier = Modifier.size(36.dp)
        )
        
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(if (isHandsFree) ElectricBlue.copy(alpha = 0.2f) else GlassWhite.copy(alpha = 0.05f))
                .border(1.dp, if (isHandsFree) ElectricBlue.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(24.dp))
                .clickable { onToggleHandsFree() }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AutoMode, 
                contentDescription = null, 
                tint = if (isHandsFree) ElectricBlue else SoftGray, 
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "CONVERSATIONAL", 
                color = if (isHandsFree) TextWhite else SoftGray, 
                fontSize = 10.sp, 
                letterSpacing = 1.sp
            )
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier.background(GlassWhite.copy(alpha = 0.1f), CircleShape)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhite)
        }
    }
}

@Composable
private fun NeuralCognitiveCore(isListening: Boolean, isSpeaking: Boolean, isProcessing: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    
    val orbScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening || isSpeaking) 1.25f else 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 800 else 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val orbColor = when {
        isListening -> ElectricBlue
        isSpeaking -> CyanAccent
        isProcessing -> GoldAccent
        else -> GlassWhite.copy(alpha = 0.3f)
    }

    Box(
        modifier = Modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isListening || isSpeaking) {
            NeuralWaveform(color = orbColor, active = true, speaking = isSpeaking)
        } else if (isProcessing) {
            ThinkingRings(color = orbColor)
        }

        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(orbScale)
                .blur(40.dp)
                .background(orbColor.copy(alpha = glowAlpha * 0.4f), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(orbScale * 0.9f)
                .background(
                    Brush.radialGradient(
                        listOf(orbColor, orbColor.copy(alpha = 0.6f), Color.Transparent)
                    ),
                    CircleShape
                )
                .border(1.dp, orbColor.copy(alpha = 0.3f), CircleShape)
        )
    }
}

@Composable
private fun NeuralWaveform(color: Color, active: Boolean, speaking: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (speaking) 4000 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = Modifier.size(220.dp)) {
        val radius = size.minDimension / 2
        val lineCount = 100
        
        for (i in 0 until lineCount) {
            val angleDeg = (i.toFloat() / lineCount) * 360f + rotation
            val angleRad = Math.toRadians(angleDeg.toDouble()).toFloat()
            
            val amplitude = if (active) (if (speaking) (10..35).random() else (5..20).random()).toFloat() else 5f
            val startX = center.x + (radius - 5) * cos(angleRad)
            val startY = center.y + (radius - 5) * sin(angleRad)
            
            val endX = center.x + (radius + amplitude) * cos(angleRad)
            val endY = center.y + (radius + amplitude) * sin(angleRad)
            
            drawLine(
                color = color.copy(alpha = 0.5f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ThinkingRings(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = Modifier.size(200.dp)) {
        drawArc(
            color = color.copy(alpha = 0.4f),
            startAngle = rotation,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
        drawArc(
            color = color.copy(alpha = 0.2f),
            startAngle = rotation + 180f,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun ConversationalStateIndicator(isListening: Boolean, isSpeaking: Boolean, isProcessing: Boolean) {
    var cognitiveText by remember { mutableStateOf("TAP TO BEGIN VOICE TUTORING") }
    
    LaunchedEffect(isListening, isSpeaking, isProcessing) {
        if (isProcessing) {
            val hints = listOf(
                "Analyzing your question...",
                "Constructing explanation...",
                "Generating adaptive insight...",
                "Preparing lesson flow...",
                "Synthesizing knowledge..."
            )
            var i = 0
            while (isProcessing) {
                cognitiveText = hints[i]
                i = (i + 1) % hints.size
                delay(2500)
            }
        } else {
            cognitiveText = when {
                isListening -> "Listening... Speak naturally"
                isSpeaking -> "Gemma Narrating"
                else -> "Tap to begin voice tutoring"
            }
        }
    }

    Text(
        text = cognitiveText.uppercase(),
        color = when {
            isListening -> ElectricBlue
            isSpeaking -> CyanAccent
            isProcessing -> GoldAccent
            else -> SoftGray
        },
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 4.sp,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun LiveTranscriptPanel(text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.04f),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.2.dp, GlassWhite.copy(alpha = 0.15f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                "UNDERSTANDING LIVE",
                color = ElectricBlue.copy(alpha = 0.6f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = text,
                color = TextWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start,
                lineHeight = 28.sp
            )
        }
    }
}

@Composable
private fun IdleCognitiveHint() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.GraphicEq, 
            contentDescription = null, 
            tint = SoftGray.copy(alpha = 0.3f), 
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "“Explore the foundations of AI”\n“Explain quantum logic simply”\n“Help me practice my pronunciation”",
            color = SoftGray.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun InteractionButton(
    isListening: Boolean,
    isSpeaking: Boolean,
    isProcessing: Boolean,
    onAction: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.4f else 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .scale(glowScale)
                .blur(20.dp)
                .background(
                    color = when {
                        isListening -> ElectricBlue.copy(alpha = 0.3f)
                        isSpeaking -> CyanAccent.copy(alpha = 0.3f)
                        isProcessing -> GoldAccent.copy(alpha = 0.3f)
                        else -> Color.Transparent
                    },
                    shape = CircleShape
                )
        )

        FloatingActionButton(
            onClick = onAction,
            containerColor = when {
                isListening -> ElectricBlue
                isSpeaking -> CyanAccent
                isProcessing -> GoldAccent
                else -> GlassWhite
            },
            contentColor = if (isProcessing || isSpeaking) DeepBlack else TextWhite,
            shape = CircleShape,
            modifier = Modifier.size(92.dp)
        ) {
            Icon(
                imageVector = when {
                    isListening -> Icons.Default.Stop
                    isSpeaking -> Icons.Default.GraphicEq
                    isProcessing -> Icons.Default.GraphicEq
                    else -> Icons.Default.Mic
                },
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
private fun AmbientNeuralAtmosphere(isListening: Boolean, isSpeaking: Boolean, isProcessing: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient")
    val driftX by infiniteTransition.animateFloat(
        initialValue = -0.2f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX"
    )

    val baseColor = when {
        isListening -> ElectricBlue
        isSpeaking -> CyanAccent
        isProcessing -> GoldAccent
        else -> DarkPurple
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(baseColor.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * (0.5f + driftX), size.height * 0.4f),
                radius = size.width * 1.2f
            )
        )
    }
}
