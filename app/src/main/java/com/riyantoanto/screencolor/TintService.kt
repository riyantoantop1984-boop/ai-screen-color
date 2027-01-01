package com.riyantoanto.screencolor

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.IBinder
import android.view.WindowManager
import android.view.Gravity
import android.view.View

class TintService : Service() {
    private var overlay: View? = null
    private lateinit var wm: WindowManager

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val channel = "screen_color_filter"
        if (Build.VERSION.SDK_INT >= 26) {
            val c = NotificationChannel(channel, "Screen color filter", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(c)
        }
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channel).setContentTitle("AI Screen Color aktif")
                .setSmallIcon(android.R.drawable.ic_menu_view).build()
        else Notification.Builder(this).setContentTitle("AI Screen Color aktif")
            .setSmallIcon(android.R.drawable.ic_menu_view).build()
        startForeground(7, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val t = (intent?.getIntExtra("temp", 35) ?: 35).coerceIn(0,100)
        val amount = (intent?.getIntExtra("strength", 22) ?: 22).coerceIn(0,60) / 100f
        val color = when {
            t < 50 -> blend(Color.rgb(255, 150, 60), Color.WHITE, t / 50f)
            t > 50 -> blend(Color.WHITE, Color.rgb(130, 190, 255), (t - 50) / 50f)
            else -> Color.WHITE
        }
        val v = overlay ?: View(this).also {
            overlay = it
            val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                       else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
            val p = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT
            )
            p.gravity = Gravity.TOP or Gravity.START
            wm.addView(it, p)
        }
        v.setBackgroundColor(Color.argb((amount * 150).toInt(), Color.red(color), Color.green(color), Color.blue(color)))
        if (amount <= 0f) v.visibility = View.GONE else v.visibility = View.VISIBLE
        return START_STICKY
    }

    private fun blend(a: Int, b: Int, f: Float): Int {
        val x = f.coerceIn(0f,1f)
        return Color.rgb(
            (Color.red(a)*(1-x)+Color.red(b)*x).toInt(),
            (Color.green(a)*(1-x)+Color.green(b)*x).toInt(),
            (Color.blue(a)*(1-x)+Color.blue(b)*x).toInt()
        )
    }

    override fun onDestroy() {
        overlay?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        overlay = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
