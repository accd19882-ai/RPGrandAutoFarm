package com.example.rpgrandautofarm

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class FarmAccessibilityService : AccessibilityService() {
    companion object { @Volatile var testMode = false }
    private val handler = Handler(Looper.getMainLooper())
    private var busy = false
    private val joystickX = 0.15f
    private val joystickY = 0.80f
    private val radius = 0.09f
    private var panel: LinearLayout? = null
    private var statusText: TextView? = null
    private var targetText: TextView? = null
    private var windowManager: WindowManager? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { testMode = false; updatePanel("INTERRUPTED", "Scanning paused") }
    override fun onServiceConnected() { super.onServiceConnected(); showOverlay(); handler.post(loop) }
    override fun onDestroy() {
        try { panel?.let { windowManager?.removeView(it) } } catch (_: Exception) {}
        panel = null
        super.onDestroy()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun showOverlay() {
        if (panel != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); setBackgroundColor(0xEE111820.toInt()) }
        box.addView(TextView(this).apply { text = "RP GRAND • AUTO FARM"; textSize = 16f; setTextColor(Color.WHITE) })
        statusText = TextView(this).apply { text = "● READY — TEST MODE OFF"; textSize = 13f; setTextColor(0xFFFFD43B.toInt()); setPadding(0, dp(8), 0, dp(4)) }
        box.addView(statusText)
        targetText = TextView(this).apply { text = "TARGET: waiting for yellow marker"; textSize = 12f; setTextColor(0xFFD5DCE7.toInt()); setPadding(0, dp(4), 0, dp(10)) }
        box.addView(targetText)
        box.addView(Button(this).apply {
            text = "START / STOP TEST"
            setOnClickListener { testMode = !testMode; updatePanel(if (testMode) "TEST MODE ON" else "TEST MODE OFF", if (testMode) "Scanning for yellow target…" else "Scanning paused") }
        })
        box.addView(Button(this).apply { text = "HIDE PANEL"; setOnClickListener { box.visibility = android.view.View.GONE } })
        val params = WindowManager.LayoutParams(dp(270), WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END; x = dp(8); y = dp(110)
        }
        try { windowManager?.addView(box, params); panel = box } catch (_: Exception) { panel = null }
    }
    private fun updatePanel(status: String, target: String) {
        handler.post { statusText?.text = "● $status"; targetText?.text = "TARGET: $target" }
    }
    private val loop = object : Runnable {
        override fun run() { if (testMode && !busy) captureAndAnalyze(); handler.postDelayed(this, 900) }
    }
    private fun captureAndAnalyze() {
        if (android.os.Build.VERSION.SDK_INT < 30) return
        busy = true
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(result: ScreenshotResult) {
                try {
                    val bmp = Bitmap.wrapHardwareBuffer(result.hardwareBuffer, result.colorSpace)?.copy(Bitmap.Config.ARGB_8888, false)
                    result.hardwareBuffer.close()
                    if (bmp != null) {
                        val target = findYellowTarget(bmp)
                        if (target != null) {
                            val dx = target.first / bmp.width.toFloat() - 0.5f
                            updatePanel("TEST MODE ON", "YELLOW MARKER DETECTED")
                            if (abs(dx) > 0.08f) performJoystickGesture(if (dx > 0) 1f else -1f)
                        } else updatePanel("TEST MODE ON", "No yellow marker found")
                        bmp.recycle()
                    }
                } catch (_: Exception) { updatePanel("TEST MODE ON", "Screenshot analysis unavailable") }
                busy = false
            }
            override fun onFailure(errorCode: Int) { updatePanel("TEST MODE ON", "Screenshot blocked (code $errorCode)"); busy = false }
        })
    }
    private fun findYellowTarget(bitmap: Bitmap): Pair<Int, Int>? {
        val left = (bitmap.width * 0.18f).toInt(); val right = (bitmap.width * 0.88f).toInt()
        val top = (bitmap.height * 0.08f).toInt(); val bottom = (bitmap.height * 0.88f).toInt()
        var sx = 0L; var sy = 0L; var count = 0
        val step = max(2, min(bitmap.width, bitmap.height) / 240)
        var y = top
        while (y < bottom) {
            var x = left
            while (x < right) {
                val c = bitmap.getPixel(x, y); val r = Color.red(c); val g = Color.green(c); val bl = Color.blue(c)
                if (r > 185 && g > 145 && bl < 105 && r - bl > 95 && g - bl > 65) { sx += x; sy += y; count++ }
                x += step
            }
            y += step
        }
        if (count < 8) return null
        return Pair((sx / count).toInt(), (sy / count).toInt())
    }
    private fun performJoystickGesture(horizontal: Float) {
        val metrics = resources.displayMetrics
        val cx = metrics.widthPixels * joystickX; val cy = metrics.heightPixels * joystickY
        val ex = cx + metrics.widthPixels * radius * horizontal
        val path = Path().apply { moveTo(cx, cy); lineTo(ex, cy) }
        val gesture = android.accessibilityservice.GestureDescription.Builder().addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 650)).build()
        dispatchGesture(gesture, null, null)
    }
}