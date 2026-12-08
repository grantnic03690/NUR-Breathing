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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun smoothCycle(t: Float): Float {
    val x = ((t % 4f) + 4f) % 4f
    val s = when {
        x < 1f -> x
        x < 3f -> 2f - x
        else -> x - 4f
    }
    return s * s * (3f - 2f * kotlin.math.abs(s)) * (if (s >= 0f) 1f else -1f)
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
    val inf = rememberInfiniteTransition(label = "nur_orb_reference")

    val driftA by inf.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_a"
    )

    val driftB by inf.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_b"
    )

    val driftC by inf.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_c"
    )

    val idleScale by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_scale"
    )

    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(isActiveSession, sessionScale, transitionMillis) {
        if (isActiveSession) {
            scaleAnim.animateTo(
                targetValue = sessionScale,
                animationSpec = tween(
                    durationMillis = transitionMillis.coerceAtLeast(250),
                    easing = LinearEasing
                )
            )
        }
    }

    LaunchedEffect(isActiveSession, idleScale) {
        if (!isActiveSession) {
            scaleAnim.snapTo(idleScale)
        }
    }

    val currentScale = scaleAnim.value

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        // Soft ambient & fluid core layer
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 34.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        ) {
            val baseR = (this.size.minDimension / 2f) * 0.68f
            val r = baseR * currentScale
            val c = this.center

            // Subtle outer ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.42f),
                        palette.orbAccent.copy(alpha = 0.20f),
                        palette.orbSecondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.58f
                ),
                radius = r * 1.58f,
                center = c
            )

            // Main unified aura body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.88f),
                        palette.orbAccent.copy(alpha = 0.64f),
                        palette.orbSecondary.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.18f
                ),
                radius = r * 1.18f,
                center = c
            )

            // Violet/lavender glow toward upper-right with gentle drift
            val vx = smoothCycle(driftA)
            val vy = smoothCycle(driftA + 1.0f)
            val violetCenter = Offset(
                x = c.x + r * (0.14f + 0.14f * vx),
                y = c.y - r * (0.12f - 0.12f * vy)
            )
            val violetRad = r * (0.98f + 0.10f * smoothCycle(driftB))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbAccent.copy(alpha = 0.90f),
                        palette.orbPrimary.copy(alpha = 0.44f),
                        Color.Transparent
                    ),
                    center = violetCenter,
                    radius = violetRad
                ),
                radius = violetRad,
                center = violetCenter
            )

            // Sky/cyan glow toward lower-left with gentle drift
            val bx = smoothCycle(driftB + 1.6f)
            val by = smoothCycle(driftB + 0.4f)
            val blueCenter = Offset(
                x = c.x - r * (0.15f - 0.14f * bx),
                y = c.y + r * (0.14f + 0.12f * by)
            )
            val blueRad = r * (0.96f + 0.10f * smoothCycle(driftC))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.86f),
                        palette.orbSecondary.copy(alpha = 0.36f),
                        Color.Transparent
                    ),
                    center = blueCenter,
                    radius = blueRad
                ),
                radius = blueRad,
                center = blueCenter
            )

            // Diagonal dark shadow band separating and blending the two luminous sides
            val bandAngle = 38f + 12f * smoothCycle(driftC)
            val bandShiftX = smoothCycle(driftA + 2.2f) * (r * 0.08f)
            val bandShiftY = smoothCycle(driftB + 2.5f) * (r * 0.08f)
            rotate(degrees = bandAngle, pivot = c) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.background.copy(alpha = 0.62f),
                            palette.background.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(c.x + bandShiftX, c.y + bandShiftY),
                        radius = r * 0.85f
                    ),
                    topLeft = Offset(c.x - r * 0.36f + bandShiftX, c.y - r * 1.15f + bandShiftY),
                    size = androidx.compose.ui.geometry.Size(r * 0.72f, r * 2.30f)
                )
            }
        }

        // Crisp thin outer ring matching the reference screenshot
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseR = (this.size.minDimension / 2f) * 0.68f
            val r = baseR * currentScale
            val c = this.center

            drawCircle(
                color = palette.orbSecondary.copy(alpha = 0.22f),
                radius = r * 1.24f,
                center = c,
                style = Stroke(width = 1.1.dp.toPx())
            )
        }
    }
}
