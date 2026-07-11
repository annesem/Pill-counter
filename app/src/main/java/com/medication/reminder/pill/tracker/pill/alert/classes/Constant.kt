package com.medication.tracker.classes

import android.media.MediaPlayer
import android.media.Ringtone

class Constant {
    companion object {
        val RINGTONEURI = "ringtoneUri"
        val ALERTSOUND = "AlertSound"
        val ISFROMDEVICE = "isFromDevice"
        val CHOOSE_SOUND_NAME: String = "choose_sound_name"
        val CHOOSE_SOUND_URI: String = "choose_sound_uri"
        const val REQUEST_CODE_SELECT_FROM_GALLERY=1111
        const val REQUEST_CODE_PHOTO_OR_COLOR=2222
        const val REQUEST_CODE_DOSAGE=3333
        const val REQUEST_CODE_ALERT_SOUND=4444

        var IS_INSERT=false
        var IS_UPDATE=false



        const val MEDICINE_ID="MedicineId"
        const val MEDICINE_NAME="MedicineName"
        const val MEDICINE_DOSAGE="MedicineDosage"
        const val MEDICINE_COLOR_PHOTO_TYPE="MedicineColorPhotoType"
        const val MEDICINE_COLOR_PHOTO="MedicineColorPhoto"
        const val MEDICINE_SOUND_TYPE="MedicineSoundType"
        const val MEDICINE_SOUND_NAME="MedicineSoundName"
        const val MEDICINE_SOUND_URI="MedicineSoundUri"
        const val CHANGE_LANGUAGE_TYPE="change_language_type"
        const val SELECT_FROM_APP="select_from_app"
        //TYPE 1 = "Photo From Gallery"
        //TYPE 2 = "None"
        //TYPE 3 = "Color"
        const val IS_ACTIVE="isActive"

        const val ARRAY_OF_MEDICINE="ArrayOfMedicine"
        const val IS_ADD_UPDATE="IsAddUpdate"

        val CapDateFormat = "dd MMM, yyyy"
        val CapTimeShortFormat = "hh:mm a"
        val CapTimeFullFormat = "HH:mm"
        val CapDateFormatDigitOnly = "dd-MM-yyyy"

        const val GOAL_PREFS_KEY = "adherence_goal"
        const val GOAL_DEFAULT = 80

        var ringtone: Ringtone? = null;
        var mediaPlayer=MediaPlayer()


    }
}
