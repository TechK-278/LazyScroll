package com.lazyscroll.app.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Insets
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.WindowInsets
import android.view.WindowManager

/**
 * Dispatches vertical swipe and optional double-tap gestures using Android's
 * AccessibilityService.dispatchGesture() API.
 *
 * Safety guarantees:
 * - Prevents overlapping gestures with an in-flight flag + cooldown window.
 * - Computes screen bounds dynamically so rotation and cutouts always stay safe.
 * - Never retries failed or cancelled gestures indefinitely.
 */
class GestureEngine(
    private val service: AccessibilityService
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isGestureInFlight = false
    private var lastGestureFinishedMs = 0L

    enum class ResultStatus {
        COMPLETED,
        CANCELLED,
        REJECTED,
        SKIPPED_COOLDOWN
    }

    fun performVerticalSwipe(
        swipeUp: Boolean,
        distanceFraction: Float,
        xFraction: Float,
        durationMs: Long,
        cooldownMs: Long,
        onResult: (ResultStatus) -> Unit
    ) {
        val now = SystemClock.elapsedRealtime()
        if (isGestureInFlight || (now - lastGestureFinishedMs) < cooldownMs) {
            onResult(ResultStatus.SKIPPED_COOLDOWN)
            return
        }

        val bounds = resolveUsableScreenBounds(service)
        val coords = GestureMath.calculateVerticalSwipe(
            bounds = bounds,
            swipeUp = swipeUp,
            distanceFraction = distanceFraction,
            xFraction = xFraction,
            durationMs = durationMs
        )

        val path = Path().apply {
            moveTo(coords.startX, coords.startY)
            lineTo(coords.endX, coords.endY)
        }

        val stroke = GestureDescription.StrokeDescription(path, 0L, coords.durationMs)
        val gesture = GestureDescription.Builder()
            .addStroke(stroke)
            .build()

        dispatchSafely(gesture, onResult)
    }

    fun performDoubleTapCenter(
        xFraction: Float,
        cooldownMs: Long,
        onResult: (ResultStatus) -> Unit
    ) {
        val now = SystemClock.elapsedRealtime()
        if (isGestureInFlight || (now - lastGestureFinishedMs) < cooldownMs) {
            onResult(ResultStatus.SKIPPED_COOLDOWN)
            return
        }

        val bounds = resolveUsableScreenBounds(service)
        val (x, y) = GestureMath.calculateAnchorPoint(bounds, xFraction)

        val tapPath1 = Path().apply { moveTo(x, y) }
        val tapPath2 = Path().apply { moveTo(x, y) }

        val firstTap = GestureDescription.StrokeDescription(tapPath1, 0L, 45L)
        val secondTap = GestureDescription.StrokeDescription(tapPath2, 110L, 45L)

        val gesture = GestureDescription.Builder()
            .addStroke(firstTap)
            .addStroke(secondTap)
            .build()

        dispatchSafely(gesture, onResult)
    }

    private fun dispatchSafely(
        gesture: GestureDescription,
        onResult: (ResultStatus) -> Unit
    ) {
        isGestureInFlight = true
        val dispatched = try {
            service.dispatchGesture(
                gesture,
                object : AccessibilityService.GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        isGestureInFlight = false
                        lastGestureFinishedMs = SystemClock.elapsedRealtime()
                        onResult(ResultStatus.COMPLETED)
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        isGestureInFlight = false
                        lastGestureFinishedMs = SystemClock.elapsedRealtime()
                        onResult(ResultStatus.CANCELLED)
                    }
                },
                mainHandler
            )
        } catch (_: Exception) {
            false
        }

        if (!dispatched) {
            isGestureInFlight = false
            lastGestureFinishedMs = SystemClock.elapsedRealtime()
            onResult(ResultStatus.REJECTED)
        }
    }

    fun resolveUsableScreenBounds(context: Context): UsableScreenBounds {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowMetrics = wm.currentWindowMetrics
            val bounds = windowMetrics.bounds
            val insets: Insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            UsableScreenBounds(
                leftPx = bounds.left + insets.left,
                topPx = bounds.top + insets.top,
                widthPx = (bounds.width() - insets.left - insets.right).coerceAtLeast(100),
                heightPx = (bounds.height() - insets.top - insets.bottom).coerceAtLeast(100)
            )
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getMetrics(metrics)
            UsableScreenBounds(
                leftPx = 0,
                topPx = 0,
                widthPx = metrics.widthPixels.coerceAtLeast(100),
                heightPx = metrics.heightPixels.coerceAtLeast(100)
            )
        }
    }
}
