package com.nur.breathing

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    ENGLISH("en", "English", false),
    PERSIAN("fa", "فارسی", true)
}

enum class ShapeType {
    BOX, WAVE, TRIANGLE, CIRCLE
}

data class BreathingExercise(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val subtitleEn: String,
    val subtitleFa: String,
    val tagEn: String,
    val tagFa: String,
    val inhaleSec: Int,
    val holdInSec: Int,
    val exhaleSec: Int,
    val holdOutSec: Int,
    val shape: ShapeType
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) titleFa else titleEn
    fun subtitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) subtitleFa else subtitleEn
    fun tag(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) tagFa else tagEn
}

object BreathingCatalog {
    val defaultHomeIds = listOf("box_breathing", "relax_478", "triangle_breathing")

    val allExercises = listOf(
        BreathingExercise(
            "box_breathing", "Box Breathing", "تنفس جعبه‌ای",
            "4 • 4 • 4 • 4", "۴ • ۴ • ۴ • ۴", "Classic", "کلاسیک",
            4, 4, 4, 4, ShapeType.BOX
        ),
        BreathingExercise(
            "relax_478", "4-7-8 Breathing", "تنفس ۴-۷-۸",
            "Inhale 4 • Hold 7 • Exhale 8", "دم ۴ • حبس ۷ • بازدم ۸", "Relax", "آرامش",
            4, 7, 8, 0, ShapeType.WAVE
        ),
        BreathingExercise(
            "triangle_breathing", "Triangle Breathing", "تنفس مثلثی",
            "4 • 4 • 4", "۴ • ۴ • ۴", "Focus", "تمرکز",
            4, 4, 4, 0, ShapeType.TRIANGLE
        ),
        BreathingExercise(
            "coherent_breathing", "Coherent Pace", "ریتم هماهنگ",
            "5 • 5", "۵ • ۵", "Balance", "تعادل",
            5, 0, 5, 0, ShapeType.CIRCLE
        ),
        BreathingExercise(
            "calm_exhale", "Extended Exhale", "بازدم طولانی",
            "4 • 2 • 6", "۴ • ۲ • ۶", "Sleep", "خواب",
            4, 2, 6, 0, ShapeType.WAVE
        ),
        BreathingExercise(
            "deep_focus", "Deep Focus", "تمرکز عمیق",
            "5 • 5 • 5 • 5", "۵ • ۵ • ۵ • ۵", "Focus", "تمرکز",
            5, 5, 5, 5, ShapeType.BOX
        ),
        BreathingExercise(
            "morning_reset", "Morning Reset", "شروع صبحگاهی",
            "3 • 0 • 3", "۳ • ۰ • ۳", "Energy", "انرژی",
            3, 0, 3, 0, ShapeType.TRIANGLE
        ),
        BreathingExercise(
            "evening_unwind", "Evening Unwind", "تخلیه شبانه",
            "4 • 4 • 8", "۴ • ۴ • ۸", "Calm", "آرامش",
            4, 4, 8, 0, ShapeType.CIRCLE
        )
    )
}
