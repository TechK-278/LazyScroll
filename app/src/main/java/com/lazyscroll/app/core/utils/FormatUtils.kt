package com.lazyscroll.app.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val dateKeyFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }
    private val dayLabelFormat = ThreadLocal.withInitial {
        SimpleDateFormat("EEE", Locale.getDefault())
    }

    fun todayDateKey(timeMs: Long = System.currentTimeMillis()): String {
        return dateKeyFormat.get()?.format(Date(timeMs)) ?: ""
    }

    fun lastNDays(days: Int = 7): List<Pair<String, String>> {
        val cal = Calendar.getInstance()
        val result = ArrayList<Pair<String, String>>(days)
        for (offset in (days - 1) downTo 0) {
            cal.timeInMillis = System.currentTimeMillis()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = dateKeyFormat.get()?.format(cal.time) ?: ""
            val label = dayLabelFormat.get()?.format(cal.time) ?: ""
            result.add(key to label)
        }
        return result
    }

    fun formatCountdown(remainingSeconds: Long): String {
        val safe = remainingSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatDurationHuman(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "${safe}s"
        }
    }

    fun appLabelFromPackage(packageName: String): String {
        return when (packageName) {
            "com.instagram.android" -> "Instagram"
            "com.google.android.youtube" -> "YouTube"
            "com.facebook.katana" -> "Facebook"
            "com.facebook.lite" -> "Facebook Lite"
            "com.snapchat.android" -> "Snapchat"
            "com.zhiliaoapp.musically" -> "TikTok"
            "com.reddit.frontpage" -> "Reddit"
            "com.twitter.android" -> "X"
            "com.pinterest" -> "Pinterest"
            "com.lazyscroll.app" -> "LazyScroll Playground"
            else -> packageName.substringAfterLast('.').replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }
        }
    }
}
