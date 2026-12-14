package com.example.domain.model

enum class GamePhase {
    READY,
    PLAYING,
    PAUSED,
    LEVEL_COMPLETE,
    GAME_OVER,
}

data class AttachedPin(
    val id: Int,
    val localAngleDeg: Float,
    val numberLabel: Int? = null,
    val attachAnimationProgress: Float = 1f,
)

data class FlyingPin(
    val id: Int,
    val distanceRatio: Float,
    val numberLabel: Int,
)

data class CollisionInfo(
    val flyingPinAngleDeg: Float,
    val flyingPinDistanceRatio: Float,
    val collidedPinId: Int,
)

data class Particle(
    val angleDeg: Float,
    val distanceRatio: Float,
    val speedRatioPerSec: Float,
    val angularDriftDegPerSec: Float,
    val radiusDp: Float,
    val alpha: Float,
)

data class GameSnapshot(
    val levelConfig: LevelConfig,
    val phase: GamePhase,
    val wheelRotationDeg: Float,
    val currentDirection: RotationDirection,
    val currentAngularVelocityDegPerSec: Float,
    val attachedPins: List<AttachedPin>,
    val flyingPins: List<FlyingPin>,
    val remainingPinsToLaunch: Int,
    val pinsSuccessfullyAttached: Int,
    val elapsedTimeSec: Float,
    val wheelPulse: Float,
    val flashSuccess: Float,
    val flashFailure: Float,
    val collisionInfo: CollisionInfo?,
    val particles: List<Particle>,
    val scoreForAttempt: Int,
)
