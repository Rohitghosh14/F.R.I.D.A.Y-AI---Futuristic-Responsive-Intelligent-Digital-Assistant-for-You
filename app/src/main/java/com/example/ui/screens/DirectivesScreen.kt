package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskEntity
import com.example.ui.FridayViewModel
import com.example.ui.components.HolographicVisualizer
import kotlinx.coroutines.launch

@Composable
fun DirectivesScreen(
    viewModel: FridayViewModel,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasks.collectAsState()
    var showCreatePrompt by remember { mutableStateOf(false) }

    // Group tasks by category status
    val pendingTasks = remember(tasks) { tasks.filter { it.status == "PENDING" } }
    val processingTasks = remember(tasks) { tasks.filter { it.status == "PROCESSING" } }
    val resolvedTasks = remember(tasks) { tasks.filter { it.status == "RESOLVED" } }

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
            // Left Column: Kanban columns grid (takes 2/3 space)
            Column(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Headers & Active mode triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Active Directives",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Protocol: Task Management & Execution",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1C1B1F))
                            .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = "KANBAN", color = themeColor, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }

                // Columns Grid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Pending Column
                    KanbanColumn(
                        title = "PENDING_",
                        count = pendingTasks.size.toString(),
                        tasks = pendingTasks,
                        themeColor = themeColor,
                        onCardClicked = { task -> viewModel.updateTaskStatus(task, "PROCESSING") },
                        modifier = Modifier.weight(1f)
                    )

                    // 2. Processing Column
                    KanbanColumn(
                        title = "PROCESSING_",
                        count = processingTasks.size.toString(),
                        tasks = processingTasks,
                        themeColor = themeColor,
                        onCardClicked = { task -> viewModel.updateTaskStatus(task, "RESOLVED") },
                        modifier = Modifier.weight(1f)
                    )

                    // 3. Resolved Column
                    KanbanColumn(
                        title = "RESOLVED_",
                        count = resolvedTasks.size.toString(),
                        tasks = resolvedTasks,
                        themeColor = themeColor,
                        onCardClicked = { task -> viewModel.updateTaskStatus(task, "PENDING") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Bottom row: Interactive Directives entry bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, themeColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = ">", color = themeColor, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(horizontal = 4.dp))
                    var taskTitleInput by remember { mutableStateOf("") }
                    TextField(
                        value = taskTitleInput,
                        onValueChange = { taskTitleInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Queue new directive...",
                                color = Color.White.copy(alpha = 0.2f),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    )
                    IconButton(
                        onClick = {
                            if (taskTitleInput.isNotBlank()) {
                                viewModel.createTask(taskTitleInput, "Offline system queued task", "DIAGNOSTICS", "NORMAL")
                                taskTitleInput = ""
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add directive", tint = themeColor)
                    }
                }
            }

            // Right Column: Diagnostic & schedule Widget Strip (takes 1/3 space)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Efficiency HUD Radial gauge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SYS_EFFICIENCY",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier.size(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Dial Canvas representation
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    style = Stroke(width = 6f)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(themeColor, themeColor.copy(alpha = 0.2f))),
                                    startAngle = -90f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    style = Stroke(width = 6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "94%", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "NOMINAL", color = themeColor, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "CPU: 42%", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "MEM: 18GB", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                // 2. Scheduled lists syncer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = "Calendar", tint = themeColor, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SCHEDULE_SYNC",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Events Timeline logs
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(themeColor)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(30.dp)
                                        .background(Color.White.copy(alpha = 0.1f))
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "14:00 - T-Minus 45m", color = themeColor, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "Stark Ind. Board Review", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "16:30", color = Color.White.copy(alpha = 0.3f), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "System Diagnostics Run", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KanbanColumn(
    title: String,
    count: String,
    tasks: List<TaskEntity>,
    themeColor: Color,
    onCardClicked: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1C1B1F).copy(alpha = 0.5f))
            .border(1.dp, Color(0x0DFFFFFF), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(
                        color = Color(0x11FFFFFF),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, color = themeColor, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(text = count, color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks) { task ->
                val isCritical = task.priority == "CRITICAL"
                val isProcessing = task.status == "PROCESSING"
                val isResolved = task.status == "RESOLVED"

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isCritical) Color(0x22FF5252) else Color(0xFF1C1B1F)
                        )
                        .border(
                            1.dp,
                            if (isCritical) Color(0x88FF5252) else if (isProcessing) themeColor else Color(0x11FFFFFF),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onCardClicked(task) }
                        .padding(8.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#TSK-${task.id}",
                                color = if (isCritical) Color.Red else Color.White.copy(alpha = 0.4f),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (isProcessing) {
                                Icon(imageVector = Icons.Default.Sync, contentDescription = "Active", tint = themeColor, modifier = Modifier.size(10.dp))
                            } else if (isResolved) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Done", tint = themeColor, modifier = Modifier.size(11.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.title,
                            color = if (isResolved) Color.White.copy(alpha = 0.4f) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (isResolved) TextDecoration.LineThrough else null
                        )
                        if (task.category.isNotEmpty() && !isResolved) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(text = task.category, color = Color.White.copy(alpha = 0.6f), fontSize = 7.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}
