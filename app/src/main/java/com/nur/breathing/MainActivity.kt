package com.nur.breathing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.launch

private enum class AppScreen {
    HOME,
    BROWSE,
    SESSION
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = NurPreferences(this)

        setContent {
            val scope = rememberCoroutineScope()
            val onboardingDone by prefs.onboardingDone.collectAsState(initial = null)
            val language by prefs.language.collectAsState(initial = AppLanguage.ENGLISH)
            val themeMode by prefs.theme.collectAsState(initial = AppThemeMode.MIDNIGHT_AURORA)
            val homeIds by prefs.homeExerciseIds.collectAsState(initial = BreathingCatalog.defaultHomeIds)

            val palette = paletteForTheme(themeMode)
            var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
            var selectedExerciseId by remember { mutableStateOf(BreathingCatalog.defaultHomeIds.first()) }
            var activeSessionExercise by remember { mutableStateOf<BreathingExercise?>(null) }

            val homeExercises = remember(homeIds) {
                homeIds.mapNotNull { id -> BreathingCatalog.allExercises.find { it.id == id } }
                    .ifEmpty { BreathingCatalog.allExercises.take(3) }
            }

            LaunchedEffect(homeExercises) {
                if (homeExercises.none { it.id == selectedExerciseId }) {
                    selectedExerciseId = homeExercises.first().id
                }
            }

            BackHandler(enabled = onboardingDone == true && currentScreen != AppScreen.HOME) {
                currentScreen = AppScreen.HOME
            }

            val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
            ) {
                when (onboardingDone) {
                    null -> Unit
                    false -> OnboardingFlow(
                        initialLanguage = language,
                        initialTheme = themeMode,
                        onSelectLanguage = { lang -> scope.launch { prefs.setLanguage(lang) } },
                        onSelectTheme = { mode -> scope.launch { prefs.setTheme(mode) } },
                        onFinishOnboarding = { scope.launch { prefs.setOnboardingDone(true) } }
                    )
                    true -> CompositionLocalProvider(LocalLayoutDirection provides dir) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                (fadeIn(tween(durationMillis = 1050)) +
                                    scaleIn(initialScale = 0.96f, animationSpec = tween(1150))) togetherWith
                                    (fadeOut(tween(durationMillis = 780)) +
                                        scaleOut(targetScale = 1.02f, animationSpec = tween(880)))
                            },
                            label = "main_screen_smooth_3x"
                        ) { screen ->
                            when (screen) {
                                AppScreen.HOME -> HomeScreen(
                                    palette = palette,
                                    language = language,
                                    homeExercises = homeExercises,
                                    selectedExerciseId = selectedExerciseId,
                                    onSelectExercise = { id -> selectedExerciseId = id },
                                    onStartExercise = { exercise ->
                                        activeSessionExercise = exercise
                                        currentScreen = AppScreen.SESSION
                                    },
                                    onOpenBrowse = { currentScreen = AppScreen.BROWSE },
                                    onRemoveFromHome = { exercise ->
                                        val updated = homeExercises.map { it.id }.filterNot { it == exercise.id }
                                        scope.launch { prefs.setHomeExerciseIds(updated) }
                                    }
                                )

                                AppScreen.BROWSE -> BrowseScreen(
                                    palette = palette,
                                    language = language,
                                    homeExerciseIds = homeExercises.map { it.id },
                                    onBack = { currentScreen = AppScreen.HOME },
                                    onStartExercise = { exercise ->
                                        activeSessionExercise = exercise
                                        currentScreen = AppScreen.SESSION
                                    },
                                    onAddExerciseToHome = { exercise ->
                                        val currentIds = homeExercises.map { it.id }
                                        if (!currentIds.contains(exercise.id) && currentIds.size < 6) {
                                            scope.launch { prefs.setHomeExerciseIds(currentIds + exercise.id) }
                                        }
                                    }
                                )

                                AppScreen.SESSION -> {
                                    val sessionItem = activeSessionExercise
                                        ?: homeExercises.find { it.id == selectedExerciseId }
                                        ?: homeExercises.first()
                                    BreathingSessionScreen(
                                        exercise = sessionItem,
                                        palette = palette,
                                        language = language,
                                        onExit = { currentScreen = AppScreen.HOME }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
