package com.wakeupchallenge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val launch = Intent(context, AlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(launch)
        val prefs = context.getSharedPreferences("alarm", Context.MODE_PRIVATE)
        if (prefs.getBoolean("enabled", false)) {
            val h = prefs.getInt("hour", 7); val m = prefs.getInt("minute", 0)
            AlarmScheduler.schedule(context, h, m)
        }
    }
}
