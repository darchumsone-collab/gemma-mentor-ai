package com.gemma.mentorai.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.ui.theme.*

/**
 * ELITE CODING TUTOR UI COMPONENTS
 * Specialized for adaptive programming education.
 */

@Composable
fun NeuralCodeIntro(title: String, description: String) {
    NeuralEntrance {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Code, null, tint = CyanAccent, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "PROGRAMMING ARCHITECTURE",
                    color = CyanAccent,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(color = TextWhite, fontWeight = FontWeight.ExtraBold)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge.copy(color = SoftGray, lineHeight = 26.sp)
            )
        }
    }
}

@Composable
fun NeuralCodeExample(language: String, code: String, title: String? = null) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(2000)
            copied = false
        }
    }

    NeuralEntrance {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0D1117), // GitHub Dark style
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (copied) Color.Green else ElectricBlue)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = (title ?: language).uppercase(),
                            color = TextWhite.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                    IconButton(
                        onClick = { 
                            clipboardManager.setText(AnnotatedString(code))
                            copied = true
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                            null,
                            tint = if (copied) Color.Green else SoftGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Code Area
                Box(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = code,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            color = TextWhite.copy(alpha = 0.9f),
                            lineHeight = 22.sp
                        ),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

@Composable
fun NeuralExpectedOutput(output: String) {
    NeuralEntrance {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color.Black.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "EXPECTED OUTPUT",
                    color = SoftGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = output,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = Color(0xFF00FFC2) // Terminal Green
                    )
                )
            }
        }
    }
}

@Composable
fun NeuralLineBreakdown(lines: List<Pair<String, String>>) {
    NeuralEntrance {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "LINE-BY-LINE ANALYSIS",
                color = ElectricBlue,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            )
            lines.forEach { (codeLine, explanation) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.02f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = codeLine,
                        modifier = Modifier.weight(0.4f),
                        style = TextStyle(fontFamily = FontFamily.Monospace, color = CyanAccent, fontSize = 13.sp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = explanation,
                        modifier = Modifier.weight(0.6f),
                        style = TextStyle(color = SoftGray, fontSize = 13.sp, lineHeight = 18.sp)
                    )
                }
            }
        }
    }
}

@Composable
fun NeuralDebuggingAnalysis(bug: String, fix: String, reasoning: String) {
    NeuralEntrance {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.Red.copy(alpha = 0.03f),
            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BugReport, null, tint = Color.Red, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("DEBUGGING INTEL", color = Color.Red, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(16.dp))
                
                Text("THE BUG:", color = Color.Red.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Black)
                Text(bug, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                
                Spacer(Modifier.height(12.dp))
                
                Text("THE FIX:", color = Color.Green.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Black)
                Text(fix, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                
                Spacer(Modifier.height(12.dp))
                
                Text("REASONING:", color = SoftGray, fontSize = 10.sp, fontWeight = FontWeight.Black)
                Text(reasoning, color = SoftGray, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
fun NeuralCodingChallenge(task: String, starterCode: String?, hint: String?) {
    var showHint by remember { mutableStateOf(false) }
    NeuralEntrance {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1E1E2E), // VSCode style
            border = BorderStroke(1.dp, Color.Yellow.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, null, tint = Color.Yellow, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("NEURAL CODING CHALLENGE", color = Color.Yellow, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(16.dp))
                Text(task, color = TextWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                
                if (starterCode != null) {
                    Spacer(Modifier.height(16.dp))
                    Surface(color = Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(starterCode, modifier = Modifier.padding(12.dp), style = TextStyle(fontFamily = FontFamily.Monospace, color = SoftGray, fontSize = 13.sp))
                    }
                }
                
                if (hint != null) {
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { showHint = !showHint }) {
                        Text(if (showHint) "HIDE HINT" else "NEED A HINT?", color = ElectricBlue, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                    AnimatedVisibility(visible = showHint) {
                        Text(hint, color = SoftGray, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NeuralOptimizationTip(target: String, improvedCode: String) {
    NeuralEntrance {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.Magenta.copy(alpha = 0.03f),
            border = BorderStroke(1.dp, Color.Magenta.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, null, tint = Color.Magenta, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("OPTIMIZATION PROTOCOL", color = Color.Magenta, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("REFACTORING: $target", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Surface(color = Color.Black.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(improvedCode, modifier = Modifier.padding(16.dp), style = TextStyle(fontFamily = FontFamily.Monospace, color = Color.Cyan, fontSize = 13.sp))
                }
            }
        }
    }
}
