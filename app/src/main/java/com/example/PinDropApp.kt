package com.example

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.design.PinDropTheme
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.feature.gameplay.GameplayScreen
import com.example.feature.gameplay.GameplayViewModel
import com.example.feature.menu.MenuScreen
import com.example.feature.menu.MenuViewModel
import com.example.feature.settings.SettingsScreen
import com.example.feature.settings.SettingsViewModel
import com.example.feature.splash.SplashScreen

object PinDropRoutes {
    const val ROUTE_SPLASH = "splash"
    const val ROUTE_MENU = "menu"
    const val ROUTE_GAMEPLAY = "gameplay"
    const val ROUTE_SETTINGS = "settings"
}

@Composable
fun PinDropApp(
    container: PinDropContainer,
    startDestination: String = PinDropRoutes.ROUTE_SPLASH,
) {
    val settings by container.repository.settingsFlow.collectAsStateWithLifecycle(
        initialValue = UserSettings()
    )

    LaunchedEffect(settings) {
        container.audioEngine.updatePreferences(
            soundEnabled = settings.soundEnabled,
            musicEnabled = settings.musicEnabled,
        )
        container.hapticEngine.updatePreferences(
            enabled = settings.hapticsEnabled,
            strength = settings.vibrationStrength,
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME ->
                    container.audioEngine.setForegroundState(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP ->
                    container.audioEngine.setForegroundState(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val useDarkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    PinDropTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() },
        ) {
            composable(PinDropRoutes.ROUTE_SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(PinDropRoutes.ROUTE_MENU) {
                            popUpTo(PinDropRoutes.ROUTE_SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(PinDropRoutes.ROUTE_MENU) {
                val vm: MenuViewModel = viewModel(factory = container.viewModelFactory)
                MenuScreen(
                    viewModel = vm,
                    onPlayClick = {
                        navController.navigate(PinDropRoutes.ROUTE_GAMEPLAY)
                    },
                    onSettingsClick = {
                        navController.navigate(PinDropRoutes.ROUTE_SETTINGS)
                    },
                )
            }

            composable(PinDropRoutes.ROUTE_GAMEPLAY) {
                val vm: GameplayViewModel = viewModel(factory = container.viewModelFactory)
                GameplayScreen(
                    viewModel = vm,
                    onNavigateMenu = {
                        navController.popBackStack(PinDropRoutes.ROUTE_MENU, inclusive = false)
                    },
                )
            }

            composable(PinDropRoutes.ROUTE_SETTINGS) {
                val vm: SettingsViewModel = viewModel(factory = container.viewModelFactory)
                SettingsScreen(
                    viewModel = vm,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}
