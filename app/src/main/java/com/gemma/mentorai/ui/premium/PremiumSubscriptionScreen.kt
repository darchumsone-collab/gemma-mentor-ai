package com.gemma.mentorai.ui.premium

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemma.mentorai.R
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@Composable
fun PremiumSubscriptionScreen(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple, ElectricBlue.copy(alpha = 0.2f))))
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhite)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))
            
            Image(
                painter = painterResource(id = R.drawable.gemma_logo),
                contentDescription = null,
                modifier = Modifier.height(60.dp)
            )
            
            Spacer(Modifier.height(16.dp))
            
            Text(
                "Gemma Pro",
                color = CyanAccent,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Unlock your full potential with AI",
                color = TextWhite,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PremiumFeatureItem("Advanced Gemma 4 Models")
                    PremiumFeatureItem("Unlimited Offline Mode")
                    PremiumFeatureItem("Long-context Document Analysis")
                    PremiumFeatureItem("Priority AI Voice Responses")
                    PremiumFeatureItem("Personalized Career Roadmaps")
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "Choose Your Plan",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PlanCard("Monthly", "$9.99", Modifier.weight(1f))
                PlanCard("Yearly", "$89.99", Modifier.weight(1f), isBestValue = true)
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Start Free Trial", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            
            Text(
                "Cancel anytime. Terms apply.",
                color = SoftGray,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun PremiumFeatureItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, color = TextWhite, fontSize = 14.sp)
    }
}

@Composable
fun PlanCard(name: String, price: String, modifier: Modifier, isBestValue: Boolean = false) {
    Box(modifier = modifier) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isBestValue) Modifier.background(ElectricBlue.copy(alpha = 0.1f), RoundedCornerShape(24.dp)) else Modifier)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(name, color = SoftGray, fontSize = 14.sp)
                Text(price, color = TextWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (isBestValue) {
                    Text("Best Value", color = CyanAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
