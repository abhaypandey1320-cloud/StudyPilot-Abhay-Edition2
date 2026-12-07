package com.abhay.studypilot

import android.app.*
import android.content.*
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "StudyPilot reminder"
        val channel = "studypilot_reminders"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(channel, "Study reminders", NotificationManager.IMPORTANCE_HIGH))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(context, channel).setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("StudyPilot").setContentText(title).setAutoCancel(true).build()
        else
            @Suppress("DEPRECATION")
            Notification.Builder(context).setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("StudyPilot").setContentText(title).setAutoCancel(true).build()
        manager.notify(intent.getIntExtra("id", 1), notification)
    }
}
