package com.example.shadeblocker

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class ShadeBlockerService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var topTouchBlockerView: View? = null

    companion object {
        var isBlockingEnabled = true
        var barHeightDp = 48
        var instance: ShadeBlockerService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        if (isBlockingEnabled) {
            attachTopBlocker()
        }
    }

    fun updateBlockerState(enabled: Boolean) {
        isBlockingEnabled = enabled
        removeTopBlocker()
        if (enabled) {
            attachTopBlocker()
        }
    }

    fun refreshHeight() {
        if (isBlockingEnabled) {
            removeTopBlocker()
            attachTopBlocker()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachTopBlocker() {
        if (topTouchBlockerView != null) return

        val density = resources.displayMetrics.density
        val barHeightPx = (barHeightDp * density).toInt()

        val view = View(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setOnTouchListener { _, _ -> true }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            barHeightPx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.FILL_HORIZONTAL
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        try {
            windowManager?.addView(view, params)
            topTouchBlockerView = view
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun removeTopBlocker() {
        topTouchBlockerView?.let {
            try {
                windowManager?.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            topTouchBlockerView = null
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isBlockingEnabled || event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return
            val cls = event.className?.toString() ?: ""

            if (pkg == "com.android.systemui" &&
                (cls.contains("NotificationShade", ignoreCase = true) ||
                 cls.contains("StatusBar", ignoreCase = true) ||
                 cls.contains("QuickSettings", ignoreCase = true))
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
                } else {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }
        }
    }

    override fun onInterrupt() {
        removeTopBlocker()
    }

    override fun onDestroy() {
        removeTopBlocker()
        instance = null
        super.onDestroy()
    }
}
