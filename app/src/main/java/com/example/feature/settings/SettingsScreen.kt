package com.example.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.design.PinDropPalette
import com.example.core.design.PinDropTheme
import com.example.core.game.PinGeometry
import com.example.domain.model.ThemeMode
import com.example.domain.model.VibrationStrength

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val progress = uiState.progress
    var showResetDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
            Spacer(modifier = Modifier.height(8.dp))

            SectionHeader(stringResource(R.string.settings_audio_section))
            SettingsCard {
                ToggleRow(
                    title = stringResource(R.string.settings_sound_effects),
                    subtitle = stringResource(R.string.settings_sound_effects_desc),
                    checked = settings.soundEnabled,
                    onCheckedChange = viewModel::setSoundEnabled,
                    testTag = "sound_switch",
                )
                HairlineDivider()
                ToggleRow(
                    title = stringResource(R.string.settings_music),
                    subtitle = stringResource(R.string.settings_music_desc),
                    checked = settings.musicEnabled,
                    onCheckedChange = viewModel::setMusicEnabled,
                    testTag = "music_switch",
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(stringResource(R.string.settings_feedback_section))
            SettingsCard {
                ToggleRow(
                    title = stringResource(R.string.settings_haptics),
                    subtitle = stringResource(R.string.settings_haptics_desc),
                    checked = settings.hapticsEnabled,
                    onCheckedChange = viewModel::setHapticsEnabled,
                    testTag = "haptics_switch",
                )
                HairlineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (settings.hapticsEnabled) 1f else 0.45f)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_vibration_strength),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SegmentedSelector(
                        options = listOf(
                            VibrationStrength.LIGHT to stringResource(R.string.settings_vibration_light),
                            VibrationStrength.MEDIUM to stringResource(R.string.settings_vibration_medium),
                            VibrationStrength.STRONG to stringResource(R.string.settings_vibration_strong),
                        ),
                        selected = settings.vibrationStrength,
                        enabled = settings.hapticsEnabled,
                        onSelect = viewModel::setVibrationStrength,
                        tagPrefix = "vibration",
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(stringResource(R.string.settings_appearance_section))
            SettingsCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_theme),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    ThemePreviewSelector(
                        selected = settings.themeMode,
                        onSelect = viewModel::setThemeMode,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(stringResource(R.string.settings_progress_section))
            SettingsCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = stringResource(
                            R.string.settings_stats_summary,
                            progress.completedLevels.size,
                            progress.totalAttempts,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("reset_progress_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, PinDropTheme.colors.failure.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PinDropTheme.colors.failure,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_reset_progress),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.settings_reset_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_reset_confirm_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetProgress()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_reset_confirm_action),
                        color = PinDropTheme.colors.failure,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_cancel),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            content()
        }
    }
}

@Composable
private fun HairlineDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

@Composable
private fun <T : Enum<T>> SegmentedSelector(
    options: List<Pair<T, String>>,
    selected: T,
    enabled: Boolean,
    onSelect: (T) -> Unit,
    tagPrefix: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable(enabled = enabled) { onSelect(value) }
                    .testTag("${tagPrefix}_${value.name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun ThemePreviewSelector(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ThemePreviewCard(
            mode = ThemeMode.LIGHT,
            title = stringResource(R.string.settings_theme_light),
            selected = selected == ThemeMode.LIGHT,
            onClick = { onSelect(ThemeMode.LIGHT) },
            modifier = Modifier
                .weight(1f)
                .testTag("theme_light"),
        )
        ThemePreviewCard(
            mode = ThemeMode.DARK,
            title = stringResource(R.string.settings_theme_dark),
            selected = selected == ThemeMode.DARK,
            onClick = { onSelect(ThemeMode.DARK) },
            modifier = Modifier
                .weight(1f)
                .testTag("theme_dark"),
        )
        ThemePreviewCard(
            mode = ThemeMode.SYSTEM,
            title = stringResource(R.string.settings_theme_system),
            selected = selected == ThemeMode.SYSTEM,
            onClick = { onSelect(ThemeMode.SYSTEM) },
            modifier = Modifier
                .weight(1f)
                .testTag("theme_system"),
        )
    }
}

@Composable
private fun ThemePreviewCard(
    mode: ThemeMode,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    val borderWidth = if (selected) 2.dp else 1.dp

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h * 0.48f

                when (mode) {
                    ThemeMode.LIGHT -> {
                        drawRect(color = PinDropPalette.LightBackground)
                        drawMiniWheelPreview(
                            cx = cx,
                            cy = cy,
                            wheelColor = PinDropPalette.LightGameWheel,
                            pinColor = PinDropPalette.LightPins,
                            withGlow = false,
                        )
                    }
                    ThemeMode.DARK -> {
                        drawRect(color = PinDropPalette.DarkBackground)
                        drawMiniWheelPreview(
                            cx = cx,
                            cy = cy,
                            wheelColor = PinDropPalette.DarkGameWheel,
                            pinColor = PinDropPalette.DarkPins,
                            withGlow = true,
                        )
                    }
                    ThemeMode.SYSTEM -> {
                        drawRect(
                            color = PinDropPalette.LightBackground,
                            topLeft = Offset.Zero,
                            size = Size(w / 2f, h),
                        )
                        drawRect(
                            color = PinDropPalette.DarkBackground,
                            topLeft = Offset(w / 2f, 0f),
                            size = Size(w / 2f, h),
                        )
                        drawMiniWheelPreview(
                            cx = cx,
                            cy = cy,
                            wheelColor = PinDropPalette.LightGameWheel,
                            pinColor = PinDropPalette.AquaSplash,
                            withGlow = false,
                        )
                    }
                }
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniWheelPreview(
    cx: Float,
    cy: Float,
    wheelColor: Color,
    pinColor: Color,
    withGlow: Boolean,
) {
    val orbit = size.minDimension * 0.34f
    val core = orbit * 0.44f
    val head = orbit * 0.14f

    if (withGlow) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    pinColor.copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = orbit * 1.45f,
            ),
            radius = orbit * 1.45f,
            center = Offset(cx, cy),
        )
    }

    val angles = listOf(35f, 145f, 235f, 320f)
    angles.forEach { deg ->
        val (ux, uy) = PinGeometry.unitVectorForAngle(deg)
        val start = Offset(cx + ux * core, cy + uy * core)
        val end = Offset(cx + ux * orbit, cy + uy * orbit)
        drawLine(
            color = pinColor,
            start = start,
            end = end,
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = pinColor,
            radius = head,
            center = end,
        )
    }

    drawCircle(
        color = wheelColor,
        radius = core,
        center = Offset(cx, cy),
    )
}
