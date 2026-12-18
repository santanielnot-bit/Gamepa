package com.virtualpadx

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private val views = mutableListOf<View>()
    private val lanes = listOf("←", "↓", "↑", "→")
    private val xRatios = listOf(0.34f, 0.445f, 0.555f, 0.66f)

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (PadAccessibilityService.instance == null) Toast.makeText(this, "Aktifkan Accessibility VirtualPad X terlebih dahulu", Toast.LENGTH_LONG).show()
        lanes.forEachIndexed { index, label -> addButton(index, label) }
        addCloseButton()
    }

    private fun addButton(index: Int, label: String) {
        val button = TextView(this).apply {
            text = label; textSize = 25f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setBackgroundColor(0xAA202A3A.toInt()); alpha = 0.88f
            contentDescription = "VirtualPad $label"
        }
        val params = WindowManager.LayoutParams(dp(54), dp(54), WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = (resources.displayMetrics.widthPixels * xRatios[index]).roundToInt() - dp(27)
            y = (resources.displayMetrics.heightPixels * 0.68f).roundToInt()
        }
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
        button.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { downX = event.rawX; downY = event.rawY; startX = params.x; startY = params.y; moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).roundToInt(); val dy = (event.rawY - downY).roundToInt()
                    if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > dp(8)) moved = true
                    if (moved) { params.x = startX + dx; params.y = startY + dy; wm.updateViewLayout(v, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        val y = getSharedPreferences("pad", MODE_PRIVATE).getInt("tap_y", 82) / 100f
                        val svc = PadAccessibilityService.instance
                        if (svc == null) Toast.makeText(this, "Accessibility belum aktif", Toast.LENGTH_SHORT).show()
                        else {
                            val accepted = svc.tapNormalized(xRatios[index], y)
                            if (!accepted) Toast.makeText(this, "Android menolak gesture", Toast.LENGTH_SHORT).show()
                        }
                    }
                    true
                }
                else -> true
            }
        }
        wm.addView(button, params); views.add(button)
    }

    private fun addCloseButton() {
        val close = TextView(this).apply { text = "×"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(Color.WHITE); setBackgroundColor(0xCC8B2020.toInt()) }
        val p = WindowManager.LayoutParams(dp(42), dp(42), WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT)
        p.gravity = Gravity.TOP or Gravity.RIGHT; p.x = dp(12); p.y = dp(12)
        close.setOnClickListener { stopSelf() }
        wm.addView(close, p); views.add(close)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    override fun onDestroy() { views.forEach { runCatching { wm.removeView(it) } }; views.clear(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
