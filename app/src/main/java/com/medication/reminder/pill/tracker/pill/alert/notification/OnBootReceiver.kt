package com.medication.tracker.notification

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.medication.tracker.alarm.AlarmUtils
import com.medication.tracker.alarm.MyBroadcastReceiver
import com.medication.tracker.classes.Constant
import com.medication.tracker.databases.DataBaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class OnBootReceiver : BroadcastReceiver() {

    @SuppressLint("SimpleDateFormat")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        Log.i("OnBootReceiver", "Device rebooted — rescheduling alarms")
        val db = DataBaseHelper(context.applicationContext)
        val notifications = db.getAllNotifications()
        val dateFormat = SimpleDateFormat("dd MMM, yyyy", Locale.ENGLISH)
        val now = Calendar.getInstance()

        for (notification in notifications) {
            try {
                if (notification.nIsActive != "true") continue

                val endDate: Date = dateFormat.parse(notification.nEndDate) ?: continue
                if (endDate.before(now.time)) continue

                val alarmTime = notification.nNotificationTime
                    .replace("PM", "").replace("AM", "")
                    .replace(" ", "").replace("'", "")
                if (alarmTime.length < 5) continue

                val hours = alarmTime.substring(0, 2).toInt()
                val minutes = alarmTime.substring(3, 5).toInt()

                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, hours)
                calendar.set(Calendar.MINUTE, minutes)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                // If the time has already passed today, schedule for tomorrow
                if (calendar.before(now)) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                val alarmIntent = Intent(context, MyBroadcastReceiver::class.java)
                alarmIntent.putExtra(Constant.MEDICINE_ID, notification.nId)
                val nId = notification.nId.toIntOrNull() ?: continue

                AlarmUtils.addAlarm(context, alarmIntent, nId, calendar)
                Log.i("OnBootReceiver", "Rescheduled alarm nId=$nId at $hours:$minutes")
            } catch (e: Exception) {
                Log.e("OnBootReceiver", "Failed to reschedule nId=${notification.nId}", e)
            }
        }
    }
}
