package com.example.core.game

import com.example.domain.model.AttachedPin
import com.example.domain.model.CollisionInfo
import com.example.domain.model.FlyingPin
import com.example.domain.model.GamePhase
import com.example.domain.model.GameSnapshot
import com.example.domain.model.LevelConfig
import com.example.domain.model.Particle
import com.example.domain.model.RotationDirection
import com.example.domain.model.RotationPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

sealed interface GameEvent {
    data object PinLaunched : GameEvent
    data object PinAttached : GameEvent
    data object CollisionDetected : GameEvent
    data object LevelCompleted : GameEvent
}

object PinGeometry {
    /** Normalized orbit radius where pin heads rest (1.0f). */
    const val PIN_ORBIT_RATIO = 1.0f

    /** Central wheel radius relative to PIN_ORBIT_RATIO. */
    const val WHEEL_CORE_RATIO = 0.36f

    /** Pin head circle radius relative to PIN_ORBIT_RATIO. */
    const val PIN_HEAD_RADIUS_RATIO = 0.088f

    /** Launch start distance below the wheel center relative to PIN_ORBIT_RATIO. */
    const val LAUNCH_START_RATIO = 1.88f

    /** Pin travel speed in normalized orbit units per second. */
    const val LAUNCH_SPEED_RATIO_PER_SEC = 10.5f

    /** Minimum safe angular separation in degrees derived from exact head circle geometry. */
    val MIN_SAFE_ANGULAR_SEPARATION_DEG: Float =
        ((2.0 * asin(PIN_HEAD_RADIUS_RATIO.toDouble())) * 180.0 / PI).toFloat()

    fun normalizeDeg(deg: Float): Float {
        var d = deg % 360f
        if (d < 0f) d += 360f
        return d
    }

    fun angularDistanceDeg(aDeg: Float, bDeg: Float): Float {
        val diff = abs(normalizeDeg(aDeg) - normalizeDeg(bDeg))
        return minOf(diff, 360f - diff)
    }

    /**
     * Converts a Pin Drop angle (0 deg = straight down / 6 o'clock) into unit circle coordinates
     * where +X is right and +Y is down.
     */
    fun unitVectorForAngle(angleDeg: Float): Pair<Float, Float> {
        val rad = angleDeg * (PI / 180.0)
        val x = -sin(rad).toFloat()
        val y = cos(rad).toFloat()
        return x to y
    }
}

