package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FridayViewModel

@Composable
fun StudyScreen(
    viewModel: FridayViewModel,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    var activeModeTool by remember { mutableStateOf("SUMMARY") } // "SUMMARY", "FLASHCARDS", "TEXT"
    var askInputText by remember { mutableStateOf("") }
    var summaryResponseText by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0510))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .padding(bottom = 70.dp), // Safe nav bottom bar
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Panel: Document knowledge base selector
            Column(
                modifier = Modifier
                    .width(160.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1B1F))
                    .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.FolderSpecial, contentDescription = "Knowledge", tint = themeColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "KNOWLEDGE BASE",
                        color = themeColor,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // PDF 1
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x0AFFFFFF))
                        .clickable {
                            summaryResponseText = "Quantum Mechanics is a fundamental theory in physics that provides a description of the physical properties of nature at the scale of atoms and subatomic particles. It is the foundation of all quantum physics including quantum chemistry, quantum field theory, quantum technology, and quantum information science."
                        }
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(text = "Quantum_Mechanics_Ch4.pdf", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, maxLines = 1)
                            Text(text = "Parsed 2h ago", color = Color.White.copy(alpha = 0.3f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // MD 1 (Active)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(themeColor.copy(alpha = 0.15f))
                        .border(1.dp, themeColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .clickable {
                            summaryResponseText = "This draft covers neural networking structures including nodes, input/output structures, hidden layers, weights, thresholds, and activation models. The target activation functions like ReLU (Rectified Linear Unit) are modeled using f(x) = max(0, x)."
                        }
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Description, contentDescription = "MD", tint = themeColor, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(text = "Neural_Networks_Draft.md", color = themeColor, fontSize = 10.sp, maxLines = 1)
                            Text(text = "Active Context", color = themeColor.copy(alpha = 0.6f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            // Center Panel: Study Workbench editor
            Column(
                modifier = Modifier
                    .weight(1.8f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Floating Toolbar options
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudyToolbarOption("HIGHLIGHT", activeModeTool == "HIGHLIGHT", themeColor) {
                        activeModeTool = "HIGHLIGHT"
                    }
                    Divider(modifier = Modifier.width(1.dp).height(12.dp), color = Color.White.copy(alpha = 0.1f))
                    StudyToolbarOption("SUMMARIZE", activeModeTool == "SUMMARY", themeColor) {
                        activeModeTool = "SUMMARY"
                    }
                    Divider(modifier = Modifier.width(1.dp).height(12.dp), color = Color.White.copy(alpha = 0.1f))
                    StudyToolbarOption("FLASHCARDS", activeModeTool == "FLASHCARDS", themeColor) {
                        activeModeTool = "FLASHCARDS"
                    }
                }

                // Main Reading block canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        when (activeModeTool) {
                            "SUMMARY" -> {
                                Text(text = "DOCUMENT ANALYSIS SUMMARY", color = themeColor, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (summaryResponseText.isEmpty()) "Select a knowledge file from your catalog to trigger immediate automated F.R.I.D.A.Y compilation." else summaryResponseText,
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                            "FLASHCARDS" -> {
                                Text(text = "GENERATED ACTIVE RECALL CARDS", color = themeColor, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                FlashcardWidget("CARD #01: What is the ReLU formula?", "f(x) = max(0, x). Activates node weights based on positive linear logic.", themeColor)
                                Spacer(modifier = Modifier.height(10.dp))
                                FlashcardWidget("CARD #02: Define Quantum Entanglement", "Spooky action at a distance where particles synchronize state variables regardless of metric distance.", themeColor)
                            }
                            else -> {
                                Text(text = "HIGHLIGHTS LABELS", color = themeColor, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "> Activation Function: f(x) = max(0, x) // ReLU", color = themeColor, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }

            // Right Panel: Assistant chat query interaction pane
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1B1F))
                    .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x0DFFFFFF))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "F.R.I.D.A.Y. ANALYST",
                            color = themeColor,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(imageVector = Icons.Default.GraphicEq, contentDescription = "Equaliser", tint = themeColor, modifier = Modifier.size(12.dp))
                    }
                }

                // Chat Log body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A0510))
                            .border(1.dp, Color(0x0DFFFFFF), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "I've analyzed the draft. Would you like me to generate a detailed summary or extract key definitions for active recall flashcards?",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }

                // Prompt Input Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x11FFFFFF))
                        .drawBehind {
                            drawLine(
                                color = Color(0x11FFFFFF),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = ">", color = themeColor, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
                    TextField(
                        value = askInputText,
                        onValueChange = { askInputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Ask questions...",
                                color = Color.White.copy(alpha = 0.2f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    )
                    IconButton(
                        onClick = {
                            if (askInputText.isNotBlank()) {
                                viewModel.runSystemCommand(askInputText)
                                askInputText = ""
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = themeColor, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun StudyToolbarOption(
    name: String,
    isActive: Boolean,
    themeColor: Color,
    onClick: () -> Unit
) {
    Text(
        text = name,
        color = if (isActive) themeColor else Color.White.copy(alpha = 0.4f),
        fontSize = 11.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    )
}

@Composable
fun FlashcardWidget(
    question: String,
    answer: String,
    themeColor: Color
) {
    var isRevealed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0A0510))
            .border(1.dp, if (isRevealed) themeColor else Color(0x11FFFFFF), RoundedCornerShape(8.dp))
            .clickable { isRevealed = !isRevealed }
            .padding(12.dp)
    ) {
        Column {
            Text(text = question, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isRevealed) answer else "Click card context node to reveal answer key.",
                color = if (isRevealed) Color.White.copy(alpha = 0.8f) else themeColor,
                fontSize = 11.sp,
                fontFamily = if (isRevealed) FontFamily.Default else FontFamily.Monospace
            )
        }
    }
}
