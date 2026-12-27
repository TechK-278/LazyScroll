package com.lazyscroll.app.engine

import com.lazyscroll.app.core.constants.LazyScrollConstants

/**
 * Pixel coordinates for a single straight-line vertical swipe gesture.
 */
data class SwipeCoordinates(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val durationMs: Long
)

/**
 * Safe usable area of the screen after subtracting system bars and display cutouts.
 */
data class UsableScreenBounds(
    val leftPx: Int,
    val topPx: Int,
    val widthPx: Int,
    val heightPx: Int
)

/**
 * Pure-Kotlin geometry math for calculating responsive swipe coordinates across
 * any screen resolution, aspect ratio, orientation, and inset layout.
 */
object GestureMath {

    fun calculateVerticalSwipe(
        bounds: UsableScreenBounds,
        swipeUp: Boolean,
        distanceFraction: Float,
        xFraction: Float,
        durationMs: Long
    ): SwipeCoordinates {
        val safeWidth = bounds.widthPx.coerceAtLeast(100)
        val safeHeight = bounds.heightPx.coerceAtLeast(100)

        val clampedX = xFraction.coerceIn(
            LazyScrollConstants.MIN_SWIPE_X_FRACTION,
            LazyScrollConstants.MAX_SWIPE_X_FRACTION
        )
        val clampedDistance = distanceFraction.coerceIn(
            LazyScrollConstants.MIN_SWIPE_DISTANCE,
            LazyScrollConstants.MAX_SWIPE_DISTANCE
        )
        val clampedDuration = durationMs.coerceIn(
            LazyScrollConstants.MIN_GESTURE_DURATION_MS,
            LazyScrollConstants.MAX_GESTURE_DURATION_MS
        )

        val centerFraction = 0.50f
        val halfSpan = clampedDistance / 2f

        val topFraction = (centerFraction - halfSpan)
            .coerceAtLeast(LazyScrollConstants.MIN_VERTICAL_MARGIN_FRACTION)
        val bottomFraction = (centerFraction + halfSpan)
            .coerceAtMost(LazyScrollConstants.MAX_VERTICAL_MARGIN_FRACTION)

        val x = bounds.leftPx + safeWidth * clampedX
        val topY = bounds.topPx + safeHeight * topFraction
        val bottomY = bounds.topPx + safeHeight * bottomFraction

        return if (swipeUp) {
            // Upward finger drag reveals the NEXT video (default: 75% -> 25%)
            SwipeCoordinates(
                startX = x,
                startY = bottomY,
                endX = x,
                endY = topY,
                durationMs = clampedDuration
            )
        } else {
            // Downward finger drag returns to the PREVIOUS video (default: 25% -> 75%)
            SwipeCoordinates(
                startX = x,
                startY = topY,
                endX = x,
                endY = bottomY,
                durationMs = clampedDuration
            )
        }
    }

    fun calculateAnchorPoint(
        bounds: UsableScreenBounds,
        xFraction: Float
    ): Pair<Float, Float> {
        val safeWidth = bounds.widthPx.coerceAtLeast(100)
        val safeHeight = bounds.heightPx.coerceAtLeast(100)
        val clampedX = xFraction.coerceIn(
            LazyScrollConstants.MIN_SWIPE_X_FRACTION,
            LazyScrollConstants.MAX_SWIPE_X_FRACTION
        )
        val x = bounds.leftPx + safeWidth * clampedX
        val y = bounds.topPx + safeHeight * 0.50f
        return x to y
    }
}
