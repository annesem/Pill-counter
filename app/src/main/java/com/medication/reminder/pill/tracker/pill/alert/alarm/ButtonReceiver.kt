package com.medication.tracker.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import com.medication.tracker.classes.Constant

class ButtonReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (Constant.mediaPlayer.isPlaying) {
            Constant.mediaPlayer.stop()
        }
    }
}