class PinDropEngine(
    initialLevel: LevelConfig,
    private val random: Random = Random.Default,
) {
    private var levelConfig: LevelConfig = initialLevel
    private var phase: GamePhase = GamePhase.PLAYING
    private var wheelRotationDeg: Float = 0f
    private var currentDirection: RotationDirection = initialLevel.initialDirection
    private var currentAngularVelocityDegPerSec: Float =
        initialLevel.baseSpeedDegPerSec * initialLevel.initialDirection.sign

    private val attachedPins = mutableListOf<AttachedPin>()
    private val flyingPins = mutableListOf<FlyingPin>()
    private val particles = mutableListOf<Particle>()

    private var nextPinId = 1
    private var remainingPinsToLaunch = initialLevel.pinsToLaunch
    private var pinsSuccessfullyAttached = 0
    private var elapsedTimeSec = 0f
    private var patternClockSec = 0f
    private var wheelPulse = 0f
    private var flashSuccess = 0f
    private var flashFailure = 0f
    private var collisionInfo: CollisionInfo? = null
    private var lastLaunchElapsedSec = -1f
    private var scoreForAttempt = 0

    init {
        loadLevel(initialLevel)
    }

    fun loadLevel(config: LevelConfig) {
        levelConfig = config
        phase = GamePhase.PLAYING
        wheelRotationDeg = 0f
        currentDirection = if (config.randomizeInitialDirection && random.nextBoolean()) {
            config.initialDirection.reversed()
        } else {
            config.initialDirection
        }
        currentAngularVelocityDegPerSec = config.baseSpeedDegPerSec * currentDirection.sign

        attachedPins.clear()
        flyingPins.clear()
        particles.clear()
        nextPinId = 1
        config.initialPinAnglesDeg.forEach { angle ->
            attachedPins.add(
                AttachedPin(
                    id = nextPinId++,
                    localAngleDeg = PinGeometry.normalizeDeg(angle),
                    numberLabel = null,
                    attachAnimationProgress = 1f,
                )
            )
        }

        remainingPinsToLaunch = config.pinsToLaunch
        pinsSuccessfullyAttached = 0
        elapsedTimeSec = 0f
        patternClockSec = 0f
        wheelPulse = 0f
        flashSuccess = 0f
        flashFailure = 0f
        collisionInfo = null
        lastLaunchElapsedSec = -1f
        scoreForAttempt = 0
    }

    fun pause() {
        if (phase == GamePhase.PLAYING) {
            phase = GamePhase.PAUSED
        }
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) {
            phase = GamePhase.PLAYING
        }
    }

    fun launchPin(): List<GameEvent> {
        if (phase != GamePhase.PLAYING) return emptyList()
        if (remainingPinsToLaunch <= 0) return emptyList()
        // Prevent hardware double-tap bounce within 75ms while permitting rapid rhythmic tapping.
        if (lastLaunchElapsedSec >= 0f && (elapsedTimeSec - lastLaunchElapsedSec) < 0.075f) {
            return emptyList()
        }

        val label = remainingPinsToLaunch
        remainingPinsToLaunch -= 1
        lastLaunchElapsedSec = elapsedTimeSec
        flyingPins.add(
            FlyingPin(
                id = nextPinId++,
                distanceRatio = PinGeometry.LAUNCH_START_RATIO,
                numberLabel = label,
            )
        )
        return listOf(GameEvent.PinLaunched)
    }

    fun step(deltaSec: Float): List<GameEvent> {
        val dt = deltaSec.coerceIn(0f, 0.05f)
        if (dt <= 0f) return emptyList()

        val events = mutableListOf<GameEvent>()

        // Decay visual impulses and particles across all non-paused phases so completion/fail anims play smoothly.
        if (phase != GamePhase.PAUSED) {
            wheelPulse = (wheelPulse - dt * 5.0f).coerceAtLeast(0f)
            flashSuccess = (flashSuccess - dt * 2.2f).coerceAtLeast(0f)
            flashFailure = (flashFailure - dt * 1.8f).coerceAtLeast(0f)

            for (i in attachedPins.indices) {
                val p = attachedPins[i]
                if (p.attachAnimationProgress < 1f) {
                    attachedPins[i] = p.copy(
                        attachAnimationProgress = (p.attachAnimationProgress + dt * 7.5f).coerceAtMost(1f)
                    )
                }
            }

            updateParticles(dt)
        }

        if (phase != GamePhase.PLAYING) {
            // Keep gentle coasting rotation after level completion for elegance.
            if (phase == GamePhase.LEVEL_COMPLETE) {
                wheelRotationDeg = PinGeometry.normalizeDeg(
                    wheelRotationDeg + (currentAngularVelocityDegPerSec * 0.45f) * dt
                )
            }
            return events
        }

        elapsedTimeSec += dt
        patternClockSec += dt

        val angularVelocity = computeAngularVelocity()
        currentAngularVelocityDegPerSec = angularVelocity
        wheelRotationDeg = PinGeometry.normalizeDeg(wheelRotationDeg + angularVelocity * dt)

        // Advance flying pins and check exact 2D circle collision + orbit lock.
        val iterator = flyingPins.listIterator()
        while (iterator.hasNext()) {
            val flying = iterator.next()
            val newDist = flying.distanceRatio - PinGeometry.LAUNCH_SPEED_RATIO_PER_SEC * dt

            // Check collision against all attached pins while flying near the outer ring.
            val hitPin = findCollision(newDist)
            if (hitPin != null) {
                iterator.remove()
                triggerGameOver(newDist, hitPin.id)
                events.add(GameEvent.CollisionDetected)
                return events
            }

            if (newDist <= PinGeometry.PIN_ORBIT_RATIO) {
                iterator.remove()
                val attachedLocalAngle = PinGeometry.normalizeDeg(-wheelRotationDeg)

                // Final exact angular safety check right at lock-in.
                val angularHit = attachedPins.firstOrNull { existing ->
                    PinGeometry.angularDistanceDeg(
                        existing.localAngleDeg,
                        attachedLocalAngle
                    ) < PinGeometry.MIN_SAFE_ANGULAR_SEPARATION_DEG
                }

                if (angularHit != null) {
                    triggerGameOver(PinGeometry.PIN_ORBIT_RATIO, angularHit.id)
                    events.add(GameEvent.CollisionDetected)
                    return events
                }

                attachedPins.add(
                    AttachedPin(
                        id = flying.id,
                        localAngleDeg = attachedLocalAngle,
                        numberLabel = flying.numberLabel,
                        attachAnimationProgress = 0f,
                    )
                )
                pinsSuccessfullyAttached += 1
                wheelPulse = 1f
                scoreForAttempt += calculatePinScore(levelConfig.levelNumber, pinsSuccessfullyAttached)
                events.add(GameEvent.PinAttached)

                if (levelConfig.rotationPattern == RotationPattern.ALTERNATING_ON_PIN &&
                    pinsSuccessfullyAttached % levelConfig.reverseEveryNPins.coerceAtLeast(1) == 0
                ) {
                    currentDirection = currentDirection.reversed()
                }

                if (remainingPinsToLaunch == 0 && flyingPins.isEmpty()) {
                    triggerLevelComplete()
                    events.add(GameEvent.LevelCompleted)
                    return events
                }
            } else {
                iterator.set(flying.copy(distanceRatio = newDist))
            }
        }

        return events
    }

    private fun computeAngularVelocity(): Float {
        val base = levelConfig.baseSpeedDegPerSec
        val variance = levelConfig.speedVariance.coerceIn(0f, 0.85f)
        val period = levelConfig.patternPeriodSec.coerceAtLeast(0.8f)

        return when (levelConfig.rotationPattern) {
            RotationPattern.CONSTANT,
            RotationPattern.ALTERNATING_ON_PIN -> {
                base * currentDirection.sign
            }

            RotationPattern.SPEED_PULSE -> {
                val wave = sin((patternClockSec / period) * 2.0 * PI).toFloat()
                val speed = base * (1f + variance * wave)
                speed.coerceAtLeast(28f) * currentDirection.sign
            }

            RotationPattern.ALTERNATING_TIMED -> {
                val cycle = (patternClockSec % (period * 2f))
                val activeDir = if (cycle < period) {
                    levelConfig.initialDirection
                } else {
                    levelConfig.initialDirection.reversed()
                }
                currentDirection = activeDir
                // Smooth ease near direction flip for fair predictability.
                val phaseInHalf = (cycle % period) / period
                val edgeEase = when {
                    phaseInHalf < 0.12f -> 0.35f + (phaseInHalf / 0.12f) * 0.65f
                    phaseInHalf > 0.88f -> 0.35f + ((1f - phaseInHalf) / 0.12f) * 0.65f
                    else -> 1f
                }
                (base * edgeEase) * activeDir.sign
            }

            RotationPattern.BURST_ACCELERATION -> {
                val normalized = (patternClockSec % period) / period
                val multiplier = if (normalized < 0.55f) {
                    1f - variance * 0.45f
                } else {
                    1f + variance * 0.85f
                }
                (base * multiplier) * currentDirection.sign
            }
        }
    }

    private fun findCollision(flyingDistanceRatio: Float): AttachedPin? {
        if (flyingDistanceRatio > PinGeometry.PIN_ORBIT_RATIO + PinGeometry.PIN_HEAD_RADIUS_RATIO * 2.1f) {
            return null
        }

        // Flying pin travels straight along worldAngle = 0 deg -> unitVector = (0, +1).
        val fx = 0f
        val fy = flyingDistanceRatio
        val collisionDistSq =
            (PinGeometry.PIN_HEAD_RADIUS_RATIO * 2f) * (PinGeometry.PIN_HEAD_RADIUS_RATIO * 2f)

        for (pin in attachedPins) {
            val worldAngle = PinGeometry.normalizeDeg(wheelRotationDeg + pin.localAngleDeg)
            val (ux, uy) = PinGeometry.unitVectorForAngle(worldAngle)
            val px = ux * PinGeometry.PIN_ORBIT_RATIO
            val py = uy * PinGeometry.PIN_ORBIT_RATIO
            val dx = fx - px
            val dy = fy - py
            val distSq = dx * dx + dy * dy
            if (distSq < collisionDistSq) {
                return pin
            }
        }
        return null
    }

    private fun triggerGameOver(flyingDistanceRatio: Float, collidedPinId: Int) {
        phase = GamePhase.GAME_OVER
        flashFailure = 1f
        collisionInfo = CollisionInfo(
            flyingPinAngleDeg = PinGeometry.normalizeDeg(-wheelRotationDeg),
            flyingPinDistanceRatio = flyingDistanceRatio.coerceAtLeast(PinGeometry.PIN_ORBIT_RATIO),
            collidedPinId = collidedPinId,
        )
        spawnParticles(count = 14, baseSpeed = 0.9f)
    }

    private fun triggerLevelComplete() {
        phase = GamePhase.LEVEL_COMPLETE
        flashSuccess = 1f
        scoreForAttempt += levelConfig.levelNumber * 25
        spawnParticles(count = 24, baseSpeed = 1.25f)
    }

    private fun spawnParticles(count: Int, baseSpeed: Float) {
        particles.clear()
        for (i in 0 until count) {
            val angle = (360f / count) * i + random.nextFloat() * 14f
            particles.add(
                Particle(
                    angleDeg = angle,
                    distanceRatio = 0.85f + random.nextFloat() * 0.25f,
                    speedRatioPerSec = baseSpeed * (0.55f + random.nextFloat() * 0.7f),
                    angularDriftDegPerSec = (random.nextFloat() - 0.5f) * 45f,
                    radiusDp = 2.5f + random.nextFloat() * 3.5f,
                    alpha = 1f,
                )
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val it = particles.listIterator()
        while (it.hasNext()) {
            val p = it.next()
            val newAlpha = p.alpha - dt * 1.15f
            if (newAlpha <= 0f) {
                it.remove()
            } else {
                it.set(
                    p.copy(
                        angleDeg = PinGeometry.normalizeDeg(p.angleDeg + p.angularDriftDegPerSec * dt),
                        distanceRatio = p.distanceRatio + p.speedRatioPerSec * dt,
                        alpha = newAlpha,
                    )
                )
            }
        }
    }

    private fun calculatePinScore(levelNumber: Int, attachedCount: Int): Int =
        10 + (levelNumber / 5) * 2 + attachedCount

    fun snapshot(): GameSnapshot = GameSnapshot(
        levelConfig = levelConfig,
        phase = phase,
        wheelRotationDeg = wheelRotationDeg,
        currentDirection = currentDirection,
        currentAngularVelocityDegPerSec = currentAngularVelocityDegPerSec,
        attachedPins = attachedPins.toList(),
        flyingPins = flyingPins.toList(),
        remainingPinsToLaunch = remainingPinsToLaunch,
        pinsSuccessfullyAttached = pinsSuccessfullyAttached,
        elapsedTimeSec = elapsedTimeSec,
        wheelPulse = wheelPulse,
        flashSuccess = flashSuccess,
        flashFailure = flashFailure,
        collisionInfo = collisionInfo,
        particles = particles.toList(),
        scoreForAttempt = scoreForAttempt,
    )
}
