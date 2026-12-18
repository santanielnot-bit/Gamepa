package com.virtualpadx

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class PadAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onServiceConnected() {
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun tapNormalized(xRatio: Float, yRatio: Float, durationMs: Long = 75L): Boolean {
        val dm = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(dm)
        val x = (dm.widthPixels * xRatio.coerceIn(0f, 1f)).coerceIn(1f, (dm.widthPixels - 1).toFloat())
        val y = (dm.heightPixels * yRatio.coerceIn(0f, 1f)).coerceIn(1f, (dm.heightPixels - 1).toFloat())
        val path = Path().apply { moveTo(x, y); lineTo(x + 1f, y + 1f) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceIn(40L, 250L))
        return dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    companion object {
        @Volatile var instance: PadAccessibilityService? = null
            private set
    }
}
