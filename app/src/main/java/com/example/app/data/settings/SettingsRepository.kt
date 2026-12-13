package com.example.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode(val label: String) {
    SYSTEM("Podle systému"),
    LIGHT("Světlý"),
    DARK("Tmavý")
}

/** Typ týdenního cíle. [step] = o kolik se mění tlačítky +/-. */
enum class GoalType(
    val label: String,
    val unit: String,
    val step: Int,
    val defaultValue: Int,
    val maxValue: Int
) {
    WORKOUTS("Počet tréninků", "tréninků", 1, 3, 21),
    MINUTES("Čas", "min", 30, 150, 1200),
    KILOMETERS("Vzdálenost", "km", 5, 20, 500)
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val goalType: GoalType = GoalType.WORKOUTS,
    val goalValue: Int = GoalType.WORKOUTS.defaultValue
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Ukládání nastavení do DataStore (jednoduchý key-value soubor). */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val GOAL_TYPE = stringPreferencesKey("goal_type")
        val GOAL_VALUE = intPreferencesKey("goal_value")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
                ?: ThemeMode.SYSTEM
            val goalType = GoalType.entries.firstOrNull { it.name == prefs[Keys.GOAL_TYPE] }
                ?: GoalType.WORKOUTS
            AppSettings(
                themeMode = themeMode,
                goalType = goalType,
                goalValue = prefs[Keys.GOAL_VALUE] ?: goalType.defaultValue
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setGoal(type: GoalType, value: Int) {
        context.settingsDataStore.edit {
            it[Keys.GOAL_TYPE] = type.name
            it[Keys.GOAL_VALUE] = value
        }
    }
}
