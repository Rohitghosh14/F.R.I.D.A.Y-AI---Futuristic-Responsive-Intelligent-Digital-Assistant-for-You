package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FridayViewModel

@Composable
fun AnalyticsScreen(
    viewModel: FridayViewModel,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val cpuLoad by viewModel.cpuLoad.collectAsState()
    val memoryAlloc by viewModel.memoryAlloc.collectAsState()
    val uptimeString by viewModel.uptimeString.collectAsState()

    // Slide reveals animation factor
    val transition = rememberInfiniteTransition(label = "chartsPulse")
    val animProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "anim"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0510))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(bottom = 70.dp) // safenav bar height spacing
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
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
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "ANALYTICS_CORE",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "> SYSTEM PERFORMANCE & USER METRICS",
                        color = themeColor,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(themeColor.copy(alpha = 0.2f))
                            .border(0.5.dp, themeColor, RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "LIVE_DATA", color = themeColor, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Stripped telemetry horizontal summary card panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1B1F))
                    .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryItem(
                    icon = Icons.Default.Memory,
                    label = "CPU LOAD",
                    value = String.format("%.1f%%", cpuLoad),
                    status = "STABLE",
                    color = themeColor,
                    modifier = Modifier.weight(1f)
                )
                TelemetryItem(
                    icon = Icons.Default.Storage,
                    label = "MEM ALLOC",
                    value = String.format("%.2f GB", memoryAlloc),
                    status = "OPT",
                    color = Color.Magenta,
                    modifier = Modifier.weight(1f)
                )
                TelemetryItem(
                    icon = Icons.Default.Schedule,
                    label = "UPTIME",
                    value = uptimeString,
                    status = "NOMINAL",
                    color = themeColor,
                    modifier = Modifier.weight(1.2f)
                )
            }

            // Bento row 1: Productivity radial arc & task completion spline curves
            Row(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Productivity radial gauge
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
                            text = "PRODUCTIVITY INDEX",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(90.dp)) {
                                drawArc(
                                    color = Color.White.copy(alpha = 0.05f),
                                    startAngle = -210f,
                                    sweepAngle = 240f,
                                    useCenter = false,
                                    style = Stroke(width = 15f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.horizontalGradient(listOf(themeColor, Color.White)),
                                    startAngle = -210f,
                                    sweepAngle = 200f * animProgress,
                                    useCenter = false,
                                    style = Stroke(width = 15f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "84", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "SCORE", color = themeColor, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                //Spline Line Chart (Task CompletionSpline velocity)
                Box(
                    modifier = Modifier
                        .weight(1.8f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "TASK VELOCITY SPLINE",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom drawn line curve path
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            // Grid gridlines
                            val gridCount = 4
                            for (i in 0..gridCount) {
                                val y = (size.height / gridCount) * i
                                drawLine(
                                    color = Color.White.copy(alpha = 0.03f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f
                                )
                            }

                            // Spline curve coordinates
                            val points = listOf(
                                Offset(0f, size.height * 0.82f),
                                Offset(size.width * 0.25f, size.height * 0.45f),
                                Offset(size.width * 0.5f, size.height * 0.75f),
                                Offset(size.width * 0.75f, size.height * 0.22f),
                                Offset(size.width, size.height * 0.15f)
                            )

                            // Spline curve Path
                            val path = Path().apply {
                                moveTo(points[0].x, points[0].y)
                                cubicTo(
                                    points[0].x + 40f, points[0].y - 30f,
                                    points[1].x - 40f, points[1].y + 30f,
                                    points[1].x, points[1].y
                                )
                                cubicTo(
                                    points[1].x + 40f, points[1].y - 30f,
                                    points[2].x - 40f, points[2].y + 30f,
                                    points[2].x, points[2].y
                                )
                                cubicTo(
                                    points[2].x + 40f, points[2].y - 30f,
                                    points[3].x - 40f, points[3].y + 30f,
                                    points[3].x, points[3].y
                                )
                                cubicTo(
                                    points[3].x + 40f, points[3].y - 30f,
                                    points[4].x - 40f, points[4].y + 30f,
                                    points[4].x, points[4].y
                                )
                            }

                            // Gradient filled area underneath line path
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(themeColor.copy(alpha = 0.15f), Color.Transparent)
                                )
                            )

                            drawPath(
                                path = path,
                                color = themeColor,
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )

                            // Nodes endpoints points
                            points.forEach { pt ->
                                drawCircle(color = Color.White, radius = 5f, center = pt)
                                drawCircle(color = themeColor, radius = 2f, center = pt)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("MON", "TUE", "WED", "THU", "FRI").forEach { day ->
                                Text(text = day, color = Color.White.copy(alpha = 0.3f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }

            // Bento row 2: Bar charts & command histograms
            Row(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Study Session Duration Bars
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "STUDY SESSION DURATION",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Custom drawn vertical bars inside raw Canvas
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            val barWidth = 18f
                            val barSpacing = (size.width - (barWidth * 7)) / 6
                            val heights = listOf(0.4f, 0.7f, 0.3f, 0.9f, 0.6f, 0.8f, 0.5f)

                            for (i in 0 until 7) {
                                val x = (barWidth + barSpacing) * i
                                val h = size.height * heights[i] * animProgress
                                val y = size.height - h

                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(themeColor, themeColor.copy(alpha = 0.2f))),
                                    topLeft = Offset(x, y),
                                    size = androidx.compose.ui.geometry.Size(barWidth, h),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }
                        }
                    }
                }

                // Command frequency list panel
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "VOICE COMMAND FREQUENCY",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))

                        CommandStatBar("Search...", 0.85f, "342", Color.Magenta)
                        CommandStatBar("Remind me", 0.62f, "128", themeColor)
                        CommandStatBar("Summarize", 0.45f, "86", themeColor)
                        CommandStatBar("Query pdf", 0.20f, "41", Color.White.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    status: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = label, color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Text(text = value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun CommandStatBar(
    label: String,
    pct: Float,
    countText: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(70.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.05f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(pct)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = countText, color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(24.dp))
    }
}
