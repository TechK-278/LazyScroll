package com.lazyscroll.app.engine

import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode

/**
 * Determines whether button remapping should be active for the current foreground app
 * and window class. Pure Kotlin for easy unit testing.
 *
 * Important privacy note:
 * This detector ONLY inspects packageName and window className metadata.
 * It NEVER reads or stores screen text, messages, captions, or passwords.
 */
class ForegroundAppDetector {

    @Volatile
    var currentPackage: String = ""
        private set

    @Volatile
    var currentClassName: String = ""
        private set

    data class Evaluation(
        val shouldRemap: Boolean,
        val activeRule: AppRule?,
        val inPlayground: Boolean,
        val smartModeMatched: Boolean
    )

    /**
     * Updates the current foreground window metadata.
     *
     * @return true if the foreground package changed (signals ButtonEventProcessor to reset).
     */
    fun onWindowStateChanged(packageName: String?, className: String?): Boolean {
        val pkg = packageName.orEmpty()
        if (pkg.isBlank() || pkg == "com.android.systemui") {
            return false
        }
        val packageChanged = pkg != currentPackage
        currentPackage = pkg
        currentClassName = className.orEmpty()
        return packageChanged
    }

    fun evaluate(
        settings: LazyScrollSettings,
        selfPackageName: String,
        isPlaygroundActive: Boolean
    ): Evaluation {
        // Test Playground lets users test physical volume buttons right inside LazyScroll
        if (isPlaygroundActive && currentPackage == selfPackageName) {
            return Evaluation(
                shouldRemap = true,
                activeRule = null,
                inPlayground = true,
                smartModeMatched = true
            )
        }

        if (!settings.masterEnabled) {
            return Evaluation(
                shouldRemap = false,
                activeRule = null,
                inPlayground = false,
                smartModeMatched = false
            )
        }

        // Never remap inside LazyScroll itself outside the Test Playground
        if (currentPackage.isBlank() || currentPackage == selfPackageName) {
            return Evaluation(
                shouldRemap = false,
                activeRule = null,
                inPlayground = false,
                smartModeMatched = false
            )
        }

        val rule = settings.appRules[currentPackage]
        if (rule == null || !rule.enabled) {
            return Evaluation(
                shouldRemap = false,
                activeRule = null,
                inPlayground = false,
                smartModeMatched = false
            )
        }

        return when (rule.mode) {
            OperatingMode.APP_WIDE -> Evaluation(
                shouldRemap = true,
                activeRule = rule,
                inPlayground = false,
                smartModeMatched = false
            )

            OperatingMode.SMART_MODE -> {
                val matched = matchesSmartModeHeuristic(currentPackage, currentClassName)
                // Safety rule: when Smart Mode is uncertain, pass normal volume control!
                Evaluation(
                    shouldRemap = matched,
                    activeRule = rule,
                    inPlayground = false,
                    smartModeMatched = matched
                )
            }
        }
    }

    private fun matchesSmartModeHeuristic(packageName: String, className: String): Boolean {
        if (className.isBlank()) return false
        val normalized = className.lowercase()

        // Explicitly skip obvious non-video screens (chats, comments, settings, dialogs)
        val blockedKeywords = listOf("chat", "direct", "message", "comment", "settings", "dialog", "login", "profile")
        if (blockedKeywords.any { normalized.contains(it) }) {
            return false
        }

        val profile = LazyScrollConstants.KNOWN_APPS[packageName]
        val keywords = profile?.smartModeKeywords ?: listOf("reel", "short", "video", "player", "feed")
        return keywords.any { normalized.contains(it) }
    }
}
