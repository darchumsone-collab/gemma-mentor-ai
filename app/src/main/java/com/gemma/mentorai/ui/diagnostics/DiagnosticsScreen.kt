package com.gemma.mentorai.ui.diagnostics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gemma.mentorai.data.remote.OllamaStatus
import com.gemma.mentorai.ui.components.GlassCard
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(
    onBack: () -> Unit,
    viewModel: GemmaDiagnosticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Neural Diagnostics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = CyanAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlack, titleContentColor = TextWhite)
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
                StatusCard(uiState)
            }

            item {
                SectionHeader("Network Topology")
            }
            item {
                DiagnosticItem("Endpoint", uiState.endpoint, Icons.Default.Router, ElectricBlue)
            }
            item {
                DiagnosticItem("Environment", if (uiState.isEmulator) "Android Emulator (10.0.2.2)" else "Physical Device", Icons.Default.CellTower, CyanAccent)
            }
            item {
                DiagnosticItem("Latency", "${uiState.latency}ms", Icons.Default.CheckCircle, Color.Green)
            }

            item {
                SectionHeader("Available Neural Models")
            }
            if (uiState.models.isEmpty()) {
                item {
                    Text("No local models detected via Ollama.", color = SoftGray, fontSize = 14.sp, modifier = Modifier.padding(8.dp))
                }
            } else {
                items(uiState.models) { model ->
                    DiagnosticItem("Model", model, Icons.Default.Memory, Color.Magenta)
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                Text(
                    "This panel monitors real-time connectivity between the Gemma Mentor app and your local Ollama instance. Ensure Ollama is running with CORS enabled.",
                    color = SoftGray.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun StatusCard(state: DiagnosticsState) {
    val (statusText, statusColor, statusIcon) = when (state.status) {
        OllamaStatus.CONNECTED -> Triple("CONNECTED", Color.Green, Icons.Default.CheckCircle)
        OllamaStatus.DISCONNECTED -> Triple("OFFLINE", Color.Red, Icons.Default.Error)
        OllamaStatus.CHECKING -> Triple("SYNCING...", CyanAccent, Icons.Default.Refresh)
        OllamaStatus.UNAVAILABLE -> Triple("UNREACHABLE", Color.Gray, Icons.Default.Error)
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(48.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Ollama Status", color = SoftGray, fontSize = 12.sp)
                Text(statusText, color = statusColor, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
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
fun DiagnosticItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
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
            Column {
                Text(label, color = SoftGray, fontSize = 11.sp)
                Text(value, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
