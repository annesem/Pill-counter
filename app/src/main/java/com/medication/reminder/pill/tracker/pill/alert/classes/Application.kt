package com.medication.tracker.classes

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.util.Log
import com.medication.tracker.R
import com.medication.tracker.databases.DataBaseHelper
import uk.co.chrisjenx.calligraphy.CalligraphyConfig

class Application:Application() {
    lateinit var context:Context
    override fun onCreate() {
        super.onCreate()
        context=this
        CalligraphyConfig.initDefault(CalligraphyConfig.Builder()
                .setDefaultFontPath("Font/Quicksand-Bold.ttf")
                .setFontAttrId(R.attr.fontPath)
                .build()
        )
        DataBaseHelper(context).getReadWriteDB()
    }
}
