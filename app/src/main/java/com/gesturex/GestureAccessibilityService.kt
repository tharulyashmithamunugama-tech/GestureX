package com.gesturex

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.view.accessibility.AccessibilityEvent

/**
 * Optional system-navigation bridge. It does nothing until the user enables it in Android settings.
 */
class GestureAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        active = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (active === this) active = null
        super.onDestroy()
    }

    private fun swipe(up: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels * 0.5f
        val fromY = if (up) metrics.heightPixels * 0.78f else metrics.heightPixels * 0.28f
        val toY = if (up) metrics.heightPixels * 0.28f else metrics.heightPixels * 0.78f
        val path = Path().apply {
            moveTo(x, fromY)
            lineTo(x, toY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 350))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    companion object {
        @Volatile private var active: GestureAccessibilityService? = null

        fun isConnected(): Boolean = active != null
        fun scroll(up: Boolean): Boolean = active?.swipe(up) ?: false
        fun goHome(): Boolean = active?.performGlobalAction(GLOBAL_ACTION_HOME) ?: false
        fun goBack(): Boolean = active?.performGlobalAction(GLOBAL_ACTION_BACK) ?: false
    }
}
