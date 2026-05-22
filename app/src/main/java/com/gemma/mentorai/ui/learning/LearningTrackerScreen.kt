package com.gemma.mentorai.ui.learning

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.R
import com.gemma.mentorai.data.model.SkillProgress
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningTrackerScreen(
    onBack: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    viewModel: LearningTrackerViewModel = hiltViewModel()
) {
    val userProgress by viewModel.userProgress.collectAsState()
    val skills by viewModel.skills.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.gemma_icon),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text("Neural Growth Tracker", fontWeight = FontWeight.ExtraBold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple)))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text("Cognitive Mastery", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { (userProgress.experiencePoints % 1000) / 1000f },
                                modifier = Modifier.size(80.dp),
                                color = ElectricBlue,
                                trackColor = GlassWhite,
                                strokeWidth = 8.dp,
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                            Text("Lv ${userProgress.level}", color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(24.dp))
                        Column {
                            Text("${userProgress.experiencePoints} XP", color = TextWhite, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Gemma Mentor Rank: Elite", color = SoftGray, fontSize = 14.sp)
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (userProgress.experiencePoints % 1000) / 1000f },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                color = CyanAccent,
                                trackColor = GlassWhite
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onNavigateToQuiz,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, tint = DeepBlack)
                    Spacer(Modifier.width(12.dp))
                    Text("Take Knowledge Check", color = DeepBlack, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Text("Skill Proficiency", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    skills.forEach { skill ->
                        SkillBar(skill)
                    }
                }
            }

            item {
                Text("Elite Achievements", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    item { AchievementCard("Polyglot Master", Icons.Default.Language, CyanAccent) }
                    item { AchievementCard("Deep Work Guru", Icons.Default.Psychology, ElectricBlue) }
                    item { AchievementCard("Context King", Icons.Default.Memory, Color.Magenta) }
                    item { AchievementCard("Offline Warrior", Icons.Default.WifiOff, SoftGray) }
                }
            }
            
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun SkillBar(skill: SkillProgress) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(skill.name, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("${(skill.progress * 100).toInt()}%", color = skill.color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { skill.progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = skill.color,
            trackColor = GlassWhite
        )
    }
}

@Composable
fun AchievementCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassWhite)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
