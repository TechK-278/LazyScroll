package com.lazyscroll.app

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.DiagnosticSnapshot
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ServiceStatus
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.ui.help.HelpScreen
import com.lazyscroll.app.ui.home.HomeScreen
import com.lazyscroll.app.ui.onboarding.OnboardingScreen
import com.lazyscroll.app.ui.permissions.PermissionSetupScreen
import com.lazyscroll.app.ui.playground.TestPlaygroundScreen
import com.lazyscroll.app.ui.theme.LazyScrollTheme
import com.lazyscroll.app.ui.timer.SleepTimerScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Non-destructive Compose UI tests running directly on the physical device.
 *
 * Uses isolated `createComposeRule()` so saved user preferences, Room analytics,
 * and the active ScrollAccessibilityService are NEVER modified or cleared.
 */
@RunWith(AndroidJUnit4::class)
class LazyScrollSmokeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_rendersActiveStateAndRespondsToMasterToggle() {
        var toggleCount = 0
        var appsOpened = false

        composeRule.setContent {
            LazyScrollTheme {
                HomeScreen(
                    settings = LazyScrollSettings(masterEnabled = true),
                    status = ServiceStatus.ACTIVE,
                    analytics = AnalyticsSummary(todaySwipes = 12),
                    timerState = TimerManager.TimerState(),
                    conflictingServices = emptyList(),
                    onMasterToggle = { toggleCount++ },
                    onOpenPermissions = {},
                    onOpenApps = { appsOpened = true },
                    onOpenControls = {},
                    onOpenPlayground = {},
                    onOpenTimer = {},
                    onOpenAnalytics = {},
                    onOpenSettings = {},
                    onToggleBedMode = {}
                )
            }
        }

        composeRule.onNodeWithText("LazyScroll is active").assertIsDisplayed()
        composeRule.onNodeWithText("Manage Apps").performClick()
        composeRule.onNodeWithContentDescription("Turn LazyScroll off").performClick()

        assertTrue(appsOpened)
        assertEquals(1, toggleCount)
    }

    @Test
    fun onboardingScreen_stepsThroughAllThreePages() {
        var completed = false

        composeRule.setContent {
            LazyScrollTheme {
                OnboardingScreen(
                    reducedAnimations = true,
                    onFinished = { completed = true }
                )
            }
        }

        composeRule.onNodeWithText("Scroll without lifting a finger").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()
        composeRule.onNodeWithText("Your buttons, your rules").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()
        composeRule.onNodeWithText("Your privacy comes first").assertIsDisplayed()
        composeRule.onNodeWithText("Get Started").performClick()

        assertTrue(completed)
    }

    @Test
    fun permissionSetupScreen_gatesEnableButtonBehindConsent() {
        composeRule.setContent {
            LazyScrollTheme {
                PermissionSetupScreen(
                    permissionEnabled = false,
                    consentGiven = false,
                    onEnableClick = {},
                    onMaybeLater = {},
                    onOpenPrivacyPolicy = {}
                )
            }
        }

        composeRule.onNodeWithText("Enable Accessibility Service").assertIsNotEnabled()
        composeRule.onNodeWithText("View Instructions").performClick()
        composeRule.onNodeWithText("How to enable LazyScroll").assertIsDisplayed()
        composeRule.onNodeWithText("Got it").performClick()
    }

    @Test
    fun testPlaygroundScreen_displaysCardsAndDiagnostics() {
        var active = false

        composeRule.setContent {
            LazyScrollTheme {
                TestPlaygroundScreen(
                    permissionEnabled = true,
                    reverseDirection = false,
                    diagnostics = DiagnosticSnapshot(
                        lastButton = "Volume Down",
                        lastPressType = "Single press",
                        lastAction = "Next video",
                        gestureStatus = "Completed",
                        responseTimeMs = 240L
                    ),
                    onSetPlaygroundActive = { active = it },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("1 / 12").assertIsDisplayed()
        composeRule.onNodeWithText("Completed").assertIsDisplayed()
        composeRule.onNodeWithText("240 ms").assertIsDisplayed()
        assertTrue(active)
    }

    @Test
    fun sleepTimerScreen_rendersPresetsAndTriggersStart() {
        var startedMinutes = 0

        composeRule.setContent {
            LazyScrollTheme {
                SleepTimerScreen(
                    timerState = TimerManager.TimerState(),
                    notifyEnabled = true,
                    onStartMinutes = { startedMinutes = it },
                    onPause = {},
                    onResume = {},
                    onCancel = {},
                    onNotifyToggle = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("00:00").assertIsDisplayed()
        composeRule.onNodeWithText("15 min").assertIsDisplayed().performClick()
        assertEquals(15, startedMinutes)
    }

    @Test
    fun helpScreen_expandsTroubleshootingAnswer() {
        composeRule.setContent {
            LazyScrollTheme {
                HelpScreen(onBack = {})
            }
        }

        composeRule.onNodeWithText("Accessibility Service is not enabled").performClick()
        composeRule.onNodeWithText("Allow restricted settings", substring = true).assertIsDisplayed()
    }
}
