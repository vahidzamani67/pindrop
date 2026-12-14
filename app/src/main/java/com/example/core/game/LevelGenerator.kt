package com.example.core.game

import com.example.domain.model.LevelConfig
import com.example.domain.model.RotationDirection
import com.example.domain.model.RotationPattern
import kotlin.math.min
import kotlin.random.Random

object LevelGenerator {
    const val TOTAL_LEVELS = 120

    fun getLevel(levelNumber: Int): LevelConfig {
        val safeLevel = levelNumber.coerceAtLeast(1)
        val rng = Random(safeLevel * 7919L + 104729L)

        // Handcrafted onboarding curve for levels 1..10 so the first impression feels crisp and addictive.
        return when (safeLevel) {
            1 -> LevelConfig(
                levelNumber = 1,
                initialPinAnglesDeg = listOf(0f, 180f),
                pinsToLaunch = 5,
                baseSpeedDegPerSec = 72f,
                initialDirection = RotationDirection.CLOCKWISE,
                rotationPattern = RotationPattern.CONSTANT,
            )
            2 -> LevelConfig(
                levelNumber = 2,
                initialPinAnglesDeg = listOf(0f, 120f, 240f),
                pinsToLaunch = 6,
                baseSpeedDegPerSec = 82f,
                initialDirection = RotationDirection.CLOCKWISE,
                rotationPattern = RotationPattern.CONSTANT,
            )
            3 -> LevelConfig(
                levelNumber = 3,
                initialPinAnglesDeg = listOf(45f, 135f, 225f, 315f),
                pinsToLaunch = 7,
                baseSpeedDegPerSec = 88f,
                initialDirection = RotationDirection.COUNTER_CLOCKWISE,
                rotationPattern = RotationPattern.CONSTANT,
            )
            4 -> LevelConfig(
                levelNumber = 4,
                initialPinAnglesDeg = listOf(0f, 90f, 180f, 270f),
                pinsToLaunch = 8,
                baseSpeedDegPerSec = 94f,
                initialDirection = RotationDirection.CLOCKWISE,
                rotationPattern = RotationPattern.SPEED_PULSE,
                patternPeriodSec = 3.6f,
                speedVariance = 0.25f,
            )
            5 -> LevelConfig(
                levelNumber = 5,
                initialPinAnglesDeg = listOf(0f, 72f, 144f, 216f, 288f),
                pinsToLaunch = 8,
                baseSpeedDegPerSec = 98f,
                initialDirection = RotationDirection.CLOCKWISE,
                rotationPattern = RotationPattern.ALTERNATING_TIMED,
                patternPeriodSec = 2.8f,
                isChallenge = true,
            )
            6 -> LevelConfig(
                levelNumber = 6,
                initialPinAnglesDeg = listOf(20f, 110f, 200f, 290f),
                pinsToLaunch = 9,
                baseSpeedDegPerSec = 104f,
                initialDirection = RotationDirection.COUNTER_CLOCKWISE,
                rotationPattern = RotationPattern.CONSTANT,
            )
            7 -> LevelConfig(
                levelNumber = 7,
                initialPinAnglesDeg = listOf(0f, 60f, 180f, 240f),
                pinsToLaunch = 9,
                baseSpeedDegPerSec = 106f,
                initialDirection = RotationDirection.CLOCKWISE,
                rotationPattern = RotationPattern.ALTERNATING_ON_PIN,
                reverseEveryNPins = 2,
            )
            8 -> LevelConfig(
                levelNumber = 8,
                initialPinAnglesDeg = listOf(0f, 72f, 144f, 216f, 288f),
                pinsToLaunch = 10,
                baseSpeedDegPerSec = 110f,
                initialDirection = RotationDirection.COUNTER_CLOCKWISE,
                rotationPattern = RotationPattern.SPEED_PULSE,
                patternPeriodSec = 3.0f,
                speedVariance = 0.35f,
            )
            9 -> LevelConfig(
                levelNumber = 9,
                initialPinAnglesDeg = listOf(15f, 75f, 135f, 195f, 255f, 315f),
                pinsToLaunch = 10,
                baseSpeedDegPerSec = 114f,
                initialDirection = RotationDirection.CLOCKWISE,
                rotationPattern = RotationPattern.BURST_ACCELERATION,
                patternPeriodSec = 2.6f,
                speedVariance = 0.35f,
            )
            10 -> LevelConfig(
                levelNumber = 10,
                initialPinAnglesDeg = listOf(0f, 45f, 90f, 180f, 225f, 270f),
                pinsToLaunch = 11,
                baseSpeedDegPerSec = 118f,
                initialDirection = RotationDirection.COUNTER_CLOCKWISE,
                rotationPattern = RotationPattern.ALTERNATING_ON_PIN,
                reverseEveryNPins = 1,
                isChallenge = true,
            )
            else -> generateProceduralLevel(safeLevel, rng)
        }
    }

