package com.nur.breathing

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    palette: NurPalette,
    language: AppLanguage,
    homeExercises: List<BreathingExercise>,
    selectedExerciseId: String,
    onSelectExercise: (String) -> Unit,
    onStartExercise: (BreathingExercise) -> Unit,
    onOpenBrowse: () -> Unit,
    onRemoveFromHome: (BreathingExercise) -> Unit
) {
    val isFa = language == AppLanguage.PERSIAN
    var pendingDelete by remember { mutableStateOf<BreathingExercise?>(null) }

    // If more than 3 cards are on home, compact mode activates automatically
    val isCompact = homeExercises.size > 3

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 18.dp, vertical = 28.dp)
    ) {
        // Top title & subtitle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "NUR",
                color = palette.textPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 7.sp
            )
            Text(
                text = if (isFa) "نفس بکش. اینجا باش." else "Breathe. Be here.",
                color = palette.textSecondary,
                fontSize = 14.sp
            )
        }

        // Center rotating orb — tap to start selected exercise
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(140.dp))
                .clickable {
                    val target = homeExercises.find { it.id == selectedExerciseId }
                        ?: homeExercises.firstOrNull()
                        ?: BreathingCatalog.allExercises.first()
                    onStartExercise(target)
                }
                .padding(8.dp)
        ) {
            NurBreathingOrb(
                palette = palette,
                size = if (isCompact) 185.dp else 225.dp
            )
        }

        // Exercise cards (up to 6, compacted when > 3)
        Column(
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(280))
        ) {
            val rows = homeExercises.chunked(3)
            rows.forEach { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { exercise ->
                        HomeExerciseCard(
                            exercise = exercise,
                            language = language,
                            palette = palette,
                            selected = exercise.id == selectedExerciseId,
                            compact = isCompact,
                            onTap = { onSelectExercise(exercise.id) },
                            onLongPressOver1500ms = { pendingDelete = exercise },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill empty slots in partial row so cards keep balanced width
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Bottom Browse trigger
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenBrowse)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (isFa) "مرور تمرین‌ها" else "Browse",
                color = palette.textSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (isFa) "←" else "→",
                color = palette.textSecondary,
                fontSize = 16.sp
            )
        }
    }

    // Confirm remove dialog after >= 1.5s long press on home card
    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = palette.surfaceCardSelected,
            title = {
                Text(
                    text = if (isFa) "حذف از صفحه اصلی؟" else "Remove from Home?",
                    color = palette.textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isFa)
                        "آیا می‌خواهی «${item.title(language)}» از صفحه اصلی حذف شود؟"
                    else
                        "Remove "${item.title(language)}" from your home screen?",
                    color = palette.textSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveFromHome(item)
                        pendingDelete = null
                    }
                ) {
                    Text(
                        text = if (isFa) "حذف" else "Remove",
                        color = palette.borderSelected
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(
                        text = if (isFa) "لغو" else "Cancel",
                        color = palette.textSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun HomeExerciseCard(
    exercise: BreathingExercise,
    language: AppLanguage,
    palette: NurPalette,
    selected: Boolean,
    compact: Boolean,
    onTap: () -> Unit,
    onLongPressOver1500ms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongPress by rememberUpdatedState(onLongPressOver1500ms)

    val bg = if (selected) palette.surfaceCardSelected else palette.surfaceCard
    val borderColor = if (selected) palette.borderSelected else palette.borderIdle

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 9.dp),
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 16.dp else 22.dp))
            .background(bg)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(if (compact) 16.dp else 22.dp)
            )
            .pointerInput(exercise.id) {
                detectTapGestures(
                    onTap = { currentOnTap() },
                    onPress = {
                        var triggered = false
                        val job = kotlinx.coroutines.coroutineScope {
                            kotlinx.coroutines.launch {
                                kotlinx.coroutines.delay(1500L)
                                triggered = true
                                currentOnLongPress()
                            }
                        }
                        tryAwaitRelease()
                        if (!triggered) {
                            job.cancel()
                        }
                    }
                )
            }
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 10.dp else 16.dp
            )
    ) {
        ExerciseShapeIcon(
            shape = exercise.shape,
            color = palette.textSecondary,
            modifier = Modifier.size(if (compact) 20.dp else 26.dp)
        )

        Text(
            text = exercise.title(language),
            color = palette.textPrimary,
            fontSize = if (compact) 12.sp else 13.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Text(
            text = exercise.subtitle(language),
            color = palette.textSecondary,
            fontSize = if (compact) 9.5.sp else 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(palette.badgeBg)
                .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 3.dp)
        ) {
            Text(
                text = exercise.tag(language),
                color = palette.textSecondary,
                fontSize = if (compact) 9.5.sp else 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ExerciseShapeIcon(
    shape: ShapeType,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (shape) {
            ShapeType.BOX -> {
                val pad = w * 0.18f
                drawRect(
                    color = color,
                    topLeft = Offset(pad, pad),
                    size = androidx.compose.ui.geometry.Size(w - pad * 2, h - pad * 2),
                    style = stroke
                )
            }
            ShapeType.WAVE -> {
                val path = Path()
                val steps = 28
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = w * 0.1f + t * w * 0.8f
                    val y = h * 0.5f - sin(t * 2f * PI.toFloat()) * (h * 0.24f)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path = path, color = color, style = stroke)
            }
            ShapeType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.82f)
                    lineTo(w * 0.14f, h * 0.82f)
                    close()
                }
                drawPath(path = path, color = color, style = stroke)
            }
            ShapeType.CIRCLE -> {
                drawCircle(
                    color = color,
                    radius = minOf(w, h) * 0.34f,
                    center = center,
                    style = stroke
                )
            }
        }
    }
}

