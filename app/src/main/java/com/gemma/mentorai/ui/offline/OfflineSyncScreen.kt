package com.gemma.mentorai.ui.offline

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineSyncScreen(
    onBack: () -> Unit,
    viewModel: OfflineSyncViewModel = hiltViewModel()
) {
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncProgress by viewModel.syncProgress.collectAsState()
    val isGemma2BReady by viewModel.isGemma2BReady.collectAsState()
    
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
                        Text("Neural Sync Engine", fontWeight = FontWeight.ExtraBold)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(DeepBlack, DarkPurple)))
                .padding(20.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(CyanAccent.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = CyanAccent)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Global Sync State: ${if (isSyncing) "Syncing..." else "Optimized"}", color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("128MB local cache active", color = SoftGray, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Text("On-Device AI Models", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))

            ModelItem(
                name = "Gemma 4 (2B-IT-Quant)", 
                size = "4.2 GB", 
                isDownloaded = isGemma2BReady, 
                status = if (isGemma2BReady) "Active" else "Available",
                onDownloadClick = { viewModel.downloadGemma2B() }
            )
            Spacer(Modifier.height(12.dp))
            ModelItem("Gemma 4 (7B-IT-Quant)", "8.1 GB", isDownloaded = false, status = "Cloud Only")
            Spacer(Modifier.height(12.dp))
            ModelItem("Whisper V3 Turbo (Speech)", "650 MB", isDownloaded = true, status = "Active")

            Spacer(Modifier.height(32.dp))

            Text("Differential Knowledge Sync", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SyncRow("Learning History", if (syncProgress >= 0.4f) "Synced" else "Waiting", if (syncProgress >= 0.4f) CyanAccent else Color.Yellow)
                    SyncRow("Productivity Logs", if (syncProgress >= 0.7f) "Synced" else "Waiting", if (syncProgress >= 0.7f) CyanAccent else Color.Yellow)
                    SyncRow("Document Index", if (syncProgress >= 1.0f) "Synced" else "Pending", if (syncProgress >= 1.0f) CyanAccent else Color.Yellow)
                }
            }
            
            Spacer(Modifier.weight(1f))

            if (isSyncing) {
                LinearProgressIndicator(
                    progress = { syncProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = CyanAccent,
                    trackColor = GlassWhite
                )
                Spacer(Modifier.height(16.dp))
            }
            
            Button(
                onClick = { viewModel.executeGlobalSync() },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                enabled = !isSyncing,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(color = TextWhite, modifier = Modifier.size(24.dp))
                } else {
                    Text("Execute Global Sync", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun SyncRow(label: String, state: String, color: Color) {
    Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = color.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = SoftGray, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(state, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ModelItem(
    name: String, 
    size: String, 
    isDownloaded: Boolean, 
    status: String,
    onDownloadClick: () -> Unit = {}
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = TextWhite, fontWeight = FontWeight.Bold)
                Text(size, color = SoftGray, fontSize = 12.sp)
            }
            Surface(
                color = (if (isDownloaded) CyanAccent else GlassWhite).copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(1.dp, (if (isDownloaded) CyanAccent else GlassWhite).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            ) {
                Text(
                    status,
                    color = if (isDownloaded) CyanAccent else SoftGray,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            if (!isDownloaded) {
                Spacer(Modifier.width(12.dp))
                IconButton(onClick = onDownloadClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Download, contentDescription = "Download", tint = ElectricBlue)
                }
            }
        }
    }
}
