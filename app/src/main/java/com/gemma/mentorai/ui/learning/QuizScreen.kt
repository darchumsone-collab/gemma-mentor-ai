package com.gemma.mentorai.ui.learning

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val questions by viewModel.questions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    LaunchedEffect(questions) {
        currentQuestionIndex = 0
        selectedOption = null
        score = 0
        isFinished = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Neural Mastery", fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("Session Intelligence Active", fontSize = 12.sp, color = CyanAccent.copy(alpha = 0.7f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                actions = {
                    if (!isLoading && !isFinished) {
                        IconButton(onClick = { viewModel.generateDynamicQuiz() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Quiz", tint = CyanAccent)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlack,
                    titleContentColor = TextWhite
                )
            )
        },
        containerColor = DeepBlack
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple.copy(alpha = 0.5f), DeepBlack)))
        ) {
            when {
                isLoading -> {
                    LoadingState()
                }
                questions.isEmpty() -> {
                    EmptyState { viewModel.generateDynamicQuiz() }
                }
                !isFinished -> {
                    val currentQuestion = questions[currentQuestionIndex]
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Progress Indicator
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            LinearProgressIndicator(
                                progress = { (currentQuestionIndex + 1).toFloat() / questions.size },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                                color = CyanAccent,
                                trackColor = GlassWhite
                            )
                        }
                        
                        Spacer(Modifier.height(32.dp))
                        
                        Text(
                            "CHALLENGE ${currentQuestionIndex + 1} OF ${questions.size}",
                            color = CyanAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        
                        Spacer(Modifier.height(16.dp))
                        
                        // Adaptive Question Card with Markdown support
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = 8.dp
                        ) {
                            Markdown(
                                content = currentQuestion.text,
                                colors = markdownColor(text = TextWhite),
                                typography = markdownTypography(text = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 28.sp
                                ))
                            )
                        }
                        
                        Spacer(Modifier.height(32.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            currentQuestion.options.forEachIndexed { index, option ->
                                val isSelected = selectedOption == index
                                val isCorrect = index == currentQuestion.correctIndex
                                val showResult = selectedOption != null
                                
                                val animatedColor by animateColorAsState(
                                    targetValue = when {
                                        showResult && isCorrect -> Color.Green.copy(alpha = 0.4f)
                                        isSelected && !isCorrect -> Color.Red.copy(alpha = 0.4f)
                                        isSelected -> ElectricBlue.copy(alpha = 0.3f)
                                        else -> Color.Transparent
                                    },
                                    label = "OptionColor"
                                )

                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = selectedOption == null) {
                                            selectedOption = index
                                            if (isCorrect) score++
                                        },
                                    isSelected = isSelected,
                                    borderColor = animatedColor,
                                    elevation = if (isSelected) 12.dp else 2.dp
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Options also support Markdown if needed
                                        Markdown(
                                            content = option,
                                            colors = markdownColor(text = if (isSelected) TextWhite else SoftGray),
                                            typography = markdownTypography(text = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )),
                                            modifier = Modifier.weight(1f)
                                        )
                                        
                                        if (showResult) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                                                contentDescription = null,
                                                tint = if (isCorrect) Color.Green else Color.Red,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        
                        Spacer(Modifier.weight(1f))
                        
                        AnimatedVisibility(
                            visible = selectedOption != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Button(
                                onClick = {
                                    if (currentQuestionIndex < questions.size - 1) {
                                        currentQuestionIndex++
                                        selectedOption = null
                                    } else {
                                        isFinished = true
                                        viewModel.onQuizComplete(score, questions.size)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text(
                                    if (currentQuestionIndex < questions.size - 1) "NEXT CHALLENGE" else "FINISH ASSESSMENT",
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
                else -> {
                    QuizResultScreen(score = score, total = questions.size, onBack = onBack)
                }
            }
        }
    }
}

@Composable
fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "loading")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.size(80.dp),
                color = CyanAccent,
                strokeWidth = 6.dp,
                trackColor = GlassWhite
            )
            Icon(
                Icons.Default.TrendingUp,
                contentDescription = null,
                tint = CyanAccent,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.height(32.dp))
        Text(
            "SYNTHESIZING COGNITIVE CHALLENGES",
            color = TextWhite.copy(alpha = alpha),
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            fontSize = 12.sp
        )
    }
}

@Composable
fun EmptyState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("NEURAL LINK INTERRUPTED", color = Color.Red.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(16.dp))
        Text("Gemma could not synthesize questions at this time.", color = SoftGray, textAlign = TextAlign.Center)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = GlassWhite)) {
            Text("RETRY LINK", color = TextWhite)
        }
    }
}

@Composable
fun QuizResultScreen(score: Int, total: Int, onBack: () -> Unit) {
    val percentage = (score.toFloat() / total * 100).toInt()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "ASSESSMENT COMPLETE",
            color = CyanAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )
        
        Spacer(Modifier.height(48.dp))
        
        Box(contentAlignment = Alignment.Center) {
            // Background Glow
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ElectricBlue.copy(alpha = 0.2f), Color.Transparent)
                        )
                    )
            )
            
            CircularProgressIndicator(
                progress = { score.toFloat() / total },
                modifier = Modifier.size(200.dp),
                color = if (percentage >= 70) Color.Green else ElectricBlue,
                trackColor = GlassWhite,
                strokeWidth = 12.dp,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$percentage%", color = TextWhite, fontSize = 56.sp, fontWeight = FontWeight.Black)
                Text("MASTERY", color = SoftGray, fontSize = 14.sp, letterSpacing = 2.sp)
            }
        }
        
        Spacer(Modifier.height(48.dp))
        
        GlassCard {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (percentage >= 80) "EXCEPTIONAL PROGRESS" else "CONTINUE EVOLVING",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(8.dp))
                // Result text could also be Markdown
                Markdown(
                    content = "Your cognitive patterns are adapting to complex concepts. **XP** and progression data synchronized.",
                    colors = markdownColor(text = SoftGray),
                    typography = markdownTypography(text = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center))
                )
            }
        }
        
        Spacer(Modifier.height(64.dp))
        
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("RETURN TO ACADEMY", color = DeepBlack, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}
