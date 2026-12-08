package com.nur.breathing

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun nCos(rad: Float): Float = cos(rad.toDouble()).toFloat()
private fun nSin(rad: Float): Float = sin(rad.toDouble()).toFloat()

@Composable
fun NurBreathingOrb(
    palette: NurPalette,
    modifier: Modifier = Modifier,
    size: Dp = 285.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f,
    transitionMillis: Int = 4000
) {
    val fullCircle = (2.0 * PI).toFloat()
    val inf = rememberInfiniteTransition(label = "nur_orb_fluid_motion")

    val wave1 by inf.animateFloat(
        initialValue = 0f,
        targetValue = fullCircle,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_1"
    )

    val wave2 by inf.animateFloat(
        initialValue = 0f,
        targetValue = fullCircle,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_2"
    )

    val wave3 by inf.animateFloat(
        initialValue = 0f,
        targetValue = fullCircle,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_3"
    )

    val idlePulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_pulse"
    )

    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(isActiveSession, sessionScale, transitionMillis) {
        if (isActiveSession) {
            scaleAnim.animateTo(
                targetValue = sessionScale,
                animationSpec = tween(
                    durationMillis = transitionMillis.coerceAtLeast(250),
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    LaunchedEffect(isActiveSession, idlePulse) {
        if (!isActiveSession) {
            scaleAnim.snapTo(idlePulse)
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

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.34f),
                        palette.orbAccent.copy(alpha = 0.16f),
                        palette.orbSecondary.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.45f
                ),
                radius = r * 1.45f,
                center = c
            )

            drawCircle(
                color = palette.orbSecondary.copy(alpha = 0.26f),
                radius = r * 1.16f,
                center = c,
                style = Stroke(width = 1.2.dp.toPx())
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.65f),
                        palette.orbPrimary.copy(alpha = 0.88f),
                        palette.orbAccent.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.06f
                ),
                radius = r * 1.06f,
                center = c
            )

            val m1 = 0.5f + 0.5f * nSin(wave1 + 0.4f * nCos(wave2))
            val p1 = Offset(
                x = c.x + nCos(wave1) * (r * (0.18f + 0.24f * m1)),
                y = c.y + nSin(wave1 * 1.15f + 0.6f) * (r * (0.16f + 0.22f * (1f - m1)))
            )
            val rad1 = r * (0.64f + 0.26f * m1)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.88f),
                        palette.orbSecondary.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    center = p1,
                    radius = rad1
                ),
                radius = rad1,
                center = p1
            )

            val m2 = 0.5f + 0.5f * nCos(wave2 - 0.5f * nSin(wave3))
            val p2 = Offset(
                x = c.x + nCos(wave2 + 2.1f) * (r * (0.20f + 0.22f * m2)),
                y = c.y + nSin(wave2 * 0.9f + 1.4f) * (r * (0.18f + 0.22f * (1f - m2)))
            )
            val rad2 = r * (0.68f + 0.24f * m2)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbAccent.copy(alpha = 0.90f),
                        palette.orbPrimary.copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = p2,
                    radius = rad2
                ),
                radius = rad2,
                center = p2
            )

            val m3 = 0.5f + 0.5f * nSin(wave3 + 0.7f * nSin(wave1))
            val p3 = Offset(
                x = c.x + nCos(wave3 * 0.8f + 0.9f) * (r * 0.30f),
                y = c.y + nSin(wave3 * 1.1f - 0.5f) * (r * 0.28f)
            )
            val rad3 = r * (0.34f + 0.22f * m3)
            val shadowAlpha = 0.24f + 0.36f * (1f - m3)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.background.copy(alpha = shadowAlpha),
                        palette.background.copy(alpha = shadowAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = p3,
                    radius = rad3
                ),
                radius = rad3,
                center = p3
            )
        }
    }
}
