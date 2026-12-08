package com.nur.breathing

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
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
    size: Dp = 280.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f,
    transitionMillis: Int = 4000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nur_orb_fluid")

    // Slow continuous aurora rotation (26s per revolution)
    val slowAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )

    // Smooth organic wave cycle (exact 2*PI period)
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_wave"
    )

    // Gentle idle breathing pulse when not in an active exercise
    val idleScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_pulse"
    )

    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(isActiveSession, sessionScale, transitionMillis, idleScale) {
        if (isActiveSession) {
            scaleAnim.animateTo(
                targetValue = sessionScale,
                animationSpec = tween(
                    durationMillis = transitionMillis.coerceAtLeast(200),
                    easing = LinearEasing
                )
            )
        } else {
            scaleAnim.animateTo(
                targetValue = idleScale,
                animationSpec = tween(
                    durationMillis = 320,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val currentScale = scaleAnim.value

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = (this.size.minDimension / 2f) * 0.74f
            val r = baseRadius * currentScale
            val c = this.center

            // 1. Soft outer ambient halo matching reference
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.30f),
                        palette.orbAccent.copy(alpha = 0.14f),
                        palette.orbSecondary.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.42f
                ),
                radius = r * 1.42f,
                center = c
            )

            // 2. Subtle outer ring around the glowing orb
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.34f),
                        palette.orbAccent.copy(alpha = 0.42f),
                        palette.orbPrimary.copy(alpha = 0.25f),
                        palette.orbSecondary.copy(alpha = 0.34f)
                    ),
                    center = c
                ),
                radius = r * 1.18f,
                center = c,
                style = Stroke(width = 1.3.dp.toPx())
            )

            // 3. Rotating aurora sphere with rich multi-layered gradients
            rotate(degrees = slowAngle, pivot = c) {
                // Base luminous sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.65f),
                            palette.orbPrimary.copy(alpha = 0.88f),
                            palette.orbAccent.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = r * 1.04f
                    ),
                    radius = r * 1.04f,
                    center = c
                )

                // Soft cyan/blue glowing lobe on upper-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.90f),
                            palette.orbSecondary.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        center = c + Offset(-r * 0.34f, -r * 0.12f),
                        radius = r * 0.80f
                    ),
                    radius = r * 0.80f,
                    center = c + Offset(-r * 0.34f, -r * 0.12f)
                )

                // Rich violet/purple glowing lobe on lower-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbAccent.copy(alpha = 0.92f),
                            palette.orbPrimary.copy(alpha = 0.48f),
                            Color.Transparent
                        ),
                        center = c + Offset(r * 0.30f, r * 0.18f),
                        radius = r * 0.84f
                    ),
                    radius = r * 0.84f,
                    center = c + Offset(r * 0.30f, r * 0.18f)
                )

                // Soft inner dark core contour for depth & dimension
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.background.copy(alpha = 0.55f),
                            palette.orbPrimary.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = c + Offset(-r * 0.05f, r * 0.04f),
                        radius = r * 0.56f
                    ),
                    radius = r * 0.56f,
                    center = c + Offset(-r * 0.05f, r * 0.04f)
                )

                // Soft organic breathing cloud edge
                val steps = 84
                val wavePath = Path()
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val ripple = sin(theta * 2f + wavePhase) * (r * 0.045f) +
                        cos(theta * 3f - wavePhase * 0.85f) * (r * 0.025f)
                    val rad = r * 0.95f + ripple
                    val px = c.x + cos(theta) * rad
                    val py = c.y + sin(theta) * rad
                    if (i == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
                }
                wavePath.close()

                drawPath(
                    path = wavePath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.42f),
                            palette.orbAccent.copy(alpha = 0.48f),
                            palette.orbPrimary.copy(alpha = 0.28f)
                        ),
                        start = Offset(c.x - r, c.y - r),
                        end = Offset(c.x + r, c.y + r)
                    ),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}
