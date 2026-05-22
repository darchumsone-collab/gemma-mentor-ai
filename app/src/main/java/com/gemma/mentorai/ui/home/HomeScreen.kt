package com.gemma.mentorai.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.R
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.components.NeuralIntelligenceFeed
import com.gemma.mentorai.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToChat: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToProductivity: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToDocumentAi: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCareer: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToDemo: () -> Unit,
    onNavigateToEnglishMastery: () -> Unit,
    onNavigateToVault: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val userProgress by viewModel.userProgress.collectAsState()
    val dynamicGreeting by viewModel.dynamicGreeting.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "neural_pulse")
    val ambientGlow by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        // --- Futuristic Ambient Layers ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = ambientGlow), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0f, 0f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(56.dp))
            
            // --- Neural Status Header ---
            NeuralStatusHeader(
                level = userProgress?.level ?: 1,
                onProfileClick = onNavigateToSettings
            )
            
            Spacer(Modifier.height(32.dp))

            // --- Intelligence Greeting ---
            NeuralIntelligenceFeed(
                content = dynamicGreeting.ifEmpty { "<adaptive_feedback>Initializing Neural Interface... Synchronizing context.</adaptive_feedback>" },
                isStreaming = false
            )
            
            Spacer(Modifier.height(32.dp))
            
            // --- Cognitive Metrics Row ---
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricWidget("NEURAL XP", "${userProgress?.experiencePoints ?: 0}", ElectricBlue, Modifier.weight(1f))
                MetricWidget("SYNC RATE", "98.4%", CyanAccent, Modifier.weight(1f))
                MetricWidget("RANK", "ALPHA", Color.Magenta, Modifier.weight(1f))
            }

            Spacer(Modifier.height(32.dp))
            
            Text(
                "MISSION CONTINUUM",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = TextWhite.copy(alpha = 0.5f)
                )
            )
            
            Spacer(Modifier.height(16.dp))
            
            LearningPathCards(onChat = onNavigateToChat, onCareer = onNavigateToCareer, onEnglish = onNavigateToEnglishMastery)
            
            Spacer(Modifier.height(32.dp))
            
            Text(
                "ADAPTIVE SUGGESTIONS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = TextWhite.copy(alpha = 0.5f)
                )
            )
            
            Spacer(Modifier.height(16.dp))
            
            AdaptiveSuggestionsRow()

            Spacer(Modifier.height(32.dp))
            
            Text(
                "INTELLIGENCE TOOLS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = TextWhite.copy(alpha = 0.5f)
                )
            )
            
            Spacer(Modifier.height(16.dp))
            
            QuickActionsGrid(onVoice = onNavigateToVoice, onDocument = onNavigateToDocumentAi, onLearning = onNavigateToLearning, onVault = onNavigateToVault)
            
            Spacer(Modifier.height(120.dp))
        }

        // --- Cinematic Floating Action ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            FloatingNeuralButton(onClick = onNavigateToChat)
        }
    }
}

@Composable
fun AdaptiveSuggestionsRow() {
    // Mocking suggestions for UI presentation
    val suggestions = listOf(
        "Neural Prompting" to "Master high-precision AI guidance.",
        "Tense Mastery" to "Reinforce English past/future tenses.",
        "Computational Logic" to "Core principles of algorithmic thinking."
    )
    
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(suggestions) { (title, desc) ->
            Surface(
                color = Color.White.copy(alpha = 0.02f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.width(220.dp).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(title, color = CyanAccent, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(desc, color = SoftGray, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }
    }
}

@Composable
fun NeuralStatusHeader(level: Int, onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "GEMMA MENTOR v4.2",
                color = CyanAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text(
                "SYSTEM ACTIVE",
                color = TextWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        
        Surface(
            onClick = onProfileClick,
            color = GlassWhite,
            shape = CircleShape,
            modifier = Modifier.size(48.dp).border(1.dp, CyanAccent.copy(alpha = 0.2f), CircleShape)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.BlurOn, contentDescription = null, tint = CyanAccent)
            }
        }
    }
}

@Composable
fun MetricWidget(label: String, value: String, accent: Color, modifier: Modifier) {
    Surface(
        color = Color.White.copy(alpha = 0.02f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = accent, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(value, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LearningPathCards(onChat: () -> Unit, onCareer: () -> Unit, onEnglish: () -> Unit) {
    val items = listOf(
        LearningItem("NEURAL TUTOR", "ADAPTIVE", Icons.Default.Psychology, CyanAccent, onChat),
        LearningItem("ENGLISH MASTERY", "LINGUISTIC", Icons.Default.Translate, ElectricBlue, onEnglish),
        LearningItem("CAREER ARCHITECT", "STRATEGIC", Icons.Default.Hub, Color.Magenta, onCareer)
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(items) { item ->
            Surface(
                onClick = item.onClick,
                color = GlassWhite,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.width(200.dp).height(160.dp).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(32.dp))
                    Column {
                        Text(item.title, color = TextWhite, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text(item.subtitle, color = item.color.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionsGrid(onVoice: () -> Unit, onDocument: () -> Unit, onLearning: () -> Unit, onVault: () -> Unit) {
    val actions = listOf(
        ActionItem("DOC INTEL", Icons.Default.Description, onDocument, CyanAccent),
        ActionItem("VOCAL SYNC", Icons.Default.GraphicEq, onVoice, ElectricBlue),
        ActionItem("ANALYTICS", Icons.Default.Analytics, onLearning, Color.Magenta),
        ActionItem("VAULT", Icons.Default.Storage, onVault, SoftGray)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        actions.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { item ->
                    Surface(
                        onClick = item.onClick,
                        color = Color.White.copy(alpha = 0.02f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(100.dp).border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(item.icon, contentDescription = null, tint = item.accentColor, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(item.title, color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingNeuralButton(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "btn")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "scale"
    )

    Button(
        onClick = onClick,
        modifier = Modifier.height(64.dp).width(240.dp).scale(scale),
        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
        shape = RoundedCornerShape(32.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Terminal, contentDescription = null, tint = TextWhite)
            Spacer(Modifier.width(12.dp))
            Text("OPEN NEURAL LINK", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
    }
}

data class LearningItem(val title: String, val subtitle: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)
data class ActionItem(val title: String, val icon: ImageVector, val onClick: () -> Unit, val accentColor: Color)
