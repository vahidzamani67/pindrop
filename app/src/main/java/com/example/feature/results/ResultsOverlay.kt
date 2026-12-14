package com.example.feature.results

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.design.PinDropTheme
import com.example.domain.model.GamePhase
import com.example.domain.model.ThemeMode

@Composable
fun ResultsOverlay(
    phase: GamePhase,
    levelNumber: Int,
    attemptScore: Int,
    bestScore: Int,
    currentThemeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onNextLevel: () -> Unit,
    onRetry: () -> Unit,
    onResume: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val visible = phase == GamePhase.LEVEL_COMPLETE ||
        phase == GamePhase.GAME_OVER ||
        phase == GamePhase.PAUSED

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(
            initialScale = 0.92f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (phase) {
                GamePhase.LEVEL_COMPLETE -> LevelCompleteCard(
                    levelNumber = levelNumber,
                    attemptScore = attemptScore,
                    bestScore = maxOf(bestScore, attemptScore),
                    onNextLevel = onNextLevel,
                    onMainMenu = onMainMenu,
                )
                GamePhase.GAME_OVER -> GameOverCard(
                    levelNumber = levelNumber,
                    attemptScore = attemptScore,
                    bestScore = maxOf(bestScore, attemptScore),
                    onRetry = onRetry,
                    onMainMenu = onMainMenu,
                )
                GamePhase.PAUSED -> PauseCard(
                    levelNumber = levelNumber,
                    currentThemeMode = currentThemeMode,
                    onSelectTheme = onSelectTheme,
                    onResume = onResume,
                    onRestart = onRetry,
                    onMainMenu = onMainMenu,
                )
                else -> Unit
            }
        }
    }
}

@Composable
private fun LevelCompleteCard(
    levelNumber: Int,
    attemptScore: Int,
    bestScore: Int,
    onNextLevel: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val extended = PinDropTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 380.dp)
            .testTag("level_complete_overlay"),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extended.success.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = extended.success,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.result_complete_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.result_complete_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(24.dp))

            ResultMetricsRow(
                levelNumber = levelNumber,
                score = attemptScore,
                best = bestScore,
            )

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = onNextLevel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("next_level_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            ) {
                Text(
                    text = stringResource(R.string.result_next_level).uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onMainMenu,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("results_menu_button"),
            ) {
                Text(
                    text = stringResource(R.string.result_main_menu),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GameOverCard(
    levelNumber: Int,
    attemptScore: Int,
    bestScore: Int,
    onRetry: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val extended = PinDropTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 380.dp)
            .testTag("game_over_overlay"),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extended.failure.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = extended.failure,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.result_gameover_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.result_gameover_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(24.dp))

            ResultMetricsRow(
                levelNumber = levelNumber,
                score = attemptScore,
                best = bestScore,
            )

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("retry_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.failure,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            ) {
                Text(
                    text = stringResource(R.string.result_retry).uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onMainMenu,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("results_menu_button"),
            ) {
                Text(
                    text = stringResource(R.string.result_main_menu),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PauseCard(
    levelNumber: Int,
    currentThemeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .testTag("pause_overlay"),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.gameplay_paused_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.gameplay_level_label, levelNumber),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Instant theme switcher inside Pause so theme changes never interrupt progress
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val options = listOf(
                    ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
                    ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
                    ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
                )
                options.forEach { (mode, label) ->
                    val selected = mode == currentThemeMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.surface
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onSelectTheme(mode) }
                            .testTag("pause_theme_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("resume_button"),
                shape = CircleShape,
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            ) {
                Text(
                    text = stringResource(R.string.gameplay_resume).uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = onRestart,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("pause_restart_button"),
            ) {
                Text(
                    text = stringResource(R.string.gameplay_restart),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            TextButton(
                onClick = onMainMenu,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("results_menu_button"),
            ) {
                Text(
                    text = stringResource(R.string.gameplay_exit_menu),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ResultMetricsRow(
    levelNumber: Int,
    score: Int,
    best: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        MetricCell(label = stringResource(R.string.result_level_label), value = levelNumber.toString())
        MetricCell(label = stringResource(R.string.result_score_label), value = score.toString())
        MetricCell(label = stringResource(R.string.result_best_label), value = best.toString())
    }
}

@Composable
private fun MetricCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
