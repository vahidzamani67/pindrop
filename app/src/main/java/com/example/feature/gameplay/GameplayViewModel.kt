package com.example.feature.gameplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.AudioEngine
import com.example.core.common.HapticEngine
import com.example.core.game.GameEvent
import com.example.core.game.LevelGenerator
import com.example.core.game.PinDropEngine
import com.example.domain.model.GamePhase
import com.example.domain.model.GameSnapshot
import com.example.domain.model.PlayerProgress
import com.example.domain.model.ThemeMode
import com.example.domain.repository.GameRepository
import com.example.domain.usecase.GetLevelUseCase
import com.example.domain.usecase.RecordAttemptUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameplayViewModel(
    private val repository: GameRepository,
    private val getLevelUseCase: GetLevelUseCase,
    private val recordAttemptUseCase: RecordAttemptUseCase,
    private val audioEngine: AudioEngine,
    private val hapticEngine: HapticEngine,
) : ViewModel() {

    private val engine = PinDropEngine(getLevelUseCase(1))

    private val _snapshot = MutableStateFlow(engine.snapshot())
    val snapshot: StateFlow<GameSnapshot> = _snapshot.asStateFlow()

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlayerProgress(),
    )

    val currentThemeMode: StateFlow<ThemeMode> = repository.settingsFlow
        .map { it.themeMode }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ThemeMode.SYSTEM,
        )

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(themeMode)
        }
    }

    private var activeLevelNumber: Int = 1
    private var outcomeRecordedForRun: Boolean = false
    private var hasLaunchedAnyPinInSession: Boolean = false

    private val _showTapHint = MutableStateFlow(true)
    val showTapHint: StateFlow<Boolean> = _showTapHint.asStateFlow()

    fun startCurrentSavedLevel() {
        viewModelScope.launch {
            val saved = repository.progressFlow.first()
            loadLevel(saved.currentLevel)
        }
    }

    fun loadLevel(levelNumber: Int) {
        val clamped = levelNumber.coerceIn(1, LevelGenerator.TOTAL_LEVELS)
        activeLevelNumber = clamped
        outcomeRecordedForRun = false
        engine.loadLevel(getLevelUseCase(clamped))
        _snapshot.value = engine.snapshot()
        _showTapHint.value = !hasLaunchedAnyPinInSession && clamped == 1
    }

    fun onTapLaunch() {
        val currentPhase = _snapshot.value.phase
        if (currentPhase != GamePhase.PLAYING) return

        val events = engine.launchPin()
        if (events.isNotEmpty()) {
            hasLaunchedAnyPinInSession = true
            _showTapHint.value = false
            handleEvents(events)
            _snapshot.value = engine.snapshot()
        }
    }

    fun onFrame(deltaSec: Float) {
        val events = engine.step(deltaSec)
        if (events.isNotEmpty()) {
            handleEvents(events)
        }
        _snapshot.value = engine.snapshot()
    }

    fun pauseGame() {
        if (_snapshot.value.phase == GamePhase.PLAYING) {
            engine.pause()
            _snapshot.value = engine.snapshot()
        }
    }

    fun resumeGame() {
        if (_snapshot.value.phase == GamePhase.PAUSED) {
            engine.resume()
            _snapshot.value = engine.snapshot()
        }
    }

    fun retryLevel() {
        loadLevel(activeLevelNumber)
    }

    fun nextLevel() {
        val next = (activeLevelNumber + 1).coerceAtMost(LevelGenerator.TOTAL_LEVELS)
        loadLevel(next)
    }

    private fun handleEvents(events: List<GameEvent>) {
        for (event in events) {
            when (event) {
                GameEvent.PinLaunched -> {
                    audioEngine.playLaunch()
                    hapticEngine.tickLaunch()
                }
                GameEvent.PinAttached -> {
                    audioEngine.playAttach()
                    hapticEngine.pulseAttach()
                }
                GameEvent.CollisionDetected -> {
                    audioEngine.playCollision()
                    hapticEngine.pulseCollision()
                    if (!outcomeRecordedForRun) {
                        outcomeRecordedForRun = true
                        val score = engine.snapshot().scoreForAttempt
                        viewModelScope.launch {
                            recordAttemptUseCase.onLevelFailure(score)
                        }
                    }
                }
                GameEvent.LevelCompleted -> {
                    audioEngine.playLevelComplete()
                    hapticEngine.pulseLevelComplete()
                    if (!outcomeRecordedForRun) {
                        outcomeRecordedForRun = true
                        val snap = engine.snapshot()
                        viewModelScope.launch {
                            recordAttemptUseCase.onLevelSuccess(
                                levelNumber = snap.levelConfig.levelNumber,
                                attemptScore = snap.scoreForAttempt,
                            )
                        }
                    }
                }
            }
        }
    }
}
