package com.wakeupchallenge

import android.Manifest
import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private var hour = 7
    private var minute = 0
    private lateinit var timeText: TextView
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            setBackgroundColor(0xFF10111A.toInt())
        }
        fun label(text: String, size: Float) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(0xFFFFFFFF.toInt())
        }
        layout.addView(label("WAKE UP CHALLENGE", 26f))
        layout.addView(label("Pesu. Ezhundhuru. Rendu jumps. Appuram dhaan OFF! 🔥", 16f))
        timeText = label("Alarm: 07:00", 22f)
        layout.addView(timeText)
        val choose = Button(this).apply { text = "Choose alarm time" }
        choose.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                hour = h; minute = m
                timeText.text = "Alarm: %02d:%02d".format(h, m)
            }, hour, minute, false).show()
        }
        layout.addView(choose)
        val set = Button(this).apply { text = "SET CHALLENGE ALARM" }
        set.setOnClickListener {
            requestNeededPermissions()
            AlarmScheduler.schedule(this, hour, minute)
            timeText.text = "Alarm set for %02d:%02d".format(hour, minute)
        }
        layout.addView(set)
        val cancel = Button(this).apply { text = "Cancel alarm" }
        cancel.setOnClickListener {
            AlarmScheduler.cancel(this)
            timeText.text = "Alarm cancelled"
        }
        layout.addView(cancel)
        setContentView(layout)
    }

    private fun requestNeededPermissions() {
        val list = mutableListOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= 33) list.add(Manifest.permission.POST_NOTIFICATIONS)
        permissions.launch(list.toTypedArray())
        if (Build.VERSION.SDK_INT >= 31) {
            val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!am.canScheduleExactAlarms()) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            }
        }
    }
}
