package com.example.domain.model

enum class RotationDirection(val sign: Float) {
    CLOCKWISE(1f),
    COUNTER_CLOCKWISE(-1f);

    fun reversed(): RotationDirection =
        if (this == CLOCKWISE) COUNTER_CLOCKWISE else CLOCKWISE
}

enum class RotationPattern {
    CONSTANT,
    SPEED_PULSE,
    ALTERNATING_TIMED,
    ALTERNATING_ON_PIN,
    BURST_ACCELERATION,
}

data class LevelConfig(
    val levelNumber: Int,
    val initialPinAnglesDeg: List<Float>,
    val pinsToLaunch: Int,
    val baseSpeedDegPerSec: Float,
    val initialDirection: RotationDirection,
    val rotationPattern: RotationPattern,
    val patternPeriodSec: Float = 3.0f,
    val speedVariance: Float = 0f,
    val reverseEveryNPins: Int = 1,
    val isChallenge: Boolean = false,
    val randomizeInitialDirection: Boolean = false,
) {
    val totalPinsOnCompletion: Int
        get() = initialPinAnglesDeg.size + pinsToLaunch
}
