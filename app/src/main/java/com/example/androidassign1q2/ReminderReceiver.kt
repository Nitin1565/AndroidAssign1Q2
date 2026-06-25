package com.example.androidassign1q2

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("EXTRA_TITLE") ?: "Smart Reminder"
        val message = intent.getStringExtra("EXTRA_MESSAGE") ?: "You have a reminder!"
        val notes = intent.getStringExtra("EXTRA_NOTES")
        val dateText = intent.getStringExtra("EXTRA_DATE") ?: ""
        val timeText = intent.getStringExtra("EXTRA_TIME") ?: ""

        Log.d("ReminderReceiver", "Alarm triggered for reminder: $title")

        // 1. Trigger Notification with high priority
        val notificationHelper = NotificationHelper(context)
        notificationHelper.showNotification(title, message, notes, dateText, timeText)

        // 2. Attempt to open ReminderActivity immediately (background activity launch)
        val activityIntent = Intent(context, ReminderActivity::class.java).apply {
            putExtra("EXTRA_TITLE", title)
            putExtra("EXTRA_MESSAGE", message)
            putExtra("EXTRA_NOTES", notes ?: "")
            putExtra("EXTRA_DATE", dateText)
            putExtra("EXTRA_TIME", timeText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        try {
            context.startActivity(activityIntent)
            Log.d("ReminderReceiver", "Launched ReminderActivity successfully")
        } catch (e: Exception) {
            Log.e("ReminderReceiver", "Failed to launch activity directly. Handled by fullScreenIntent and notification.", e)
        }
    }
}
