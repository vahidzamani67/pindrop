package com.example.core.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PinDropExtendedColors(
    val isDark: Boolean,
    val pinPrimary: Color,
    val pinPreplaced: Color,
    val wheelCore: Color,
    val wheelCoreText: Color,
    val wheelRing: Color,
    val wheelGlow: Color,
    val success: Color,
    val failure: Color,
    val subtleGrid: Color,
    val hasAmbientGlow: Boolean,
)

private val LightExtendedColors = PinDropExtendedColors(
    isDark = false,
    pinPrimary = PinDropPalette.LightPins,
    pinPreplaced = PinDropPalette.LightGameWheel,
    wheelCore = PinDropPalette.LightGameWheel,
    wheelCoreText = PinDropPalette.LightBackground,
    wheelRing = PinDropPalette.LightPrimary,
    wheelGlow = PinDropPalette.LightSecondary,
    success = PinDropPalette.LightSuccess,
    failure = PinDropPalette.LightFailure,
    subtleGrid = PinDropPalette.LightBorder,
    hasAmbientGlow = false,
)

private val DarkExtendedColors = PinDropExtendedColors(
    isDark = true,
    pinPrimary = PinDropPalette.DarkPins,
    pinPreplaced = PinDropPalette.DarkSecondary,
    wheelCore = PinDropPalette.DarkGameWheel,
    wheelCoreText = PinDropPalette.DarkBackground,
    wheelRing = PinDropPalette.DarkPrimary,
    wheelGlow = PinDropPalette.DarkPrimary,
    success = PinDropPalette.DarkSuccess,
    failure = PinDropPalette.DarkFailure,
    subtleGrid = PinDropPalette.DarkBorder,
    hasAmbientGlow = true,
)

val LocalPinDropColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = PinDropPalette.LightPrimary,
    onPrimary = PinDropPalette.LightTextMain,
    primaryContainer = PinDropPalette.LightSecondary,
    onPrimaryContainer = PinDropPalette.LightTextMain,
    secondary = PinDropPalette.LightSecondary,
    onSecondary = PinDropPalette.LightTextMain,
    secondaryContainer = PinDropPalette.LightBorder,
    onSecondaryContainer = PinDropPalette.LightTextMain,
    background = PinDropPalette.LightBackground,
    onBackground = PinDropPalette.LightTextMain,
    surface = PinDropPalette.LightSurface,
    onSurface = PinDropPalette.LightTextMain,
    surfaceVariant = PinDropPalette.LightBorder,
    onSurfaceVariant = PinDropPalette.LightTextSecondary,
    outline = PinDropPalette.LightBorder,
    error = PinDropPalette.LightFailure,
    onError = PinDropPalette.LightSurface,
    errorContainer = PinDropPalette.LightFailureContainer,
    onErrorContainer = PinDropPalette.LightFailure,
)

private val DarkColorScheme = darkColorScheme(
    primary = PinDropPalette.DarkPrimary,
    onPrimary = PinDropPalette.DarkBackground,
    primaryContainer = PinDropPalette.DarkSecondary,
    onPrimaryContainer = PinDropPalette.DarkTextMain,
    secondary = PinDropPalette.DarkSecondary,
    onSecondary = PinDropPalette.DarkTextMain,
    secondaryContainer = PinDropPalette.DarkSurfaceElevated,
    onSecondaryContainer = PinDropPalette.DarkTextMain,
    background = PinDropPalette.DarkBackground,
    onBackground = PinDropPalette.DarkTextMain,
    surface = PinDropPalette.DarkSurface,
    onSurface = PinDropPalette.DarkTextMain,
    surfaceVariant = PinDropPalette.DarkSurfaceElevated,
    onSurfaceVariant = PinDropPalette.DarkTextSecondary,
    outline = PinDropPalette.DarkBorder,
    error = PinDropPalette.DarkFailure,
    onError = PinDropPalette.DarkBackground,
    errorContainer = PinDropPalette.DarkFailureContainer,
    onErrorContainer = PinDropPalette.DarkFailure,
)

object PinDropTheme {
    val colors: PinDropExtendedColors
        @Composable get() = LocalPinDropColors.current
}

@Composable
fun PinDropTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val targetScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val targetExtended = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val animSpec = tween<Color>(durationMillis = 260)

    val animatedScheme = targetScheme.copy(
        primary = animateColorAsState(targetScheme.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(targetScheme.onPrimary, animSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(targetScheme.primaryContainer, animSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(targetScheme.onPrimaryContainer, animSpec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(targetScheme.secondary, animSpec, label = "secondary").value,
        onSecondary = animateColorAsState(targetScheme.onSecondary, animSpec, label = "onSecondary").value,
        secondaryContainer = animateColorAsState(targetScheme.secondaryContainer, animSpec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(targetScheme.onSecondaryContainer, animSpec, label = "onSecondaryContainer").value,
        background = animateColorAsState(targetScheme.background, animSpec, label = "background").value,
        onBackground = animateColorAsState(targetScheme.onBackground, animSpec, label = "onBackground").value,
        surface = animateColorAsState(targetScheme.surface, animSpec, label = "surface").value,
        onSurface = animateColorAsState(targetScheme.onSurface, animSpec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(targetScheme.surfaceVariant, animSpec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(targetScheme.onSurfaceVariant, animSpec, label = "onSurfaceVariant").value,
        outline = animateColorAsState(targetScheme.outline, animSpec, label = "outline").value,
        error = animateColorAsState(targetScheme.error, animSpec, label = "error").value,
        onError = animateColorAsState(targetScheme.onError, animSpec, label = "onError").value,
    )

    val animatedExtended = PinDropExtendedColors(
        isDark = darkTheme,
        pinPrimary = animateColorAsState(targetExtended.pinPrimary, animSpec, label = "pinPrimary").value,
        pinPreplaced = animateColorAsState(targetExtended.pinPreplaced, animSpec, label = "pinPreplaced").value,
        wheelCore = animateColorAsState(targetExtended.wheelCore, animSpec, label = "wheelCore").value,
        wheelCoreText = animateColorAsState(targetExtended.wheelCoreText, animSpec, label = "wheelCoreText").value,
        wheelRing = animateColorAsState(targetExtended.wheelRing, animSpec, label = "wheelRing").value,
        wheelGlow = animateColorAsState(targetExtended.wheelGlow, animSpec, label = "wheelGlow").value,
        success = animateColorAsState(targetExtended.success, animSpec, label = "success").value,
        failure = animateColorAsState(targetExtended.failure, animSpec, label = "failure").value,
        subtleGrid = animateColorAsState(targetExtended.subtleGrid, animSpec, label = "subtleGrid").value,
        hasAmbientGlow = darkTheme,
    )

    CompositionLocalProvider(LocalPinDropColors provides animatedExtended) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = PinDropTypography,
            shapes = PinDropShapes,
            content = content,
        )
    }
}
