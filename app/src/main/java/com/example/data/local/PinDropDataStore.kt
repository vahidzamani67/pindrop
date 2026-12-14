package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.game.LevelGenerator
import com.example.domain.model.PlayerProgress
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.VibrationStrength
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.max

private val Context.pinDropDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pin_drop_prefs"
)

class PinDropDataStore(private val context: Context) {

    private object Keys {
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val HIGHEST_UNLOCKED_LEVEL = intPreferencesKey("highest_unlocked_level")
        val BEST_SCORE = intPreferencesKey("best_score")
        val TOTAL_ATTEMPTS = intPreferencesKey("total_attempts")
        val COMPLETED_LEVELS = stringPreferencesKey("completed_levels")

        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val VIBRATION_STRENGTH = stringPreferencesKey("vibration_strength")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val progressFlow: Flow<PlayerProgress> = context.pinDropDataStore.data.map { prefs ->
        val completedRaw = prefs[Keys.COMPLETED_LEVELS].orEmpty()
        val completedSet = if (completedRaw.isBlank()) {
            emptySet()
        } else {
            completedRaw.split(",")
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        }
        val highestUnlocked = (prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1)
            .coerceIn(1, LevelGenerator.TOTAL_LEVELS)
        val currentLevel = (prefs[Keys.CURRENT_LEVEL] ?: 1)
            .coerceIn(1, highestUnlocked)

        PlayerProgress(
            currentLevel = currentLevel,
            highestUnlockedLevel = highestUnlocked,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            totalAttempts = prefs[Keys.TOTAL_ATTEMPTS] ?: 0,
            completedLevels = completedSet,
        )
    }

    val settingsFlow: Flow<UserSettings> = context.pinDropDataStore.data.map { prefs ->
        val vibName = prefs[Keys.VIBRATION_STRENGTH] ?: VibrationStrength.MEDIUM.name
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name

        UserSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            vibrationStrength = runCatching { VibrationStrength.valueOf(vibName) }
                .getOrDefault(VibrationStrength.MEDIUM),
            themeMode = runCatching { ThemeMode.valueOf(themeName) }
                .getOrDefault(ThemeMode.SYSTEM),
        )
    }

    suspend fun selectLevel(levelNumber: Int) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { prefs ->
                val highest = (prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1)
                    .coerceIn(1, LevelGenerator.TOTAL_LEVELS)
                prefs[Keys.CURRENT_LEVEL] = levelNumber.coerceIn(1, highest)
            }
        }
    }

    suspend fun recordLevelSuccess(levelNumber: Int, attemptScore: Int) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { prefs ->
                val prevBest = prefs[Keys.BEST_SCORE] ?: 0
                val prevAttempts = prefs[Keys.TOTAL_ATTEMPTS] ?: 0
                val prevHighest = prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1
                val existingCompleted = prefs[Keys.COMPLETED_LEVELS]
                    .orEmpty()
                    .split(",")
                    .mapNotNull { it.toIntOrNull() }
                    .toMutableSet()

                existingCompleted.add(levelNumber)
                val nextLevel = (levelNumber + 1).coerceAtMost(LevelGenerator.TOTAL_LEVELS)
                val newHighest = max(prevHighest, nextLevel)

                prefs[Keys.COMPLETED_LEVELS] = existingCompleted.sorted().joinToString(",")
                prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = newHighest
                prefs[Keys.CURRENT_LEVEL] = nextLevel
                prefs[Keys.BEST_SCORE] = max(prevBest, attemptScore)
                prefs[Keys.TOTAL_ATTEMPTS] = prevAttempts + 1
            }
        }
    }

    suspend fun recordLevelFailure(attemptScore: Int) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { prefs ->
                val prevBest = prefs[Keys.BEST_SCORE] ?: 0
                val prevAttempts = prefs[Keys.TOTAL_ATTEMPTS] ?: 0
                prefs[Keys.BEST_SCORE] = max(prevBest, attemptScore)
                prefs[Keys.TOTAL_ATTEMPTS] = prevAttempts + 1
            }
        }
    }

    suspend fun resetProgress() {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { prefs ->
                prefs[Keys.CURRENT_LEVEL] = 1
                prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = 1
                prefs[Keys.BEST_SCORE] = 0
                prefs[Keys.TOTAL_ATTEMPTS] = 0
                prefs[Keys.COMPLETED_LEVELS] = ""
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
        }
    }

    suspend fun setVibrationStrength(strength: VibrationStrength) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { it[Keys.VIBRATION_STRENGTH] = strength.name }
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.pinDropDataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
        }
    }
}
