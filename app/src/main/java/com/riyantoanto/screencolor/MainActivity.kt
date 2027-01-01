package com.riyantoanto.screencolor

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private var temp = 35
    private var strength = 22
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun buildUi() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(13, 19, 31))
        }
        fun label(s: String, size: Float = 16f) = TextView(this).apply {
            text = s; textSize = size; setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 8)
        }
        outer.addView(label("AI SCREEN COLOR", 24f))
        outer.addView(label("Atur suhu warna layar sesuai kenyamanan mata."))
        status = label("Mode: iPhone Style")
        outer.addView(status)

        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("Natural", "Warm", "iPhone", "Cool").forEach { name ->
            val b = Button(this).apply { text = name; isAllCaps = false }
            b.setOnClickListener {
                when(name) {
                    "Natural" -> { temp = 50; strength = 0 }
                    "Warm" -> { temp = 15; strength = 30 }
                    "iPhone" -> { temp = 35; strength = 22 }
                    "Cool" -> { temp = 85; strength = 18 }
                }
                buildUi()
                applyTint()
            }
            presets.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        outer.addView(presets)

        outer.addView(label("Suhu warna  •  Hangat  ← →  Dingin"))
        val tempText = label("$temp / 100")
        outer.addView(tempText)
        outer.addView(SeekBar(this).apply {
            max = 100; progress = temp
            setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    temp = p; tempText.text = "$p / 100"; status.text = "Suhu warna: $p"
                    applyTint()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        outer.addView(label("Kekuatan filter"))
        val strengthText = label("$strength%")
        outer.addView(strengthText)
        outer.addView(SeekBar(this).apply {
            max = 60; progress = strength
            setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    strength = p; strengthText.text = "$p%"
                    applyTint()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        val start = Button(this).apply { text = "Aktifkan filter layar"; isAllCaps = false }
        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            } else applyTint()
        }
        outer.addView(start)
        val off = Button(this).apply { text = "Matikan filter"; isAllCaps = false }
        off.setOnClickListener { stopService(Intent(this, TintService::class.java)); status.text = "Filter mati" }
        outer.addView(off)
        outer.addView(label("Catatan: filter memakai lapisan warna di atas layar. Ini bukan pengaturan hardware panel.", 13f))
        setContentView(ScrollView(this).apply { addView(outer) })
    }

    private fun applyTint() {
        if (!Settings.canDrawOverlays(this)) return
        val i = Intent(this, TintService::class.java)
            .putExtra("temp", temp).putExtra("strength", strength)
        startService(i)
    }
}
