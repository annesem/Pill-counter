package com.medication.tracker.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bumptech.glide.Glide
import com.jaredrummler.materialspinner.MaterialSpinner
import com.medication.tracker.BuildConfig
import com.medication.tracker.R
import com.medication.tracker.alarm.AlarmUtils
import com.medication.tracker.alarm.MyBroadcastReceiver
import com.medication.tracker.classes.Constant
import com.medication.tracker.databases.DataBaseHelper
import com.medication.tracker.databinding.ActivityAddPillBinding
import com.medication.tracker.model.ModelMedicine
import com.medication.tracker.model.ModelNotification
import com.medication.tracker.utils.LocaleHelper
import com.medication.tracker.utils.MedicineStatus
import com.medication.tracker.utils.MedicineStatusUtils
import com.medication.tracker.utils.Utils
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
/**
 * Add/edit screen for a medication and its scheduled reminders.
 *
 * `Constant.IS_ADD_UPDATE == "1"` opens a blank form for a new record.
 * `Constant.IS_ADD_UPDATE == "2"` opens the existing record in view mode first,
 * then switches into edit mode on demand.
 */
class AddPillActivity : AppCompatActivity(), View.OnClickListener {

    lateinit var context: Context
    private var arrOfTime = ArrayList<String>()
    private var arrOfDays = ArrayList<String>()
    private var arrayDayTime = ArrayList<String>()
    private var arrayDayTimeTemp = ArrayList<String>()
    private var arrayListOfTimeFromDb = ArrayList<String>()
    private var previousIntent = Intent()
    private var isUpdate = false
    private var isAddUpdate: String = ""
    private lateinit var medicine: ModelMedicine
    var dosageType:ArrayList<String>? =null
    private lateinit var binding: ActivityAddPillBinding
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPillBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        supportActionBar?.hide()
        configureEdgeToEdge()
        applyTopInset()
        context = this
        dataBaseHelper = DataBaseHelper(context)

        dosageType = ArrayList()
        dosageType!!.add(getString(R.string.carton))
        dosageType!!.add(getString(R.string.cc))
        dosageType!!.add(getString(R.string.frops))
        dosageType!!.add(getString(R.string.gr))
        dosageType!!.add(getString(R.string.iu))
        dosageType!!.add(getString(R.string.pills))
        dosageType!!.add(getString(R.string.ml))
        dosageType!!.add(getString(R.string.mg))
        dosageType!!.add(getString(R.string.mcg))
        dosageType!!.add(getString(R.string.meq))
        dosageType!!.add(getString(R.string.pieces))
        dosageType!!.add(getString(R.string.puffs))
        dosageType!!.add(getString(R.string.patch))
        dosageType!!.add(getString(R.string.spray))
        dosageType!!.add(getString(R.string.tea_spoon))
        dosageType!!.add(getString(R.string.table_spoon))
        dosageType!!.add(getString(R.string.units))

        initAction()
        arrOfTime = ArrayList()
        arrayDayTime = ArrayList()
        arrayDayTimeTemp = ArrayList()
        arrayDayTime.clear()
        arrOfTime.clear()
        arrayDayTimeTemp.clear()
        arrayListOfTimeFromDb.clear()

