package com.medication.tracker.activity

import android.annotation.TargetApi
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.databinding.ActivityAddPillBinding
import com.medication.tracker.databinding.ActivityAlertSoundBinding
import com.medication.tracker.utils.LocaleHelper
import com.medication.tracker.utils.Utils


class AlertSoundActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityAlertSoundBinding
    lateinit var context: Context
    var RC_OVERLAY = 1425
    var overlayEnabled = false


    var ringtoneUri: Uri? = null
    var ringtone: Ringtone? = null
    var isPlay = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlertSoundBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        context = this
        initDefine()
        initAction()
        setPreferenceData()
        setAlertSoundAdapter()
    }

    private fun setPreferenceData() {
        if (Utils.getPref(this, Constant.CHOOSE_SOUND_NAME, "") != "" && Utils.getPref(this, Constant.CHOOSE_SOUND_URI, "") != "") {
            val ringtoneName = Utils.getPref(this, Constant.CHOOSE_SOUND_NAME, "")
            val ringtoneUri = Utils.getPref(this, Constant.CHOOSE_SOUND_URI, "")
            binding.tvRingtoneUri.text = ringtoneName
            binding.imgSound.setImageResource(R.drawable.ic_baseline_play_arrow_24)
            ringtone = RingtoneManager.getRingtone(this, Uri.parse(ringtoneUri))
            selectedPosition = -1
        }else{
            var ringtoneUri = ""
            var ringtoneName = ""
            if (intent.extras != null && intent.hasExtra(Constant.MEDICINE_SOUND_URI)){
                ringtoneUri = intent.getStringExtra(Constant.MEDICINE_SOUND_URI)!!
                ringtoneName = intent.getStringExtra(Constant.MEDICINE_SOUND_NAME)!!
                binding.tvRingtoneUri.text = ringtoneName
                binding.imgSound.setImageResource(R.drawable.ic_baseline_play_arrow_24)
                ringtone = RingtoneManager.getRingtone(this, Uri.parse(ringtoneUri))
                selectedPosition = -1
            }else {
                binding.tvRingtoneUri.text = getString(R.string.choose_from_device)
            }
        }
    }


    private fun initDefine() {
        ivBack = findViewById(R.id.ivBack);
        rvAlertSound = findViewById(R.id.rvAlertSound);
        binding.rltInternalStorage.setOnClickListener {
            /*var uri: Uri = Uri.EMPTY
            var intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Tone");
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, uri);
            this.startActivityForResult(intent, 5);*/

            val ringtone = Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
            ringtone.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE);
            ringtone.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
            ringtone.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));
            this.startActivityForResult(ringtone, 5);
        }
        binding.tvDone.setOnClickListener {

            if (mediaPlayer != null) {
                if (mediaPlayer!!.isPlaying) {
                    mediaPlayer!!.stop()
                }
            }
            var alertSoundName = ""
            var isFromDevice = false
            val intent = Intent()
            if (binding.tvRingtoneUri.text == getString(R.string.choose_from_device)) {
                alertSoundName = soundName[selectedPosition]
                isFromDevice = false
            } else {
                isFromDevice = true
                Utils.setPref(this, Constant.CHOOSE_SOUND_NAME, binding.tvRingtoneUri.text.toString())
                Utils.setPref(this, Constant.CHOOSE_SOUND_URI, ringtoneUri.toString())

                alertSoundName = binding.tvRingtoneUri.text.toString()
            }
            intent.putExtra(Constant.ALERTSOUND, alertSoundName)
            intent.putExtra(Constant.ISFROMDEVICE, isFromDevice)
            intent.putExtra(Constant.RINGTONEURI, ringtoneUri.toString())
            setResult(Constant.REQUEST_CODE_ALERT_SOUND, intent)
            finish()
        }

        binding.imgSound.setOnClickListener {
            if (binding.tvRingtoneUri.text != getString(R.string.choose_from_device)) {
                if (!isPlay) {
                    ringtone!!.play()
                    isPlay = true
                    binding.imgSound.setImageResource(R.drawable.ic_baseline_stop_24)
                } else {
                    ringtone!!.stop()
                    isPlay = false
                    binding.imgSound.setImageResource(R.drawable.ic_baseline_play_arrow_24)
                }
            }
        }
    }

    override fun onDestroy() {
        try {
            if (ringtone!!.isPlaying) {
                ringtone!!.stop()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        super.onDestroy()
    }

    private fun initAction() {
        ivBack.setOnClickListener(this)
    }

    @TargetApi(Build.VERSION_CODES.M)
    private fun openOverlaySettings() {
        var intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        try {
            startActivityForResult(intent, RC_OVERLAY)
        } catch (e: ActivityNotFoundException) {
            e.printStackTrace()
        }
    }


    @RequiresApi(Build.VERSION_CODES.M)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_OVERLAY) {
            overlayEnabled = Settings.canDrawOverlays(this)
        } else if (requestCode == 5 && resultCode == RESULT_OK) {
            try {
                ringtoneUri = data!!.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)!!
                ringtone = RingtoneManager.getRingtone(this, ringtoneUri)
                Log.e("TAG", "onActivityResult:::::Uri of ringtone:::  $ringtoneUri  $ringtone  ${ringtone!!.getTitle(this)}")
                binding.tvRingtoneUri.text = ringtone!!.getTitle(this)
                binding.imgSound.setImageResource(R.drawable.ic_baseline_play_arrow_24)
                selectedPosition = -1
                setAlertSoundAdapter()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private lateinit var rvAlertSound: RecyclerView
    lateinit var alertAdapter: AlertAdapter
    lateinit var layoutManager: LinearLayoutManager
    lateinit var soundName: Array<String>

    private fun setAlertSoundAdapter() {
        soundName = context.resources.getStringArray(R.array.soundName)
        val intent = intent
        val soundType = intent.getStringExtra(Constant.MEDICINE_SOUND_TYPE)
        if (soundType != "") {
            selectedPosition = getPosition(soundType!!)
        }
        val itemDecorator = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
        itemDecorator.setDrawable(ContextCompat.getDrawable(context, R.drawable.dividere)!!)
        rvAlertSound.addItemDecoration(itemDecorator)
        layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        rvAlertSound.layoutManager = layoutManager
        alertAdapter = AlertAdapter(soundName)
        rvAlertSound.adapter = alertAdapter
    }

    private fun getPosition(soundType: String): Int {
        var sPos = -1;
        for (i in soundName.indices) {
            if (soundName[i].compareTo(soundType, true) == 0) {
                sPos = i;
            }
        }
        return sPos
    }


    var selectedPosition = 0;
    var mediaPlayer: MediaPlayer? = null

    inner class AlertAdapter(var soundName: Array<String>) : RecyclerView.Adapter<AlertAdapter.CustomViewHolder>() {


        inner class CustomViewHolder(view: View) : RecyclerView.ViewHolder(view), View.OnClickListener {

            var tvSoundName: TextView = view.findViewById(R.id.tvSoundName)
            var ivIndicator: ImageView = view.findViewById(R.id.ivIndicator)
            var rltSoundSelector: RelativeLayout = view.findViewById(R.id.rltSoundSelector)


            init {
                rltSoundSelector.setOnClickListener(this)
            }


            override fun onClick(view: View) {
                if (view.id == R.id.rltSoundSelector) {

                    try {
                        if (ringtone!!.isPlaying) {
                            ringtone!!.stop()
                            isPlay = false
                            binding.imgSound.setImageResource(R.drawable.ic_baseline_play_arrow_24)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    ringtoneUri = null
                    ringtone = null
                    binding.tvRingtoneUri.text = getString(R.string.choose_from_device)

                    selectedPosition = view.tag as Int
                    alertAdapter.notifyDataSetChanged()


                    try {
                        if (mediaPlayer != null) {
                            if (mediaPlayer!!.isPlaying) {
                                mediaPlayer!!.stop()
                            }
                        }

                        val resID = context.resources.getIdentifier(soundName[selectedPosition].toLowerCase().replace(" ", ""), "raw", context.packageName)
                        mediaPlayer = MediaPlayer.create(context, resID)
                        mediaPlayer!!.start()
                        mediaPlayer!!.isLooping = true
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

        override fun getItemCount(): Int {
            return soundName.size
        }


        override fun onCreateViewHolder(p0: ViewGroup, p1: Int): AlertAdapter.CustomViewHolder {
            var view = LayoutInflater.from(context).inflate(R.layout.cell_sound_adapter, p0, false)
            return CustomViewHolder(view)
        }


        @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
        override fun onBindViewHolder(holder: AlertAdapter.CustomViewHolder, position: Int) {

            holder.tvSoundName.text = soundName[position]

            if (position == selectedPosition) {
                holder.ivIndicator.visibility = View.VISIBLE
            } else {
                holder.ivIndicator.visibility = View.GONE
            }
            if (binding.tvRingtoneUri.text == getString(R.string.choose_from_device) && selectedPosition == -1) {
                holder.ivIndicator.visibility = View.VISIBLE
            } else if (selectedPosition == -1) {
                holder.ivIndicator.visibility = View.GONE
            }
            holder.rltSoundSelector.tag = position
        }

    }


    private fun checkSystemWritePermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.System.canWrite(context))
                return true
            else
                openAndroidPermissionsMenu(context)
        }
        return false
    }


    private fun openAndroidPermissionsMenu(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:" + context.getPackageName())
            context.startActivity(intent)
        }
    }


    lateinit var ivBack: ImageView
    override fun onClick(v: View) {
        if (v.id == R.id.ivBack) {
            onBackPressed()
        }
    }

    override fun onBackPressed() {

        if (mediaPlayer != null) {
            if (mediaPlayer!!.isPlaying) {
                mediaPlayer!!.stop()
            }
        }
        var intent = Intent()
        setResult(Activity.RESULT_CANCELED, intent)
        super.onBackPressed()
    }

}
