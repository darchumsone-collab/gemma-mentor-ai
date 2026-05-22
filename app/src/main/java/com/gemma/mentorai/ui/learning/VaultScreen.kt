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
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.gemma.mentorai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    onBack: () -> Unit,
    viewModel: LearningViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("ALL", "DOCS", "SESSIONS", "SAVED")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("NEURAL VAULT", 
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 3.sp,
                            fontWeight = FontWeight.Black
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlack,
                    titleContentColor = ElectricBlue
                )
            )
        },
        containerColor = DeepBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(DeepBlack, Color(0xFF120422))))
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = CyanAccent,
                edgePadding = 24.dp,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CyanAccent
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(title, 
                                fontSize = 12.sp, 
                                fontWeight = if (selectedTab == index) FontWeight.Black else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 24.dp, bottom = 40.dp)
            ) {
                item {
                    VaultStorageStatus()
                }

                items(getMockVaultItems()) { item ->
                    VaultItemCard(item)
                }
            }
        }
    }
}

@Composable
fun VaultStorageStatus() {
    Surface(
        color = Color.White.copy(alpha = 0.02f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Storage, contentDescription = null, tint = SoftGray, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("PERSISTENT MEMORY", color = SoftGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { 0.34f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = ElectricBlue,
                trackColor = GlassWhite
            )
            Spacer(Modifier.height(8.dp))
            Text("2.4 GB / 10 GB SECURE STORAGE", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun VaultItemCard(item: VaultItem) {
    Surface(
        onClick = { },
        color = Color.White.copy(alpha = 0.04f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.03f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(item.color.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(item.timestamp, color = SoftGray, fontSize = 11.sp)
            }
            IconButton(onClick = { }) {
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = SoftGray)
            }
        }
    }
}

data class VaultItem(
    val title: String,
    val timestamp: String,
    val icon: ImageVector,
    val color: Color
)

fun getMockVaultItems() = listOf(
    VaultItem("Quantum Mechanics Lesson", "2 hours ago", Icons.Default.Science, CyanAccent),
    VaultItem("Financial Report Q4.pdf", "Yesterday", Icons.Default.Description, Color.Red),
    VaultItem("English Grammar Mastery", "3 days ago", Icons.Default.Translate, ElectricBlue),
    VaultItem("Career Roadmap: AI Engineer", "Last week", Icons.Default.Timeline, Color.Magenta),
    VaultItem("Personal Bio Research", "Oct 12", Icons.Default.Psychology, Color.Yellow)
)
