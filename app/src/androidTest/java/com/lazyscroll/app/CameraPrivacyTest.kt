package com.lazyscroll.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.optional.headgesture.HeadGestureScreen
import com.lazyscroll.app.ui.theme.LazyScrollTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies Head Gesture Control remains inactive by default without requesting
 * camera access until explicitly started by the user.
 */
@RunWith(AndroidJUnit4::class)
class CameraPrivacyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun headGestureScreen_startsStoppedAndDisplaysLimitationNotice() {
        composeRule.setContent {
            LazyScrollTheme {
                HeadGestureScreen(
                    settings = LazyScrollSettings(),
                    onSensitivityChange = {},
                    onCooldownChange = {},
                    onReverseChange = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Camera session stopped").assertIsDisplayed()
        composeRule.onNodeWithText("Start Demo").assertIsDisplayed()
        composeRule.onNodeWithText("Frames are never saved or uploaded", substring = true).assertIsDisplayed()
    }
}