@Composable
fun BrowseScreen(
    palette: NurPalette,
    language: AppLanguage,
    homeExerciseIds: List<String>,
    onBack: () -> Unit,
    onStartExercise: (BreathingExercise) -> Unit,
    onAddExerciseToHome: (BreathingExercise) -> Unit
) {
    val isFa = language == AppLanguage.PERSIAN
    var pendingAdd by remember { mutableStateOf<BreathingExercise?>(null) }
    var limitNotice by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isFa) "← بازگشت" else "← Back",
                color = palette.textSecondary,
                fontSize = 15.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .padding(vertical = 6.dp, horizontal = 4.dp)
            )
            Text(
                text = if (isFa) "همه تمرین‌ها" else "All Exercises",
                color = palette.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(60.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isFa)
                "دوبار ضربه: شروع تمرین • نگه‌داشتن ۱.۵ ثانیه: افزودن به صفحه اصلی (حداکثر ۶)"
            else
                "Double tap to start • Hold 1.5s to pin to Home (max 6)",
            color = palette.textSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(BreathingCatalog.allExercises, key = { it.id }) { exercise ->
                val alreadyOnHome = homeExerciseIds.contains(exercise.id)
                val currentStart by rememberUpdatedState { onStartExercise(exercise) }
                val currentLongPress by rememberUpdatedState {
                    if (homeExerciseIds.size >= 6 && !alreadyOnHome) {
                        limitNotice = true
                    } else {
                        pendingAdd = exercise
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.borderIdle, RoundedCornerShape(20.dp))
                        .pointerInput(exercise.id) {
                            detectTapGestures(
                                onDoubleTap = { currentStart() },
                                onPress = {
                                    var triggered = false
                                    val job = kotlinx.coroutines.coroutineScope {
                                        kotlinx.coroutines.launch {
                                            kotlinx.coroutines.delay(1500L)
                                            triggered = true
                                            currentLongPress()
                                        }
                                    }
                                    tryAwaitRelease()
                                    if (!triggered) {
                                        job.cancel()
                                    }
                                }
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    ExerciseShapeIcon(
                        shape = exercise.shape,
                        color = palette.borderSelected,
                        modifier = Modifier.size(28.dp)
                    )

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = exercise.title(language),
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = exercise.subtitle(language),
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.badgeBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (alreadyOnHome)
                                (if (isFa) "در خانه" else "Pinned")
                            else
                                exercise.tag(language),
                            color = if (alreadyOnHome) palette.borderSelected else palette.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    pendingAdd?.let { exercise ->
        AlertDialog(
            onDismissRequest = { pendingAdd = null },
            containerColor = palette.surfaceCardSelected,
            title = {
                Text(
                    text = if (isFa) "افزودن به صفحه اصلی؟" else "Add to Home Screen?",
                    color = palette.textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isFa)
                        "آیا می‌خواهی «${exercise.title(language)}» به صفحه اصلی اضافه شود؟"
                    else
                        "Add "${exercise.title(language)}" to your Home Screen?",
                    color = palette.textSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddExerciseToHome(exercise)
                        pendingAdd = null
                    }
                ) {
                    Text(
                        text = if (isFa) "بله، اضافه کن" else "Add",
                        color = palette.borderSelected
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAdd = null }) {
                    Text(
                        text = if (isFa) "خیر" else "Cancel",
                        color = palette.textSecondary
                    )
                }
            }
        )
    }

    if (limitNotice) {
        AlertDialog(
            onDismissRequest = { limitNotice = false },
            containerColor = palette.surfaceCardSelected,
            title = {
                Text(
                    text = if (isFa) "حداکثر ۶ تمرین" else "Maximum 6 Reached",
                    color = palette.textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isFa)
                        "در صفحه اصلی حداکثر ۶ تمرین می‌توان قرار داد. ابتدا یکی را با نگه‌داشتن ۱.۵ ثانیه‌ای حذف کن."
                    else
                        "You can pin up to 6 exercises on Home. Long-press a Home card for 1.5s to remove one first.",
                    color = palette.textSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { limitNotice = false }) {
                    Text(
                        text = if (isFa) "باشه" else "OK",
                        color = palette.borderSelected
                    )
                }
            }
        )
    }
}