        val intent = intent
        previousIntent = intent
        isAddUpdate = previousIntent.getStringExtra(Constant.IS_ADD_UPDATE)!!
        if (isAddUpdate == "1") {
            binding.svWriteMode.visibility = View.VISIBLE
            binding.svReadMode.visibility = View.GONE
            binding.tvMyMedicine.text = getString(R.string.add_medicine)
           binding.tvStartDateValue.text = getCurrentDate()
           binding.btnDelete.visibility = View.GONE
           binding.rltSuspendActive.visibility = View.GONE
            setTimeAdapter(arrOfTime)
        } else if (isAddUpdate == "2") {
            isUpdate = true
            binding.svWriteMode.visibility = View.GONE
            binding.svReadMode.visibility = View.VISIBLE
            if (Constant.mediaPlayer.isPlaying) {
                Constant.mediaPlayer.stop()
            }
            setReadMode()
        }
        refreshTrackedReminderTimes()
    }

    private fun setUpdateMode() {
        try {
            binding.ivDone.setImageResource(R.drawable.ic_new_done)
            medicine = previousIntent.getSerializableExtra(Constant.ARRAY_OF_MEDICINE) as ModelMedicine
            binding.tvMyMedicine.text = getString(R.string.update_medi)
            binding.btnDelete.visibility = View.VISIBLE
            binding.rltSuspendActive.visibility = View.VISIBLE
            binding.svWriteMode.visibility = View.VISIBLE
            binding.svReadMode.visibility = View.GONE
            binding.etMedicineName.setHintTextColor(context.resources.getColor(R.color.gray_4))
            binding.etMedicineName.setText(medicine.mName)
            binding.etMedicineName.isEnabled = true
            binding.etMedicineName.isFocusableInTouchMode = true
            binding.etMedicineName.requestFocus()
            binding.tvDosageValue.text = medicine.mDosage
            if (medicine.mIsActive == "true") {
                isActive = "true"
                binding.ivCheckUnCheckActive.visibility = View.VISIBLE
                binding.ivCheckUnCheckSuspend.visibility = View.GONE
            } else {
                isActive = "false"
                binding.ivCheckUnCheckActive.visibility = View.GONE
                binding.ivCheckUnCheckSuspend.visibility = View.VISIBLE
            }

            binding.tvStartDateValue.text = medicine.mStartDate
            binding.tvEndDateValue.text = medicine.mEndDate

            binding.tvFrequencyType.text = medicine.mFrequencyType

            if (binding.tvFrequencyType.text == resources.getString(R.string.str_specific_days)) {
                arrOfDays = (medicine.mDayOfWeek.split(",")) as ArrayList<String>
                arrOfDays.removeAt(arrOfDays.size - 1)
                for (i in 0 until arrOfDays.size) {
                    arrOfDays[i].replace("'", "")
                }
            }
            arrOfTime = (medicine.mTime.split(",")) as ArrayList<String>
            arrOfTime.removeAt(arrOfTime.size - 1)
            setTimeAdapter(arrOfTime)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }




    private fun setReadMode() {
        if (BuildConfig.DEBUG) {
            Log.d("TAG", "setReadMode: loading medicine for view/edit")
        }
        medicine = previousIntent.getSerializableExtra(Constant.ARRAY_OF_MEDICINE) as ModelMedicine
        binding.ivDone.setImageResource(R.drawable.ic_baseline_edit_24)
        binding.tvMyMedicine.text = getString(R.string.medicine_detail)
        binding.tvReadMedicineName.text = medicine.mName
        binding.tvReadDosageValue.text = medicine.mDosage
        binding.tvReadStartDate.text = medicine.mStartDate
        binding.tvReadEndDate.text = medicine.mEndDate
        binding.tvReadFrequency.text = medicine.mFrequencyType
        val arrOfTime = (medicine.mTime.split(",")) as ArrayList<String>
        arrOfTime.removeAt(arrOfTime.size - 1)
        setReadTimeAdapter(arrOfTime)

        val status = MedicineStatusUtils.effectiveStatus(medicine)
        binding.tvReadActiveSuspend.text = context.resources.getString(
            when (status) {
                MedicineStatus.ACTIVE -> R.string.str_active
                MedicineStatus.PAUSED -> R.string.str_paused
                MedicineStatus.COMPLETED -> R.string.str_completed
            }
        )
        binding.tvReadActiveSuspend.setTextColor(
            context.resources.getColor(MedicineStatusUtils.colorResFor(status))
        )
    }


    private fun initAction() {
        binding.ivBack.setOnClickListener(this)
        binding.etMedicineName.setOnClickListener(this)
        binding.rltDosage.setOnClickListener(this)
        binding.btnAddUpdate.setOnClickListener(this)
        binding.rltEndValue.setOnClickListener(this)
        binding.tvFrequencyType.setOnClickListener(this)
        binding.rltFrequency.setOnClickListener(this)
        binding.tvAddTime.setOnClickListener(this)
        binding.btnDelete.setOnClickListener(this)
        binding.rltActive.setOnClickListener(this)
        binding.rltSuspend.setOnClickListener(this)
    }

    override fun onClick(view: View) {
        when {
            view.id == R.id.ivBack -> onBackPressed()
            view.id == R.id.etMedicineName -> binding.etMedicineName.isCursorVisible = true
            view.id == R.id.rltDosage -> {
                openDosagePicker()
                binding.etMedicineName.isCursorVisible = false
            }
            view.id == R.id.rltEndValue -> {
                openDatePickerDialog();
            }
            view.id == R.id.tvFrequencyType || view.id == R.id.rltFrequency -> {
                selectFrequencyTypeDialog()
            }
            view.id == R.id.tvAddTime -> {
                selectTimePickerDialog(true, 0)
            }
            view.id == R.id.btnAddUpdate -> {
                if (isAddUpdate == "2" && isUpdate) {
                    isUpdate = false
                    setUpdateMode()
                } else {
                    checkValidation()
                }
            }
            view.id == R.id.btnDelete -> {
                openDeleteConfirm()
            }
            view.id == R.id.rltActive || view.id == R.id.rltSuspend -> {
                activeSuspend(view)
            }
        }
    }

    private var isActive = "true"

    private fun activeSuspend(view: View) {
        if (view.id == R.id.rltActive) {
            isActive = "true"
            binding.ivCheckUnCheckActive.visibility = View.VISIBLE
            binding.ivCheckUnCheckSuspend.visibility = View.GONE
        } else {
            isActive = "false"
            binding.ivCheckUnCheckActive.visibility = View.GONE
            binding.ivCheckUnCheckSuspend.visibility = View.VISIBLE
        }
    }

    private fun checkValidation() {
        when {
            binding.etMedicineName.text!!.isEmpty() -> Toast.makeText(context, context.resources.getText(R.string.str_enter_medicine_name), Toast.LENGTH_SHORT).show()
            binding.tvDosageValue.text.isEmpty() -> Toast.makeText(context, context.resources.getText(R.string.str_select_dosage), Toast.LENGTH_SHORT).show()
            else -> {
                Utils.setPref(this, Constant.CHOOSE_SOUND_URI, "")
                Utils.setPref(this, Constant.CHOOSE_SOUND_NAME, "")
                if (isAddUpdate == "1") {
                    insertRecord()
                } else {
                    updateRecord()
                }
            }
        }
    }

    private lateinit var alertDialog: AlertDialog.Builder

    private fun openDeleteConfirm() {
        alertDialog = AlertDialog.Builder(context)
        alertDialog.setTitle(resources.getString(R.string.app_name))
        alertDialog.setMessage(getString(R.string.are_you_sure_delete))
        alertDialog.setCancelable(true)
        alertDialog.setNegativeButton(getString(R.string.no)) { dialog, _ ->
            dialog.dismiss()
        }
        alertDialog.setPositiveButton(getString(R.string.yes)) { dialog, _ ->
            dialog.dismiss()
            try {
                for (savedTime in existingMedicineTimes()) {
                    val intent = Intent(context, MyBroadcastReceiver::class.java)
                    AlarmUtils.cancelAlarm(
                        context,
                        intent,
                        dataBaseHelper.getNotificationIdByMedicineId(medicine.mId, savedTime)
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            dataBaseHelper.deleteNotification(medicine.mId)
            if (dataBaseHelper.delete(medicine.mId)) {
                Toast.makeText(context, context.resources.getString(R.string.str_toast_delete), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        alertDialog.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constant.REQUEST_CODE_DOSAGE) {
            var intent = data
            if (intent != null) {
                binding.tvDosageValue.text = intent.getStringExtra(getString(R.string.dosage));
            }
        }
    }

    var isFromDevice = false
    var ringtoneUriDevice = ""
    private lateinit var dataBaseHelper: DataBaseHelper


    private fun insertRecord() {
        if (!isEndDataSelected) {
            Toast.makeText(context, context.resources.getText(R.string.str_select_end_date), Toast.LENGTH_SHORT).show()
        } else if (arrOfTime.isEmpty()) {
            Toast.makeText(context, context.resources.getText(R.string.str_select_time), Toast.LENGTH_SHORT).show()
        } else {
            val modelMedicine = ModelMedicine()
            modelMedicine.mName = binding.etMedicineName.text.toString()
            modelMedicine.mDosage = binding.tvDosageValue.text.toString()
            modelMedicine.mStartDate = binding.tvStartDateValue.text.toString()
            modelMedicine.mEndDate = binding.tvEndDateValue.text.toString()
            modelMedicine.mFrequencyType = binding.tvFrequencyType.text.toString()
            modelMedicine.mDayOfWeek = getDayInString()
            modelMedicine.mTime = getTimeInString()
            modelMedicine.mIsActive = "true"
            modelMedicine.mCurrentTime = System.currentTimeMillis().toString()
            if (BuildConfig.DEBUG) {
                Log.d("TAG", "insertRecord: ringtoneUriDevice=$ringtoneUriDevice")
            }
            Constant.IS_INSERT = true
            var mCount = dataBaseHelper.insert(modelMedicine)
            if (mCount != -1) {
                startAlarm(arrOfTime, mCount.toString(), modelMedicine)
            } else {
                Toast.makeText(context, context.resources.getString(R.string.str_something_wrong), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateRecord() {
        if (arrOfTime.isEmpty()) {
            Toast.makeText(context, context.resources.getText(R.string.str_select_time), Toast.LENGTH_SHORT).show()
        } else {
            val modelMedicine = ModelMedicine()
            modelMedicine.mId = medicine.mId
            modelMedicine.mName = binding.etMedicineName.text.toString()
            modelMedicine.mDosage = binding.tvDosageValue.text.toString()
            modelMedicine.mStartDate = binding.tvStartDateValue.text.toString()
            modelMedicine.mEndDate = binding.tvEndDateValue.text.toString()
            modelMedicine.mFrequencyType = binding.tvFrequencyType.text.toString()
            modelMedicine.mDayOfWeek = getDayInString()
            modelMedicine.mTime = getTimeInString()
            modelMedicine.mIsActive = isActive
            modelMedicine.mCurrentTime = System.currentTimeMillis().toString()
            Constant.IS_UPDATE = true
            try {
                for (savedTime in existingMedicineTimes()) {
                    val intent = Intent(context, MyBroadcastReceiver::class.java)
                    AlarmUtils.cancelAlarm(
                        context,
                        intent,
                        dataBaseHelper.getNotificationIdByMedicineId(medicine.mId, savedTime)
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            dataBaseHelper.deleteNotification(medicine.mId)
            val updatedId = dataBaseHelper.update(modelMedicine)
            if (updatedId != -1) {
                medicine = modelMedicine
                refreshTrackedReminderTimes()
                startAlarm(arrOfTime, medicine.mId, modelMedicine)
            } else {
                Toast.makeText(context, context.resources.getString(R.string.str_something_wrong), Toast.LENGTH_SHORT).show()
            }
        }
    }


    @SuppressLint("SimpleDateFormat")
    private fun startAlarm(arrOfTime: ArrayList<String>, medicineId: String, modelMedicine: ModelMedicine) {
        for (i in 0 until arrOfTime.size) {
            val alarmTime = arrOfTime[i].replace("PM", "").replace("AM", "").replace(" ", "")
            val hours = alarmTime.replace("'", "").substring(0, 2).toInt()
            val min = alarmTime.replace("'", "").substring(3, 5).toInt()
            val alarmStartTime = Calendar.getInstance()

            val modelNotification = ModelNotification()
            /*if (!Constant.IS_UPDATE) {
                modelNotification.notificationMid = mCount.toString()
                modelNotification.nCurrentTime = System.currentTimeMillis().toString()
            } else {
                modelNotification.notificationMid = modelMedicine.mId
                modelNotification.nCurrentTime = modelMedicine.mCurrentTime
            }*/
            modelNotification.notificationMid = medicineId
            modelNotification.nCurrentTime = modelMedicine.mCurrentTime
            modelNotification.nName = modelMedicine.mName
            modelNotification.nDosage = modelMedicine.mDosage
            modelNotification.nStartDate = modelMedicine.mStartDate
            modelNotification.nEndDate = modelMedicine.mEndDate
            modelNotification.nFrequencyType = modelMedicine.mFrequencyType
            modelNotification.nDayOfWeek = modelMedicine.mDayOfWeek
            modelNotification.nTime = modelMedicine.mTime
            modelNotification.nIsActive = modelMedicine.mIsActive
            modelNotification.nNotificationTime = arrOfTime[i]

            var nId = 0
            nId = dataBaseHelper.insertNotification(modelNotification)

            alarmStartTime.set(Calendar.HOUR_OF_DAY, hours)
            alarmStartTime.set(Calendar.MINUTE, min)
            alarmStartTime.set(Calendar.SECOND, 0)
            val intent = Intent(this, MyBroadcastReceiver::class.java)
            if (BuildConfig.DEBUG) {
                Log.d("TAG", "startAlarm: nId=$nId")
            }
            intent.putExtra(Constant.MEDICINE_ID, "" + nId)
            if (!alarmStartTime.before(Calendar.getInstance())) {
                AlarmUtils.addAlarm(context, intent, nId, alarmStartTime)
            }
        }

        setResultAndFinishActivity()
    }



    private fun setResultAndFinishActivity() {
        val intentStartActivity = Intent(context, MainActivity::class.java)
        intentStartActivity.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intentStartActivity)
        finish()
    }


    private lateinit var stringBuilderTime: StringBuilder
    private fun getTimeInString(): String {
        stringBuilderTime = StringBuilder()
        for (i in 0 until arrOfTime.size) {
            if (arrOfTime[i].contains("'").not()) {
                stringBuilderTime.append("'").append(arrOfTime[i]).append("'")
            } else {
                stringBuilderTime.append(arrOfTime[i])
            }


            if (stringBuilderTime.isNotEmpty()) stringBuilderTime.append(',')
        }
        return stringBuilderTime.toString()
    }

    private lateinit var stringBuilderDay: StringBuilder
    private fun getDayInString(): String {

        stringBuilderDay = StringBuilder()
        for (i in 0 until arrOfDays.size) {
            if (arrOfDays[i].contains("'").not()) {
                stringBuilderDay.append("'").append(arrOfDays[i]).append("'");
            } else {
                stringBuilderDay.append(arrOfDays[i])
            }
            if (stringBuilderDay.isNotEmpty()) stringBuilderDay.append(',');
        }
        return stringBuilderDay.toString()
    }

    private var isAnotherAddTime = false
    private var mCountAnotherAddTime = 0
    private fun selectTimePickerDialog(isFromAdd: Boolean, position: Int) {


        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)
        val timePickerDialog = TimePickerDialog(context, TimePickerDialog.OnTimeSetListener { timePickerDialog, selectedHourss, selectedMinituee ->
            var selectedHours: String = ""
            var selectedMin: String = ""
            val ampm: String = if (selectedHourss < 12) {
                "AM"
            } else {
                "PM"
            }
            selectedHours = if (selectedHourss <= 9) {
                "0$selectedHourss"
            } else {
                selectedHourss.toString()
            }
            selectedMin = if (selectedMinituee <= 9) {
                "0$selectedMinituee"
            } else {
                selectedMinituee.toString()
            }

            val time = "$selectedHours/$selectedMin $ampm"
            val currentTimeAtPosition = if (isFromAdd) null else arrOfTime[position].replace("'", "")
            val duplicateExists = arrayListOfTimeFromDb.any { tracked ->
                val normalized = tracked.replace("'", "")
                normalized == time && normalized != currentTimeAtPosition
            }
            if (duplicateExists) {
                Toast.makeText(this, time + " " + getString(R.string.alredy_added_this_time), Toast.LENGTH_LONG).show()
                return@OnTimeSetListener
            }
            if (isFromAdd) {
                if (isAddUpdate == "1") {
                    arrOfTime.add("$selectedHours/$selectedMin $ampm")
                    arrayDayTime.add("$selectedHours/$selectedMin $ampm")
                } else {
                    arrOfTime.add("'$selectedHours/$selectedMin $ampm'")
                    arrayDayTime.add("$selectedHours/$selectedMin $ampm")
                }
                mCountAnotherAddTime++
                isAnotherAddTime = true
            } else {
                arrOfTime.removeAt(position)
                arrOfTime.add(position, "'$selectedHours/$selectedMin $ampm'")
                if (position < arrayDayTime.size) {
                    arrayDayTime[position] = "$selectedHours/$selectedMin $ampm"
                }
            }
            if (isFromAdd || position >= arrayListOfTimeFromDb.size) {
                arrayListOfTimeFromDb.add(time)
            } else {
                arrayListOfTimeFromDb[position] = time
            }
            timeAdapter.notifyDataSetChanged()
            Utils.setListViewHeightBasedOnChildren(binding.lvTime);
        }, hour, minute, true)
        timePickerDialog.show()
    }

    private fun existingMedicineTimes(): List<String> {
        return medicine.mTime
            .split(",")
            .map { it.replace("'", "").trim() }
            .filter { it.isNotBlank() }
    }

    private fun refreshTrackedReminderTimes() {
        arrayListOfTimeFromDb.clear()
        arrayListOfTimeFromDb.addAll(arrOfTime.map { it.replace("'", "").trim() }.filter { it.isNotBlank() })
    }

    private lateinit var alertFrequencyTypeDialog: AlertDialog

    private fun selectFrequencyTypeDialog() {
        var builderDialog: AlertDialog.Builder = AlertDialog.Builder(context)
        builderDialog.setTitle(context.resources.getString(R.string.frequency))
        builderDialog.setMessage(context.resources.getString(R.string.frequency_msg))
        builderDialog.setPositiveButton(context.resources.getString(R.string.str_specific_days)) { _, _ ->
            repeatDialog = null
            openRepeatDialog(context)
        }
        builderDialog.setNegativeButton(context.resources.getString(R.string.str_everyday)) { _, _ ->
            binding.llDaysType.visibility = View.GONE
            binding.tvFrequencyType.text = context.resources.getString(R.string.str_everyday)
        }
        alertFrequencyTypeDialog = builderDialog.create()
        alertFrequencyTypeDialog.show()
    }


    private var repeatDialog: AlertDialog? = null

    private fun openRepeatDialog(context: Context) {
        if (repeatDialog == null) {
            var stringArrayList = ArrayList<String>()
            stringArrayList.clear()
            stringArrayList = arrOfDays
            for (i in 0 until stringArrayList.size) {
                stringArrayList[i].replace("'", "")
            }
            try {
                val margin = resources.getDimension(R.dimen.twenty_dp).toInt()
                val llRepeat = layoutInflater.inflate(R.layout.dialog_repeat_type, null) as LinearLayout

                val chkMon = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkMon)
                if (stringArrayList.contains("\'1\'")) {
                    chkMon.isChecked = true
                    //stringArrayList.add("1")
                }
                val chkTue = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkTue)
                if (stringArrayList.contains("\'2\'")) {
                    chkTue.isChecked = true
                    //stringArrayList.add("2")
                }

                val chkWed = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkWed)
                if (stringArrayList.contains("\'3\'")) {
                    chkWed.isChecked = true
                    //stringArrayList.add("3")
                }

                val chkThu = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkThu)
                if (stringArrayList.contains("\'4\'")) {
                    chkThu.isChecked = true
                    //stringArrayList.add("4")
                }

                val chkFri = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkFri)
                if (stringArrayList.contains("\'5\'")) {
                    chkFri.isChecked = true
                    //stringArrayList.add("5")
                }

                val chkSat = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkSat)
                if (stringArrayList.contains("\'6\'")) {
                    chkSat.isChecked = true
                    //stringArrayList.add("6")
                }

                val chkSun = llRepeat.findViewById<AppCompatCheckBox>(R.id.chkSun)
                if (stringArrayList.contains("\'7\'")) {
                    chkSun.isChecked = true
                    //stringArrayList.add("7")
                }

                val builder = AlertDialog.Builder(context)
                builder.setMessage("Select Days")
                builder.setCancelable(true)
                val llMain = LinearLayout(context)
                val layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                layoutParams.setMargins(margin, 0, margin, 0)

                chkMon.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("1")
                    } else {
                        stringArrayList.remove("1")
                    }
                }

                chkTue.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("2")
                    } else {
                        stringArrayList.remove("2")
                    }
                }

                chkWed.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("3")
                    } else {
                        stringArrayList.remove("3")
                    }
                }

                chkThu.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("4")
                    } else {
                        stringArrayList.remove("4")
                    }
                }

                chkFri.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("5")
                    } else {
                        stringArrayList.remove("5")
                    }
                }

                chkSat.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("6")
                    } else {
                        stringArrayList.remove("6")
                    }
                }

                chkSun.setOnCheckedChangeListener { _, b ->
                    if (b) {
                        stringArrayList.add("7")
                    } else {
                        stringArrayList.remove("7")
                    }
                }

                if (stringArrayList.size == 7) {
                    binding.tvFrequencyType.text = context.resources.getString(R.string.str_everyday)
                }

                llRepeat.layoutParams = layoutParams
                llMain.addView(llRepeat)
                builder.setView(llMain)
                builder.setPositiveButton(getString(R.string.done)) { dialog, _ ->
                    try {
                        if (stringArrayList.size == 0 || stringArrayList.size == 7) {
                            binding.tvFrequencyType.text = context.resources.getString(R.string.str_everyday)
                            arrOfDays = stringArrayList;
                        } else {
//                            tdRepeatType = TextUtils.join(",", stringArrayList)
                            arrOfDays = stringArrayList;
                            binding.tvFrequencyType.text = context.resources.getString(R.string.str_specific_days)
//                            tvRepeat.text = CommonUtilities.getDaysNameFromIndex(TextUtils.join(",", stringArrayList))
                        }
                        dialog.dismiss()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                repeatDialog = builder.create()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        try {
            if (!repeatDialog!!.isShowing) {
                repeatDialog!!.show()

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun getCurrentDate(): String {
        var cal = Calendar.getInstance(Locale.ENGLISH)
        var sdf = SimpleDateFormat("dd MMM, yyyy", Locale.ENGLISH)
        return sdf.format(cal.time)
    }

    private var datePickerDialog: DatePickerDialog? = null
    private var monthData = 0
    private var dayData = 0
    private var tdTime: String = ""
    private var isEndDataSelected = false

    private fun openDatePickerDialog() {
        try {
            if (datePickerDialog == null) {
                val calendar = Calendar.getInstance(Locale.ENGLISH)
                val cYear = calendar.get(Calendar.YEAR)
                val cMonth = calendar.get(Calendar.MONTH)
                val cDay = calendar.get(Calendar.DAY_OF_MONTH)
                datePickerDialog = DatePickerDialog(context, DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
                    try {
                        try {
                            calendar.set(Calendar.YEAR, year)
                            calendar.set(Calendar.MONTH, month)
                            monthData = month

                            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                            dayData = dayOfMonth

                            val sdf = SimpleDateFormat(Constant.CapDateFormat, Locale.ENGLISH)
                            var tdDate = sdf.format(calendar.time)

                            binding.tvEndDateValue.text = tdDate
                            isEndDataSelected = true

                        } catch (e: Exception) {
                            e.printStackTrace()
                            binding.tvEndDateValue.text = getCurrentDate()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        tdTime = ""
                        binding.tvEndDateValue.text = ""
                    }
                }, cYear, cMonth, cDay)
                datePickerDialog!!.datePicker.minDate = Date().time
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            if (!datePickerDialog!!.isShowing) {
                datePickerDialog!!.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    lateinit var timeAdapter: TimeAdapter
    private fun setTimeAdapter(arrOfTime: ArrayList<String>) {
        timeAdapter = TimeAdapter(arrOfTime)
        binding.lvTime.adapter = timeAdapter
        Utils.setListViewHeightBasedOnChildren(binding.lvTime);
    }

    lateinit var readModeTimeAdapter: ReadModeTimeAdapter
    private fun setReadTimeAdapter(arrOfTime: ArrayList<String>) {
        readModeTimeAdapter = ReadModeTimeAdapter(arrOfTime)
        binding.lvReadTime.adapter = readModeTimeAdapter
        Utils.setListViewHeightBasedOnChildren(binding.lvReadTime);
    }


    inner class TimeAdapter(private var arrOfTime: ArrayList<String>) : BaseAdapter() {

        override fun getView(position: Int, convertView: View?, p2: ViewGroup?): View {
            val view = LayoutInflater.from(context).inflate(R.layout.cell_time_adapter, null)
            val tvCellTime: TextView = view.findViewById(R.id.tvCellTime)
            val ivClose: ImageView = view.findViewById(R.id.ivClose)
            val rlTime: LinearLayout = view.findViewById(R.id.rlTime)
            if (arrOfTime.isNotEmpty()) {
                tvCellTime.text = arrOfTime[position].replace("'", "")
            }


            rlTime.setOnClickListener {
                selectTimePickerDialog(false, position)
            }

            ivClose.setOnClickListener {
                try {
                    if (arrayListOfTimeFromDb.size != 0) {
                        for (i in 0 until arrayListOfTimeFromDb.size) {

                            if (arrayListOfTimeFromDb[i].replace("'", "") == arrOfTime[position].replace("'", "")) {
                                arrayListOfTimeFromDb.removeAt(i)
                            }

                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                if (arrOfTime.size > 1) {
                    arrOfTime.removeAt(position)
                    arrayDayTime.removeAt(position)
                    timeAdapter.notifyDataSetChanged()
                    Utils.setListViewHeightBasedOnChildren(binding.lvTime)
                } else {
                    Toast.makeText(context, getString(R.string.at_least_one_item), Toast.LENGTH_SHORT).show()
                }
            }
            return view
        }

        override fun getItem(p0: Int): Any {
            return p0
        }

        override fun getItemId(p0: Int): Long {
            return p0.toLong()
        }

        override fun getCount(): Int {
            return arrOfTime.size
        }

    }

    inner class ReadModeTimeAdapter(private var arrOfTime: ArrayList<String>) : BaseAdapter() {

        override fun getView(position: Int, convertView: View?, p2: ViewGroup?): View {
            val view = LayoutInflater.from(context).inflate(R.layout.cell_read_time_adapter, null)
            val tvCellTime: TextView = view.findViewById(R.id.tvCellTime)
            val ivClose: ImageView = view.findViewById(R.id.ivClose)
            if (arrOfTime.isNotEmpty()) {
                tvCellTime.text = arrOfTime[position].replace("'", "")
            }

            arrayDayTime.add(arrOfTime[position].replace("'", ""))
            arrayDayTimeTemp.add(arrOfTime[position].replace("'", ""))

            ivClose.setOnClickListener {
                if (arrayListOfTimeFromDb.size != 0) {
                    for (i in 0 until arrayListOfTimeFromDb.size) {
                        if (arrayListOfTimeFromDb[i].replace("'", "") == arrOfTime[position]) {
                            arrayListOfTimeFromDb.removeAt(i)
                        }
                    }
                }
                if (arrOfTime.size > 1) {
                    arrOfTime.removeAt(position)
                    arrayDayTime.removeAt(position)
                    timeAdapter.notifyDataSetChanged()
                    Utils.setListViewHeightBasedOnChildren(binding.lvTime)
                } else {
                    Toast.makeText(context, getString(R.string.at_least_one_item), Toast.LENGTH_SHORT).show()
                }
            }
            return view
        }

        override fun getItem(p0: Int): Any {
            return p0
        }

        override fun getItemId(p0: Int): Long {
            return p0.toLong()
        }

        override fun getCount(): Int {
            return arrOfTime.size
        }

    }

    private fun configureEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    private fun applyTopInset() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            (binding.addPillScroll.layoutParams as ViewGroup.MarginLayoutParams).apply {
                topMargin = statusTop
                binding.addPillScroll.layoutParams = this
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }


    private lateinit var dialogDosage: AlertDialog.Builder
    lateinit var spinner: MaterialSpinner

    var position = 0;


    @SuppressLint("ClickableViewAccessibility")
    private fun openDosagePicker() {
        dialogDosage = AlertDialog.Builder(context)
        val viewDosage = LayoutInflater.from(context).inflate(R.layout.dialog_dosage, null)
        dialogDosage.setView(viewDosage)
        dialogDosage.setCancelable(true)
        var updateIndex = -1
        val etDosage: EditText = viewDosage.findViewById(R.id.etDosage)
        val btnDone: Button = viewDosage.findViewById(R.id.btnDone)
        val tvTitle: TextView = viewDosage.findViewById(R.id.tvTitle)

        etDosage.setOnClickListener {
            etDosage.isCursorVisible = true
        }
        spinner = viewDosage.findViewById(R.id.spinner)
        spinner.setItems(
                getString(R.string.carton),
                getString(R.string.cc),
                getString(R.string.frops),
                getString(R.string.gr),
                getString(R.string.iu),
                getString(R.string.pills),
                getString(R.string.ml),
                getString(R.string.mg),
                getString(R.string.mcg),
                getString(R.string.meq),
                getString(R.string.pieces),
                getString(R.string.puffs),
                getString(R.string.patch),
                getString(R.string.spray),
                getString(R.string.tea_spoon),
                getString(R.string.table_spoon),
                getString(R.string.units)
        )
        try {

            if (isAddUpdate == "2"){
                tvTitle.text = getString(R.string.update_dosages)
                etDosage.setText(medicine.mDosage.split(" ")[0])

                for (i in dosageType!!.indices){
                    if (dosageType!![i] == medicine.mDosage.split(" ")[1]){
                        updateIndex = i
                        break
                    }
                }
                if (BuildConfig.DEBUG) {
                    Log.d("TAG", "openDosagePicker: resolved index=$updateIndex")
                }
                spinner.selectedIndex  = updateIndex
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        spinner.setOnItemSelectedListener { view, position, id, item ->
            updateIndex = position
            binding.tvDosageValue.text = etDosage.text.toString() + dosageType!![position]
            this.position = position
        }

        etDosage.isCursorVisible = false

        spinner.setOnTouchListener { v, event ->
            hideKeyboard(v!!)
            false
        }

        val dialog = dialogDosage.create()
        dialog.window!!.setBackgroundDrawableResource(android.R.color.transparent);

        btnDone.setOnClickListener {
            if (!TextUtils.isEmpty(etDosage.text)) {
                if (isAddUpdate == "2"){
                    binding.tvDosageValue.text = etDosage.text.toString() + " " + dosageType!![updateIndex]
                }else{

                    binding.tvDosageValue.text = etDosage.text.toString() + " " + dosageType!![position]
                }
                dialog.dismiss()
            } else {
                Toast.makeText(context, getString(R.string.please_enter_dosage_value), Toast.LENGTH_SHORT).show()
            }
//
        }
        dialog.show()
        dialog.window!!.setBackgroundDrawableResource(android.R.color.transparent);


    }


    fun hideKeyboard(view: View) {
        val imm = context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

}
