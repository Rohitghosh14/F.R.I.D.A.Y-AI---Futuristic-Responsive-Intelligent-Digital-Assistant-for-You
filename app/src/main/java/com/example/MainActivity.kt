package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FridayViewModel
import com.example.ui.FridayViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FridayViewModel by viewModels {
        FridayViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FridayAppContent(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridayAppContent(viewModel: FridayViewModel) {
    // Collect settings to dynamically change the global scifi accent theme colors
    val persona by viewModel.persona.collectAsState()
    val themeAccentColor = remember(persona) {
        if (persona == "JARVIS") {
            Color(0xFF00DAF3) // J.A.R.V.I.S Cyan
        } else {
            Color(0xFFF8ACFF) // F.R.I.D.A.Y Violet Magenta
        }
    }

    var selectedTab by remember { mutableStateOf("ASSISTANT") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "SYS_HUD_v1.0",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (persona == "JARVIS") "J.A.R.V.I.S. PROTOCOL" else "F.R.I.D.A.Y. CORE",
                                color = themeAccentColor,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Text(
                                text = "98% SYNC",
                                color = themeAccentColor,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "STABLE SECURED",
                                color = Color.White.copy(alpha = 0.3f),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1C1B1F),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1C1B1F),
                contentColor = Color.White,
                tonalElevation = 8.dp
            ) {
                // Tab 1: Assistant
                NavigationBarItem(
                    selected = selectedTab == "ASSISTANT",
                    onClick = { selectedTab = "ASSISTANT" },
                    icon = { Icon(imageVector = Icons.Default.GraphicEq, contentDescription = "Voice Assistant") },
                    label = { Text("Assistant", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )

                // Tab 2: Notes
                NavigationBarItem(
                    selected = selectedTab == "NOTES",
                    onClick = { selectedTab = "NOTES" },
                    icon = { Icon(imageVector = Icons.Default.FolderOpen, contentDescription = "Work documents") },
                    label = { Text("Notes", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )

                // Tab 3: Directives
                NavigationBarItem(
                    selected = selectedTab == "DIRECTIVES",
                    onClick = { selectedTab = "DIRECTIVES" },
                    icon = { Icon(imageVector = Icons.Default.Checklist, contentDescription = "Directives") },
                    label = { Text("Directives", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )

                // Tab 4: Study
                NavigationBarItem(
                    selected = selectedTab == "STUDY",
                    onClick = { selectedTab = "STUDY" },
                    icon = { Icon(imageVector = Icons.Default.HomeWork, contentDescription = "Study focus") },
                    label = { Text("NotebookLM", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )

                // Tab 5: Extensions
                NavigationBarItem(
                    selected = selectedTab == "EXTENSIONS",
                    onClick = { selectedTab = "EXTENSIONS" },
                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Extensions Hub") },
                    label = { Text("Extensions", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )

                // Tab 6: Analytics
                NavigationBarItem(
                    selected = selectedTab == "ANALYTICS",
                    onClick = { selectedTab = "ANALYTICS" },
                    icon = { Icon(imageVector = Icons.Default.StackedLineChart, contentDescription = "Telemetry") },
                    label = { Text("Telemetry", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )

                // Tab 7: Settings
                NavigationBarItem(
                    selected = selectedTab == "SETTINGS",
                    onClick = { selectedTab = "SETTINGS" },
                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Config") },
                    label = { Text("Settings", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = themeAccentColor,
                        selectedTextColor = themeAccentColor,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = themeAccentColor.copy(alpha = 0.15f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0A0510))
        ) {
            when (selectedTab) {
                "ASSISTANT" -> AssistantScreen(viewModel = viewModel, themeColor = themeAccentColor)
                "NOTES" -> NotesScreen(viewModel = viewModel, themeColor = themeAccentColor)
                "DIRECTIVES" -> DirectivesScreen(viewModel = viewModel, themeColor = themeAccentColor)
                "STUDY" -> StudyScreen(viewModel = viewModel, themeColor = themeAccentColor)
                "EXTENSIONS" -> ExtensionsScreen(viewModel = viewModel, themeColor = themeAccentColor)
                "ANALYTICS" -> AnalyticsScreen(viewModel = viewModel, themeColor = themeAccentColor)
                "SETTINGS" -> SettingsScreen(viewModel = viewModel, themeColor = themeAccentColor)
            }
        }
    }
}
