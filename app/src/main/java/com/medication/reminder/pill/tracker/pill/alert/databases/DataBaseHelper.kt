package com.medication.tracker.databases

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.medication.tracker.BuildConfig
import com.medication.tracker.model.ModelMedicine
import com.medication.tracker.model.ModelNotification
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.StringBuilder

/**
 * SQLite data-access layer for medication and notification records.
 *
 * On the first call to [getReadWriteDB], the pre-built `PillReminder.db` asset is
 * copied into the app's private database directory and opened in read/write mode.
 * Dose-taken state is kept separately in the `"today_doses"` SharedPreferences file.
 */
class DataBaseHelper(context: Context) {
    private val DBName = "PillReminder.db"
    private val MedicineTable = "Medicine"
    private val mId = "mId"
    private val mName = "mName"
    private val mDosage = "mDosage"
    private val mColorPhotoType = "mColorPhotoType"
    private val mColorPhoto = "mColorPhoto"
    private val mSoundType = "mSoundType"
    private val mStartDate = "mStartDate"
    private val mEndDate = "mEndDate"
    private val mFrequencyType = "mFrequencyType"
    private val mDayOfWeek = "mDayOfWeek"
    private val mTime = "mTime"
    private val mIsActive = "mIsActive"
    private val mCurrentTime = "mCurrentTime"
    private val mIsFromDevice = "mIsFromDevice"
    private val mDeviceSoundUri = "mDeviceSoundUri"



    private var NotificationTable = "NotificationTable"
    private val nId = "nId"
    private val notificationMid = "notificationMid"
    private val nCurrentTime = "nCurrentTime"
    private val nName = "nName"
    private val nDosage = "nDosage"
    private val nColorPhotoType = "nColorPhotoType"
    private val nColorPhoto = "nColorPhoto"
    private val nSoundType = "nSoundType"
    private val nStartDate = "nStartDate"
    private val nEndDate = "nEndDate"
    private val nFrequencyType = "nFrequencyType"
    private val nDayOfWeek = "nDayOfWeek"
    private val nTime = "nTime"
    private val nIsActive = "nIsActive"
    private val nNotificationTime = "nNotificationTime"
    private val nIsFromDevice = "nIsFromDevice"
    private val nDeviceSoundUri = "nDeviceSoundUri"

    private var context: Context = context.applicationContext

