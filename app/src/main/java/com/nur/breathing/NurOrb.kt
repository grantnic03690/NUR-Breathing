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
import androidx.compose.ui.graphics.drawscope.Stroke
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

            // هاله بیرونی نرم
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

            // حلقه ظریف بیرونی شبیه طرح مرجع
            drawCircle(
                color = palette.orbAccent.copy(alpha = 0.28f),
                radius = r * 1.17f,
                center = c,
                style = Stroke(width = 1.25.dp.toPx())
            )

            // بدنه اصلی هاله
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.78f),
                        palette.orbAccent.copy(alpha = 0.52f),
                        palette.orbSecondary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = r * 1.05f
                ),
                radius = r * 1.05f,
                center = c
            )

            // توده متحرک آبی/فیروزه‌ای
            val c1 = Offset(
                x = c.x + fCos(t1) * (r * 0.34f),
                y = c.y + fSin(t1 * 0.85f) * (r * 0.28f)
            )
            val rad1 = r * 0.78f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.85f),
                        palette.orbSecondary.copy(alpha = 0.32f),
                        Color.Transparent
                    ),
                    center = c1,
                    radius = rad1
                ),
                radius = rad1,
                center = c1
            )

            // توده متحرک بنفش/ارغوانی
            val c2 = Offset(
                x = c.x + fCos(t2 + piFloat * 0.7f) * (r * 0.36f),
                y = c.y + fSin(t2 * 1.1f + 0.5f) * (r * 0.32f)
            )
            val rad2 = r * 0.82f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbAccent.copy(alpha = 0.88f),
                        palette.orbPrimary.copy(alpha = 0.38f),
                        Color.Transparent
                    ),
                    center = c2,
                    radius = rad2
                ),
                radius = rad2,
                center = c2
            )

            // ناحیه سایه متحرک که در فضا جابه‌جا و پوشیده می‌شود
            val d1 = Offset(
                x = c.x + fCos(t3 * 0.9f + 1.2f) * (r * 0.26f),
                y = c.y + fSin(t3 * 1.2f - 0.6f) * (r * 0.24f)
            )
            val dRad1 = r * (0.58f + 0.10f * fSin(t2))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.background.copy(alpha = 0.68f),
                        palette.background.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = d1,
                    radius = dRad1
                ),
                radius = dRad1,
                center = d1
            )

            // سایه ثانویه کوچک‌تر برای حرکت نامتقارن طبیعی
            val d2 = Offset(
                x = c.x + fCos(-t1 * 0.7f + 2.4f) * (r * 0.32f),
                y = c.y + fSin(-t2 * 0.9f + 1.8f) * (r * 0.28f)
            )
            val dRad2 = r * (0.45f + 0.08f * fCos(t3))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.background.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    center = d2,
                    radius = dRad2
                ),
                radius = dRad2,
                center = d2
            )

            // موج نرم لبه‌ای
            val steps = 84
            val wavePath = Path()
            for (i in 0..steps) {
                val theta = (i.toFloat() / steps) * twoPi
                val ripple = fSin(theta * 2f + t1) * (r * 0.04f) +
                    fCos(theta * 3f - t2) * (r * 0.022f)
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
                        palette.orbSecondary.copy(alpha = 0.40f),
                        palette.orbAccent.copy(alpha = 0.44f),
                        palette.orbPrimary.copy(alpha = 0.24f)
                    ),
                    start = Offset(c.x - r, c.y - r),
                    end = Offset(c.x + r, c.y + r)
                ),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    }
}
