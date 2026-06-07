package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.math.cos
import kotlin.random.Random

@Composable
fun HolographicVisualizer(
    isListening: Boolean,
    isGenerating: Boolean,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    // Continuous rotation angle for outer ring
    val infiniteTransition = rememberInfiniteTransition(label = "HoloRotation")
    val angle1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outerRing"
    )

    // Reverse rotating angle for inner ring
    val angle2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerRing"
    )

    // Pulse factor for scaling
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Sinus wave offsets based on real time
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    // Particle state helper
    val particles = remember {
        List(40) {
            ParticleInfo(
                xFactor = Random.nextFloat() * 2f - 1f,
                yFactor = Random.nextFloat() * 2f - 1f,
                speed = 0.02f + Random.nextFloat() * 0.03f,
                size = 2f + Random.nextFloat() * 5f,
                phase = Random.nextFloat() * 3.14f
            )
        }
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = (size.width.coerceAtMost(size.height) / 2f) * 0.85f

        // Draw background radial overlay aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    themeColor.copy(alpha = 0.15f),
                    themeColor.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = center,
                radius = maxRadius * 1.3f
            ),
            radius = maxRadius * 1.3f,
            center = center
        )

        // Draw multiple starry floating particles
        particles.forEach { p ->
            val factorSpeed = if (isListening) 3f else if (isGenerating) 2f else 1f
            val dynamicOffsetAngle = (angle1 * p.speed * factorSpeed * 3.141592f / 180.0f) + p.phase
            val rX = center.x + p.xFactor * maxRadius * 0.9f + kotlin.math.cos(dynamicOffsetAngle) * 15f
            val rY = center.y + p.yFactor * maxRadius * 0.9f + kotlin.math.sin(dynamicOffsetAngle) * 15f

            // Pulsing transparency
            val alpha = (0.3f + 0.5f * kotlin.math.sin(angle1 * 0.05f + p.phase)).coerceIn(0.1f, 0.9f)
            drawCircle(
                color = themeColor.copy(alpha = alpha),
                radius = p.size,
                center = Offset(rX, rY)
            )
        }

        // Draw animated waveform bands if active
        if (isListening || isGenerating) {
            val waveCount = if (isListening) 3 else 1
            for (w in 0 until waveCount) {
                val waveAmplitude = if (isListening) (15f + w * 12f) else 10f
                val points = 60
                val path = androidx.compose.ui.graphics.Path()
                val sweep = 2f * 3.141592f / points

                for (i in 0..points) {
                    val a = i * sweep
                    val waveVariance = kotlin.math.sin((a * 6f) + waveOffset + w) * waveAmplitude
                    val r = (maxRadius * 0.5f) + waveVariance
                    val px = center.x + kotlin.math.cos(a) * r
                    val py = center.y + kotlin.math.sin(a) * r

                    if (i == 0) {
                        path.moveTo(px, py)
                    } else {
                        path.lineTo(px, py)
                    }
                }
                path.close()
                drawPath(
                    path = path,
                    color = themeColor.copy(alpha = 0.4f - w * 0.1f),
                    style = Stroke(width = 2f - w * 0.5f)
                )
            }
        }

        // Animated Orb Core Circle
        drawCircle(
            color = themeColor.copy(alpha = 0.08f),
            radius = maxRadius * 0.45f * pulse,
            center = center
        )

        // Dashed holographic rings
        // Rotating Outer Ring
        drawCircle(
            color = themeColor.copy(alpha = 0.6f),
            radius = maxRadius * 0.7f,
            center = center,
            style = Stroke(
                width = 2f,
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(25f, 15f, 50f, 15f),
                    phase = angle1
                )
            )
        )

        // Reverse rotating inner ring
        drawCircle(
            color = themeColor.copy(alpha = 0.4f),
            radius = maxRadius * 0.55f,
            center = center,
            style = Stroke(
                width = 1.5f,
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(15f, 10f, 10f, 10f),
                    phase = angle2
                )
            )
        )

        // Decorative Crosshairs
        val tickSize = 12.dp.toPx()
        // Top
        drawLine(
            color = themeColor.copy(alpha = 0.5f),
            start = Offset(center.x, center.y - maxRadius * 0.8f),
            end = Offset(center.x, center.y - maxRadius * 0.8f + tickSize),
            strokeWidth = 2f
        )
        // Bottom
        drawLine(
            color = themeColor.copy(alpha = 0.5f),
            start = Offset(center.x, center.y + maxRadius * 0.8f),
            end = Offset(center.x, center.y + maxRadius * 0.8f - tickSize),
            strokeWidth = 2f
        )
        // Left
        drawLine(
            color = themeColor.copy(alpha = 0.5f),
            start = Offset(center.x - maxRadius * 0.8f, center.y),
            end = Offset(center.x - maxRadius * 0.8f + tickSize, center.y),
            strokeWidth = 2f
        )
        // Right
        drawLine(
            color = themeColor.copy(alpha = 0.5f),
            start = Offset(center.x + maxRadius * 0.8f, center.y),
            end = Offset(center.x + maxRadius * 0.8f - tickSize, center.y),
            strokeWidth = 2f
        )

        // Glowing center core dot
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = 6f,
            center = center
        )
        drawCircle(
            color = themeColor.copy(alpha = 0.4f),
            radius = 16f,
            center = center
        )
    }
}

private data class ParticleInfo(
    val xFactor: Float,
    val yFactor: Float,
    val speed: Float,
    val size: Float,
    val phase: Float
)
