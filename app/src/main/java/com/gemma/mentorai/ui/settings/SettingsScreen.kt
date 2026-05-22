package com.gemma.mentorai.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.R
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToOffline: () -> Unit,
    onNavigateToDiagnostics: () -> Unit,
    onNavigateToTrust: () -> Unit
) {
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
                        Text("System Configuration", fontWeight = FontWeight.ExtraBold)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                UserProfileSection()
            }

            item {
                SectionHeader("Neural Core")
            }
            item {
                SettingsItem("AI Language Model", "Gemma 3 (Local)", Icons.Default.Memory, CyanAccent)
            }
            item {
                SettingsItem("Neural Diagnostics", "Real-time AI Health", Icons.Default.BarChart, Color.Yellow, onClick = onNavigateToDiagnostics)
            }
            item {
                SettingsItem("Offline Intelligence", "Sync & Cache", Icons.Default.CloudOff, ElectricBlue, onClick = onNavigateToOffline)
            }
            item {
                SettingsItem("Knowledge Graph", "Context Memory", Icons.Default.Hub, Color.Magenta)
            }
            
            item {
                SectionHeader("User Interface")
            }
            item {
                SettingsItem("Interface Language", "English (Auto)", Icons.Default.Translate, CyanAccent)
            }
            item {
                SettingsItem("Voice Synthesis", "Natural Neural", Icons.Default.RecordVoiceOver, ElectricBlue)
            }

            item {
                SectionHeader("Security & Compliance")
            }
            item {
                SettingsItem("Biometric Unlock", "Enabled", Icons.Default.Fingerprint, Color.Green)
            }
            item {
                SettingsItem("Trust & Privacy", "Legal & Safety Center", Icons.Default.VerifiedUser, CyanAccent, onClick = onNavigateToTrust)
            }
            item {
                SettingsItem("Privacy Protocol", "Local Processing", Icons.Default.Shield, ElectricBlue)
            }
            
            item {
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassWhite),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Secure Log Out", color = Color.Red.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Gemma Mentor AI v4.0.0-PRO",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = SoftGray,
                    fontSize = 10.sp
                )
            }
            
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun UserProfileSection() {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ElectricBlue, CyanAccent))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = DeepBlack, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Archum Darchums", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Elite Mentor Plan", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = SoftGray, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        color = SoftGray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 8.dp, top = 8.dp)
    )
}

@Composable
fun SettingsItem(
    title: String, 
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit = {}
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = SoftGray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(20.dp))
        }
    }
}
