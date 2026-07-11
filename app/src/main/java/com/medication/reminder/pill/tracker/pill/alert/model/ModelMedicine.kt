package com.medication.tracker.model

import java.io.Serializable


class ModelMedicine:Serializable {
    var mId=""
    var mName:String = ""
    var mDosage:String = ""
    var mColorPhotoType:String = ""
    var mColorPhoto:String = ""
    var mSoundType:String = ""
    var mStartDate:String = ""
    var mEndDate:String = ""
    var mFrequencyType:String = ""
    var mDayOfWeek:String = ""
    var mTime:String = ""
    var mIsActive:String = ""
    var mCurrentTime:String=""
    var mIsFromDevice:String=""
    var mDeviceSoundUri:String=""

}