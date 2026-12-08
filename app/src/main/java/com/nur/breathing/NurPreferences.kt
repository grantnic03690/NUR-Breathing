package com.nur.breathing

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nurDataStore: DataStore<Preferences> by preferencesDataStore(name = "nur_prefs")

class NurPreferences(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val HOME_IDS = stringPreferencesKey("home_ids")
    }

    val onboardingDone: Flow<Boolean> = context.nurDataStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }

    val language: Flow<AppLanguage> = context.nurDataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.PERSIAN.code -> AppLanguage.PERSIAN
            else -> AppLanguage.ENGLISH
        }
    }

    val theme: Flow<AppThemeMode> = context.nurDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME] ?: AppThemeMode.MIDNIGHT_AURORA.name
        runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.MIDNIGHT_AURORA)
    }

    val homeExerciseIds: Flow<List<String>> = context.nurDataStore.data.map { prefs ->
        val raw = prefs[Keys.HOME_IDS]
        if (raw.isNullOrBlank()) {
            BreathingCatalog.defaultHomeIds
        } else {
            raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(6)
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.nurDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.nurDataStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setTheme(mode: AppThemeMode) {
        context.nurDataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setHomeExerciseIds(ids: List<String>) {
        context.nurDataStore.edit { it[Keys.HOME_IDS] = ids.take(6).joinToString(",") }
    }
}
