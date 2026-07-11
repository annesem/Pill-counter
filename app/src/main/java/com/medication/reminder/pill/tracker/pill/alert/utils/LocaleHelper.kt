package com.medication.tracker.utils

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import java.util.*


object LocaleHelper {

    fun setLocale(c: Context): Context {
        return updateResources(c, getLanguageCode(c))
    }

    fun getLanguageCode(c: Context): String {
        var languageCode = ""
        if (Utils.getPref(c, Constant.CHANGE_LANGUAGE_TYPE,"") != ""){
            when (Utils.getPref(c,Constant.CHANGE_LANGUAGE_TYPE,"")) {
                c.getString(R.string.english) -> {
                    languageCode = "en"
                }
                c.getString(R.string.arabic) -> {
                    languageCode = "ar"
                }
                c.getString(R.string.bengali) -> {
                    languageCode = "bn"
                }
                c.getString(R.string.german) -> {
                    languageCode = "de"
                }
                c.getString(R.string.spanish) -> {
                    languageCode = "es"
                }
                c.getString(R.string.french) -> {
                    languageCode = "fr"
                }
                c.getString(R.string.hindi) -> {
                    languageCode = "hi"
                }
                c.getString(R.string.indonesian) -> {
                    languageCode = "in"
                }
                c.getString(R.string.italian) -> {
                    languageCode = "it"
                }
                c.getString(R.string.japanese) -> {
                    languageCode = "ja"
                }
                c.getString(R.string.javanese) -> {
                    languageCode = "jv"
                }
                c.getString(R.string.korean) -> {
                    languageCode = "ko"
                }
                c.getString(R.string.punjabi) -> {
                    languageCode = "pa"
                }
                c.getString(R.string.portuguese) -> {
                    languageCode = "pt"
                }
                c.getString(R.string.russian) -> {
                    languageCode = "ru"
                }
                c.getString(R.string.tamil) -> {
                    languageCode = "ta"
                }
                c.getString(R.string.telugu) -> {
                    languageCode = "te"
                }
                c.getString(R.string.turkish) -> {
                    languageCode = "tr"
                }
                c.getString(R.string.urdu) -> {
                    languageCode = "ur"
                }
                c.getString(R.string.vietnamese) -> {
                    languageCode = "vi"
                }
                c.getString(R.string.chinese) -> {
                    languageCode = "zh"
                }
                c.getString(R.string.chinese_traditional) -> {
                    languageCode = "zh-rTW"
                }
            }
        }
        return languageCode
    }


    private fun updateResources(context: Context, language: String): Context {
        var context: Context = context
        var locale: Locale? = null
        locale = if (language == "zh-rTW"){
            Locale("zh","TW")
        }else {
            Locale(language)
        }
        Locale.setDefault(locale)
        val res: Resources = context.resources
        val config = Configuration(res.configuration)
        if (Build.VERSION.SDK_INT >= 17) {
            config.setLocale(locale)
            context = context.createConfigurationContext(config)
        } else {
            config.locale = locale
            res.updateConfiguration(config, res.displayMetrics)
        }
        return context
    }

}