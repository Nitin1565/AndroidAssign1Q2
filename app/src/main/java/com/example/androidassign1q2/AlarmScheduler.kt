package com.example.androidassign1q2

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

interface AlarmScheduler {
    fun schedule(
        timeInMillis: Long,
        title: String,
        message: String,
        notes: String?,
        dateText: String,
        timeText: String
    )
    fun cancel(title: String)
}

class AndroidAlarmScheduler(private val context: Context) : AlarmScheduler {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(
        timeInMillis: Long,
        title: String,
        message: String,
        notes: String?,
        dateText: String,
        timeText: String
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("EXTRA_TITLE", title)
            putExtra("EXTRA_MESSAGE", message)
            putExtra("EXTRA_NOTES", notes ?: "")
            putExtra("EXTRA_DATE", dateText)
            putExtra("EXTRA_TIME", timeText)
        }

        // Use title.hashCode() as a unique requestCode to distinguish multiple alarms
        val requestCode = title.hashCode()

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // API 31+ (Android 12) requires checking if we can schedule exact alarms
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent
                )
                Log.d("AlarmScheduler", "Scheduled exact alarm for $title at $timeInMillis")
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent
                )
                Log.w("AlarmScheduler", "Exact alarms permission not granted. Scheduled inexact alarm.")
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
            Log.d("AlarmScheduler", "Scheduled exact alarm for $title at $timeInMillis")
        }
    }

    override fun cancel(title: String) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val requestCode = title.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d("AlarmScheduler", "Cancelled alarm for $title")
        }
    }
}
