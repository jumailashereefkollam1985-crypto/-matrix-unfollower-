package com.matrix.unfollower

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MatrixAccessibilityService : AccessibilityService() {
    companion object { var instance: MatrixAccessibilityService? = null }
    private var floatingView: View? = null
    private var windowManager: WindowManager? = null
    override fun onServiceConnected() { super.onServiceConnected(); instance = this; windowManager = getSystemService(WINDOW_SERVICE) as WindowManager }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { hideFloatingPanel(); instance = null; super.onDestroy() }

    fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        dispatchGesture(gesture, null, null)
    }
    fun scrollDown() = swipe(0.5f, 0.78f, 0.5f, 0.28f)
    fun scrollUp() = swipe(0.5f, 0.28f, 0.5f, 0.78f)
    private fun swipe(sx: Float, sy: Float, ex: Float, ey: Float) {
        val dm = resources.displayMetrics
        val path = Path().apply { moveTo(dm.widthPixels*sx, dm.heightPixels*sy); lineTo(dm.widthPixels*ex, dm.heightPixels*ey) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 350)).build()
        dispatchGesture(gesture, null, null)
    }
    fun findActionLabels(): List<String> {
        val root = rootInActiveWindow ?: return emptyList()
        val found = linkedSetOf<String>()
        scan(root, found)
        return found.toList()
    }
    private fun scan(node: AccessibilityNodeInfo, found: MutableSet<String>) {
        val text = (node.text ?: node.contentDescription)?.toString()?.trim().orEmpty()
        if (text.isNotEmpty() && listOf("unfollow", "follow", "following", "remove").any { text.contains(it, true) }) found.add(text)
        for (i in 0 until node.childCount) node.getChild(i)?.let { scan(it, found) }
    }
    fun showFloatingPanel() {
        if (floatingView != null) return
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(12,12,12,12); setBackgroundColor(Color.rgb(205,20,35))
            addView(TextView(this@MatrixAccessibilityService).apply { text = "MATRIX PANEL"; setTextColor(Color.WHITE); textSize=16f })
            addView(Button(this@MatrixAccessibilityService).apply { text = "SCROLL ↓"; setOnClickListener { scrollDown() } })
            addView(Button(this@MatrixAccessibilityService).apply { text = "SCROLL ↑"; setOnClickListener { scrollUp() } })
            addView(Button(this@MatrixAccessibilityService).apply { text = "HIDE"; setOnClickListener { hideFloatingPanel() } })
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT)
        params.gravity = Gravity.TOP or Gravity.END
        params.x = 12; params.y = 120
        windowManager?.addView(panel, params)
        floatingView = panel
    }
    fun hideFloatingPanel() {
        floatingView?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        floatingView = null
    }
}
