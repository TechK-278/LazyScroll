package com.lazyscroll.app

import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.engine.ForegroundAppDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForegroundAppDetectorTest {

    private val selfPkg = "com.lazyscroll.app"
    private val igPkg = "com.instagram.android"

    @Test
    fun masterDisabled_neverRemapsThirdPartyApp() {
        val detector = ForegroundAppDetector()
        detector.onWindowStateChanged(igPkg, "com.instagram.reels.ReelsActivity")
        val settings = LazyScrollSettings(
            masterEnabled = false,
            appRules = mapOf(igPkg to AppRule(igPkg, enabled = true))
        )
        val eval = detector.evaluate(settings, selfPkg, isPlaygroundActive = false)
        assertFalse(eval.shouldRemap)
    }

    @Test
    fun selectedApp_appWideMode_remaps() {
        val detector = ForegroundAppDetector()
        detector.onWindowStateChanged(igPkg, "com.instagram.mainactivity.MainActivity")
        val settings = LazyScrollSettings(
            masterEnabled = true,
            appRules = mapOf(igPkg to AppRule(igPkg, enabled = true, mode = OperatingMode.APP_WIDE))
        )
        val eval = detector.evaluate(settings, selfPkg, isPlaygroundActive = false)
        assertTrue(eval.shouldRemap)
    }

    @Test
    fun unselectedApp_passesNormalVolume() {
        val detector = ForegroundAppDetector()
        detector.onWindowStateChanged("com.android.chrome", "ChromeActivity")
        val settings = LazyScrollSettings(
            masterEnabled = true,
            appRules = mapOf(igPkg to AppRule(igPkg, enabled = true))
        )
        val eval = detector.evaluate(settings, selfPkg, isPlaygroundActive = false)
        assertFalse(eval.shouldRemap)
    }

    @Test
    fun smartMode_matchesReelsAndSkipsDirectChat() {
        val detector = ForegroundAppDetector()
        val settings = LazyScrollSettings(
            masterEnabled = true,
            appRules = mapOf(igPkg to AppRule(igPkg, enabled = true, mode = OperatingMode.SMART_MODE))
        )

        detector.onWindowStateChanged(igPkg, "com.instagram.clips.viewer.ReelsFragment")
        assertTrue(detector.evaluate(settings, selfPkg, false).shouldRemap)

        detector.onWindowStateChanged(igPkg, "com.instagram.direct.ChatActivity")
        assertFalse(detector.evaluate(settings, selfPkg, false).shouldRemap)
    }

    @Test
    fun playground_allowsTestingEvenWhenMasterDisabled() {
        val detector = ForegroundAppDetector()
        detector.onWindowStateChanged(selfPkg, "MainActivity")
        val settings = LazyScrollSettings(masterEnabled = false)
        val eval = detector.evaluate(settings, selfPkg, isPlaygroundActive = true)
        assertTrue(eval.shouldRemap)
        assertTrue(eval.inPlayground)
    }

    @Test
    fun appSwitch_returnsTrueOnlyWhenPackageChanges() {
        val detector = ForegroundAppDetector()
        assertTrue(detector.onWindowStateChanged(igPkg, "MainActivity"))
        assertFalse(detector.onWindowStateChanged(igPkg, "ReelsActivity"))
        assertFalse(detector.onWindowStateChanged("com.android.systemui", "VolumeDialog"))
        assertTrue(detector.onWindowStateChanged("com.google.android.youtube", "WatchActivity"))
    }
}
