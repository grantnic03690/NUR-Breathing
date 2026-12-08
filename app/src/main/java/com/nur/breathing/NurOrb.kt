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
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun smoothWave(t: Float): Float {
    // Smooth periodic curve in [-1f, 1f] using pure Float arithmetic
    val x = ((t % 4f) + 4f) % 4f
    val tri = when {
        x < 1f -> x
        x < 3f -> 2f - x
        else -> x - 4f
    }
    return tri * tri * (3f - 2f * kotlin.math.abs(tri)) * (if (tri >= 0f) 1f else -1f)
}

@Composable
fun NurBreathingOrb(
    palette: NurPalette,
    modifier: Modifier = Modifier,
    size: Dp = 285.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f,
    transitionMillis: Int = 4000
) {
    val inf = rememberInfiniteTransition(label = "nur_orb_soft_aura")

    val flowA by inf.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow_a"
    )

    val flowB by inf.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 21000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow_b"
    )

    val flowC by inf.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 13500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow_c"
    )

    val idleBreath by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_breath"
    )

    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(isActiveSession, sessionScale, transitionMillis) {
        if (isActiveSession) {
            scaleAnim.animateTo(
                targetValue = sessionScale,
                animationSpec = tween(
                    durationMillis = transitionMillis.coerceAtLeast(200),
                    easing = LinearEasing
                )
            )
        }
    }

    LaunchedEffect(isActiveSession, idleBreath) {
        if (!isActiveSession) {
            scaleAnim.snapTo(idleBreath)
        }
    }

    val currentScale = scaleAnim.value

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 36.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        ) {
            val baseR = (this.size.minDimension / 2f) * 0.68f
            val r = baseR * currentScale
            val c = this.center

            // Wide soft outer glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.55f),
                        palette.orbAccent.copy(alpha = 0.28f),
                        palette.orbSecondary.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.65f
                ),
                radius = r * 1.65f,
                center = c
            )

            // Luminous full center (no donut hole)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.85f),
                        palette.orbPrimary.copy(alpha = 0.90f),
                        palette.orbAccent.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.25f
                ),
                radius = r * 1.25f,
                center = c
            )

            // Shifting soft secondary glow mass
            val wAx = smoothWave(flowA)
            val wAy = smoothWave(flowA + 1.1f)
            val pos1 = Offset(
                x = c.x + wAx * (r * 0.32f),
                y = c.y + wAy * (r * 0.28f)
            )
            val rad1 = r * (1.05f + 0.14f * smoothWave(flowB))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.85f),
                        palette.orbSecondary.copy(alpha = 0.35f),
                        Color.Transparent
                    ),
                    center = pos1,
                    radius = rad1
                ),
                radius = rad1,
                center = pos1
            )

            // Shifting soft accent glow mass
            val wBx = smoothWave(flowB + 1.7f)
            val wBy = smoothWave(flowB + 0.5f)
            val pos2 = Offset(
                x = c.x + wBx * (r * 0.34f),
                y = c.y + wBy * (r * 0.30f)
            )
            val rad2 = r * (1.10f + 0.14f * smoothWave(flowC))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbAccent.copy(alpha = 0.88f),
                        palette.orbPrimary.copy(alpha = 0.40f),
                        Color.Transparent
                    ),
                    center = pos2,
                    radius = rad2
                ),
                radius = rad2,
                center = pos2
            )

            // Soft shifting shadow pocket that drifts & gets covered smoothly
            val wCx = smoothWave(flowC + 0.4f)
            val wCy = smoothWave(flowC + 2.2f)
            val shadowPos = Offset(
                x = c.x + wCx * (r * 0.26f),
                y = c.y + wCy * (r * 0.24f)
            )
            val shadowRad = r * (0.68f + 0.16f * smoothWave(flowA + 2.0f))
            val shadowAlpha = 0.32f + 0.18f * (0.5f + 0.5f * smoothWave(flowB + 1.3f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.background.copy(alpha = shadowAlpha),
                        palette.background.copy(alpha = shadowAlpha * 0.3f),
                        Color.Transparent
                    ),
                    center = shadowPos,
                    radius = shadowRad
                ),
                radius = shadowRad,
                center = shadowPos
            )
        }
    }
}
