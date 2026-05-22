package com.gemma.mentorai.ui.learning

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*
import com.gemma.mentorai.data.model.UserProgress

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnglishMasteryScreen(
    onBack: () -> Unit,
    onStartLesson: (String) -> Unit,
    viewModel: LearningViewModel = hiltViewModel()
) {
    val progress by viewModel.userProgress.collectAsState(initial = null)
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("ENGLISH MASTERY ACADEMY", 
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DeepBlack,
                    titleContentColor = CyanAccent
                )
            )
        },
        containerColor = DeepBlack
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(DeepBlack, Color(0xFF0D0221))))
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                MasteryHeader(progress?.englishProficiency ?: 0.1f)
            }

            item {
                Text("LEARNING SERIES", 
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SoftGray,
                        letterSpacing = 2.sp
                    )
                )
            }

            items(getEnglishSeries()) { series ->
                SeriesCard(series, onStartLesson)
            }
            
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun MasteryHeader(proficiency: Float) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = CyanAccent)
                Spacer(Modifier.width(12.dp))
                Text("ACADEMIC STANDING", color = TextWhite, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { proficiency },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = CyanAccent,
                trackColor = GlassWhite
            )
            Spacer(Modifier.height(8.dp))
            Text("${(proficiency * 100).toInt()}% Mastery Level", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun SeriesCard(series: EnglishSeries, onStart: (String) -> Unit) {
    Surface(
        onClick = { onStart(series.id) },
        color = Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(series.color.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(series.icon, contentDescription = null, tint = series.color)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(series.title, color = TextWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(series.description, color = SoftGray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SoftGray)
        }
    }
}

data class EnglishSeries(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

fun getEnglishSeries() = listOf(
    EnglishSeries("foundation", "Foundation", "Greetings & Sentence Structure", Icons.Default.MenuBook, CyanAccent),
    EnglishSeries("intermediate", "Intermediate", "Contextual Interpretation", Icons.Default.RecordVoiceOver, ElectricBlue),
    EnglishSeries("advanced", "Advanced Mastery", "Persuasion & Academic Writing", Icons.Default.Gavel, Color.Magenta),
    EnglishSeries("history", "History Analysis", "Historical Document Interpretation", Icons.Default.HistoryEdu, Color.Yellow)
)
