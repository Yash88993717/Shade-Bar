package com.example.shadeblocker

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 120, 64, 64)
        }

        statusText = TextView(this).apply {
            textSize = 16f
            setPadding(0, 0, 0, 32)
        }

        val infoText = TextView(this).apply {
            text = "1. Tap 'Open Accessibility Settings' and enable Game Shade Blocker.\n" +
                   "2. Turn on the switch below before launching your game."
            textSize = 15f
            setPadding(0, 0, 0, 40)
        }

        val permButton = Button(this).apply {
            text = "Open Accessibility Settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val toggleSwitch = Switch(this).apply {
            text = "Block Notification Shade Pull-Down"
            textSize = 18f
            isChecked = ShadeBlockerService.isBlockingEnabled
            setPadding(0, 48, 0, 48)
            setOnCheckedChangeListener { _, isChecked ->
                ShadeBlockerService.isBlockingEnabled = isChecked
                ShadeBlockerService.instance?.updateBlockerState(isChecked)
            }
        }

        val heightLabel = TextView(this).apply {
            text = "Top Blocker Strip Thickness: ${ShadeBlockerService.barHeightDp} dp"
            textSize = 15f
            setPadding(0, 0, 0, 16)
        }

        val heightSlider = SeekBar(this).apply {
            max = 60 // represents 20dp to 80dp
            progress = ShadeBlockerService.barHeightDp - 20
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val dp = progress + 20
                    ShadeBlockerService.barHeightDp = dp
                    heightLabel.text = "Top Blocker Strip Thickness: $dp dp"
                    ShadeBlockerService.instance?.refreshHeight()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        layout.addView(statusText)
        layout.addView(infoText)
        layout.addView(permButton)
        layout.addView(toggleSwitch)
        layout.addView(heightLabel)
        layout.addView(heightSlider)
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        val isRunning = ShadeBlockerService.instance != null
        statusText.text = if (isRunning) {
            "Service Status: ACTIVE"
        } else {
            "Service Status: INACTIVE (Enable in Accessibility)"
        }
    }
}
