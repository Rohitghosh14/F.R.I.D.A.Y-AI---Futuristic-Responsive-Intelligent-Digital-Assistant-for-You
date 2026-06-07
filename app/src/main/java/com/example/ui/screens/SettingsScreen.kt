package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FridayViewModel

@Composable
fun SettingsScreen(
    viewModel: FridayViewModel,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val activePersona by viewModel.persona.collectAsState()
    val cloudSync by viewModel.cloudSyncEnabled.collectAsState()
    val anonymization by viewModel.dataAnonymizationEnabled.collectAsState()

    val coreTemp by viewModel.coreTemp.collectAsState()
    val latency by viewModel.neuralLatency.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0510))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(bottom = 70.dp) // Height safe height spacing nav
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column {
                Text(
                    text = "System Configuration",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Manage F.R.I.D.A.Y. operating parameters and neural links.",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Persona Selector bento card panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1B1F))
                    .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Neural Persona Selector",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(imageVector = Icons.Default.RecordVoiceOver, contentDescription = "Voice selection", tint = themeColor, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // JARVIS Option card layout selector
                        val activeJarvis = activePersona == "JARVIS"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (activeJarvis) Color(0xFF00daf3).copy(alpha = 0.1f) else Color(0xFF0A0510))
                                .border(1.dp, if (activeJarvis) Color(0xFF00daf3) else Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { viewModel.setPersona("JARVIS") }
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Memory, contentDescription = "JARVIS Selector", tint = Color(0xFF00daf3), modifier = Modifier.size(18.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, if (activeJarvis) Color(0xFF00daf3) else Color.White.copy(alpha = 0.4f), CircleShape)
                                            .background(if (activeJarvis) Color(0xFF00daf3) else Color.Transparent)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "J.A.R.V.I.S. Protocol", color = Color(0xFF00daf3), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "Male harmonic. Analytical, formal, cyan acoustic signature.", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, lineHeight = 12.sp)
                            }
                        }

                        // FRIDAY Option card layout selector
                        val activeFriday = activePersona == "FRIDAY"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (activeFriday) Color(0xFFf8acff).copy(alpha = 0.1f) else Color(0xFF0A0510))
                                .border(1.dp, if (activeFriday) Color(0xFFf8acff) else Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { viewModel.setPersona("FRIDAY") }
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "FRIDAY Selector", tint = Color(0xFFf8acff), modifier = Modifier.size(18.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, if (activeFriday) Color(0xFFf8acff) else Color.White.copy(alpha = 0.4f), CircleShape)
                                            .background(if (activeFriday) Color(0xFFf8acff) else Color.Transparent)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "F.R.I.D.A.Y. Core", color = Color(0xFFf8acff), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "Female dynamic. Intuitive, responsive, magenta acoustic signature.", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, lineHeight = 12.sp)
                            }
                        }
                    }
                }
            }

            // Sync, Security, Extensions switches block card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1B1F))
                    .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
            ) {
                Column {
                    // Item 1: Cloud processing sync
                    SettingSwitchRow(
                        icon = Icons.Default.CloudSync,
                        title = "Cloud Processing Sync",
                        subtitle = "Allow remote neural network offloading for complex tasks.",
                        checked = cloudSync,
                        color = themeColor,
                        onCheckedChange = { viewModel.setCloudSync(it) }
                    )
                    Divider(color = Color.White.copy(alpha = 0.05f))

                    // Item 2: Data Anonymization
                    SettingSwitchRow(
                        icon = Icons.Default.Security,
                        title = "Data Anonymization",
                        subtitle = "Scrub PII from local memory before quantum storage.",
                        checked = anonymization,
                        color = themeColor,
                        onCheckedChange = { viewModel.setDataAnonymization(it) }
                    )
                }
            }

            // Bento row 3: Diagnostic progress sliders & customization card matrices preview
            Row(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Diagnostics Sliders widget
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "DIAGNOSTIC",
                            color = themeColor,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Sliders indicator bar 1
                        Text(text = "Core Temp: ${coreTemp}°C", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        LinearProgressIndicator(
                            progress = { (coreTemp / 100f).coerceIn(0.1f, 0.9f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = themeColor,
                            trackColor = Color.White.copy(alpha = 0.05f)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Sliders indicator bar 2
                        Text(text = "Neural Latency: ${latency}ms", color = Color.Yellow, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        LinearProgressIndicator(
                            progress = { (latency / 50f).coerceIn(0.1f, 0.9f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color.Yellow,
                            trackColor = Color.White.copy(alpha = 0.05f)
                        )
                    }
                }

                // Interactive overrides preview box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxHeight()) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Visual Override", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Icon(imageVector = Icons.Default.Palette, contentDescription = "Palette", tint = themeColor, modifier = Modifier.size(12.dp))
                        }

                        // Matrix layout simulation
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(6.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(0.85f).height(4.dp).background(themeColor.copy(alpha = 0.4f)))
                            Box(modifier = Modifier.fillMaxWidth(0.5f).height(3.dp).background(Color.White.copy(alpha = 0.2f)))
                            Box(modifier = Modifier.fillMaxWidth(0.6f).height(3.dp).background(Color.White.copy(alpha = 0.1f)))
                        }

                        Button(
                            onClick = { },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(text = "Customize Matrix", color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    color: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = subtitle, color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, lineHeight = 12.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = color,
                uncheckedThumbColor = Color.White.copy(alpha = 0.4f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}
