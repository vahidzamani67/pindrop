package com.example.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.design.PinDropTheme
import com.example.core.game.PinGeometry
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val contentAlpha = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0.65f) }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        )
    }

    LaunchedEffect(Unit) {
        ringProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        )
        delay(550)
        onFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_wheel")
    val rotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "splash_rotation",
    )

    val extended = PinDropTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .safeDrawingPadding()
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Canvas(modifier = Modifier.size(136.dp)) {
                val scale = ringProgress.value
                val cx = size.width / 2f
                val cy = size.height / 2f
                val orbitRadius = (size.minDimension * 0.42f) * scale
                val coreRadius = orbitRadius * 0.38f
                val headRadius = orbitRadius * 0.10f

                if (extended.hasAmbientGlow) {
                    drawCircle(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                primary.copy(alpha = 0.22f),
                                primary.copy(alpha = 0f),
                            ),
                            center = Offset(cx, cy),
                            radius = orbitRadius * 1.45f,
                        ),
                        radius = orbitRadius * 1.45f,
                        center = Offset(cx, cy),
                    )
                }

                // Outer precision guide ring
                drawCircle(
                    color = primary.copy(alpha = 0.28f),
                    radius = orbitRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx()),
                )

                // Six symmetric geometric pins
                for (i in 0 until 6) {
                    val angle = rotationDeg + i * 60f
                    val (ux, uy) = PinGeometry.unitVectorForAngle(angle)
                    val start = Offset(cx + ux * coreRadius, cy + uy * coreRadius)
                    val end = Offset(cx + ux * orbitRadius, cy + uy * orbitRadius)
                    val color = if (i % 2 == 0) extended.pinPrimary else extended.pinPreplaced
                    drawLine(
                        color = color,
                        start = start,
                        end = end,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = color,
                        radius = headRadius,
                        center = end,
                    )
                }

                // Core disc
                drawCircle(
                    color = extended.wheelCore,
                    radius = coreRadius,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = primary,
                    radius = coreRadius * 0.34f,
                    center = Offset(cx, cy),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 6.sp),
                color = onBg,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.labelMedium,
                color = secondary,
            )
        }
    }
}
