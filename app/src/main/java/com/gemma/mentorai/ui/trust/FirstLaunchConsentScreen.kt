package com.gemma.mentorai.ui.trust

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.R
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@Composable
fun FirstLaunchConsentScreen(
    onAccepted: () -> Unit,
    onViewPolicies: () -> Unit = {},
    viewModel: TrustViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))
            
            Image(
                painter = painterResource(id = R.drawable.gemma_logo),
                contentDescription = null,
                modifier = Modifier.size(80.dp)
            )

            Spacer(Modifier.height(24.dp))
            
            Text(
                text = "NEURAL TRUST PROTOCOL",
                color = TextWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Initializing secure educational environment",
                color = CyanAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            ConsentCard(
                icon = Icons.Default.AutoAwesome,
                title = "AI Tutoring Disclosure",
                description = "Gemma is an AI mentor. Responses are neural-generated and should be verified for critical accuracy.",
                accentColor = GoldAccent
            )

            ConsentCard(
                icon = Icons.Default.Mic,
                title = "Vocal Sync Permission",
                description = "Microphone access is used only during active conversation. Audio is processed locally for privacy.",
                accentColor = ElectricBlue
            )

            ConsentCard(
                icon = Icons.Default.Security,
                title = "Data & Privacy Summary",
                description = "We use AES-256 encryption. Your learning data is stored locally and synced securely to the cloud.",
                accentColor = CyanAccent
            )

            ConsentCard(
                icon = Icons.Default.Info,
                title = "Educational Disclaimer",
                description = "This platform is an assistant, not a substitute for formal professional or legal advice.",
                accentColor = SoftGray
            )

            Spacer(Modifier.height(40.dp))

            Text(
                text = "By selecting 'Accept & Continue', you agree to our Terms of Use and Privacy Policy.",
                color = SoftGray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.acceptAllCompliance()
                    onAccepted()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = DeepBlack)
                Spacer(Modifier.width(12.dp))
                Text("ACCEPT & CONTINUE", color = DeepBlack, fontWeight = FontWeight.ExtraBold)
            }

            TextButton(
                onClick = onViewPolicies,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text("VIEW FULL POLICIES", color = SoftGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
fun ConsentCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    accentColor: Color
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(description, color = SoftGray, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}
