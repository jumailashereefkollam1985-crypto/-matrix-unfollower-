package com.matrix.unfollower

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val red = Color.rgb(205, 20, 35)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(250, 250, 250))
        }
        layout.addView(TextView(this).apply {
            text = "MATRIX UNFOLLOWER"; textSize = 25f; setTextColor(red)
            gravity = Gravity.CENTER; setPadding(0, 12, 0, 4)
        })
        layout.addView(TextView(this).apply {
            text = "ACCOUNT MANAGER  •  RED / WHITE"; textSize = 12f
            gravity = Gravity.CENTER; setTextColor(Color.DKGRAY)
        })
        val status = TextView(this).apply {
            text = "Ready\n25 coordinate slots • Floating panel • Screen-label finder\nActions require your confirmation."
            textSize = 15f; setTextColor(Color.DKGRAY); setPadding(0, 22, 0, 18)
        }
        layout.addView(status)
        fun button(label: String, action: () -> Unit) {
            layout.addView(Button(this).apply {
                text = label; setTextColor(Color.WHITE); setBackgroundColor(red)
                isAllCaps = false; setOnClickListener { action() }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
        }
        button("Enable MATRIX Accessibility") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        button("Grant Floating Panel Permission") {
            if (!Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            else status.text = "Overlay permission is enabled. Open controls to show the floating panel."
        }
        button("Open Control Panel") { startActivity(Intent(this, ControlsActivity::class.java)) }
        button("Help & Privacy") {
            status.text = "MATRIX does not ask for or store your Instagram password. Screen labels may be inspected locally while the accessibility service is enabled. Confirm each action yourself."
        }
        setContentView(ScrollView(this).apply { addView(layout) })
    }
}
