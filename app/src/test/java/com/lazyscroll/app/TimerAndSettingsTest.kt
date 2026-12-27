package com.lazyscroll.app

import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.engine.TimerManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TimerAndSettingsTest {

    @Test
    fun reverseDirection_swapsUpAndDownSingleActions() {
        val settings = LazyScrollSettings(reverseDirection = true)
        val volDown = settings.effectiveMappingFor(isVolumeDown = true, appRule = null)
        val volUp = settings.effectiveMappingFor(isVolumeDown = false, appRule = null)
        assertEquals(ButtonAction.SWIPE_DOWN, volDown.singlePress)
        assertEquals(ButtonAction.SWIPE_UP, volUp.singlePress)
    }

    @Test
    fun perAppOverride_takesPrecedenceOverGlobalReverse() {
        val settings = LazyScrollSettings(reverseDirection = true)
        val rule = AppRule(
            packageName = "com.instagram.android",
            enabled = true,
            volumeDownSingle = ButtonAction.SWIPE_UP
        )
        val volDown = settings.effectiveMappingFor(isVolumeDown = true, appRule = rule)
        assertEquals(ButtonAction.SWIPE_UP, volDown.singlePress)
    }

    @Test
    fun sleepTimer_countsDownPausesResumesAndExpires() = runTest {
        var expired = false
        val timer = TimerManager(this) { expired = true }

        timer.startSeconds(5L)
        assertTrue(timer.state.value.isRunning)

        advanceTimeBy(2100L)
        assertEquals(3L, timer.state.value.remainingSeconds)

        timer.pause()
        assertTrue(timer.state.value.isPaused)
        advanceTimeBy(3000L)
        assertEquals(3L, timer.state.value.remainingSeconds)

        timer.resume()
        advanceTimeBy(3500L)
        assertTrue(expired)
        assertFalse(timer.state.value.isActive)
    }
}
