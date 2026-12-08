package com.nur.breathing

import android.graphics.BlurMaskFilter
import android.graphics.Paint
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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NurBreathingOrb(
    palette: NurPalette,
    modifier: Modifier = Modifier,
    size: Dp = 285.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f,
    transitionMillis: Int = 4000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nur_orb_blur")

    val slowAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_wave"
    )

    val idleScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_scale"
    )

    val targetScale = if (isActiveSession) sessionScale else idleScale

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (isActiveSession) transitionMillis.coerceAtLeast(300) else 650,
            easing = FastOutSlowInEasing
        ),
        label = "session_breath_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = (this.size.minDimension / 2f) * 0.78f
            val r = baseRadius * animatedScale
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
                    radius = r * 1.38f
                ),
                radius = r * 1.38f,
                center = c
            )

            rotate(degrees = slowAngle, pivot = c) {
                val steps = 72

                drawIntoCanvas { canvas ->
                    val blurRadiusPx = (r * 0.24f).coerceAtLeast(18f)

                    val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                        color = palette.orbPrimary.copy(alpha = 0.85f).toArgb()
                        maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.nativeCanvas.drawCircle(c.x, c.y, r * 0.88f, basePaint)

                    val lobePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                        color = palette.orbSecondary.copy(alpha = 0.78f).toArgb()
                        maskFilter = BlurMaskFilter(blurRadiusPx * 1.05f, BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.nativeCanvas.drawCircle(
                        c.x - r * 0.26f,
                        c.y - r * 0.10f,
                        r * 0.56f,
                        lobePaint
                    )

                    val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                        color = palette.orbAccent.copy(alpha = 0.82f).toArgb()
                        maskFilter = BlurMaskFilter(blurRadiusPx * 1.05f, BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.nativeCanvas.drawCircle(
                        c.x + r * 0.24f,
                        c.y + r * 0.14f,
                        r * 0.58f,
                        accentPaint
                    )

                    val contourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                        color = palette.orbPrimary.copy(alpha = 0.45f).toArgb()
                        maskFilter = BlurMaskFilter(blurRadiusPx * 0.85f, BlurMaskFilter.Blur.NORMAL)
                    }
                    val androidPath = android.graphics.Path()
                    for (i in 0..steps) {
                        val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                        val m1 = sin(theta * 2f + wavePhase) * (r * 0.085f)
                        val m2 = cos(theta * 3f - wavePhase * 0.8f) * (r * 0.055f)
                        val rad = r * 0.88f + m1 + m2
                        val px = c.x + cos(theta) * rad
                        val py = c.y + sin(theta) * rad
                        if (i == 0) androidPath.moveTo(px, py) else androidPath.lineTo(px, py)
                    }
                    androidPath.close()
                    canvas.nativeCanvas.drawPath(androidPath, contourPaint)
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f),
                            palette.orbSecondary.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = c + Offset(-r * 0.18f, -r * 0.12f),
                        radius = r * 0.72f
                    ),
                    radius = r * 0.72f,
                    center = c + Offset(-r * 0.18f, -r * 0.12f)
                )
            }
        }
    }
}
