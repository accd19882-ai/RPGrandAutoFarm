package com.example.rpgrandautofarm

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class FarmAccessibilityService : AccessibilityService() {
    companion object { @Volatile var testMode = false }
    private val handler = Handler(Looper.getMainLooper())
    private var busy = false
    private var joystickX = 0.15f
    private var joystickY = 0.80f
    private var radius = 0.09f

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { testMode = false }
    override fun onServiceConnected() { super.onServiceConnected(); handler.post(loop) }

    private val loop = object : Runnable {
        override fun run() {
            if (testMode && !busy) captureAndAnalyze()
            handler.postDelayed(this, 900)
        }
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
                            val normalizedX = target.first / bmp.width.toFloat()
                            val dx = normalizedX - 0.5f
                            if (abs(dx) > 0.08f) {
                                val direction = if (dx > 0) 1f else -1f
                                performJoystickGesture(direction)
                            }
                        }
                        bmp.recycle()
                    }
                } catch (_: Exception) { }
                busy = false
            }
            override fun onFailure(errorCode: Int) { busy = false }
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
                val c = bitmap.getPixel(x, y)
                val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
                if (r > 185 && g > 145 && b < 105 && r - b > 95 && g - b > 65) {
                    sx += x; sy += y; count++
                }
                x += step
            }
            y += step
        }
        if (count < 8) return null
        return Pair((sx / count).toInt(), (sy / count).toInt())
    }

    private fun performJoystickGesture(horizontal: Float) {
        val metrics = resources.displayMetrics
        val cx = metrics.widthPixels * joystickX
        val cy = metrics.heightPixels * joystickY
        val ex = cx + metrics.widthPixels * radius * horizontal
        val path = Path().apply { moveTo(cx, cy); lineTo(ex, cy) }
        val gesture = android.accessibilityservice.GestureDescription.Builder()
            .addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 650))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
