package com.example.feature.menu

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.design.PinDropTheme
import com.example.core.game.LevelGenerator
import com.example.core.game.PinGeometry

@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    onPlayClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLevelSheet by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "menu_emblem")
    val emblemRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "menu_emblem_rot",
    )

    val extended = PinDropTheme.colors
    val primary = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .testTag("menu_screen"),
        contentAlignment = Alignment.Center,
    ) {
        val isCompactHeight = maxHeight < 560.dp
        val emblemSize = if (isCompactHeight) 144.dp else 196.dp
        val heroSpacing = if (isCompactHeight) 14.dp else 28.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Wordmark + Sound toggle + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(primary)
                    )
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.8.sp),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { viewModel.toggleSound(uiState.settings.soundEnabled) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .testTag("menu_sound_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (uiState.settings.soundEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }

                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .testTag("menu_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Center hero: Minimalist animated wheel + Current Level selector
            Column(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier.size(emblemSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val orbitRadius = size.minDimension * 0.42f
                        val coreRadius = orbitRadius * 0.46f
                        val headRadius = orbitRadius * 0.085f

                        if (extended.hasAmbientGlow) {
                            drawCircle(
                                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                    colors = listOf(
                                        extended.wheelGlow.copy(alpha = 0.22f),
                                        extended.wheelGlow.copy(alpha = 0f),
                                    ),
                                    center = Offset(cx, cy),
                                    radius = orbitRadius * 1.4f,
                                ),
                                radius = orbitRadius * 1.4f,
                                center = Offset(cx, cy),
                            )
                        }

                        drawCircle(
                            color = extended.subtleGrid,
                            radius = orbitRadius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        val pinAngles = listOf(0f, 51f, 102f, 180f, 231f, 305f)
                        pinAngles.forEachIndexed { idx, baseAngle ->
                            val angle = emblemRotation + baseAngle
                            val (ux, uy) = PinGeometry.unitVectorForAngle(angle)
                            val start = Offset(cx + ux * coreRadius, cy + uy * coreRadius)
                            val end = Offset(cx + ux * orbitRadius, cy + uy * orbitRadius)
                            val color = if (idx % 2 == 0) extended.pinPrimary else extended.pinPreplaced
                            drawLine(
                                color = color,
                                start = start,
                                end = end,
                                strokeWidth = 1.75.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(
                                color = color,
                                radius = headRadius,
                                center = end,
                            )
                        }

                        drawCircle(
                            color = extended.wheelCore,
                            radius = coreRadius,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = primary.copy(alpha = 0.7f),
                            radius = coreRadius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }

                    // Level number inside wheel core (tappable to open level selector)
                    Column(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showLevelSheet = true }
                            .padding(14.dp)
                            .testTag("menu_level_selector"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.menu_current_level),
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.wheelCoreText.copy(alpha = 0.65f),
                        )
                        Text(
                            text = uiState.progress.currentLevel.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.headlineMedium,
                            color = extended.wheelCoreText,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(heroSpacing))

                Text(
                    text = stringResource(R.string.menu_continue_level, uiState.progress.currentLevel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 20.dp))

                Button(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .height(60.dp)
                        .widthIn(min = 216.dp)
                        .testTag("play_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.menu_play).uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                    )
                }
            }

            // Bottom minimal stats bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatColumn(
                        label = stringResource(R.string.menu_best_score),
                        value = uiState.progress.bestScore.toString(),
                        testTag = "menu_best_score",
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )

                    StatColumn(
                        label = stringResource(R.string.menu_completed),
                        value = "${uiState.progress.completedLevels.size}/${LevelGenerator.TOTAL_LEVELS}",
                        testTag = "menu_completed_count",
                    )
                }
            }
        }
    }

    if (showLevelSheet) {
        LevelSelectSheet(
            progress = uiState.progress,
            onSelectLevel = { level ->
                showLevelSheet = false
                viewModel.selectLevel(level)
                onPlayClick()
            },
            onDismiss = { showLevelSheet = false },
        )
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag(testTag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
