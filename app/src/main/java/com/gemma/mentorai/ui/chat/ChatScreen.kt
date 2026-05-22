package com.gemma.mentorai.ui.chat

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.data.model.ChatMessage
import com.gemma.mentorai.data.model.MessageRole
import com.gemma.mentorai.ui.components.*
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val messages by viewModel.messages.collectAsState(initial = emptyList())
    val isTyping by viewModel.isTyping.collectAsState()
    val selectedImage by viewModel.selectedImage.collectAsState()
    var textState by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bitmap = if (Build.VERSION.SDK_INT < 28) {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, it)
            } else {
                val source = ImageDecoder.createSource(context.contentResolver, it)
                ImageDecoder.decodeBitmap(source)
            }
            viewModel.onImageSelected(bitmap)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        // --- CINEMATIC NEURAL ENVIRONMENT ---
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(DeepBlack, DarkPurple.copy(alpha = 0.4f), DeepBlack))
        ))

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "NEURAL INTERFACE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 4.sp,
                                    color = CyanAccent
                                )
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val pulseAlpha by rememberInfiniteTransition("pulse").animateFloat(
                                    initialValue = 0.4f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
                                    label = "pulse"
                                )
                                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(
                                    (if (isTyping) Color.Yellow else Color.Green).copy(alpha = pulseAlpha)
                                ))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "LINK SECURE: 128K ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = TextWhite.copy(alpha = 0.4f))
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextWhite)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                // --- CHAT STREAM ---
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    items(messages) { message ->
                        NeuralMessageBubble(message, isTyping && message == messages.lastOrNull())
                    }
                    if (isTyping && (messages.isEmpty() || messages.last().role == MessageRole.USER)) {
                        item { CinematicThinkingIndicator() }
                    }
                }

                // --- INPUT ARCHITECTURE ---
                IntelligenceInputBar(
                    text = textState,
                    onTextChange = { textState = it },
                    selectedImage = selectedImage,
                    onClearImage = { viewModel.onImageSelected(null) },
                    onSend = {
                        if (textState.isNotBlank()) {
                            viewModel.sendMessage(textState)
                            textState = ""
                        }
                    },
                    onAttachClick = { imagePickerLauncher.launch("image/*") }
                )
            }
        }
    }
}

@Composable
fun NeuralMessageBubble(message: ChatMessage, isLastAndStreaming: Boolean) {
    val isUser = message.role == MessageRole.USER
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, CyanAccent.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = CyanAccent, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(16.dp))
        }

        Box(modifier = Modifier.weight(1f, fill = false)) {
            if (isUser) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .border(1.dp, ElectricBlue.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .align(Alignment.CenterEnd)
                ) {
                    Text(
                        message.content, 
                        color = TextWhite, 
                        modifier = Modifier.padding(16.dp), 
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            } else {
                // Use the shared robust NeuralIntelligenceFeed
                NeuralIntelligenceFeed(
                    content = message.content,
                    isStreaming = isLastAndStreaming
                )
            }
        }
    }
}

@Composable
fun CinematicThinkingIndicator() {
    val alpha by rememberInfiniteTransition("thinking").animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "alpha"
    )

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 48.dp, top = 8.dp)) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CyanAccent.copy(alpha = alpha)))
        Spacer(Modifier.width(10.dp))
        Text(
            "SYNTHESIZING...",
            color = CyanAccent.copy(alpha = alpha),
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun IntelligenceInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    selectedImage: Bitmap?,
    onClearImage: () -> Unit,
    onSend: () -> Unit,
    onAttachClick: () -> Unit
) {
    Column {
        if (selectedImage != null) {
            Box(modifier = Modifier.padding(start = 24.dp, bottom = 12.dp)) {
                Image(
                    bitmap = selectedImage.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, CyanAccent, RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onClearImage,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp).background(Color.Black.copy(alpha = 0.7f), CircleShape).size(24.dp)
                ) { Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            }
        }

        Surface(
            color = DeepBlack,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
        ) {
            GlassCard(
                modifier = Modifier.padding(16.dp),
                borderColor = Color.White.copy(alpha = 0.1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                    IconButton(onClick = onAttachClick) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = CyanAccent)
                    }
                    TextField(
                        value = text,
                        onValueChange = onTextChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Consult Gemma Mentor...", color = SoftGray, fontSize = 15.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            cursorColor = CyanAccent
                        )
                    )
                    IconButton(
                        onClick = onSend,
                        enabled = text.isNotBlank(),
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = CyanAccent,
                            disabledContentColor = SoftGray.copy(alpha = 0.3f)
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    }
                }
            }
        }
    }
}