    /**
     * Returns an open read/write handle to `PillReminder.db`.
     *
     * The first call creates the private DB file and replaces it with the bundled asset.
     */
    fun getReadWriteDB(): SQLiteDatabase {
        var dbFile = context.getDatabasePath(DBName)
        if (!dbFile.exists()) {
            try {
                var checkDB = context.openOrCreateDatabase(DBName, Context.MODE_PRIVATE, null)
                checkDB?.close()
                copyDatabase(dbFile)
            } catch (e: Exception) {
                throw RuntimeException("Error creating source database", e)
            }

        }
        return SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READWRITE)
    }

    @Throws(IOException::class)
    private fun copyDatabase(dbFile: File) {
        var `is` = context.assets.open(DBName)
        var os = FileOutputStream(dbFile)
        var buffer = ByteArray(1024)
        while (`is`.read(buffer) > 0) {
            os.write(buffer)
        }
        os.flush()
        os.close()
        `is`.close()
    }

    /**
     * Inserts a scheduled alarm record into `NotificationTable`.
     *
     * Called by [com.medication.tracker.alarm.AlarmUtils] each time a new alarm is
     * scheduled so the record can be used to restore alarms after a device reboot.
     *
     * @param medicine The notification data to persist.
     * @return The new row ID cast to [Int], or -1 if the insert failed.
     */
    fun insertNotification(medicine: ModelNotification): Int {
        var mCount = -1
        var db: SQLiteDatabase? = null
        try {
            db = getReadWriteDB()
            val contentValues = ContentValues()
            contentValues.put(notificationMid, medicine.notificationMid)
            contentValues.put(nCurrentTime, medicine.nCurrentTime)
            contentValues.put(nName, medicine.nName)
            contentValues.put(nDosage, medicine.nDosage)
            contentValues.put(nColorPhotoType, medicine.nColorPhotoType)
            contentValues.put(nColorPhoto, medicine.nColorPhoto)
            contentValues.put(nSoundType, medicine.nSoundType)
            contentValues.put(nStartDate, medicine.nStartDate)
            contentValues.put(nEndDate, medicine.nEndDate)
            contentValues.put(nFrequencyType, medicine.nFrequencyType)
            contentValues.put(nDayOfWeek, medicine.nDayOfWeek)
            contentValues.put(nTime, medicine.nTime)
            contentValues.put(nIsActive, medicine.nIsActive)
            contentValues.put(nNotificationTime, medicine.nNotificationTime)
            contentValues.put(nIsFromDevice, medicine.nIsFromDevice)
            contentValues.put(nDeviceSoundUri, medicine.nDeviceSoundUri)
            mCount = db.insert(NotificationTable, null, contentValues).toInt()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return mCount
    }

    /**
     * Updates an existing alarm record in `NotificationTable`.
     *
     * @param medicine Updated notification data.
     * @param notificationId Primary key of the row to update (`nId`).
     * @return Number of rows affected (1 on success, 0 if no matching row found).
     */
    fun updateNotification(medicine: ModelNotification,notificationId:Int): Int {
        if (BuildConfig.DEBUG) {
            Log.d("TAG", "updateNotification: notificationId=$notificationId")
        }
        var mCount: Int=-1;
        var db: SQLiteDatabase? = null
        try {
            db = getReadWriteDB()
            var contentValues = ContentValues()
            contentValues.put(nCurrentTime,medicine.nCurrentTime)
            contentValues.put(nName, medicine.nName)
            contentValues.put(nDosage, medicine.nDosage)
            contentValues.put(nColorPhotoType, medicine.nColorPhotoType)
            contentValues.put(nColorPhoto, medicine.nColorPhoto)
            contentValues.put(nSoundType, medicine.nSoundType)
            contentValues.put(nStartDate, medicine.nStartDate)
            contentValues.put(nEndDate, medicine.nEndDate)
            contentValues.put(nFrequencyType, medicine.nFrequencyType)
            contentValues.put(nDayOfWeek, medicine.nDayOfWeek)
            contentValues.put(nTime, medicine.nTime)
            contentValues.put(nIsActive, medicine.nIsActive)
            contentValues.put(nNotificationTime, medicine.nNotificationTime)

            mCount = db.update(NotificationTable, contentValues, "$nId=?", arrayOf(notificationId.toString()))
            return mCount
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return mCount
    }

    /**
     * Deletes all alarm records from `NotificationTable` whose `notificationMid`
     * (medicine foreign key) matches [id].
     *
     * @param id The medicine ID whose alarm records should be removed.
     * @return `true` if at least one row was deleted.
     */
    fun deleteNotification(id: String): Boolean {
        var isSuccess = false
        var db: SQLiteDatabase? = null
        try {
            db = getReadWriteDB()
            var mCount = db.delete(NotificationTable, "$notificationMid=?", arrayOf(id))
            if (mCount > 0) {
                isSuccess = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return isSuccess
    }



    /**
     * Inserts a new medication record into the `Medicine` table.
     *
     * @param medicine The medication to insert. The `mId` field is assigned by
     *                 SQLite auto-increment and does not need to be set by the caller.
     * @return The new row ID cast to [Int], or -1 if the insert failed.
     */
    fun insert(medicine: ModelMedicine): Int {
        var mCount = -1
        var db: SQLiteDatabase? = null
        try {
            db = getReadWriteDB()
            val contentValues = ContentValues()
            contentValues.put(mName, medicine.mName)
            contentValues.put(mDosage, medicine.mDosage)
            contentValues.put(mColorPhotoType, medicine.mColorPhotoType)
            contentValues.put(mColorPhoto, medicine.mColorPhoto)
            contentValues.put(mSoundType, medicine.mSoundType)
            contentValues.put(mStartDate, medicine.mStartDate)
            contentValues.put(mEndDate, medicine.mEndDate)
            contentValues.put(mFrequencyType, medicine.mFrequencyType)
            contentValues.put(mDayOfWeek, medicine.mDayOfWeek)
            contentValues.put(mTime, medicine.mTime)
            contentValues.put(mIsActive, medicine.mIsActive)
            contentValues.put(mCurrentTime, medicine.mCurrentTime)
            contentValues.put(mIsFromDevice, medicine.mIsFromDevice)
            contentValues.put(mDeviceSoundUri, medicine.mDeviceSoundUri)
            mCount = db.insert(MedicineTable, null, contentValues).toInt()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return mCount
    }



    /**
     * Updates an existing medication record in the `Medicine` table.
     *
     * @param medicine Medication data with an `mId` matching the row to update.
     * @return The `mId` of the updated medication on success, or -1 if the update failed.
     */
    fun update(medicine: ModelMedicine): Int {
        var mCount: Int=-1;
        var db: SQLiteDatabase? = null
        try {
            db = getReadWriteDB()
            var contentValues = ContentValues()
            contentValues.put(mName, medicine.mName)
            contentValues.put(mDosage, medicine.mDosage)
            contentValues.put(mColorPhotoType, medicine.mColorPhotoType)
            contentValues.put(mColorPhoto, medicine.mColorPhoto)
            contentValues.put(mSoundType, medicine.mSoundType)
            contentValues.put(mStartDate, medicine.mStartDate)
            contentValues.put(mEndDate, medicine.mEndDate)
            contentValues.put(mFrequencyType, medicine.mFrequencyType)
            contentValues.put(mDayOfWeek, medicine.mDayOfWeek)
            contentValues.put(mTime, medicine.mTime)
            contentValues.put(mIsActive, medicine.mIsActive)
            contentValues.put(mCurrentTime, medicine.mCurrentTime)
            mCount = db.update(MedicineTable, contentValues, "$mId=?", arrayOf(medicine.mId))
            return if (mCount > 0) medicine.mId.toInt() else -1
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return mCount
    }


    /**
     * Deletes a medication from the `Medicine` table and cleans up its dose-taken
     * state from SharedPreferences.
     *
     * The `"today_doses"` preference file stores entries keyed as
     * `"${medicineId}_${date}_${timeLabel}"`. All entries whose key starts with
     * `"${id}_"` are removed so stale taken-state records do not accumulate for
     * deleted medications.
     *
     * @param id The `mId` of the medication to delete.
     * @return `true` if the medication row was deleted successfully.
     */
    fun delete(id: String): Boolean {
        var isSuccess = false
        var db: SQLiteDatabase? = null
        try {
            db = getReadWriteDB()
            var mCount = db.delete(MedicineTable, "$mId=?", arrayOf(id))
            if (mCount > 0) {
                isSuccess = true
                val prefs = context.getSharedPreferences("today_doses", Context.MODE_PRIVATE)
                val editor = prefs.edit()
                prefs.all.keys.filter { it.startsWith("${id}_") }.forEach { editor.remove(it) }
                editor.apply()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return isSuccess
    }




    /**
     * Returns all medication records from the `Medicine` table, newest first.
     *
     * Used by [com.medication.tracker.fragment.TodayFragment] to build the daily
     * dose list and by [com.medication.tracker.activity.ProgressActivity] to compute
     * weekly adherence.
     *
     * @return List of all [ModelMedicine] records, ordered by `mId` descending.
     *         Returns an empty list if the table is empty or a database error occurs.
     */
    @SuppressLint("Recycle")
    fun getAllMedicineList(): ArrayList<ModelMedicine> {
        var arrOfAllMedicine = ArrayList<ModelMedicine>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = getReadWriteDB()
            val query = "Select * From $MedicineTable Order By $mId Desc"
            cursor = db.rawQuery(query, null)
            if (cursor != null && cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    var modelMedicine = ModelMedicine()
                    modelMedicine.mId = cursor.getString(cursor.getColumnIndexOrThrow(mId))
                    modelMedicine.mName = cursor.getString(cursor.getColumnIndexOrThrow(mName))
                    modelMedicine.mDosage = cursor.getString(cursor.getColumnIndexOrThrow(mDosage))
                    modelMedicine.mColorPhotoType = cursor.getString(cursor.getColumnIndexOrThrow(mColorPhotoType))
                    modelMedicine.mColorPhoto = cursor.getString(cursor.getColumnIndexOrThrow(mColorPhoto))
                    modelMedicine.mSoundType = cursor.getString(cursor.getColumnIndexOrThrow(mSoundType))
                    modelMedicine.mStartDate = cursor.getString(cursor.getColumnIndexOrThrow(mStartDate))
                    modelMedicine.mEndDate = cursor.getString(cursor.getColumnIndexOrThrow(mEndDate))
                    modelMedicine.mFrequencyType = cursor.getString(cursor.getColumnIndexOrThrow(mFrequencyType))
                    modelMedicine.mDayOfWeek = cursor.getString(cursor.getColumnIndexOrThrow(mDayOfWeek))
                    modelMedicine.mTime = cursor.getString(cursor.getColumnIndexOrThrow(mTime))
                    modelMedicine.mIsActive = cursor.getString(cursor.getColumnIndexOrThrow(mIsActive))
                    modelMedicine.mCurrentTime = cursor.getString(cursor.getColumnIndexOrThrow(mCurrentTime))
                    modelMedicine.mIsFromDevice = cursor.getString(cursor.getColumnIndexOrThrow(mIsFromDevice))
                    modelMedicine.mDeviceSoundUri = cursor.getString(cursor.getColumnIndexOrThrow(mDeviceSoundUri))
                    arrOfAllMedicine.add(modelMedicine)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close()
            }
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return arrOfAllMedicine
    }



    /**
     * Looks up the primary key (`nId`) of a `NotificationTable` row by medicine ID and
     * scheduled time, used by [com.medication.tracker.alarm.AlarmUtils] to find the
     * record to update when an alarm is rescheduled.
     *
     * @param notificationMidValue The medicine foreign key to match.
     * @param nNotificationTimeValue The notification time string to match.
     * @return The `nId` primary key, or 0 if no matching record is found.
     */
    fun getNotificationIdByMedicineId(notificationMidValue:String,nNotificationTimeValue:String):Int{
        if (BuildConfig.DEBUG) {
            Log.d("TAG", "getNotificationIdByMedicineId: looking up notification for medicine $notificationMidValue")
        }
//        var id = 0;
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = getReadWriteDB()
            val query = "SELECT $nId FROM $NotificationTable WHERE $notificationMid = ? AND $nNotificationTime = ?"
            cursor = db.rawQuery(query, arrayOf(notificationMidValue, nNotificationTimeValue))
            if (cursor != null && cursor.count > 0){
                while (cursor.moveToNext()){
                    return  cursor.getInt(cursor.getColumnIndexOrThrow(nId))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }finally {
            if (cursor != null && !cursor.isClosed) {
                cursor.close()
            }
            if (db != null && db.isOpen) {
                db.close()
            }
        }

        return  0
    }


    /**
     * Returns all notification time strings from `NotificationTable`.
     *
     * Used to detect scheduling conflicts when the user adds a new reminder time.
     *
     * @return List of `nNotificationTime` values; empty if the table is empty.
     */
    fun getAllNotificationTime():ArrayList<String>{
        val arrayOfTime = ArrayList<String>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = getReadWriteDB()
            val query = "SELECT $nNotificationTime FROM $NotificationTable"
            cursor = db.rawQuery(query,null)
            if (cursor != null && cursor.count > 0){
                while (cursor.moveToNext()){
                    arrayOfTime.add(cursor.getString(cursor.getColumnIndexOrThrow(nNotificationTime)))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }finally {
            if (cursor != null && !cursor.isClosed) {
                cursor.close()
            }
            if (db != null && db.isOpen) {
                db.close()
            }
        }

        return  arrayOfTime
    }

    /**
     * Fetches a single row from `NotificationTable` by its primary key.
     *
     * Note: despite the name, this queries `NotificationTable`, not `Medicine`.
     * It returns a [ModelNotification] used internally by the alarm system to
     * reconstruct the alarm intent after a reboot.
     *
     * @param mid The `nId` primary key value.
     * @return A populated [ModelNotification], or a default (empty-string) instance
     *         if no matching row exists.
     */
    @SuppressLint("Recycle")
    fun getMedicineByMedicineId(mid:String): ModelNotification {
        var modelMedicine = ModelNotification()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = getReadWriteDB()
            val query = "Select * From $NotificationTable where $nId = ? Order By $nId Desc"
            cursor = db.rawQuery(query, arrayOf(mid))
            if (cursor != null && cursor.count > 0) {
                while (cursor.moveToNext()) {
                    modelMedicine.nId = cursor.getString(cursor.getColumnIndexOrThrow(nId))
                    modelMedicine.notificationMid = cursor.getString(cursor.getColumnIndexOrThrow(notificationMid))
                    modelMedicine.nCurrentTime = cursor.getString(cursor.getColumnIndexOrThrow(nCurrentTime))
                    modelMedicine.nName = cursor.getString(cursor.getColumnIndexOrThrow(nName))
                    modelMedicine.nDosage = cursor.getString(cursor.getColumnIndexOrThrow(nDosage))
                    modelMedicine.nColorPhotoType = cursor.getString(cursor.getColumnIndexOrThrow(nColorPhotoType))
                    modelMedicine.nColorPhoto = cursor.getString(cursor.getColumnIndexOrThrow(nColorPhoto))
                    modelMedicine.nSoundType = cursor.getString(cursor.getColumnIndexOrThrow(nSoundType))
                    modelMedicine.nStartDate = cursor.getString(cursor.getColumnIndexOrThrow(nStartDate))
                    modelMedicine.nEndDate = cursor.getString(cursor.getColumnIndexOrThrow(nEndDate))
                    modelMedicine.nFrequencyType = cursor.getString(cursor.getColumnIndexOrThrow(nFrequencyType))
                    modelMedicine.nDayOfWeek = cursor.getString(cursor.getColumnIndexOrThrow(nDayOfWeek))
                    modelMedicine.nTime = cursor.getString(cursor.getColumnIndexOrThrow(nTime))
                    modelMedicine.nIsActive = cursor.getString(cursor.getColumnIndexOrThrow(nIsActive))
                    modelMedicine.nNotificationTime = cursor.getString(cursor.getColumnIndexOrThrow(nNotificationTime))
                    modelMedicine.nIsFromDevice = cursor.getString(cursor.getColumnIndexOrThrow(nIsFromDevice))
                    modelMedicine.nDeviceSoundUri = cursor.getString(cursor.getColumnIndexOrThrow(nDeviceSoundUri))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (cursor != null && !cursor.isClosed) {
                cursor.close()
            }
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return modelMedicine
    }


    /**
     * Returns all rows from `NotificationTable`.
     *
     * Used by [com.medication.tracker.alarm.OnBootReceiver] to re-schedule all
     * alarms after the device restarts (alarms are not persisted by the OS).
     *
     * @return List of [ModelNotification] records; empty if the table is empty.
     */
    @SuppressLint("Recycle")
    fun getAllNotifications(): ArrayList<ModelNotification> {
        val list = ArrayList<ModelNotification>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = getReadWriteDB()
            val query = "SELECT * FROM $NotificationTable"
            cursor = db.rawQuery(query, null)
            if (cursor != null && cursor.count > 0) {
                while (cursor.moveToNext()) {
                    val n = ModelNotification()
                    n.nId = cursor.getString(cursor.getColumnIndexOrThrow(nId))
                    n.notificationMid = cursor.getString(cursor.getColumnIndexOrThrow(notificationMid))
                    n.nIsActive = cursor.getString(cursor.getColumnIndexOrThrow(nIsActive))
                    n.nEndDate = cursor.getString(cursor.getColumnIndexOrThrow(nEndDate))
                    n.nNotificationTime = cursor.getString(cursor.getColumnIndexOrThrow(nNotificationTime))
                    list.add(n)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (cursor != null && !cursor.isClosed) cursor.close()
            if (db != null && db.isOpen) db.close()
        }
        return list
    }

    /**
     * Fetches a single [ModelMedicine] row from the `Medicine` table by its primary key.
     *
     * @param notificationMid The `mId` of the medicine to retrieve.
     * @return A populated [ModelMedicine], or a default (empty-string) instance if
     *         no matching row exists.
     */
    @SuppressLint("Recycle")
    fun getMedicineById(notificationMid:String): ModelMedicine {
        var modelMedicine = ModelMedicine()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = getReadWriteDB()
            val query = "Select * From $MedicineTable where $mId = ?"
            cursor = db.rawQuery(query, arrayOf(notificationMid))
            if (cursor != null && cursor.count > 0) {
                while (cursor.moveToNext()) {

                    modelMedicine.mId = cursor.getString(cursor.getColumnIndexOrThrow(mId))
                    modelMedicine.mName = cursor.getString(cursor.getColumnIndexOrThrow(mName))
                    modelMedicine.mDosage = cursor.getString(cursor.getColumnIndexOrThrow(mDosage))
                    modelMedicine.mColorPhotoType = cursor.getString(cursor.getColumnIndexOrThrow(mColorPhotoType))
                    modelMedicine.mColorPhoto = cursor.getString(cursor.getColumnIndexOrThrow(mColorPhoto))
                    modelMedicine.mSoundType = cursor.getString(cursor.getColumnIndexOrThrow(mSoundType))
                    modelMedicine.mStartDate = cursor.getString(cursor.getColumnIndexOrThrow(mStartDate))
                    modelMedicine.mEndDate = cursor.getString(cursor.getColumnIndexOrThrow(mEndDate))
                    modelMedicine.mFrequencyType = cursor.getString(cursor.getColumnIndexOrThrow(mFrequencyType))
                    modelMedicine.mDayOfWeek = cursor.getString(cursor.getColumnIndexOrThrow(mDayOfWeek))
                    modelMedicine.mTime = cursor.getString(cursor.getColumnIndexOrThrow(mTime))
                    modelMedicine.mIsActive = cursor.getString(cursor.getColumnIndexOrThrow(mIsActive))
                    modelMedicine.mCurrentTime = cursor.getString(cursor.getColumnIndexOrThrow(mCurrentTime))
                    modelMedicine.mIsFromDevice = cursor.getString(cursor.getColumnIndexOrThrow(mIsFromDevice))
                    modelMedicine.mDeviceSoundUri = cursor.getString(cursor.getColumnIndexOrThrow(mDeviceSoundUri))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (cursor != null && !cursor.isClosed) {
                cursor.close()
            }
            if (db != null && db.isOpen) {
                db.close()
            }
        }
        return modelMedicine
    }


}
