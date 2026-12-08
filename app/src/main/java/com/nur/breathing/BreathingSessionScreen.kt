package com.nur.breathing

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private enum class BreathPhase(val scaleTarget: Float) {
    PREPARE(1.0f),
    INHALE(1.28f),
    HOLD_IN(1.28f),
    EXHALE(0.78f),
    HOLD_OUT(0.78f);

    fun label(isFa: Boolean): String = when (this) {
        PREPARE -> if (isFa) "آماده باش و راحت بنشین" else "Get comfortable"
        INHALE -> if (isFa) "دم بگیر" else "Breathe In"
        HOLD_IN -> if (isFa) "نگه دار" else "Hold"
        EXHALE -> if (isFa) "بازدم بده" else "Breathe Out"
        HOLD_OUT -> if (isFa) "مکث کن" else "Hold"
    }
}

@Composable
fun BreathingSessionScreen(
    exercise: BreathingExercise,
    palette: NurPalette,
    language: AppLanguage,
    onExit: () -> Unit
) {
    val isFa = language == AppLanguage.PERSIAN

    val phases = remember(exercise) {
        buildList {
            add(BreathPhase.PREPARE to 5)
            if (exercise.inhaleSec > 0) add(BreathPhase.INHALE to exercise.inhaleSec)
            if (exercise.holdInSec > 0) add(BreathPhase.HOLD_IN to exercise.holdInSec)
            if (exercise.exhaleSec > 0) add(BreathPhase.EXHALE to exercise.exhaleSec)
            if (exercise.holdOutSec > 0) add(BreathPhase.HOLD_OUT to exercise.holdOutSec)
        }
    }

    var isPaused by remember { mutableStateOf(false) }
    var phaseIndex by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(phases.first().second) }
    var cyclesCompleted by remember { mutableIntStateOf(0) }

    val currentPair = phases[phaseIndex % phases.size]
    val currentPhase = currentPair.first
    val phaseDurationMs = currentPair.second * 1000

    LaunchedEffect(exercise.id, isPaused) {
        while (!isPaused) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft -= 1
            } else {
                val prevPhase = phases[phaseIndex % phases.size].first
                val nextIndex = if (phaseIndex == phases.lastIndex) 1 else (phaseIndex + 1) % phases.size
                val nextPhase = phases[nextIndex].first
                if (prevPhase == BreathPhase.EXHALE || (prevPhase == BreathPhase.HOLD_OUT && nextPhase == BreathPhase.INHALE)) {
                    cyclesCompleted += 1
                }
                phaseIndex = nextIndex
                secondsLeft = phases[nextIndex].second
            }
        }
    }

    val labelColor by animateColorAsState(
        targetValue = when (currentPhase) {
            BreathPhase.PREPARE -> Color(0xFFE6E0FF)
            BreathPhase.INHALE -> palette.orbSecondary
            BreathPhase.HOLD_IN -> Color(0xFFE5DEFF)
            BreathPhase.EXHALE -> Color(0xFFF3ECFF)
            BreathPhase.HOLD_OUT -> palette.textPrimary
        },
        animationSpec = tween(durationMillis = 900),
        label = "session_label_tint"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = exercise.title(language),
                color = palette.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (currentPhase == BreathPhase.PREPARE) {
                    if (isFa) "آماده‌سازی پیش از شروع" else "Preparing to begin"
                } else {
                    if (isFa) "دور کامل‌شده: $cyclesCompleted" else "Completed cycles: $cyclesCompleted"
                },
                color = palette.textSecondary,
                fontSize = 13.sp
            )
        }

        Box(contentAlignment = Alignment.Center) {
            NurBreathingOrb(
                palette = palette,
                size = 300.dp,
                isActiveSession = !isPaused,
                sessionScale = currentPhase.scaleTarget,
                transitionMillis = phaseDurationMs
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                AnimatedContent(
                    targetState = currentPhase.label(isFa),
                    transitionSpec = {
                        fadeIn(tween(750)) togetherWith fadeOut(tween(600))
                    },
                    label = "phase_text_smooth"
                ) { textLabel ->
                    Text(
                        text = textLabel,
                        color = labelColor,
                        fontSize = if (currentPhase == BreathPhase.PREPARE) 16.sp else 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "$secondsLeft",
                    color = palette.textPrimary,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Light
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceCardSelected)
                    .border(1.dp, palette.borderSelected, RoundedCornerShape(50))
                    .clickable { isPaused = !isPaused }
            ) {
                Text(
                    text = if (isPaused)
                        (if (isFa) "ادامه" else "Resume")
                    else
                        (if (isFa) "توقف موقت" else "Pause"),
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.borderIdle, RoundedCornerShape(50))
                    .clickable(onClick = onExit)
            ) {
                Text(
                    text = if (isFa) "پایان" else "End",
                    color = palette.textSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
