package com.example.rpgrandautofarm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24); gravity = Gravity.CENTER_HORIZONTAL }
        root.addView(TextView(this).apply { text = "RP Grand Auto Farm\n\nPrototype: yellow-target detector + joystick test"; textSize = 22f })
        root.addView(TextView(this).apply { text = "1. Enable the accessibility service.\n2. Open RP Grand and keep the usual camera view.\n3. Start in TEST mode first.\n\nThis prototype does not yet guarantee correct 3D navigation. Stop immediately if movement is wrong."; textSize = 16f; setPadding(0, 24, 0, 24) })
        root.addView(Button(this).apply { text = "Open Accessibility Settings"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        root.addView(Button(this).apply { text = "Start / Stop TEST MODE"; setOnClickListener { FarmAccessibilityService.testMode = !FarmAccessibilityService.testMode; text = if (FarmAccessibilityService.testMode) "TEST MODE: ON (tap to stop)" else "Start / Stop TEST MODE" } })
        root.addView(Button(this).apply { text = "Open RP Grand (choose manually)"; setOnClickListener { val i = packageManager.getLaunchIntentForPackage("com.gamein.com.rpgrand") ; if (i != null) startActivity(i) else android.widget.Toast.makeText(this@MainActivity, "Open RP Grand from your app list", android.widget.Toast.LENGTH_LONG).show() } })
        setContentView(root)
    }
}
