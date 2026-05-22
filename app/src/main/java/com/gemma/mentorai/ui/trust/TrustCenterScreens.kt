package com.gemma.mentorai.ui.trust

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrustCenterScreen(
    onBack: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToAiTransparency: () -> Unit,
    onNavigateToVoiceConsent: () -> Unit,
    onNavigateToDataSafety: () -> Unit,
    onNavigateToLicenses: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trust & Compliance", fontWeight = FontWeight.ExtraBold) },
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
                Text(
                    "Your privacy and trust are the foundation of Gemma Mentor AI. Explore our safety protocols and legal frameworks below.",
                    color = SoftGray,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                TrustItem(
                    "Privacy Policy",
                    "How we protect and process your data.",
                    Icons.Default.Shield,
                    CyanAccent,
                    onNavigateToPrivacy
                )
            }
            item {
                TrustItem(
                    "Terms of Use",
                    "Our agreement for educational usage.",
                    Icons.Default.Description,
                    ElectricBlue,
                    onNavigateToTerms
                )
            }
            item {
                TrustItem(
                    "AI Transparency",
                    "Understanding AI-generated content.",
                    Icons.Default.AutoAwesome,
                    GoldAccent,
                    onNavigateToAiTransparency
                )
            }
            item {
                TrustItem(
                    "Voice & Mic Consent",
                    "Vocal Sync interaction protocols.",
                    Icons.Default.Mic,
                    ElectricBlue,
                    onNavigateToVoiceConsent
                )
            }
            item {
                TrustItem(
                    "Data & Safety",
                    "Security measures and local AI info.",
                    Icons.Default.Security,
                    CyanAccent,
                    onNavigateToDataSafety
                )
            }
            item {
                TrustItem(
                    "Open Source Licenses",
                    "Third-party libraries and frameworks.",
                    Icons.Default.Code,
                    SoftGray,
                    onNavigateToLicenses
                )
            }

            item {
                Spacer(Modifier.height(40.dp))
                Text(
                    "Compliance Version 4.0.0-PRO\nLast Updated: October 2024",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = SoftGray.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun TrustItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDetailScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable (ColumnScope.() -> Unit)
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple)))
                .padding(20.dp)
                .verticalScroll(scrollState)
        ) {
            content()
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun LegalSection(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            text = title.uppercase(),
            color = CyanAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            color = TextWhite.copy(alpha = 0.9f),
            fontSize = 15.sp,
            lineHeight = 24.sp
        )
    }
}
