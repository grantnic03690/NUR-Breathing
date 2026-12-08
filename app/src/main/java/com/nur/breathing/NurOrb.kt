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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun fCos(angle: Float): Float = cos(angle.toDouble()).toFloat()
private fun fSin(angle: Float): Float = sin(angle.toDouble()).toFloat()

@Composable
fun NurBreathingOrb(
    palette: NurPalette,
    modifier: Modifier = Modifier,
    size: Dp = 285.dp,
    isActiveSession: Boolean = false,
    sessionScale: Float = 1f,
    transitionMillis: Int = 4000
) {
    val twoPi = (2.0 * PI).toFloat()
    val piFloat = PI.toFloat()
    val infiniteTransition = rememberInfiniteTransition(label = "nur_orb_living")

    val t1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = twoPi,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_1"
    )

    val t2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = twoPi,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_2"
    )

    val t3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = twoPi,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_3"
    )

    val idleScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_breath"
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
                    durationMillis = 900,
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
            val baseRadius = (this.size.minDimension / 2f) * 0.75f
            val r = baseRadius * currentScale
            val c = this.center

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.28f),
                        palette.orbAccent.copy(alpha = 0.14f),
                        palette.orbSecondary.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.44f
                ),
                radius = r * 1.44f,
                center = c
            )

            drawCircle(
                color = palette.orbAccent.copy(alpha = 0.28f),
                radius = r * 1.17f,
                center = c,
                style = Stroke(width = 1.25.dp.toPx())
            )

            drawIntoCanvas { canvas ->
                val blurPx = (r * 0.26f).coerceAtLeast(18f)

                val pPrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.orbPrimary.copy(alpha = 0.85f).toArgb()
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
                val pSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.orbSecondary.copy(alpha = 0.82f).toArgb()
                    maskFilter = BlurMaskFilter(blurPx * 1.1f, BlurMaskFilter.Blur.NORMAL)
                }
                val pAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.orbAccent.copy(alpha = 0.86f).toArgb()
                    maskFilter = BlurMaskFilter(blurPx * 1.05f, BlurMaskFilter.Blur.NORMAL)
                }
                val pDarkPocket = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.background.copy(alpha = 0.72f).toArgb()
                    maskFilter = BlurMaskFilter(blurPx * 1.25f, BlurMaskFilter.Blur.NORMAL)
                }

                canvas.nativeCanvas.drawCircle(c.x, c.y, r * 0.88f, pPrimary)

                val b1x = c.x + fCos(t1) * (r * 0.34f)
                val b1y = c.y + fSin(t1 * 0.85f) * (r * 0.28f)
                canvas.nativeCanvas.drawCircle(b1x, b1y, r * 0.62f, pSecondary)

                val b2x = c.x + fCos(t2 + piFloat * 0.7f) * (r * 0.36f)
                val b2y = c.y + fSin(t2 * 1.1f + 0.5f) * (r * 0.32f)
                canvas.nativeCanvas.drawCircle(b2x, b2y, r * 0.66f, pAccent)

                val d1x = c.x + fCos(t3 * 0.9f + 1.2f) * (r * 0.28f)
                val d1y = c.y + fSin(t3 * 1.2f - 0.6f) * (r * 0.26f)
                val d1r = r * (0.42f + 0.12f * fSin(t2))
                canvas.nativeCanvas.drawCircle(d1x, d1y, d1r, pDarkPocket)

                val d2x = c.x + fCos(-t1 * 0.7f + 2.4f) * (r * 0.34f)
                val d2y = c.y + fSin(-t2 * 0.9f + 1.8f) * (r * 0.30f)
                val d2r = r * (0.30f + 0.10f * fCos(t3))
                canvas.nativeCanvas.drawCircle(d2x, d2y, d2r, pDarkPocket)
            }

            val steps = 84
            val wavePath = Path()
            for (i in 0..steps) {
                val theta = (i.toFloat() / steps) * twoPi
                val ripple = fSin(theta * 2f + t1) * (r * 0.045f) +
                    fCos(theta * 3f - t2) * (r * 0.025f)
                val rad = r * 0.94f + ripple
                val px = c.x + fCos(theta) * rad
                val py = c.y + fSin(theta) * rad
                if (i == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
            }
            wavePath.close()

            drawPath(
                path = wavePath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.42f),
                        palette.orbAccent.copy(alpha = 0.45f),
                        palette.orbPrimary.copy(alpha = 0.25f)
                    ),
                    start = Offset(c.x - r, c.y - r),
                    end = Offset(c.x + r, c.y + r)
                ),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    }
}
