package com.example

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.core.common.AudioEngine
import com.example.core.common.HapticEngine
import com.example.data.local.PinDropDataStore
import com.example.data.repository.GameRepositoryImpl
import com.example.domain.repository.GameRepository
import com.example.domain.usecase.GetLevelUseCase
import com.example.domain.usecase.RecordAttemptUseCase
import com.example.feature.gameplay.GameplayViewModel
import com.example.feature.menu.MenuViewModel
import com.example.feature.settings.SettingsViewModel

class PinDropContainer(context: Context) {
    private val appContext = context.applicationContext

    val dataStore: PinDropDataStore by lazy { PinDropDataStore(appContext) }
    val repository: GameRepository by lazy { GameRepositoryImpl(dataStore) }
    val getLevelUseCase: GetLevelUseCase by lazy { GetLevelUseCase() }
    val recordAttemptUseCase: RecordAttemptUseCase by lazy { RecordAttemptUseCase(repository) }
    val audioEngine: AudioEngine by lazy { AudioEngine() }
    val hapticEngine: HapticEngine by lazy { HapticEngine(appContext) }

    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when {
                modelClass.isAssignableFrom(MenuViewModel::class.java) -> {
                    MenuViewModel(repository) as T
                }
                modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                    SettingsViewModel(repository, hapticEngine) as T
                }
                modelClass.isAssignableFrom(GameplayViewModel::class.java) -> {
                    GameplayViewModel(
                        repository = repository,
                        getLevelUseCase = getLevelUseCase,
                        recordAttemptUseCase = recordAttemptUseCase,
                        audioEngine = audioEngine,
                        hapticEngine = hapticEngine,
                    ) as T
                }
                else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
