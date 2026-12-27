package com.lazyscroll.app

import com.lazyscroll.app.engine.GestureMath
import com.lazyscroll.app.engine.UsableScreenBounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureMathTest {

    @Test
    fun defaultUpwardSwipe_matches75To25Percent() {
        val bounds = UsableScreenBounds(leftPx = 0, topPx = 100, widthPx = 1080, heightPx = 2000)
        val swipe = GestureMath.calculateVerticalSwipe(
            bounds = bounds,
            swipeUp = true,
            distanceFraction = 0.50f,
            xFraction = 0.50f,
            durationMs = 220L
        )
        assertEquals(540f, swipe.startX, 0.01f)
        assertEquals(540f, swipe.endX, 0.01f)
        assertEquals(1600f, swipe.startY, 0.01f) // 100 + 2000 * 0.75
        assertEquals(600f, swipe.endY, 0.01f)    // 100 + 2000 * 0.25
        assertEquals(220L, swipe.durationMs)
    }

    @Test
    fun downwardSwipe_reversesStartAndEndY() {
        val bounds = UsableScreenBounds(leftPx = 0, topPx = 0, widthPx = 1080, heightPx = 2400)
        val up = GestureMath.calculateVerticalSwipe(bounds, true, 0.50f, 0.50f, 220L)
        val down = GestureMath.calculateVerticalSwipe(bounds, false, 0.50f, 0.50f, 220L)
        assertEquals(up.startY, down.endY, 0.01f)
        assertEquals(up.endY, down.startY, 0.01f)
    }

    @Test
    fun extremeValues_areClampedWithinSafeArea() {
        val bounds = UsableScreenBounds(leftPx = 20, topPx = 80, widthPx = 1000, heightPx = 1000)
        val swipe = GestureMath.calculateVerticalSwipe(bounds, true, 1.5f, -0.5f, 5L)
        assertTrue(swipe.startX >= 220f)
        assertTrue(swipe.endY >= 200f)
        assertTrue(swipe.startY <= 960f)
        assertTrue(swipe.durationMs >= 100L)
    }
}
