package com.example.domain.usecase

import com.example.core.game.LevelGenerator
import com.example.domain.model.LevelConfig

class GetLevelUseCase {
    operator fun invoke(levelNumber: Int): LevelConfig =
        LevelGenerator.getLevel(levelNumber)
}
