package com.medication.tracker.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.Window
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.medication.tracker.BuildConfig
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.utils.LocaleHelper
import com.medication.tracker.utils.Utils

class SplashActivity : AppCompatActivity() {

    private var languageCode = "en"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            window.requestFeature(Window.FEATURE_NO_TITLE)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        setContentView(R.layout.activity_splash)

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.splash_fade_in)
        findViewById<View>(R.id.splashContent).startAnimation(fadeIn)
        if (intent.extras != null) {
            if (BuildConfig.DEBUG) {
                Log.d("TAG", "onCreate: activity_splash $intent")
            }
        }
        if(!Utils.getPref(this,Constant.SELECT_FROM_APP,false)){
            val dataArray = Utils.getAllCodeWithName(this)
            val defaultLanguageCode = Utils.getSystemCurrentLanguage(this)
            for(i in 0 until dataArray.size){
                if(defaultLanguageCode == dataArray[i].code){
                    Utils.setPref(this, Constant.CHANGE_LANGUAGE_TYPE,dataArray[i].languageName)
                    if (BuildConfig.DEBUG) {
                        Log.d("TAG", "onCreate: dataArray=${dataArray[i].languageName}")
                    }
                    break
                }
            }
        }
        if (BuildConfig.DEBUG) {
            Log.d("TAG", "onCreate: SystemClock.elapsedRealtime()=" + SystemClock.elapsedRealtime())
        }
        startNextActivity()
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(base))
    }

    private val handler = Handler(Looper.getMainLooper())

    private fun startNextActivity() {
        handler.postDelayed({
            if (!isFinishing) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }, 1500)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }

}
