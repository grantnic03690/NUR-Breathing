package com.nur.breathing

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NurBreathingOrb(
    palette: NurPalette,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nur_orb")

    val slowAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slow_rotate"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_pulse"
    )

    val targetScale = if (isActiveSession) sessionScale else idlePulse
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 90f),
        label = "orb_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (this.size.minDimension / 2f) * 0.84f * animatedScale
            val center = this.center

            // Soft outer halo ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.22f),
                        palette.orbSecondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.24f
                ),
                radius = radius * 1.24f,
                center = center
            )

            // Thin outer guide circle like reference
            drawCircle(
                color = palette.orbAccent.copy(alpha = 0.34f),
                radius = radius * 1.04f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Rotating inner aurora blob
            rotate(degrees = slowAngle, pivot = center) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.90f),
                            palette.orbPrimary.copy(alpha = 0.72f),
                            palette.orbAccent.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = center + Offset(radius * 0.14f, -radius * 0.12f),
                        radius = radius * 1.02f
                    ),
                    radius = radius * 0.96f,
                    center = center
                )

                val wavePath = Path()
                val steps = 48
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val ripple = sin(theta * 3f + wavePhase) * (radius * 0.08f) +
                        cos(theta * 2f - wavePhase * 0.7f) * (radius * 0.05f)
                    val r = radius * 0.66f + ripple
                    val px = center.x + cos(theta) * r
                    val py = center.y + sin(theta) * r
                    if (i == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
                }
                wavePath.close()

                drawPath(
                    path = wavePath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.orbAccent.copy(alpha = 0.65f),
                            palette.orbSecondary.copy(alpha = 0.55f),
                            palette.orbPrimary.copy(alpha = 0.45f)
                        ),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x + radius, center.y + radius)
                    )
                )

                drawPath(
                    path = wavePath,
                    color = palette.textPrimary.copy(alpha = 0.22f),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}
