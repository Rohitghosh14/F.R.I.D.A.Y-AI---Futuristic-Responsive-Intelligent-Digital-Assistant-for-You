package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.ExtensionEntity
import com.example.ui.FridayViewModel

@Composable
fun ExtensionsScreen(
    viewModel: FridayViewModel,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val extensions by viewModel.extensions.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") } // "ALL", "PRODUCTIVITY", "SECURITY", "DEVELOPER"

    val filteredExtensions = remember(extensions, searchQuery, selectedCategory) {
        extensions.filter { ext ->
            val matchesSearch = ext.name.contains(searchQuery, ignoreCase = true) || ext.description.contains(searchQuery, ignoreCase = true)
            val matchesCat = if (selectedCategory == "ALL") true else ext.category.uppercase() == selectedCategory
            matchesSearch && matchesCat
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0510))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(bottom = 70.dp) // height of safe navigation bottom bar
        ) {
            // Header search & metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Extension Hub",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(themeColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MARKETPLACE.INDEX_ACTIVE",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Search inputs
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search Extensions...", color = Color.White.copy(alpha = 0.2f), fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                            singleLine = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Filter pills row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExtensionFilterPill("ALL", selectedCategory == "ALL", themeColor) { selectedCategory = "ALL" }
                ExtensionFilterPill("PRODUCTIVITY", selectedCategory == "PRODUCTIVITY", themeColor) { selectedCategory = "PRODUCTIVITY" }
                ExtensionFilterPill("SECURITY", selectedCategory == "SECURITY", themeColor) { selectedCategory = "SECURITY" }
                ExtensionFilterPill("DEVELOPER", selectedCategory == "DEVELOPER", themeColor) { selectedCategory = "DEVELOPER" }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Adaptive Card Grid view of Marketplace Extensions
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 180.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredExtensions) { ext ->
                    ExtensionCard(ext, themeColor) {
                        viewModel.toggleExtensionInstallation(ext)
                    }
                }
            }
        }
    }
}

@Composable
fun ExtensionFilterPill(
    name: String,
    isActive: Boolean,
    themeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (isActive) themeColor.copy(alpha = 0.2f) else Color(0xFF1C1B1F))
            .border(1.dp, if (isActive) themeColor else Color(0x11FFFFFF), RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = name,
            color = if (isActive) themeColor else Color.White.copy(alpha = 0.5f),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ExtensionCard(
    ext: ExtensionEntity,
    themeColor: Color,
    onInstallClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1C1B1F))
            .border(1.dp, if (ext.isInstalled) themeColor.copy(alpha = 0.4f) else Color(0x0DFFFFFF), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Icon representation
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x15FFFFFF))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (ext.iconName) {
                        "partly_cloudy_day" -> Icons.Default.Cloud
                        "terminal" -> Icons.Default.Terminal
                        "lock" -> Icons.Default.Lock
                        "qr_code_scanner" -> Icons.Default.QrCodeScanner
                        "translate" -> Icons.Default.Translate
                        "calculate" -> Icons.Default.Calculate
                        "content_paste" -> Icons.Default.ContentPaste
                        else -> Icons.Default.Newspaper
                    }
                    Icon(imageVector = icon, contentDescription = ext.name, tint = themeColor, modifier = Modifier.size(18.dp))
                }

                // Button state switch
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (ext.isInstalled) themeColor.copy(alpha = 0.2f) else themeColor)
                        .clickable(onClick = onInstallClicked)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (ext.isInstalled) "ACTIVE" else "INSTALL",
                        color = if (ext.isInstalled) themeColor else Color.Black,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = ext.name,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = ext.description,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ext.version,
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = ext.category.uppercase(),
                    color = themeColor.copy(alpha = 0.6f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
