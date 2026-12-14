package com.example.feature.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.PlayerProgress
import com.example.domain.model.UserSettings
import com.example.domain.repository.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MenuUiState(
    val progress: PlayerProgress = PlayerProgress(),
    val settings: UserSettings = UserSettings(),
)

class MenuViewModel(
    private val repository: GameRepository,
) : ViewModel() {

    val uiState: StateFlow<MenuUiState> = combine(
        repository.progressFlow,
        repository.settingsFlow,
    ) { progress, settings ->
        MenuUiState(progress = progress, settings = settings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MenuUiState(),
    )

    fun toggleSound(currentEnabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(!currentEnabled)
        }
    }

    fun selectLevel(levelNumber: Int) {
        viewModelScope.launch {
            repository.selectLevel(levelNumber)
        }
    }
}
