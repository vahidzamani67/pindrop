package com.example.domain.usecase

import com.example.domain.repository.GameRepository

class RecordAttemptUseCase(
    private val repository: GameRepository,
) {
    suspend fun onLevelSuccess(levelNumber: Int, attemptScore: Int) {
        repository.recordLevelSuccess(levelNumber, attemptScore)
    }

    suspend fun onLevelFailure(attemptScore: Int) {
        repository.recordLevelFailure(attemptScore)
    }
}