    private fun generateProceduralLevel(level: Int, rng: Random): LevelConfig {
        val tier = (level - 1) / 10 // 1..11+
        val isChallenge = level % 5 == 0

        val initialPinCount = when {
            isChallenge -> min(8, 4 + tier / 2)
            else -> min(7, 2 + (level % 4) + tier / 3)
        }

        // Keep total pins strictly within fair capacity (<= 21 pins, leaving >= 17 deg avg gap).
        val maxTotalPins = min(21, 12 + tier)
        val rawPinsToLaunch = 7 + (level % 5) + (tier / 2) + if (isChallenge) 2 else 0
        val pinsToLaunch = rawPinsToLaunch.coerceIn(6, (maxTotalPins - initialPinCount).coerceAtLeast(6))

        val initialPins = generateInitialPinAngles(
            count = initialPinCount,
            clustered = isChallenge || (level % 3 == 0),
            rng = rng,
        )

        val baseSpeed = (95f + min(115f, level * 1.15f) + if (isChallenge) 14f else 0f)
            .coerceAtMost(235f)

        val direction = if (rng.nextBoolean()) {
            RotationDirection.CLOCKWISE
        } else {
            RotationDirection.COUNTER_CLOCKWISE
        }

        val pattern = when {
            isChallenge && level % 10 == 0 -> RotationPattern.ALTERNATING_ON_PIN
            isChallenge -> RotationPattern.BURST_ACCELERATION
            level % 7 == 0 -> RotationPattern.ALTERNATING_TIMED
            level % 4 == 0 -> RotationPattern.SPEED_PULSE
            level % 6 == 0 -> RotationPattern.ALTERNATING_ON_PIN
            level % 5 == 2 -> RotationPattern.BURST_ACCELERATION
            else -> RotationPattern.CONSTANT
        }

        val variance = when (pattern) {
            RotationPattern.SPEED_PULSE -> (0.28f + tier * 0.03f).coerceAtMost(0.58f)
            RotationPattern.BURST_ACCELERATION -> (0.30f + tier * 0.03f).coerceAtMost(0.60f)
            else -> 0f
        }

        val period = when (pattern) {
            RotationPattern.ALTERNATING_TIMED -> (2.9f - tier * 0.1f).coerceAtLeast(1.6f)
            RotationPattern.SPEED_PULSE -> (3.2f - tier * 0.08f).coerceAtLeast(1.8f)
            RotationPattern.BURST_ACCELERATION -> (2.8f - tier * 0.08f).coerceAtLeast(1.7f)
            else -> 3.0f
        }

        val reverseEveryN = if (pattern == RotationPattern.ALTERNATING_ON_PIN) {
            if (isChallenge || level > 50) 1 else 2
        } else {
            1
        }

        return LevelConfig(
            levelNumber = level,
            initialPinAnglesDeg = initialPins,
            pinsToLaunch = pinsToLaunch,
            baseSpeedDegPerSec = baseSpeed,
            initialDirection = direction,
            rotationPattern = pattern,
            patternPeriodSec = period,
            speedVariance = variance,
            reverseEveryNPins = reverseEveryN,
            isChallenge = isChallenge,
            randomizeInitialDirection = level >= 12 && !isChallenge && (level % 3 == 1),
        )
    }

    private fun generateInitialPinAngles(
        count: Int,
        clustered: Boolean,
        rng: Random,
    ): List<Float> {
        if (count <= 0) return emptyList()
        val minGap = PinGeometry.MIN_SAFE_ANGULAR_SEPARATION_DEG * 1.4f
        if (!clustered) {
            val offset = rng.nextInt(0, 360).toFloat()
            val step = 360f / count
            return List(count) { idx -> PinGeometry.normalizeDeg(offset + idx * step) }
        }

        val angles = mutableListOf<Float>()
        val start = rng.nextInt(0, 360).toFloat()
        angles.add(start)
        var attempts = 0
        while (angles.size < count && attempts < 200) {
            attempts++
            val candidate = if (rng.nextFloat() < 0.65f) {
                PinGeometry.normalizeDeg(angles.last() + minGap + rng.nextFloat() * 28f)
            } else {
                rng.nextFloat() * 360f
            }
            val valid = angles.all { PinGeometry.angularDistanceDeg(it, candidate) >= minGap }
            if (valid) {
                angles.add(candidate)
            }
        }
        // Fallback symmetric fill if random clustering couldn't place all pins.
        if (angles.size < count) {
            val step = 360f / count
            return List(count) { idx -> PinGeometry.normalizeDeg(start + idx * step) }
        }
        return angles.sorted()
    }
}
