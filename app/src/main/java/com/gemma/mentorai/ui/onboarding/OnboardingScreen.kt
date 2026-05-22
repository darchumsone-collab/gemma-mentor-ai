package com.gemma.mentorai.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var currentPage by remember { mutableIntStateOf(0) }
    var userName by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedMode by remember { mutableStateOf("Intermediate") }
    
    val languages = listOf(
        "English", "French", "Swahili", 
        "Igbo", "Yoruba", "Lingala", 
        "Hausa", "Spanish", "Portuguese", "Arabic"
    )
    val modes = listOf("Beginner", "Intermediate", "Advanced", "Immersion")

    val pages = remember {
        listOf(
            OnboardingPage(
                "Intelligence Everywhere",
                "Gemma Mentor brings world-class AI coaching to everyone, everywhere—even without an internet connection.",
                ElectricBlue,
                R.drawable.gemma_logo
            ),
            OnboardingPage(
                "Neural Identity",
                "What should I call you as we begin your journey?",
                CyanAccent,
                R.drawable.gemma_icon,
                isIdentityPage = true
            ),
            OnboardingPage(
                "Linguistic Adaptation",
                "What language would you like to learn and communicate in?",
                Color.Magenta,
                R.drawable.gemma_icon,
                isLanguagePage = true
            ),
            OnboardingPage(
                "Cognitive Intensity",
                "Select your learning mode to calibrate Gemma's educational depth.",
                ElectricBlue,
                R.drawable.gemma_icon,
                isModePage = true
            )
        )
    }

    val page = pages[currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Content Area - Flexible weight to push button down
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentPage,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (fadeIn() + slideInHorizontally { it }).togetherWith(fadeOut() + slideOutHorizontally { -it })
                        } else {
                            (fadeIn() + slideInHorizontally { -it }).togetherWith(fadeOut() + slideOutHorizontally { it })
                        }
                    },
                    label = "onboarding_animation"
                ) { pageIndex ->
                    val pageData = pages[pageIndex]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(Modifier.height(48.dp))
                        
                        Image(
                            painter = painterResource(id = pageData.imageRes),
                            contentDescription = null,
                            modifier = Modifier.size(150.dp)
                        )

                        Spacer(Modifier.height(32.dp))
                        
                        Text(
                            text = pageData.title,
                            color = TextWhite,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(Modifier.height(16.dp))
                        
                        Text(
                            text = pageData.description,
                            color = SoftGray,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )

                        Spacer(Modifier.height(32.dp))

                        if (pageData.isIdentityPage) {
                            OutlinedTextField(
                                value = userName,
                                onValueChange = { userName = it },
                                placeholder = { Text("Enter your name", color = SoftGray) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    focusedBorderColor = CyanAccent,
                                    unfocusedBorderColor = GlassWhite
                                ),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )
                        }

                        if (pageData.isLanguagePage) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                languages.chunked(2).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        row.forEach { lang ->
                                            val isSelected = selectedLanguage == lang
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) Color.Magenta else GlassWhite)
                                                    .clickable { selectedLanguage = lang }
                                                    .padding(12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(lang, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (pageData.isModePage) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                modes.forEach { mode ->
                                    val isSelected = selectedMode == mode
                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedMode = mode }
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) ElectricBlue else Color.Transparent,
                                                shape = RoundedCornerShape(24.dp)
                                            ),
                                        isSelected = isSelected,
                                        borderColor = if (isSelected) ElectricBlue else Color.Transparent
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedMode = mode },
                                                colors = RadioButtonDefaults.colors(selectedColor = ElectricBlue)
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(mode, color = TextWhite, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = when(mode) {
                                                        "Beginner" -> "Full support & simplified language."
                                                        "Intermediate" -> "Balanced dual-language guidance."
                                                        "Advanced" -> "Technical depth & complex nuances."
                                                        else -> "95% target language focus."
                                                    },
                                                    color = SoftGray,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(48.dp))
                    }
                }
            }

            // Fixed Button Area at the bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
            ) {
                Button(
                    onClick = {
                        if (currentPage < pages.size - 1) {
                            if (pages[currentPage].isIdentityPage && userName.isBlank()) return@Button
                            currentPage++
                        } else {
                            viewModel.completeOnboarding(userName, selectedLanguage, selectedMode)
                            onFinished()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = page.color),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = if (currentPage < pages.size - 1) "Next" else "Synchronize Gemma",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (page.color == CyanAccent) DeepBlack else TextWhite
                    )
                }
            }
        }
    }
}

data class OnboardingPage(
    val title: String, 
    val description: String, 
    val color: Color,
    val imageRes: Int,
    val isIdentityPage: Boolean = false,
    val isLanguagePage: Boolean = false,
    val isModePage: Boolean = false
)
