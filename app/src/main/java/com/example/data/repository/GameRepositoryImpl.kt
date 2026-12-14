package com.example.data.repository

import com.example.data.local.PinDropDataStore
import com.example.domain.model.PlayerProgress
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.VibrationStrength
import com.example.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow

class GameRepositoryImpl(
    private val dataStore: PinDropDataStore,
) : GameRepository {

    override val progressFlow: Flow<PlayerProgress> = dataStore.progressFlow
    override val settingsFlow: Flow<UserSettings> = dataStore.settingsFlow

    override suspend fun selectLevel(levelNumber: Int) = dataStore.selectLevel(levelNumber)

    override suspend fun recordLevelSuccess(levelNumber: Int, attemptScore: Int) =
        dataStore.recordLevelSuccess(levelNumber, attemptScore)

    override suspend fun recordLevelFailure(attemptScore: Int) =
        dataStore.recordLevelFailure(attemptScore)

    override suspend fun resetProgress() = dataStore.resetProgress()

    override suspend fun setSoundEnabled(enabled: Boolean) = dataStore.setSoundEnabled(enabled)

    override suspend fun setMusicEnabled(enabled: Boolean) = dataStore.setMusicEnabled(enabled)

    override suspend fun setHapticsEnabled(enabled: Boolean) = dataStore.setHapticsEnabled(enabled)

    override suspend fun setVibrationStrength(strength: VibrationStrength) =
        dataStore.setVibrationStrength(strength)

    override suspend fun setThemeMode(themeMode: ThemeMode) = dataStore.setThemeMode(themeMode)
}
