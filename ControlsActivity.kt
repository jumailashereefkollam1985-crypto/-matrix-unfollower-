package com.matrix.unfollower

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class ControlsActivity : Activity() {
    private val saved = mutableListOf<Pair<Int,Int>>()
    private lateinit var status: TextView
    private lateinit var list: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("matrix", MODE_PRIVATE)
        for (i in 0 until 25) {
            val x = prefs.getInt("x$i", -1); val y = prefs.getInt("y$i", -1)
            if (x >= 0 && y >= 0) saved.add(x to y)
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18,18,18,18) }
        root.addView(TextView(this).apply { text = "MATRIX CONTROL PANEL"; textSize = 22f; setTextColor(Color.rgb(205,20,35)); gravity=Gravity.CENTER })
        status = TextView(this).apply { text = "Status: STOPPED • Coordinates: ${saved.size}/25"; setPadding(0,12,0,12) }
        root.addView(status)
        val x = EditText(this).apply { hint = "X coordinate"; inputType = 2 }
        val y = EditText(this).apply { hint = "Y coordinate"; inputType = 2 }
        root.addView(x); root.addView(y)
        root.addView(Button(this).apply { text = "SAVE COORDINATE"; setOnClickListener {
            val xx = x.text.toString().toIntOrNull(); val yy = y.text.toString().toIntOrNull()
            if (xx == null || yy == null) { status.text = "Enter valid X and Y."; return@setOnClickListener }
            if (saved.size >= 25) { status.text = "All 25 slots are full. Clear app data to reset."; return@setOnClickListener }
            saved.add(xx to yy)
            prefs.edit().putInt("x${saved.lastIndex}", xx).putInt("y${saved.lastIndex}", yy).apply()
            status.text = "Saved coordinate ${saved.size}/25"; refreshList()
        }})
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list); refreshList()
        root.addView(Button(this).apply { text = "FIND VISIBLE BUTTON LABELS"; setOnClickListener {
            val labels = MatrixAccessibilityService.instance?.findActionLabels()
            if (labels == null) status.text = "Enable MATRIX Accessibility first."
            else AlertDialog.Builder(this@ControlsActivity).setTitle("Visible action labels")
                .setMessage(if (labels.isEmpty()) "No matching labels found on the current screen." else labels.joinToString("\n"))
                .setPositiveButton("OK", null).show()
        }})
        root.addView(Button(this).apply { text = "SHOW FLOATING PANEL"; setOnClickListener {
            MatrixAccessibilityService.instance?.showFloatingPanel()
                ?: run { status.text = "Enable MATRIX Accessibility first." }
        }})
        root.addView(Button(this).apply { text = "HIDE FLOATING PANEL"; setOnClickListener { MatrixAccessibilityService.instance?.hideFloatingPanel() }})
        root.addView(Button(this).apply { text = "SCROLL DOWN"; setOnClickListener { MatrixAccessibilityService.instance?.scrollDown() ?: run { status.text = "Enable accessibility first." } } })
        root.addView(Button(this).apply { text = "SCROLL UP"; setOnClickListener { MatrixAccessibilityService.instance?.scrollUp() ?: run { status.text = "Enable accessibility first." } } })
        root.addView(Button(this).apply { text = "TAP A SAVED COORDINATE (CONFIRM EACH TAP)"; setOnClickListener { chooseTap() } })
        root.addView(Button(this).apply { text = "START"; setOnClickListener { status.text = "STARTED • Ready for one user-confirmed action at a time." } })
        root.addView(Button(this).apply { text = "PAUSE"; setOnClickListener { status.text = "PAUSED" } })
        root.addView(Button(this).apply { text = "STOP"; setOnClickListener { status.text = "STOPPED" } })
        root.addView(TextView(this).apply {
            text = "\nNo unattended click loop or bulk-unfollow sequence is included. Review the screen and confirm every tap."
            setTextColor(Color.DKGRAY)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }
    private fun refreshList() {
        list.removeAllViews()
        saved.forEachIndexed { i, p ->
            list.addView(TextView(this).apply { text = "Slot ${i+1}: X=${p.first}, Y=${p.second}"; setPadding(4,4,4,4) })
        }
    }
    private fun chooseTap() {
        if (saved.isEmpty()) { status.text = "Save a coordinate first."; return }
        val labels = saved.mapIndexed { i,p -> "Slot ${i+1}: ${p.first}, ${p.second}" }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Choose coordinate").setItems(labels) { _, which ->
            AlertDialog.Builder(this).setMessage("Perform one tap at ${labels[which]}?")
                .setPositiveButton("CONFIRM TAP") { _, _ ->
                    MatrixAccessibilityService.instance?.tap(saved[which].first.toFloat(), saved[which].second.toFloat())
                    status.text = "One tap requested at slot ${which+1}."
                }.setNegativeButton("CANCEL", null).show()
        }.setNegativeButton("CANCEL", null).show()
    }
}
