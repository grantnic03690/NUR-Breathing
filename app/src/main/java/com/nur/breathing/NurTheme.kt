package com.nur.breathing

import androidx.compose.ui.graphics.Color

enum class AppThemeMode {
    MIDNIGHT_AURORA,
    DEEP_OCEAN,
    WARM_DUSK
}

data class NurPalette(
    val background: Color,
    val surfaceCard: Color,
    val surfaceCardSelected: Color,
    val borderIdle: Color,
    val borderSelected: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val badgeBg: Color
)

fun paletteForTheme(mode: AppThemeMode): NurPalette = when (mode) {
    AppThemeMode.MIDNIGHT_AURORA -> NurPalette(
        background = Color(0xFF05050A),
        surfaceCard = Color(0xFF0E0D19),
        surfaceCardSelected = Color(0xFF151228),
        borderIdle = Color(0xFF23203A),
        borderSelected = Color(0xFF8B6CFF),
        orbPrimary = Color(0xFF6B4EFF),
        orbSecondary = Color(0xFF3E8BFF),
        orbAccent = Color(0xFFB36BFF),
        textPrimary = Color(0xFFF4F3FA),
        textSecondary = Color(0xFF9E9BB3),
        badgeBg = Color(0xFF1C1830)
    )
    AppThemeMode.DEEP_OCEAN -> NurPalette(
        background = Color(0xFF04080D),
        surfaceCard = Color(0xFF0B141E),
        surfaceCardSelected = Color(0xFF102030),
        borderIdle = Color(0xFF1B2E42),
        borderSelected = Color(0xFF4CC9F0),
        orbPrimary = Color(0xFF2B7A9B),
        orbSecondary = Color(0xFF4CC9F0),
        orbAccent = Color(0xFF5E60CE),
        textPrimary = Color(0xFFF0F6FA),
        textSecondary = Color(0xFF8FA6BA),
        badgeBg = Color(0xFF142436)
    )
    AppThemeMode.WARM_DUSK -> NurPalette(
        background = Color(0xFF09060A),
        surfaceCard = Color(0xFF160E18),
        surfaceCardSelected = Color(0xFF211324),
        borderIdle = Color(0xFF342038),
        borderSelected = Color(0xFFE07A5F),
        orbPrimary = Color(0xFFC85A7C),
        orbSecondary = Color(0xFFE07A5F),
        orbAccent = Color(0xFF8C52FF),
        textPrimary = Color(0xFFFAF2F6),
        textSecondary = Color(0xFFB59EB0),
        badgeBg = Color(0xFF29172E)
    )
}
