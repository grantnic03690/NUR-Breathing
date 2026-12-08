package com.nur.breathing

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingFlow(
    initialLanguage: AppLanguage,
    initialTheme: AppThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onFinishOnboarding: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedLang by remember { mutableStateOf(initialLanguage) }
    var selectedTheme by remember { mutableStateOf(initialTheme) }
    val palette = paletteForTheme(selectedTheme)

    val dir = if (step >= 1 && selectedLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides dir) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.background,
                            palette.orbPrimary.copy(alpha = 0.12f),
                            palette.background
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(durationMillis = 1050)) +
                        slideInHorizontally(tween(durationMillis = 1150)) { it / 5 } +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(1150))) togetherWith
                        (fadeOut(tween(durationMillis = 850)) +
                            slideOutHorizontally(tween(durationMillis = 950)) { -it / 6 } +
                            scaleOut(targetScale = 1.03f, animationSpec = tween(950)))
                },
                label = "onboarding_3x_smooth",
                modifier = Modifier.align(Alignment.Center)
            ) { currentStep ->
                when (currentStep) {
                    0 -> WelcomeStep(
                        palette = palette,
                        onNext = { step = 1 }
                    )
                    1 -> LanguageStep(
                        palette = palette,
                        selectedLang = selectedLang,
                        onPickLang = {
                            selectedLang = it
                            onSelectLanguage(it)
                        },
                        onNext = { step = 2 }
                    )
                    else -> ThemeStep(
                        palette = palette,
                        selectedTheme = selectedTheme,
                        onPickTheme = {
                            selectedTheme = it
                            onSelectTheme(it)
                        },
                        onFinish = onFinishOnboarding
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                repeat(3) { index ->
                    val active = index == step
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 30.dp else 8.dp,
                        animationSpec = spring(stiffness = 140f, dampingRatio = 0.82f),
                        label = "step_indicator"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) palette.borderSelected else palette.borderIdle)
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep(
    palette: NurPalette,
    onNext: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        NurBreathingOrb(palette = palette, size = 250.dp)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "NUR",
                color = palette.textPrimary,
                fontSize = 38.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 9.sp
            )
            Text(
                text = "Breathe. Be here. Let every slow breath anchor your stillness.",
                color = palette.textSecondary,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        PrimaryPillButton(
            text = "Continue",
            palette = palette,
            onClick = onNext
        )
    }
}

@Composable
private fun LanguageStep(
    palette: NurPalette,
    selectedLang: AppLanguage,
    onPickLang: (AppLanguage) -> Unit,
    onNext: () -> Unit
) {
    val isFa = selectedLang == AppLanguage.PERSIAN
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (isFa) "انتخاب زبان" else "Choose Language",
            color = palette.textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = if (isFa) "زبان دلخواه خود را انتخاب کنید" else "Pick the language for your breathing space",
            color = palette.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        AppLanguage.entries.forEach { lang ->
            val isSelected = lang == selectedLang
            OptionCard(
                title = lang.nativeLabel,
                subtitle = if (lang == AppLanguage.ENGLISH) "English • LTR" else "فارسی • RTL",
                selected = isSelected,
                palette = palette,
                onClick = { onPickLang(lang) }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryPillButton(
            text = if (isFa) "ادامه" else "Continue",
            palette = palette,
            onClick = onNext
        )
    }
}

@Composable
private fun ThemeStep(
    palette: NurPalette,
    selectedTheme: AppThemeMode,
    onPickTheme: (AppThemeMode) -> Unit,
    onFinish: () -> Unit
) {
    val isFa = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (isFa) "انتخاب تم" else "Choose Theme",
            color = palette.textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = if (isFa) "فضای رنگی آرامش‌بخش خود را انتخاب کنید" else "Choose a calm atmosphere for your sessions",
            color = palette.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        val options = listOf(
            Triple(AppThemeMode.MIDNIGHT_AURORA, if (isFa) "شفق نیمه‌شب" else "Midnight Aurora", if (isFa) "بنفش و نیلی عمیق" else "Deep violet & indigo glow"),
            Triple(AppThemeMode.DEEP_OCEAN, if (isFa) "اقیانوس عمیق" else "Deep Ocean", if (isFa) "آبی دریایی آرام" else "Calm cyan & marine waves"),
            Triple(AppThemeMode.WARM_DUSK, if (isFa) "گرگ‌ومیش گرم" else "Warm Dusk", if (isFa) "رز و غروب ملایم" else "Soft rose & twilight haze")
        )

        options.forEach { (mode, title, sub) ->
            OptionCard(
                title = title,
                subtitle = sub,
                selected = mode == selectedTheme,
                palette = palette,
                onClick = { onPickTheme(mode) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        PrimaryPillButton(
            text = if (isFa) "شروع" else "Get Started",
            palette = palette,
            onClick = onFinish
        )
    }
}

@Composable
private fun OptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    palette: NurPalette,
    onClick: () -> Unit
) {
    val bg = if (selected) palette.surfaceCardSelected else palette.surfaceCard
    val border = if (selected) palette.borderSelected else palette.borderIdle
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(if (selected) 1.5.dp else 1.dp, border, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = palette.textSecondary, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) palette.borderSelected else Color.Transparent)
                .border(1.dp, border, RoundedCornerShape(50))
        )
    }
}

@Composable
private fun PrimaryPillButton(
    text: String,
    palette: NurPalette,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(palette.surfaceCardSelected)
            .border(1.dp, palette.borderSelected, RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
