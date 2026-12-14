package com.example.core.game

import com.example.domain.model.GamePhase
import com.example.domain.model.LevelConfig
import com.example.domain.model.RotationDirection
import com.example.domain.model.RotationPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PinDropEngineTest {

    @Test
    fun `angular distance wraps cleanly across 360 degrees`() {
        assertEquals(10f, PinGeometry.angularDistanceDeg(355f, 5f), 0.001f)
        assertEquals(180f, PinGeometry.angularDistanceDeg(0f, 180f), 0.001f)
        assertEquals(0f, PinGeometry.angularDistanceDeg(360f, 0f), 0.001f)
    }

    @Test
    fun `pin launches and attaches safely in open space`() {
        val level = LevelConfig(
            levelNumber = 1,
            initialPinAnglesDeg = listOf(180f),
            pinsToLaunch = 2,
            baseSpeedDegPerSec = 0f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.CONSTANT,
        )
        val engine = PinDropEngine(level)

        val launchEvents = engine.launchPin()
        assertEquals(listOf(GameEvent.PinLaunched), launchEvents)
        assertEquals(1, engine.snapshot().remainingPinsToLaunch)

        var attached = false
        repeat(20) {
            val events = engine.step(0.016f)
            if (events.contains(GameEvent.PinAttached)) {
                attached = true
            }
        }
        assertTrue(attached)
        val snap = engine.snapshot()
        assertEquals(GamePhase.PLAYING, snap.phase)
        assertEquals(1, snap.pinsSuccessfullyAttached)
        assertEquals(2, snap.attachedPins.size)
    }

    @Test
    fun `collision triggers game over when launching directly into existing pin`() {
        val level = LevelConfig(
            levelNumber = 1,
            initialPinAnglesDeg = listOf(0f), // Directly at bottom launch vector
            pinsToLaunch = 3,
            baseSpeedDegPerSec = 0f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.CONSTANT,
        )
        val engine = PinDropEngine(level)
        engine.launchPin()

        var collided = false
        repeat(20) {
            val events = engine.step(0.016f)
            if (events.contains(GameEvent.CollisionDetected)) {
                collided = true
            }
        }

        assertTrue(collided)
        val snap = engine.snapshot()
        assertEquals(GamePhase.GAME_OVER, snap.phase)
        assertNotNull(snap.collisionInfo)
    }

    @Test
    fun `attaching all required pins completes the level`() {
        val level = LevelConfig(
            levelNumber = 2,
            initialPinAnglesDeg = listOf(180f),
            pinsToLaunch = 2,
            baseSpeedDegPerSec = 90f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.CONSTANT,
        )
        val engine = PinDropEngine(level)

        // Launch pin 1
        engine.launchPin()
        repeat(20) { engine.step(0.016f) }

        // Advance wheel away from previous pin, then launch pin 2
        repeat(30) { engine.step(0.016f) }
        engine.launchPin()
        var completed = false
        repeat(25) {
            if (engine.step(0.016f).contains(GameEvent.LevelCompleted)) {
                completed = true
            }
        }

        assertTrue(completed)
        val snap = engine.snapshot()
        assertEquals(GamePhase.LEVEL_COMPLETE, snap.phase)
        assertTrue(snap.scoreForAttempt > 0)
    }

    @Test
    fun `double tap debounce blocks ultra-fast bounce within 75ms`() {
        val level = LevelConfig(
            levelNumber = 1,
            initialPinAnglesDeg = emptyList(),
            pinsToLaunch = 5,
            baseSpeedDegPerSec = 90f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.CONSTANT,
        )
        val engine = PinDropEngine(level)

        assertEquals(1, engine.launchPin().size)
        engine.step(0.020f)
        assertTrue(engine.launchPin().isEmpty())

        // After > 75ms, intentional rapid tap succeeds
        engine.step(0.040f)
        engine.step(0.040f)
        assertEquals(1, engine.launchPin().size)
    }

    @Test
    fun `alternating on pin reverses rotation direction`() {
        val level = LevelConfig(
            levelNumber = 10,
            initialPinAnglesDeg = listOf(180f),
            pinsToLaunch = 3,
            baseSpeedDegPerSec = 100f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.ALTERNATING_ON_PIN,
            reverseEveryNPins = 1,
        )
        val engine = PinDropEngine(level)
        assertEquals(RotationDirection.CLOCKWISE, engine.snapshot().currentDirection)

        engine.launchPin()
        repeat(20) { engine.step(0.016f) }

        assertEquals(RotationDirection.COUNTER_CLOCKWISE, engine.snapshot().currentDirection)
    }

    @Test
    fun `pause freezes wheel rotation and ignores launch taps`() {
        val level = LevelGenerator.getLevel(1)
        val engine = PinDropEngine(level)
        engine.step(0.016f)
        val angleBeforePause = engine.snapshot().wheelRotationDeg

        engine.pause()
        assertEquals(GamePhase.PAUSED, engine.snapshot().phase)
        assertTrue(engine.launchPin().isEmpty())

        repeat(10) { engine.step(0.016f) }
        assertEquals(angleBeforePause, engine.snapshot().wheelRotationDeg, 0.001f)

        engine.resume()
        assertEquals(GamePhase.PLAYING, engine.snapshot().phase)
    }

    @Test
    fun `all 120 generated levels are geometrically valid and fair`() {
        for (levelNum in 1..LevelGenerator.TOTAL_LEVELS) {
            val config = LevelGenerator.getLevel(levelNum)
            assertEquals(levelNum, config.levelNumber)
            assertTrue("Level $levelNum must require pins", config.pinsToLaunch >= 5)
            assertTrue("Level $levelNum speed must be positive", config.baseSpeedDegPerSec > 0f)
            assertEquals(levelNum % 5 == 0, config.isChallenge)

            val angles = config.initialPinAnglesDeg
            for (i in angles.indices) {
                for (j in i + 1 until angles.size) {
                    val gap = PinGeometry.angularDistanceDeg(angles[i], angles[j])
                    assertTrue(
                        "Level $levelNum initial pins overlap ($gap deg)",
                        gap >= PinGeometry.MIN_SAFE_ANGULAR_SEPARATION_DEG,
                    )
                }
            }
        }
    }

    @Test
    fun `rotation calculations advance accurately for clockwise and counter-clockwise`() {
        val cwLevel = LevelConfig(
            levelNumber = 1,
            initialPinAnglesDeg = emptyList(),
            pinsToLaunch = 4,
            baseSpeedDegPerSec = 100f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.CONSTANT,
        )
        val cwEngine = PinDropEngine(cwLevel)
        cwEngine.step(0.05f)
        assertEquals(5f, cwEngine.snapshot().wheelRotationDeg, 0.01f)

        val ccwLevel = cwLevel.copy(initialDirection = RotationDirection.COUNTER_CLOCKWISE)
        val ccwEngine = PinDropEngine(ccwLevel)
        ccwEngine.step(0.05f)
        assertEquals(355f, ccwEngine.snapshot().wheelRotationDeg, 0.01f)
    }

    @Test
    fun `variable speed pulse modulates angular velocity over period`() {
        val level = LevelConfig(
            levelNumber = 4,
            initialPinAnglesDeg = emptyList(),
            pinsToLaunch = 5,
            baseSpeedDegPerSec = 100f,
            initialDirection = RotationDirection.CLOCKWISE,
            rotationPattern = RotationPattern.SPEED_PULSE,
            patternPeriodSec = 4.0f,
            speedVariance = 0.4f,
        )
        val engine = PinDropEngine(level)

        // At quarter period (1.0s), sin(pi/2) = 1 -> velocity should be near 140 deg/s
        repeat(20) { engine.step(0.05f) }
        val peakVelocity = engine.snapshot().currentAngularVelocityDegPerSec
        assertTrue("Expected boosted speed near 140, got $peakVelocity", peakVelocity > 130f)

        // At three-quarter period (3.0s), sin(3pi/2) = -1 -> velocity should be near 60 deg/s
        repeat(40) { engine.step(0.05f) }
        val troughVelocity = engine.snapshot().currentAngularVelocityDegPerSec
        assertTrue("Expected reduced speed near 60, got $troughVelocity", troughVelocity < 70f)
    }
}
