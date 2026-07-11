package com.medication.tracker.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.*
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.databases.DataBaseHelper
import com.medication.tracker.model.ModelMedicine
import com.medication.tracker.utils.LocaleHelper

class MedicineConfigActivity : AppCompatActivity(),View.OnClickListener {

    lateinit var context: Context
    var modelMedicine=ModelMedicine()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medicine_config)
        supportActionBar?.hide()
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        context = this
        dataBaseHelper= DataBaseHelper(context)
        var intent=intent
        modelMedicine=intent.getSerializableExtra(Constant.ARRAY_OF_MEDICINE) as ModelMedicine
        initDefine()
        initAction()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    private fun initDefine() {
        ivBack = findViewById(R.id.ivBack)
        etMedicineName = findViewById(R.id.etMedicineName)
        rltDosage = findViewById(R.id.rltDosage)
        rltAddAlertSound = findViewById(R.id.rltAddAlertSound)
        tvDosageValue = findViewById(R.id.tvDosageValue)
        tvAlertSoundType = findViewById(R.id.tvAlertSoundType)
        rltSchedule = findViewById(R.id.rltSchedule)
        rltActive = findViewById(R.id.rltActive)
        rltSuspend = findViewById(R.id.rltSuspend)
        ivCheckUnCheckActive = findViewById(R.id.ivCheckUnCheckActive)
        ivCheckUnCheckSuspend = findViewById(R.id.ivCheckUnCheckSuspend)
        rltDelete = findViewById(R.id.rltDelete)


        etMedicineName.setText(modelMedicine.mName)
        tvDosageValue.text=modelMedicine.mDosage
        colorPhotoPath=modelMedicine.mColorPhoto
        colorPhotoType=modelMedicine.mColorPhotoType
        tvAlertSoundType.text=modelMedicine.mSoundType
        if(modelMedicine.mIsActive=="true"){
            isActive="true"
            ivCheckUnCheckActive.visibility=View.VISIBLE
            ivCheckUnCheckSuspend.visibility=View.GONE
        }else{
            isActive="false"
            ivCheckUnCheckActive.visibility=View.GONE
            ivCheckUnCheckSuspend.visibility=View.VISIBLE
        }
    }

    lateinit var ivBack: ImageView
    lateinit var rltDosage: RelativeLayout
    lateinit var rltAddAlertSound: RelativeLayout
    lateinit var etMedicineName: EditText
    lateinit var rltSchedule: RelativeLayout
    lateinit var rltDelete: RelativeLayout
    private fun initAction() {
        ivBack.setOnClickListener(this)
        etMedicineName.setOnClickListener(this)
        rltDosage.setOnClickListener(this)
        rltAddAlertSound.setOnClickListener(this)
        rltSchedule.setOnClickListener(this)
        rltActive.setOnClickListener(this)
        rltSuspend.setOnClickListener(this)
        rltDelete.setOnClickListener(this)
    }


    private lateinit var dataBaseHelper:DataBaseHelper
    override fun onClick(view: View) {
        when {
            view.id == R.id.ivBack -> finish()
            view.id == R.id.etMedicineName -> etMedicineName.isCursorVisible = true
            view.id == R.id.rltDosage -> {
                etMedicineName.isCursorVisible = false
                var intent = Intent(this, AddDosageActivity::class.java)
                startActivityForResult(intent, Constant.REQUEST_CODE_DOSAGE)
            }
            view.id == R.id.rltAddAlertSound -> {
                etMedicineName.isCursorVisible = false
                var intent = Intent(this, AlertSoundActivity::class.java)
                intent.putExtra(Constant.MEDICINE_SOUND_TYPE,modelMedicine.mSoundType)
                startActivityForResult(intent, Constant.REQUEST_CODE_ALERT_SOUND)
            }
            view.id==R.id.rltSchedule->{
                var intent= Intent(Intent(context,ScheduleActivity::class.java))
                intent.putExtra(Constant.IS_ADD_UPDATE,"2")
                intent.putExtra(Constant.MEDICINE_NAME,etMedicineName.text.toString())
                intent.putExtra(Constant.MEDICINE_DOSAGE,tvDosageValue.text)
                intent.putExtra(Constant.MEDICINE_COLOR_PHOTO_TYPE,colorPhotoType)
                intent.putExtra(Constant.MEDICINE_COLOR_PHOTO,colorPhotoPath)
                intent.putExtra(Constant.MEDICINE_SOUND_TYPE,tvAlertSoundType.text)
                intent.putExtra(Constant.IS_ACTIVE,isActive)
                intent.putExtra(Constant.ARRAY_OF_MEDICINE,modelMedicine)
                startActivity(intent)
            }
            view.id==R.id.rltActive || view.id==R.id.rltSuspend->{
                activeSuspend(view)
            }
            view.id==R.id.rltDelete->{
                if(dataBaseHelper.delete(modelMedicine.mId)){
                    Toast.makeText(context,context.resources.getString(R.string.str_toast_delete),Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    lateinit var rltActive:RelativeLayout
    lateinit var rltSuspend:RelativeLayout
    lateinit var ivCheckUnCheckActive:ImageView
    lateinit var ivCheckUnCheckSuspend:ImageView
    var isActive="true"
    private fun activeSuspend(view: View){
        if(view.id==R.id.rltActive){
            isActive="true"
            ivCheckUnCheckActive.visibility=View.VISIBLE
            ivCheckUnCheckSuspend.visibility=View.GONE
        }else{
            isActive="false"
            ivCheckUnCheckActive.visibility=View.GONE
            ivCheckUnCheckSuspend.visibility=View.VISIBLE
        }
    }


    lateinit var tvDosageValue: TextView
    lateinit var tvAlertSoundType: TextView
    private var colorPhotoType:String="2"
    var colorPhotoPath:String="None"
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constant.REQUEST_CODE_DOSAGE) {
            var intent = data
            if (intent != null) {
                tvDosageValue.text = intent.getStringExtra("Dosage");
            }
        } else if (requestCode == Constant.REQUEST_CODE_ALERT_SOUND) {
            var intent = data
            if (intent != null) {
                tvAlertSoundType.text = intent.getStringExtra("AlertSound");
            }
        }
    }
}
