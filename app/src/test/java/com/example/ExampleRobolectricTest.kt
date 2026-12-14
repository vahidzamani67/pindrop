package com.example

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.core.design.PinDropTheme
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pin Drop", appName)
    }

    @Test
    fun `theme preference persists across repository reads`() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val container = PinDropContainer(context)

            container.repository.setThemeMode(ThemeMode.DARK)
            assertEquals(ThemeMode.DARK, container.repository.settingsFlow.first().themeMode)

            container.repository.setThemeMode(ThemeMode.LIGHT)
            assertEquals(ThemeMode.LIGHT, container.repository.settingsFlow.first().themeMode)

            container.repository.setThemeMode(ThemeMode.SYSTEM)
            assertEquals(ThemeMode.SYSTEM, container.repository.settingsFlow.first().themeMode)
        }
    }

    @Test
    fun `menu settings theme switching and mid-game pause theme switch preserve state`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = PinDropContainer(context)
        var observedTheme = ThemeMode.SYSTEM

        var observedIsDark = false

        composeTestRule.setContent {
            PinDropApp(
                container = container,
                startDestination = PinDropRoutes.ROUTE_MENU,
            )
            val settings by container.repository.settingsFlow.collectAsState(initial = UserSettings())
            observedTheme = settings.themeMode
            observedIsDark = settings.themeMode == ThemeMode.DARK
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_screen").assertIsDisplayed()

        // Open Settings and verify visual theme preview cards
        composeTestRule.onNodeWithTag("menu_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_light").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_dark").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_system").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("theme_dark").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                container.repository.settingsFlow.first().themeMode == ThemeMode.DARK
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.DARK, observedTheme)
        assertEquals(true, observedIsDark)

        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_screen").assertIsDisplayed()

        // Enter Gameplay, pause, switch theme to Light mid-game without losing progress, then exit
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("play_button").performClick()
        repeat(24) { composeTestRule.mainClock.advanceTimeByFrame() }
        composeTestRule.onNodeWithTag("gameplay_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pause_button").performClick()
        repeat(24) { composeTestRule.mainClock.advanceTimeByFrame() }
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pause_overlay").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pause_theme_light")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                container.repository.settingsFlow.first().themeMode == ThemeMode.LIGHT
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.LIGHT, observedTheme)
        assertEquals(false, observedIsDark)
        composeTestRule.onNodeWithTag("pause_overlay").assertIsDisplayed()

        composeTestRule.onNodeWithTag("results_menu_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_screen").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "sw600dp-land")
    fun `both themes render cleanly on expanded tablet landscape layout`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = PinDropContainer(context)
        var darkThemeActive = false

        runBlocking { container.repository.setThemeMode(ThemeMode.LIGHT) }

        composeTestRule.setContent {
            val settings by container.repository.settingsFlow.collectAsState(initial = UserSettings())
            darkThemeActive = settings.themeMode == ThemeMode.DARK
            PinDropTheme(darkTheme = darkThemeActive) {
                PinDropApp(
                    container = container,
                    startDestination = PinDropRoutes.ROUTE_MENU,
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()

        runBlocking { container.repository.setThemeMode(ThemeMode.DARK) }
        composeTestRule.waitUntil(timeoutMillis = 3_000) { darkThemeActive }
        composeTestRule.onNodeWithTag("menu_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
    }

    @Test
    fun `main activity handles lifecycle pause and resume cleanly`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.moveToState(Lifecycle.State.STARTED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            scenario.moveToState(Lifecycle.State.CREATED)
        }
    }
}
