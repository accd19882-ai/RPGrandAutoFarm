package com.example.rpgrandautofarm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(22))
            setBackgroundColor(0xFF101722.toInt())
        }
        root.addView(TextView(this).apply { text = "RP GRAND  •  AUTO FARM"; textSize = 23f; setTextColor(0xFFFFFFFF.toInt()) })
        root.addView(TextView(this).apply { text = "YELLOW ZONE TEST"; textSize = 13f; setTextColor(0xFFFFD43B.toInt()); setPadding(0, dp(8), 0, 0) })
        root.addView(TextView(this).apply {
            text = "In-game test panel for RP Grand. Start with target detection and keep your hand ready to stop."
            textSize = 15f; setTextColor(0xFFD5DCE7.toInt()); setPadding(0, dp(16), 0, dp(18))
        })
        root.addView(Button(this).apply { text = "ENABLE ACCESSIBILITY CONTROL"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        root.addView(Button(this).apply {
            text = if (FarmAccessibilityService.testMode) "STOP TEST MODE" else "START TEST MODE"
            setOnClickListener { FarmAccessibilityService.testMode = !FarmAccessibilityService.testMode; text = if (FarmAccessibilityService.testMode) "STOP TEST MODE" else "START TEST MODE" }
        })
        root.addView(Button(this).apply {
            text = "OPEN RP GRAND"
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.Grand.Napal")
                if (launch != null) startActivity(launch) else android.widget.Toast.makeText(this@MainActivity, "Open RP Grand from your app list.", android.widget.Toast.LENGTH_LONG).show()
            }
        })
        root.addView(TextView(this).apply {
            text = "EXPERIMENTAL: yellow-pixel detection and a short horizontal joystick nudge only. No 3D navigation, obstacle avoidance, arrival detection, or automatic 5-second cycle yet. Supervise every test."
            textSize = 12f; setTextColor(0xFF9AA7B8.toInt()); setPadding(0, dp(20), 0, 0)
        })
        setContentView(root)
    }
}