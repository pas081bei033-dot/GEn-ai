package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vitaliaDataStore: DataStore<Preferences> by preferencesDataStore(name = "vitalia_prefs")

data class DailyTargets(
    val waterMl: Int = 2500,
    val moveMinutes: Int = 45,
    val nourishPlates: Int = 4,
    val mindfulMinutes: Int = 15,
    val sleepHours: Float = 8.0f
)

class PreferencesManager(context: Context) {
    private val dataStore = context.applicationContext.vitaliaDataStore

    private object Keys {
        val WATER_TARGET = intPreferencesKey("water_target_ml")
        val MOVE_TARGET = intPreferencesKey("move_target_min")
        val NOURISH_TARGET = intPreferencesKey("nourish_target_plates")
        val MINDFUL_TARGET = intPreferencesKey("mindful_target_min")
        val SLEEP_TARGET = floatPreferencesKey("sleep_target_hours")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SEEDED_INITIAL = booleanPreferencesKey("seeded_initial_v1")
    }

    val targetsFlow: Flow<DailyTargets> = dataStore.data.map { prefs ->
        DailyTargets(
            waterMl = prefs[Keys.WATER_TARGET] ?: 2500,
            moveMinutes = prefs[Keys.MOVE_TARGET] ?: 45,
            nourishPlates = prefs[Keys.NOURISH_TARGET] ?: 4,
            mindfulMinutes = prefs[Keys.MINDFUL_TARGET] ?: 15,
            sleepHours = prefs[Keys.SLEEP_TARGET] ?: 8.0f
        )
    }

    val themeModeFlow: Flow<ThemeMode> = dataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

    val isSeededFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.SEEDED_INITIAL] ?: false
    }

    suspend fun markSeeded() {
        dataStore.edit { prefs ->
            prefs[Keys.SEEDED_INITIAL] = true
        }
    }

    suspend fun updateTargets(targets: DailyTargets) {
        dataStore.edit { prefs ->
            prefs[Keys.WATER_TARGET] = targets.waterMl.coerceIn(1000, 5000)
            prefs[Keys.MOVE_TARGET] = targets.moveMinutes.coerceIn(10, 180)
            prefs[Keys.NOURISH_TARGET] = targets.nourishPlates.coerceIn(1, 8)
            prefs[Keys.MINDFUL_TARGET] = targets.mindfulMinutes.coerceIn(5, 90)
            prefs[Keys.SLEEP_TARGET] = targets.sleepHours.coerceIn(5.0f, 11.0f)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
