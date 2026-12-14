package com.example.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.HapticEngine
import com.example.domain.model.PlayerProgress
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.VibrationStrength
import com.example.domain.repository.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val progress: PlayerProgress = PlayerProgress(),
)

class SettingsViewModel(
    private val repository: GameRepository,
    private val hapticEngine: HapticEngine,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.settingsFlow,
        repository.progressFlow,
    ) { settings, progress ->
        SettingsUiState(settings = settings, progress = progress)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
            if (enabled) hapticEngine.tickLaunch()
        }
    }

    fun setVibrationStrength(strength: VibrationStrength) {
        viewModelScope.launch {
            repository.setVibrationStrength(strength)
            hapticEngine.updatePreferences(enabled = true, strength = strength)
            hapticEngine.pulseAttach()
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(themeMode) }
    }

    fun resetProgress() {
        viewModelScope.launch { repository.resetProgress() }
    }
}
