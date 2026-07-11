package com.medication.tracker.alarm

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.medication.tracker.BuildConfig
import com.medication.tracker.R
import com.medication.tracker.activity.MainActivity
import com.medication.tracker.classes.Constant
import com.medication.tracker.classes.Constant.Companion.mediaPlayer
import com.medication.tracker.databases.DataBaseHelper
import com.medication.tracker.model.ModelNotification
import com.medication.tracker.utils.formatNotificationTime
import java.text.SimpleDateFormat
import java.util.*


class MyBroadcastReceiver : BroadcastReceiver() {

    lateinit var dataBaseHelper: DataBaseHelper

    @SuppressLint("SimpleDateFormat", "InvalidWakeLockTag")
    override fun onReceive(context: Context, intent: Intent) {
        try {
            /*val wakeLock = (context.getSystemService(Context.POWER_SERVICE) as PowerManager).newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK,"MyActivity")
            wakeLock.acquire((0.5*60*1000L).toLong() *//*10 minutes*//*)*/
            if (BuildConfig.DEBUG) {
                Log.d("MyBroadcastReceiver", "Broadcast received")
            }
            dataBaseHelper = DataBaseHelper(context)
            val id = intent.getStringExtra(Constant.MEDICINE_ID)
            val medicine = dataBaseHelper.getMedicineByMedicineId(id!!)
            if (BuildConfig.DEBUG) {
                Log.d("TAG", "onReceive: loaded medicine nId=${medicine.nId}")
            }
            if (medicine.nIsActive == "true") {
                val endDate: Date = getDate(medicine.nEndDate)
                val currentDate: Date = Calendar.getInstance().time
                if (isDateBetweenStartEndDate(endDate, currentDate)) {
                    var arrOfTime = (medicine.nTime.split(",")) as ArrayList<String>
                    arrOfTime.removeAt(arrOfTime.size - 1)
                    var time = getTimeFromData(currentDate)
                    var isTimeContain = false
                    /*for (i in 0 until arrOfTime.size) {
                        if (arrOfTime[i].replace("\'","").replace(" ","").replace("AM","").
                                replace("PM","") == time) {
                            isTimeContain = true
                            break
                        }
                    }*/

                    if (BuildConfig.DEBUG) {
                        Log.d("TAG", "onReceive: checking notification time for nId=${medicine.nId}")
                    }
                    if (medicine.nNotificationTime.replace("\'","").replace(" ","").replace("AM","").
                            replace("PM","") == time){
                        isTimeContain = true
                    }
                    if (isTimeContain) {
                        val tvFrequencyType = medicine.nFrequencyType
                        if (tvFrequencyType == context.resources.getString(R.string.str_everyday)) {
                            fireNotification(context, medicine)
                        } else {
                            val arrOfDays = (medicine.nDayOfWeek.split(",")) as ArrayList<String>
                            arrOfDays.removeAt(arrOfDays.size - 1)
                            for (i in 0 until arrOfDays.size) {
                                arrOfDays[i] = arrOfDays[i].replace("'", "")
                            }
                            val outFormat = SimpleDateFormat("EEEE", Locale.ENGLISH)
                            val day = outFormat.format(currentDate).toUpperCase()
                            val dayNumber = getDayNumber(day)
                            if (BuildConfig.DEBUG) {
                                Log.d("TAG", "onReceive: checking day match for nId=${medicine.nId}, today=$day")
                            }
                            if (arrOfDays.contains(dayNumber)) {
                                fireNotification(context, medicine)
                            }
                        }
                        // Re-arm for the same time tomorrow so the alarm repeats daily
                        rescheduleForNextDay(context, medicine)
                    }

                } else {
                    val intent = Intent(context, MyBroadcastReceiver::class.java)
                    AlarmUtils.cancelAlarm(context, intent, id.toInt())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun rescheduleForNextDay(context: Context, medicine: ModelNotification) {
        try {
            val alarmTime = medicine.nNotificationTime
                .replace("PM", "").replace("AM", "")
                .replace(" ", "").replace("'", "")
            if (alarmTime.length < 5) return
            val hours = alarmTime.substring(0, 2).toInt()
            val minutes = alarmTime.substring(3, 5).toInt()
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            calendar.set(Calendar.HOUR_OF_DAY, hours)
            calendar.set(Calendar.MINUTE, minutes)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val alarmIntent = Intent(context, MyBroadcastReceiver::class.java)
            alarmIntent.putExtra(Constant.MEDICINE_ID, medicine.nId)
            AlarmUtils.addAlarm(context, alarmIntent, medicine.nId.toInt(), calendar)
            Log.i("MyBroadcastReceiver", "Rescheduled nId=${medicine.nId} for tomorrow at $hours:$minutes")
        } catch (e: Exception) {
            Log.e("MyBroadcastReceiver", "Failed to reschedule nId=${medicine.nId}", e)
        }
    }

    private fun getTimeFromData(date: Date): String {
        val localDateFormat = SimpleDateFormat("HH/mm")
        val time = localDateFormat.format(date)
        return time
    }


    @SuppressLint("InvalidWakeLockTag")
    private fun fireNotification(context: Context, medicine: ModelNotification) {

        val intent = Intent(context, ButtonReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_MUTABLE)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = medicine.nId
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channelName = context.resources.getString(R.string.app_name)
        val channelDescription = "Application_name Alert"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val mChannel = NotificationChannel(channelId, channelName, importance)
            mChannel.description = channelDescription;
            mChannel.enableVibration(true);
            val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
            val sound: Uri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://" + context.packageName + "/" + R.raw.silent)
            mChannel.setSound(sound,attributes)
            notificationManager.createNotificationChannel(mChannel)
        }
        if (BuildConfig.DEBUG) {
            Log.d("TAG", "fireNotification: notificationMid=${medicine.notificationMid}")
        }
        val medicineData = dataBaseHelper.getMedicineById(medicine.notificationMid)
        if (BuildConfig.DEBUG) {
            Log.d("TAG", "fireNotification: loaded medicine for notification")
        }
        val addPillIntent = Intent(context, MainActivity::class.java)
        /*val addPillIntent = Intent(context, AddPillActivity::class.java)
        addPillIntent.putExtra(Constant.IS_ADD_UPDATE, "2")
        addPillIntent.putExtra(Constant.ARRAY_OF_MEDICINE, medicineData as Serializable)*/
        val addPillPendingIntent = PendingIntent.getActivity(context, medicine.nId.toInt(), addPillIntent, PendingIntent.FLAG_MUTABLE)


        val builder = NotificationCompat.Builder(context, channelId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder.setSmallIcon(R.drawable.notification_icon)
            builder.color = context.resources.getColor(R.color.primary)
        } else {
            builder.setSmallIcon(R.drawable.notification_icon)
        }

        builder.setContentTitle("Medicine Name: " + medicine.nName + " " + formatNotificationTime(medicine.nNotificationTime))
        builder.setStyle(NotificationCompat.BigTextStyle().bigText("Dosage: " + medicine.nDosage))
        builder.setContentText("Dosage: " + medicine.nDosage).build();
        builder.setAutoCancel(true)
        builder.setOngoing(false);
        builder.setDeleteIntent(pendingIntent)
        builder.setContentIntent(addPillPendingIntent)
        notificationManager.notify(medicine.nId.toInt(), builder.build())
        playSound(context, medicine)
    }


    private fun playSound(context: Context, medicine: ModelNotification) {

        try {
            if (Constant.mediaPlayer.isPlaying) {
                Constant.mediaPlayer.stop()
            }

            var soundType =""
            if (medicine.nIsFromDevice == "true"){
                Constant.ringtone = RingtoneManager.getRingtone(context, Uri.parse(medicine.nDeviceSoundUri))
                Constant.ringtone!!.play()
            }else{
                soundType = if (medicine.nSoundType == context.getString(R.string.str_default)){
                    "defaulttone"
                }else{
                    medicine.nSoundType.toLowerCase()
                }

                val resID = context.resources.getIdentifier(soundType.replace(" ", ""), "raw", context.packageName)
                Constant.mediaPlayer = MediaPlayer.create(context, resID) as MediaPlayer
                mediaPlayer.start()
                mediaPlayer.isLooping = true
            }



        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @SuppressLint("SimpleDateFormat")
    private fun getDate(date: String): Date {
        val simpleDateFormat = SimpleDateFormat("dd MMM, yyyy", Locale.ENGLISH)
        val resultDate = simpleDateFormat.parse(date);
        return resultDate
    }

    private fun isDateBetweenStartEndDate(max: Date, date: Date): Boolean {
        var isDateBetweenToDate = false;
        var currentDate = getCurrentDate()
        var maxDate = getEndDate(max)

        if (currentDate == maxDate) {
            isDateBetweenToDate = true
        } else if (date <= max) {
            isDateBetweenToDate = true
        }
        return isDateBetweenToDate
    }

    private fun getCurrentDate(): String {
        var cal = Calendar.getInstance()
        var sdf = SimpleDateFormat("dd MMM, yyyy")
        return sdf.format(cal.time)
    }

    private fun getEndDate(date: Date): String {
        var sdf = SimpleDateFormat("dd MMM, yyyy")
        return sdf.format(date)
    }

    private fun getDayNumber(dayName: String): String {
        var dayNumber = ""
        when (dayName) {
            "MONDAY" -> dayNumber = "1"
            "TUESDAY" -> dayNumber = "2"
            "WEDNESDAY" -> dayNumber = "3"
            "THURSDAY" -> dayNumber = "4"
            "FRIDAY" -> dayNumber = "5"
            "SATURDAY" -> dayNumber = "6"
            "SUNDAY" -> dayNumber = "7"
        }
        return dayNumber
    }

}
