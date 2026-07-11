package com.medication.tracker.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import android.widget.*
import com.medication.tracker.R
import com.medication.tracker.utils.LocaleHelper
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper

class AddDosageActivity : AppCompatActivity(), View.OnClickListener {

    lateinit var context: Context
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_dosage)
        supportActionBar?.hide()
        context = this
        initDefine()
        initAction()
        setUnitPicker()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    lateinit var npUnits: NumberPicker
    var dosageType = arrayOf("PILLS", "CC", "ML", "GR", "MG", "DROPS", "PIECES", "PUFFS", "UNITS", "TEA SPOON", "TABLE SPOON", "PATCH", "MCG", "IU", "MEQ", "CARTON", "SPRAY")
//    var dosageType = arrayOf(getString(R.string.pills),getString(R.string.cc), getString(R.string.ml), getString(R.string.gr),
//    getString(R.string.mg), getString(R.string.frops), getString(R.string.pieces), "PUFFS", "UNITS", "TEA SPOON", "TABLE SPOON", "PATCH", "MCG", "IU", "MEQ", "CARTON", "SPRAY")
    private fun setUnitPicker() {
        npUnits.minValue = 0
        npUnits.maxValue = dosageType.size - 1
        npUnits.displayedValues = dosageType
    }

    lateinit var etDosage: EditText
    private fun initDefine() {
        etDosage = findViewById(R.id.etDosage);
        npUnits = findViewById(R.id.npUnits);
        tvDone = findViewById(R.id.tvDone);
        ivBack = findViewById(R.id.ivBack);
    }

    private fun initAction() {
        tvDone.setOnClickListener(this)
        ivBack.setOnClickListener(this)
    }


    lateinit var tvDone: TextView
    lateinit var ivBack: ImageView
    private val REQUEST_CODE_DOSAGE = 123
    override fun onClick(v: View) {
        if (v.id == R.id.ivBack) {
            finish()
        } else if (v.id == R.id.tvDone) {
            if (!etDosage.text.isEmpty()) {
                var intent = Intent()
                intent.putExtra("Dosage", etDosage.text.toString() + " " + dosageType.get(npUnits.value))
                setResult(REQUEST_CODE_DOSAGE, intent)
                finish()
            } else {
                Toast.makeText(context, context.resources.getText(R.string.str_enter_dosage_value), Toast.LENGTH_SHORT).show()
            }
        }
    }



}
