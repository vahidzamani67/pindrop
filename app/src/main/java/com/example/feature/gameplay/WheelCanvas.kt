package com.example.feature.gameplay

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.core.design.PinDropExtendedColors
import com.example.core.design.PinDropTheme
import com.example.core.game.PinGeometry
import com.example.domain.model.GamePhase
import com.example.domain.model.GameSnapshot
import com.example.domain.model.RotationDirection
import kotlin.math.min

@Composable
fun WheelCanvas(
    snapshotState: State<GameSnapshot>,
    modifier: Modifier = Modifier,
) {
    val extended = PinDropTheme.colors
    val pinLabelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }
    val coreTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        val snap = snapshotState.value
        val w = size.width
        val h = size.height

        // Center wheel slightly above vertical midpoint to leave generous launch runway at bottom.
        val cx = w / 2f
        val cy = h * 0.39f

        // Compute pinOrbitRadius cleanly from available vertical & horizontal space so nothing clips.
        val maxOrbitByWidth = w * 0.38f
        val maxOrbitByTop = cy * 0.78f
        val maxOrbitByBottom = (h - cy) / 2.45f
        val orbitRadius = min(maxOrbitByWidth, min(maxOrbitByTop, maxOrbitByBottom))
            .coerceAtLeast(60f)

        val coreRadius = orbitRadius * PinGeometry.WHEEL_CORE_RATIO * (1f + snap.wheelPulse * 0.055f)
        val headRadius = orbitRadius * PinGeometry.PIN_HEAD_RADIUS_RATIO
        val stemWidth = (headRadius * 0.24f).coerceIn(1.5.dp.toPx(), 3.2.dp.toPx())

        // 0. Controlled radial lighting around wheel in Dark Premium theme
        if (extended.hasAmbientGlow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extended.wheelGlow.copy(alpha = 0.20f + snap.wheelPulse * 0.14f),
                        extended.wheelGlow.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = orbitRadius * 1.48f,
                ),
                radius = orbitRadius * 1.48f,
                center = Offset(cx, cy),
            )
        }

        // 1. Subtle failure or success ambient halo
        if (snap.flashSuccess > 0f) {
            drawCircle(
                color = extended.success.copy(alpha = snap.flashSuccess * 0.18f),
                radius = orbitRadius * (1.25f + (1f - snap.flashSuccess) * 0.35f),
                center = Offset(cx, cy),
            )
        }
        if (snap.flashFailure > 0f) {
            drawCircle(
                color = extended.failure.copy(alpha = snap.flashFailure * 0.20f),
                radius = orbitRadius * 1.45f,
                center = Offset(cx, cy),
            )
        }

        // 2. Subtle architectural orbit guide circle
        drawCircle(
            color = extended.subtleGrid.copy(alpha = if (extended.isDark) 0.75f else 0.9f),
            radius = orbitRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
        )

        // 3. Attached pins
        val collidedId = snap.collisionInfo?.collidedPinId
        for (pin in snap.attachedPins) {
            val worldAngle = PinGeometry.normalizeDeg(snap.wheelRotationDeg + pin.localAngleDeg)
            val (ux, uy) = PinGeometry.unitVectorForAngle(worldAngle)

            val t = pin.attachAnimationProgress
            val popScale = if (t < 1f) {
                0.85f + 0.25f * kotlin.math.sin(t * kotlin.math.PI).toFloat() + 0.15f * t
            } else {
                1f
            }

            val tipDist = orbitRadius * popScale
            val start = Offset(cx + ux * coreRadius, cy + uy * coreRadius)
            val end = Offset(cx + ux * tipDist, cy + uy * tipDist)

            val isCollided = pin.id == collidedId && snap.phase == GamePhase.GAME_OVER
            val isPreplaced = pin.numberLabel == null
            val pinColor = when {
                isCollided -> extended.failure
                isPreplaced -> extended.pinPreplaced
                else -> extended.pinPrimary
            }

            drawLine(
                color = pinColor,
                start = start,
                end = end,
                strokeWidth = stemWidth,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = pinColor,
                radius = headRadius * (if (isCollided) 1.15f else 1f),
                center = end,
            )

            if (isPreplaced && !isCollided) {
                // Crisp inner ring distinguishes pre-mounted pins cleanly across both themes.
                drawCircle(
                    color = extended.wheelCoreText.copy(alpha = 0.75f),
                    radius = headRadius * 0.28f,
                    center = end,
                )
            }

            if (isCollided) {
                drawCircle(
                    color = extended.failure.copy(alpha = 0.42f),
                    radius = headRadius * 1.75f,
                    center = end,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            pin.numberLabel?.let { label ->
                val labelColor = if (extended.isDark) {
                    extended.wheelCoreText
                } else {
                    extended.wheelCore
                }
                drawPinLabel(
                    text = label.toString(),
                    center = end,
                    headRadius = headRadius,
                    textColor = labelColor.toArgb(),
                    paint = pinLabelPaint,
                )
            }
        }

        // 4. Flying pins in mid-launch
        for (flying in snap.flyingPins) {
            val y = cy + flying.distanceRatio * orbitRadius
            val stemTailY = y + orbitRadius * (1f - PinGeometry.WHEEL_CORE_RATIO) * 0.72f
            drawLine(
                color = extended.pinPrimary,
                start = Offset(cx, stemTailY),
                end = Offset(cx, y),
                strokeWidth = stemWidth,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = extended.pinPrimary,
                radius = headRadius,
                center = Offset(cx, y),
            )
            val labelColor = if (extended.isDark) extended.wheelCoreText else extended.wheelCore
            drawPinLabel(
                text = flying.numberLabel.toString(),
                center = Offset(cx, y),
                headRadius = headRadius,
                textColor = labelColor.toArgb(),
                paint = pinLabelPaint,
            )
        }

        // 5. Frozen colliding pin at exact impact point on Game Over
        snap.collisionInfo?.let { info ->
            if (snap.phase == GamePhase.GAME_OVER) {
                val impactY = cy + info.flyingPinDistanceRatio * orbitRadius
                val impactCenter = Offset(cx, impactY)
                drawLine(
                    color = extended.failure,
                    start = Offset(cx, impactY + orbitRadius * 0.45f),
                    end = impactCenter,
                    strokeWidth = stemWidth,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = extended.failure,
                    radius = headRadius * 1.12f,
                    center = impactCenter,
                )
                drawCircle(
                    color = extended.failure.copy(alpha = 0.45f),
                    radius = headRadius * 1.85f,
                    center = impactCenter,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }

        // 6. Central wheel core + Aqua Splash directional ring
        drawCircle(
            color = extended.wheelCore,
            radius = coreRadius,
            center = Offset(cx, cy),
        )

        val ringColor = when (snap.phase) {
            GamePhase.GAME_OVER -> extended.failure
            GamePhase.LEVEL_COMPLETE -> extended.success
            else -> extended.wheelRing
        }
        drawCircle(
            color = ringColor.copy(alpha = (if (extended.hasAmbientGlow) 0.48f else 0.30f) + snap.wheelPulse * 0.45f),
            radius = coreRadius + 3.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )

        // Subtle rotating arc tick on the wheel core to visualize rotation direction & speed
        val arcStartAngle = snap.wheelRotationDeg + 90f - 28f
        val sweep = if (snap.currentDirection == RotationDirection.CLOCKWISE) 56f else -56f
        val arcRadius = coreRadius * 0.72f
        drawArc(
            color = ringColor,
            startAngle = arcStartAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - arcRadius, cy - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
        )

        // Remaining pins counter inside the central wheel
        coreTextPaint.color = extended.wheelCoreText.toArgb()
        coreTextPaint.textSize = (coreRadius * 0.72f).coerceIn(14.dp.toPx(), 32.dp.toPx())
        val metrics = coreTextPaint.fontMetrics
        val baselineY = cy - (metrics.ascent + metrics.descent) / 2f
        drawContext.canvas.nativeCanvas.drawText(
            snap.remainingPinsToLaunch.toString(),
            cx,
            baselineY,
            coreTextPaint,
        )

        // 7. Waiting pin queue at the bottom
        drawWaitingQueue(
            cx = cx,
            cy = cy,
            orbitRadius = orbitRadius,
            headRadius = headRadius,
            remaining = snap.remainingPinsToLaunch,
            extended = extended,
            paint = pinLabelPaint,
        )

        // 8. Celebration / failure particles
        for (p in snap.particles) {
            val (ux, uy) = PinGeometry.unitVectorForAngle(p.angleDeg)
            val px = cx + ux * (p.distanceRatio * orbitRadius)
            val py = cy + uy * (p.distanceRatio * orbitRadius)
            val pColor = if (snap.phase == GamePhase.GAME_OVER) {
                extended.failure
            } else {
                extended.success
            }
            drawCircle(
                color = pColor.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(px, py),
            )
        }
    }
}

private fun DrawScope.drawWaitingQueue(
    cx: Float,
    cy: Float,
    orbitRadius: Float,
    headRadius: Float,
    remaining: Int,
    extended: PinDropExtendedColors,
    paint: Paint,
) {
    val visibleCount = min(remaining, 5)
    if (visibleCount <= 0) return

    val firstY = cy + orbitRadius * PinGeometry.LAUNCH_START_RATIO
    val spacing = headRadius * 2.7f

    for (i in 0 until visibleCount) {
        val number = remaining - i
        val y = firstY + i * spacing
        if (y + headRadius > size.height - 4.dp.toPx()) break

        val alpha = when (i) {
            0 -> 1f
            1 -> 0.72f
            2 -> 0.48f
            else -> 0.28f
        }
        val color = if (i == 0) {
            extended.pinPrimary
        } else {
            extended.pinPrimary.copy(alpha = alpha * 0.72f)
        }

        drawCircle(
            color = color,
            radius = headRadius,
            center = Offset(cx, y),
        )
        if (i == 0) {
            drawCircle(
                color = extended.wheelRing.copy(alpha = if (extended.hasAmbientGlow) 0.48f else 0.30f),
                radius = headRadius * 1.44f,
                center = Offset(cx, y),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
        val labelColor = if (extended.isDark) extended.wheelCoreText else extended.wheelCore
        drawPinLabel(
            text = number.toString(),
            center = Offset(cx, y),
            headRadius = headRadius,
            textColor = labelColor.toArgb(),
            paint = paint,
        )
    }
}

private fun DrawScope.drawPinLabel(
    text: String,
    center: Offset,
    headRadius: Float,
    textColor: Int,
    paint: Paint,
) {
    paint.color = textColor
    paint.textSize = (headRadius * 0.95f).coerceAtLeast(8.dp.toPx())
    val metrics = paint.fontMetrics
    val y = center.y - (metrics.ascent + metrics.descent) / 2f
    drawContext.canvas.nativeCanvas.drawText(text, center.x, y, paint)
}
