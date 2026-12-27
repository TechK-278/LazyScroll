package com.lazyscroll.app.engine

import android.content.Context
import android.media.AudioManager

/**
 * Adjusts media volume cleanly using Android's AudioManager.
 * Called when the user performs a long press (or maps an action to Volume Up/Down).
 */
class VolumeController(context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun adjustVolume(increase: Boolean) {
        val direction = if (increase) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        runCatching {
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                direction,
                AudioManager.FLAG_SHOW_UI
            )
        }
    }
}
