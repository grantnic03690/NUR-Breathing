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
    sessionScale: Float = 1f,
    transitionMillis: Int = 1200
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nur_orb_smooth")

    val slowAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slow_rotate"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val idleDrift by infiniteTransition.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_drift"
    )

    val targetScale = if (isActiveSession) sessionScale else idleDrift
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (isActiveSession) transitionMillis else 900,
            easing = FastOutSlowInEasing
        ),
        label = "smooth_orb_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = (this.size.minDimension / 2f) * 0.82f
            val radius = baseRadius * animatedScale
            val center = this.center

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.28f),
                        palette.orbSecondary.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.28f
                ),
                radius = baseRadius * 1.28f,
                center = center
            )

            drawCircle(
                color = palette.orbAccent.copy(alpha = 0.38f),
                radius = baseRadius * 1.05f,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )

            rotate(degrees = slowAngle, pivot = center) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbAccent.copy(alpha = 0.45f),
                            palette.orbPrimary.copy(alpha = 0.65f),
                            palette.orbSecondary.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = center + Offset(-radius * 0.12f, radius * 0.08f),
                        radius = radius * 1.04f
                    ),
                    radius = radius * 0.98f,
                    center = center
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.92f),
                            palette.orbPrimary.copy(alpha = 0.62f),
                            palette.orbAccent.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = center + Offset(radius * 0.16f, -radius * 0.14f),
                        radius = radius * 0.92f
                    ),
                    radius = radius * 0.92f,
                    center = center
                )

                val blobPath = Path()
                val steps = 96
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val harmonic1 = sin(theta * 2f + wavePhase) * (radius * 0.045f)
                    val harmonic2 = cos(theta * 3f - wavePhase) * (radius * 0.03f)
                    val r = radius * 0.84f + harmonic1 + harmonic2
                    val px = center.x + cos(theta) * r
                    val py = center.y + sin(theta) * r
                    if (i == 0) blobPath.moveTo(px, py) else blobPath.lineTo(px, py)
                }
                blobPath.close()

                drawPath(
                    path = blobPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.55f),
                            palette.orbPrimary.copy(alpha = 0.48f),
                            palette.orbAccent.copy(alpha = 0.42f)
                        ),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x + radius, center.y + radius)
                    )
                )

                drawPath(
                    path = blobPath,
                    color = palette.textPrimary.copy(alpha = 0.18f),
                    style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}
