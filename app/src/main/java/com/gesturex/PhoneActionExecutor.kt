package com.gesturex

import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent

/**
 * Executes only user-visible Android actions. Camera control remains in the foreground app.
 */
object PhoneActionExecutor {
    fun execute(context: Context, gesture: String): String {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return when (gesture) {
            "Open palm" -> mediaKey(audio, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, "Play / pause")
            "Closed fist" -> mediaKey(audio, KeyEvent.KEYCODE_MEDIA_PREVIOUS, "Previous track")
            "Peace sign" -> mediaKey(audio, KeyEvent.KEYCODE_MEDIA_NEXT, "Next track")
            "Thumbs up" -> {
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                "Volume up"
            }
            "Thumbs down" -> {
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                "Volume down"
            }
            "Pointing up" -> if (GestureAccessibilityService.scroll(true)) "Scroll up" else "Enable GestureX Accessibility for scrolling"
            "Pointing down" -> if (GestureAccessibilityService.scroll(false)) "Scroll down" else "Enable GestureX Accessibility for scrolling"
            else -> "No action"
        }
    }

    private fun mediaKey(audio: AudioManager, keyCode: Int, label: String): String {
        val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
        audio.dispatchMediaKeyEvent(down)
        audio.dispatchMediaKeyEvent(up)
        return label
    }
}

/** Requires the user to explicitly enable GestureX in Android Accessibility settings. */
class GestureActionGate(
    private val onAction: (String) -> Unit,
    private val stableFrames: Int = 4,
    private val cooldownMs: Long = 1_200L
) {
    private var candidate = ""
    private var count = 0
    private var lastTriggered = ""
    private var lastActionAt = 0L

    fun accept(label: String) {
        val actionable = label in setOf(
            "Open palm", "Closed fist", "Peace sign",
            "Thumbs up", "Thumbs down", "Pointing up", "Pointing down"
        )
        if (!actionable) {
            candidate = ""
            count = 0
            lastTriggered = ""
            return
        }
        if (candidate == label) count++ else {
            candidate = label
            count = 1
        }
        val now = android.os.SystemClock.elapsedRealtime()
        if (count >= stableFrames && label != lastTriggered && now - lastActionAt >= cooldownMs) {
            lastTriggered = label
            lastActionAt = now
            onAction(label)
        }
    }
}
