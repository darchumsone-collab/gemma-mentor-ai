package com.gemma.mentorai.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.ui.theme.*
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

@Composable
fun NeuralEntrance(content: @Composable () -> Unit) {
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible.value = true }
    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn(tween(1200)) + slideInVertically(tween(1200)) { it / 8 },
        content = { content() }
    )
}

@Composable
fun EliteLessonHeader(title: String, currentStep: Int, totalSteps: Int) {
    NeuralEntrance {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ACTIVE MODULE",
                        color = CyanAccent,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(color = TextWhite, fontWeight = FontWeight.ExtraBold)
                    )
                }
                
                // Circular Progress Indicator
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                    CircularProgressIndicator(
                        progress = { currentStep.toFloat() / totalSteps.toFloat() },
                        modifier = Modifier.fillMaxSize(),
                        color = CyanAccent,
                        strokeWidth = 4.dp,
                        trackColor = Color.White.copy(alpha = 0.1f),
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "$currentStep/$totalSteps",
                        color = TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { currentStep.toFloat() / totalSteps.toFloat() },
                modifier = Modifier.fillMaxWidth().height(2.dp).clip(CircleShape),
                color = CyanAccent,
                trackColor = Color.Transparent
            )
        }
    }
}

@Composable
fun EliteMotivationCard(content: String) {
    NeuralEntrance {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                ElectricBlue.copy(alpha = 0.3f),
                                DeepBlack.copy(alpha = 0.5f)
                            )
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RocketLaunch, null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("OBJECTIVE", color = CyanAccent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = content,
                        color = TextWhite,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp, fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
    }
}

@Composable
fun EliteConceptDeepDive(content: String) {
    val keywords = mapOf(
        "ml" to Icons.Default.Hub,
        "machine learning" to Icons.Default.Hub,
        "nlp" to Icons.Default.Message,
        "data" to Icons.Default.Storage,
        "analysis" to Icons.Default.QueryStats,
        "ai" to Icons.Default.Psychology,
        "neural" to Icons.Default.Grain
    )
    
    val foundIcon = keywords.entries.find { content.contains(it.key, ignoreCase = true) }?.value ?: Icons.Default.Lightbulb

    NeuralEntrance {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .border(1.dp, CyanAccent.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(foundIcon, null, tint = CyanAccent, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.width(2.dp).weight(1f, fill = false).heightIn(min = 40.dp).background(Brush.verticalGradient(listOf(CyanAccent.copy(alpha = 0.3f), Color.Transparent))))
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Markdown(
                    content = content,
                    colors = markdownColor(text = TextWhite.copy(alpha = 0.9f)),
                    typography = markdownTypography(paragraph = MaterialTheme.typography.bodyLarge.copy(lineHeight = 30.sp))
                )
            }
        }
    }
}

@Composable
fun EliteKeyInsightCallout(content: String) {
    NeuralEntrance {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .border(2.dp, Color(0xFF00FFC2), RoundedCornerShape(16.dp)),
            color = Color(0xFF00FFC2).copy(alpha = 0.05f),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = Color(0xFF00FFC2),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(20.dp))
                Column {
                    Text(
                        "CORE TAKEAWAY",
                        color = Color(0xFF00FFC2),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = content,
                        color = TextWhite,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EliteChoiceChips(options: List<String>, onOptionSelected: (String) -> Unit) {
    val haptic = LocalHapticFeedback.current
    NeuralEntrance {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEach { option ->
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOptionSelected(option)
                    },
                    shape = RoundedCornerShape(50.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = option,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NeuralIntroHeader(title: String, subtitle: String) {
    NeuralEntrance {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)) {
            Text(
                text = subtitle.uppercase(),
                color = CyanAccent,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 5.sp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall.copy(color = TextWhite, fontWeight = FontWeight.ExtraBold, lineHeight = 48.sp, letterSpacing = (-1.5).sp)
            )
            Spacer(Modifier.height(24.dp))
            Box(modifier = Modifier.width(100.dp).height(4.dp).background(Brush.horizontalGradient(listOf(CyanAccent, Color.Transparent))))
        }
    }
}

@Composable
fun NeuralInsightCard(title: String, content: String) {
    NeuralEntrance {
        Surface(
            color = Color.White.copy(alpha = 0.03f),
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).border(1.dp, Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.5f), Color.Transparent, ElectricBlue.copy(alpha = 0.2f))), RoundedCornerShape(32.dp))
        ) {
            Column(modifier = Modifier.padding(32.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(title.uppercase(), color = ElectricBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                }
                Spacer(Modifier.height(24.dp))
                Markdown(content = content, colors = markdownColor(text = TextWhite.copy(alpha = 0.95f)), typography = markdownTypography(paragraph = MaterialTheme.typography.bodyLarge.copy(lineHeight = 34.sp, letterSpacing = 0.4.sp)))
            }
        }
    }
}

@Composable
fun NeuralChallengeCard(question: String, options: List<String>, onOptionSelected: (Int) -> Unit) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var submitted by remember { mutableStateOf(false) }
    NeuralEntrance {
        Surface(
            color = Color.White.copy(alpha = 0.02f),
            shape = RoundedCornerShape(36.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(36.dp))
        ) {
            Column(modifier = Modifier.padding(32.dp)) {
                Text("ADAPTIVE CHALLENGE", color = Color.Yellow, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 3.sp))
                Spacer(Modifier.height(24.dp))
                Text(text = question, color = TextWhite, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, lineHeight = 38.sp))
                Spacer(Modifier.height(32.dp))
                options.forEachIndexed { index, option ->
                    val isSelected = selectedIndex == index
                    Surface(
                        onClick = { if (!submitted) selectedIndex = index },
                        color = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.03f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).border(1.dp, if (isSelected) ElectricBlue else Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    ) {
                        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = isSelected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = CyanAccent))
                            Spacer(Modifier.width(16.dp))
                            Text(option, color = if (isSelected) TextWhite else SoftGray, fontSize = 17.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = { submitted = true; selectedIndex?.let { onOptionSelected(it) } },
                    modifier = Modifier.fillMaxWidth().height(72.dp),
                    enabled = selectedIndex != null && !submitted,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    shape = RoundedCornerShape(20.dp)
                ) { Text(if (submitted) "PROTOCOL VERIFIED" else "INITIALIZE REASONING", color = DeepBlack, fontWeight = FontWeight.Black) }
            }
        }
    }
}

