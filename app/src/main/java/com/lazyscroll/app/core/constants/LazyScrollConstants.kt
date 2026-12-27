package com.lazyscroll.app.core.constants

import com.lazyscroll.app.core.model.ButtonAction

/**
 * Central defaults and safe bounds for LazyScroll.
 * Keeping every magic number here makes tuning easy and keeps engine/UI in sync.
 */
object LazyScrollConstants {
    // Timing defaults (milliseconds)
    const val DEFAULT_LONG_PRESS_MS = 500L
    const val MIN_LONG_PRESS_MS = 250L
    const val MAX_LONG_PRESS_MS = 1000L

    const val DEFAULT_DOUBLE_PRESS_MS = 250L
    const val MIN_DOUBLE_PRESS_MS = 150L
    const val MAX_DOUBLE_PRESS_MS = 450L

    const val DEFAULT_GESTURE_DURATION_MS = 220L
    const val MIN_GESTURE_DURATION_MS = 100L
    const val MAX_GESTURE_DURATION_MS = 600L

    const val DEFAULT_GESTURE_COOLDOWN_MS = 300L
    const val MIN_GESTURE_COOLDOWN_MS = 100L
    const val MAX_GESTURE_COOLDOWN_MS = 1000L

    // Gesture geometry defaults (normalized 0f..1f of usable display area)
    const val DEFAULT_SWIPE_DISTANCE = 0.50f // 75% -> 25% of usable height
    const val MIN_SWIPE_DISTANCE = 0.20f
    const val MAX_SWIPE_DISTANCE = 0.72f

    const val DEFAULT_SWIPE_X_FRACTION = 0.50f
    const val MIN_SWIPE_X_FRACTION = 0.20f
    const val MAX_SWIPE_X_FRACTION = 0.80f

    // Safe insets to stay clear of status bars, cutouts, and bottom gesture bars
    const val MIN_VERTICAL_MARGIN_FRACTION = 0.12f
    const val MAX_VERTICAL_MARGIN_FRACTION = 0.88f

    // Default button mappings
    val DEFAULT_VOL_DOWN_SINGLE = ButtonAction.SWIPE_UP
    val DEFAULT_VOL_UP_SINGLE = ButtonAction.SWIPE_DOWN
    val DEFAULT_VOL_DOWN_LONG = ButtonAction.VOLUME_DOWN
    val DEFAULT_VOL_UP_LONG = ButtonAction.VOLUME_UP
    val DEFAULT_DOUBLE_PRESS = ButtonAction.NONE

    // Sleep timer notification
    const val SLEEP_TIMER_CHANNEL_ID = "lazyscroll_sleep_timer"
    const val SLEEP_TIMER_NOTIFICATION_ID = 1001

    /**
     * Popular short-form video apps shown as suggested apps when installed.
     */
    val SUGGESTED_PACKAGES: List<String> = listOf(
        "com.instagram.android",
        "com.google.android.youtube",
        "com.facebook.katana",
        "com.facebook.lite",
        "com.snapchat.android",
        "com.zhiliaoapp.musically",
        "com.reddit.frontpage",
        "com.twitter.android",
        "com.pinterest"
    )

    /**
     * App metadata used to show friendly compatibility notes and experimental Smart Mode hints.
     */
    data class KnownAppProfile(
        val packageName: String,
        val displayHint: String,
        val note: String,
        val smartModeKeywords: List<String>
    )

    val KNOWN_APPS: Map<String, KnownAppProfile> = mapOf(
        "com.instagram.android" to KnownAppProfile(
            packageName = "com.instagram.android",
            displayHint = "Reels",
            note = "Best with App-wide mode while watching Reels. In chats or stories, pause LazyScroll or try experimental Smart Mode.",
            smartModeKeywords = listOf("reel", "clips", "viewer", "short")
        ),
        "com.google.android.youtube" to KnownAppProfile(
            packageName = "com.google.android.youtube",
            displayHint = "Shorts",
            note = "Works well in Shorts. Long-press volume buttons still adjust media volume normally.",
            smartModeKeywords = listOf("reel", "shorts", "watch")
        ),
        "com.facebook.katana" to KnownAppProfile(
            packageName = "com.facebook.katana",
            displayHint = "Reels",
            note = "Compatible with Facebook Reels vertical feed.",
            smartModeKeywords = listOf("reel", "video", "fbshorts")
        ),
        "com.facebook.lite" to KnownAppProfile(
            packageName = "com.facebook.lite",
            displayHint = "Reels",
            note = "Compatible with Facebook Lite short video feeds.",
            smartModeKeywords = listOf("reel", "video")
        ),
        "com.snapchat.android" to KnownAppProfile(
            packageName = "com.snapchat.android",
            displayHint = "Spotlight",
            note = "Compatible with Spotlight vertical video playback.",
            smartModeKeywords = listOf("spotlight", "opera", "story")
        ),
        "com.zhiliaoapp.musically" to KnownAppProfile(
            packageName = "com.zhiliaoapp.musically",
            displayHint = "For You",
            note = "Compatible with vertical video feeds.",
            smartModeKeywords = listOf("main", "feed", "detail")
        ),
        "com.reddit.frontpage" to KnownAppProfile(
            packageName = "com.reddit.frontpage",
            displayHint = "Feeds & Video",
            note = "Scrolls vertically through feeds and video players.",
            smartModeKeywords = listOf("video", "media", "feed")
        ),
        "com.twitter.android" to KnownAppProfile(
            packageName = "com.twitter.android",
            displayHint = "Feeds & Video",
            note = "Scrolls vertically through timelines and video views.",
            smartModeKeywords = listOf("video", "immersive", "media")
        ),
        "com.pinterest" to KnownAppProfile(
            packageName = "com.pinterest",
            displayHint = "Idea Pins",
            note = "Works on vertical Idea Pins and feeds.",
            smartModeKeywords = listOf("pin", "watch", "story")
        )
    )
}
