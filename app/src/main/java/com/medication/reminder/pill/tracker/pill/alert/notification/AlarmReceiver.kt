package com.medication.tracker.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import android.content.Context.NOTIFICATION_SERVICE
import com.medication.tracker.R
import com.medication.tracker.activity.MainActivity

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "alarm_reminder_channel"
        private const val NOTIFICATION_ID = 111
    }

    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.app_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val mIntent = Intent(context, MainActivity::class.java)
        mIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        val pendingIntent = PendingIntent.getActivity(context, 0, mIntent, PendingIntent.FLAG_MUTABLE)
        val icon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_notification_large)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder.setSmallIcon(R.drawable.notification_icon)
            builder.color = context.resources.getColor(R.color.primary)
        } else {
            builder.setSmallIcon(R.drawable.notification_icon)
        }
        builder.setContentTitle(context.resources.getString(R.string.app_name))
        builder.setContentText("Stay tuned with us and enjoy App!")
        builder.setLargeIcon(icon)
        builder.setAutoCancel(true)
        builder.setContentIntent(pendingIntent)
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }
}
