package com.example.domain.repository

import com.example.domain.model.PlayerProgress
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.VibrationStrength
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    val progressFlow: Flow<PlayerProgress>
    val settingsFlow: Flow<UserSettings>

    suspend fun selectLevel(levelNumber: Int)
    suspend fun recordLevelSuccess(levelNumber: Int, attemptScore: Int)
    suspend fun recordLevelFailure(attemptScore: Int)
    suspend fun resetProgress()

    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setMusicEnabled(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setVibrationStrength(strength: VibrationStrength)
    suspend fun setThemeMode(themeMode: ThemeMode)
}