@Composable
fun NeuralGrowthPathModule(steps: List<String>) {
    NeuralEntrance {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
            Text("ADAPTIVE GROWTH PROTOCOL", color = CyanAccent, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 3.sp))
            Spacer(Modifier.height(32.dp))
            steps.forEachIndexed { index, step ->
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 12.dp)) {
                    Box(modifier = Modifier.size(32.dp).background(CyanAccent.copy(alpha = 0.1f), CircleShape).border(1.dp, CyanAccent.copy(alpha = 0.4f), CircleShape), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(20.dp))
                    Text(step, color = TextWhite.copy(alpha = 0.9f), fontSize = 18.sp, lineHeight = 32.sp)
                }
            }
        }
    }
}

@Composable
fun NeuralHolographicRank(percentage: Int) {
    val animatedProgress by animateFloatAsState(targetValue = percentage / 100f, animationSpec = tween(2500, easing = FastOutSlowInEasing))
    NeuralEntrance {
        GlassCard(modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp), borderColor = ElectricBlue.copy(alpha = 0.3f)) {
            Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(color = Color.White.copy(alpha = 0.05f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(brush = Brush.sweepGradient(listOf(CyanAccent, ElectricBlue, CyanAccent)), startAngle = -90f, sweepAngle = 360f * animatedProgress, useCenter = false, style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$percentage%", color = TextWhite, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        Text("SYNC", color = CyanAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }
                }
                Spacer(Modifier.width(24.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("NEURAL RANK", color = SoftGray, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("STRATEGIC ARCHITECT", color = TextWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(12.dp))
                    Surface(color = Color.Green.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                        Text("+12.5% XP EST.", color = Color.Green, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun NeuralRecommendationCard(title: String, rationale: String) {
    NeuralEntrance {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), borderColor = CyanAccent.copy(alpha = 0.4f)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("STRATEGIC RECOMMENDATION", color = CyanAccent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text(title, color = TextWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp)
                Spacer(Modifier.height(24.dp))
                Surface(color = Color.White.copy(alpha = 0.04f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("COGNITIVE RATIONALE", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(rationale, color = TextWhite.copy(alpha = 0.85f), fontSize = 16.sp, lineHeight = 26.sp, softWrap = true)
                    }
                }
            }
        }
    }
}

@Composable
fun NeuralSimulationPanel(title: String, context: String) {
    NeuralEntrance {
        Surface(
            color = DeepBlack,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).border(1.dp, Brush.verticalGradient(listOf(CyanAccent.copy(alpha = 0.4f), Color.Transparent)), RoundedCornerShape(28.dp))
        ) {
            Column(modifier = Modifier.padding(28.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Terminal, null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("SIMULATION ACTIVE", color = CyanAccent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(28.dp))
                Text(title, color = TextWhite, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, lineHeight = 36.sp, softWrap = true)
                Spacer(Modifier.height(16.dp))
                Text(context, color = SoftGray, fontSize = 16.sp, lineHeight = 28.sp, softWrap = true)
                Spacer(Modifier.height(32.dp))
                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = CyanAccent), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(64.dp)) {
                    Text("INITIALIZE PROTOCOL", color = DeepBlack, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
fun NeuralVocabCard(word: String, phonetic: String, meaning: String) {
    NeuralEntrance {
        Surface(
            color = Color.Magenta.copy(alpha = 0.04f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).border(1.dp, Color.Magenta.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
        ) {
            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(56.dp).background(Color.Magenta.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Language, null, tint = Color.Magenta, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(word, color = TextWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text(phonetic, color = SoftGray, fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(meaning, color = TextWhite.copy(alpha = 0.8f), fontSize = 16.sp, lineHeight = 24.sp, softWrap = true)
                }
            }
        }
    }
}

@Composable
fun NeuralPronunciationModule(word: String, meaning: String) {
    NeuralEntrance {
        Surface(
            color = Color.White.copy(alpha = 0.04f),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
        ) {
            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(onClick = { }, color = CyanAccent.copy(alpha = 0.15f), shape = CircleShape, modifier = Modifier.size(56.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, null, tint = CyanAccent, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(word, color = TextWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text(meaning, color = SoftGray, fontSize = 16.sp, fontWeight = FontWeight.Medium, softWrap = true)
                }
            }
        }
    }
}

@Composable
fun NeuralTaskItemBlock(time: String, taskName: String, load: String) {
    NeuralEntrance {
        Surface(
            color = GlassWhite,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
        ) {
            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(time.uppercase(), color = CyanAccent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(taskName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Surface(color = ElectricBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                    Text(load, color = ElectricBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun NeuralAdaptivePanel(content: @Composable () -> Unit) {
    NeuralEntrance {
        Surface(color = Color.White.copy(alpha = 0.02f), shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))) {
            Box(modifier = Modifier.padding(32.dp)) { content() }
        }
    }
}

@Composable
fun NeuralReasoningPanel(thought: String) {
    var expanded by remember { mutableStateOf(false) }
    NeuralEntrance {
        Column(modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Psychology, null, tint = SoftGray.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text("NEURAL REASONING", color = SoftGray.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Spacer(Modifier.weight(1f))
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = SoftGray.copy(alpha = 0.4f))
            }
            AnimatedVisibility(visible = expanded) {
                Surface(color = Color.White.copy(alpha = 0.02f), shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(top = 10.dp, start = 12.dp)) {
                    Text(thought, color = SoftGray, fontSize = 14.sp, lineHeight = 24.sp, modifier = Modifier.padding(18.dp), softWrap = true)
                }
            }
        }
    }
}

@Composable
fun NeuralFeedbackModule(feedback: String) {
    NeuralEntrance {
        Surface(color = Color.Green.copy(alpha = 0.03f), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).border(1.dp, Color.Green.copy(alpha = 0.15f), RoundedCornerShape(20.dp))) {
            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Verified, null, tint = Color.Green, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("COGNITIVE ANALYSIS", color = Color.Green, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(text = feedback, color = TextWhite.copy(alpha = 0.85f), fontSize = 16.sp, lineHeight = 26.sp, softWrap = true)
                }
            }
        }
    }
}

@Composable
fun NeuralReflectionPanel(question: String) {
    NeuralEntrance {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), borderColor = Color.Magenta.copy(alpha = 0.4f)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PsychologyAlt, null, tint = Color.Magenta, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("NEURAL REFLECTION", color = Color.Magenta, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text(text = question, color = TextWhite, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, lineHeight = 36.sp, letterSpacing = (-0.4).sp), softWrap = true)
            }
        }
    }
}

@Composable
fun NeuralSummaryModule(content: String) {
    NeuralEntrance {
        Surface(color = Color.White.copy(alpha = 0.03f), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoStories, null, tint = SoftGray, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("KNOWLEDGE RECAP", color = SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(20.dp))
                Markdown(content = content, colors = markdownColor(text = TextWhite.copy(alpha = 0.9f)), typography = markdownTypography(paragraph = MaterialTheme.typography.bodyLarge.copy(lineHeight = 30.sp)), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun NeuralStreamingCursor() {
    val infiniteTransition = rememberInfiniteTransition(label = "cursor")
    val alpha by infiniteTransition.animateFloat(initialValue = 0.1f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "alpha")
    Box(modifier = Modifier.padding(top = 16.dp).size(12.dp, 24.dp).background(CyanAccent.copy(alpha = alpha)))
}

@Composable
fun VocalMissionControl(isStreaming: Boolean) {
    var speed by remember { mutableFloatStateOf(1.0f) }
    NeuralEntrance {
        Surface(color = GlassWhite, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.GraphicEq, null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("VOCAL SYNTHESIS", color = TextWhite, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text(if (isStreaming) "STREAMING INSIGHT..." else "ENGINE READY", color = if (isStreaming) CyanAccent else SoftGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Surface(onClick = { speed = if (speed >= 2.0f) 1.0f else speed + 0.5f }, color = Color.White.copy(alpha = 0.05f), shape = RoundedCornerShape(10.dp)) {
                    Text("${speed}x", color = SoftGray, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
        }
    }
}
