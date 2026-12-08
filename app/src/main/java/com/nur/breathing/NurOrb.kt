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
    size: Dp = 270.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f,
    transitionMillis: Int = 4000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nur_orb_v4")

    val slowAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slow_rotate"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val idleScale by infiniteTransition.animateFloat(
        initialValue = 0.965f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_scale"
    )

    val targetScale = if (isActiveSession) sessionScale else idleScale

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (isActiveSession) transitionMillis.coerceAtLeast(250) else 500,
            easing = if (isActiveSession) LinearEasing else FastOutSlowInEasing
        ),
        label = "orb_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = (this.size.minDimension / 2f) * 0.76f
            val r = baseRadius * animatedScale
            val c = this.center

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.28f),
                        palette.orbAccent.copy(alpha = 0.12f),
                        palette.orbSecondary.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.34f
                ),
                radius = r * 1.34f,
                center = c
            )

            drawCircle(
                color = palette.orbAccent.copy(alpha = 0.30f),
                radius = r * 1.14f,
                center = c,
                style = Stroke(width = 1.2.dp.toPx())
            )

            rotate(degrees = slowAngle, pivot = c) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.72f),
                            palette.orbPrimary.copy(alpha = 0.85f),
                            palette.orbAccent.copy(alpha = 0.45f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = r * 1.02f
                    ),
                    radius = r * 1.02f,
                    center = c
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.88f),
                            palette.orbSecondary.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = c + Offset(-r * 0.32f, -r * 0.08f),
                        radius = r * 0.76f
                    ),
                    radius = r * 0.76f,
                    center = c + Offset(-r * 0.32f, -r * 0.08f)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbAccent.copy(alpha = 0.88f),
                            palette.orbPrimary.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = c + Offset(r * 0.28f, r * 0.16f),
                        radius = r * 0.80f
                    ),
                    radius = r * 0.80f,
                    center = c + Offset(r * 0.28f, r * 0.16f)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.background.copy(alpha = 0.42f),
                            palette.orbPrimary.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = c + Offset(-r * 0.06f, r * 0.04f),
                        radius = r * 0.58f
                    ),
                    radius = r * 0.58f,
                    center = c + Offset(-r * 0.06f, r * 0.04f)
                )

                val steps = 80
                val wavePath = Path()
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val ripple = sin(theta * 2f + wavePhase) * (r * 0.04f) +
                        cos(theta * 3f - wavePhase * 0.8f) * (r * 0.025f)
                    val rad = r * 0.94f + ripple
                    val px = c.x + cos(theta) * rad
                    val py = c.y + sin(theta) * rad
                    if (i == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
                }
                wavePath.close()

                drawPath(
                    path = wavePath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.orbSecondary.copy(alpha = 0.45f),
                            palette.orbAccent.copy(alpha = 0.45f),
                            palette.orbPrimary.copy(alpha = 0.30f)
                        ),
                        start = Offset(c.x - r, c.y - r),
                        end = Offset(c.x + r, c.y + r)
                    ),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}
