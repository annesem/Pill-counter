package com.medication.tracker.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.medication.tracker.R
import com.medication.tracker.classes.Camera
import com.medication.tracker.classes.Constant
import com.medication.tracker.utils.LocaleHelper
import com.medication.tracker.utils.UriHelper
import com.medication.tracker.utils.Utils
import com.canhub.cropper.CropImage
import com.canhub.cropper.CropImageView
import com.medication.tracker.classes.Camera.imagePath
import com.medication.tracker.databinding.ActivityAddColorPhotoBinding
import java.io.File


class AddColorOrPhotoActivity : AppCompatActivity(), View.OnClickListener {

    lateinit var context: Context
    private lateinit var binding: ActivityAddColorPhotoBinding
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_add_color_photo)
        binding = ActivityAddColorPhotoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        context = this
        var intent = intent
        type = intent.getStringExtra(Constant.MEDICINE_COLOR_PHOTO_TYPE)!!
        imagePath = intent.getStringExtra(Constant.MEDICINE_COLOR_PHOTO)!!
        initDefine()
        initAction()
        //TYPE 1 = "Photo From Gallery"
        //TYPE 2 = "None"
        //TYPE 3 = "Color"

        if (type != "") {
            when (type) {
                "1" -> {
                    selectedPosition = -1
                    Glide.with(context as AddColorOrPhotoActivity).load(imagePath).into(ivTakePhoto)
                    ivPhotoIndicator.visibility = View.VISIBLE
                }
                "2" -> {
                    selectedPosition = 0
                }
                "3" -> {
                    selectedPosition = imagePath.toInt()
                }
            }
        }
        setColorAdapter()
    }


    private fun initDefine() {
        ivBack = findViewById(R.id.ivBack);
        rltTakePhoto = findViewById(R.id.rltTakePhoto);
        ivTakePhoto = findViewById(R.id.ivTakePhoto);
        ivPhotoIndicator = findViewById(R.id.ivPhotoIndicator);
        rvColor = findViewById(R.id.rvColor);


    }

    private fun initAction() {
        ivBack.setOnClickListener(this)
        binding.tvDone.setOnClickListener(this)
        rltTakePhoto.setOnClickListener(this)
    }


    lateinit var rvColor: RecyclerView
    lateinit var colorAdapter: ColorAdapter
    lateinit var layoutManager: LinearLayoutManager
    private fun setColorAdapter() {
        val colorName: Array<String> = context.resources.getStringArray(R.array.colorName)
        val colorArray: IntArray = context.resources.getIntArray(R.array.colorArray)
        val itemDecorator = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
        itemDecorator.setDrawable(ContextCompat.getDrawable(context, R.drawable.dividere)!!)
        rvColor.addItemDecoration(itemDecorator)
        layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        rvColor.layoutManager = layoutManager
        colorAdapter = ColorAdapter(colorName, colorArray)
        rvColor.adapter = colorAdapter
    }


    var selectedPosition = -1;

    inner class ColorAdapter(var colorName: Array<String>, var colorArray: IntArray) : RecyclerView.Adapter<ColorAdapter.CustomViewHolder>() {

        override fun getItemCount(): Int {
            return colorName.size
        }


        override fun onCreateViewHolder(p0: ViewGroup, p1: Int): ColorAdapter.CustomViewHolder {
            val view = LayoutInflater.from(context).inflate(R.layout.cell_color_adapter, p0, false)
            return CustomViewHolder(view)
        }


        @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
        override fun onBindViewHolder(holder: ColorAdapter.CustomViewHolder, position: Int) {
            if (position == 0) {
                holder.ivColor.background = resources.getDrawable(R.drawable.ic_none)
                holder.tvColorName.text = colorName[position]
            } else {
                val drawable = holder.ivColor.background as GradientDrawable
                drawable.setColor(colorArray[position])
                holder.tvColorName.text = colorName[position]
            }


            if (position == selectedPosition) {
                holder.ivIndicator.visibility = View.VISIBLE
            } else {
                holder.ivIndicator.visibility = View.GONE
            }

            holder.rltColorSelector.tag = position
        }

        inner class CustomViewHolder(view: View) : RecyclerView.ViewHolder(view), View.OnClickListener {

            var ivColor: ImageView = view.findViewById(R.id.ivColor)
            var tvColorName: TextView = view.findViewById(R.id.tvColorName)
            var ivIndicator: ImageView = view.findViewById(R.id.ivIndicator)
            var rltColorSelector: RelativeLayout = view.findViewById(R.id.rltColorSelector)

            init {
                rltColorSelector.setOnClickListener(this)
            }

            override fun onClick(view: View) {
                if (view.id == R.id.rltColorSelector) {

                    selectedPosition = view.tag as Int
                    imagePath = ""
                    if (selectedPosition == 0) {
                        imagePath = "None"
                        type = "2"
                    } else {
                        type = "3"
                        imagePath = selectedPosition.toString()
                    }
                    colorAdapter.notifyDataSetChanged()
                    ivPhotoIndicator.visibility = View.GONE
                    Glide.with(context).load(R.drawable.ic_photo).into(ivTakePhoto)
                }
            }
        }
    }

    lateinit var ivBack: ImageView
    lateinit var rltTakePhoto: RelativeLayout
    override fun onClick(v: View) {
        if (v.id == R.id.ivBack) {
            onBackPressed()
        } else if (v.id == R.id.rltTakePhoto) {
            openBottomSheet()
        } else if (v.id == R.id.tvDone) {
            var intent = Intent()
            intent.putExtra("TYPE", type)
            intent.putExtra("COLOR_OR_PHOTO", imagePath)
            setResult(Constant.REQUEST_CODE_PHOTO_OR_COLOR, intent)
            finish()
        }
    }

    var type: String = "2"
    private lateinit var bottomSheetDialog: BottomSheetDialog
    private lateinit var camera: Camera
    private fun openBottomSheet() {
        bottomSheetDialog = BottomSheetDialog(context)
        var bottomSheetView = LayoutInflater.from(context).inflate(R.layout.dialog_bottom_sheet_layout, null)
        bottomSheetDialog.setContentView(bottomSheetView)
        var llCamera: LinearLayout = bottomSheetView.findViewById(R.id.llCamera)
        var llGallery: LinearLayout = bottomSheetView.findViewById(R.id.llGallery)
        type = "1"
        llCamera.setOnClickListener {
            if (Utils.checkCameraPermission(context)) {
                isCameraClicked = true
                bottomSheetDialog.dismiss()
                camera = Camera.Builder()
                        .resetToCorrectOrientation(true)
                        .setTakePhotoRequestCode(1)
                        .setDirectory("pics")
                        .setName("ali_" + System.currentTimeMillis())
                        .setImageFormat(Camera.IMAGE_JPEG)
                        .setCompression(75)
                        .setImageHeight(1000)
                        .build(this)
                try {
                    camera.takePicture()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        llGallery.setOnClickListener {
            if (Utils.checkPermission(context)) {
                isCameraClicked = false
                bottomSheetDialog.dismiss()
                val pickImg = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
                changeImage.launch(pickImg)
//                var intent = Intent()
//                intent.type = "image/*"
//                intent.action = Intent.ACTION_GET_CONTENT
//                startActivityForResult(Intent.createChooser(intent, "Select Picture"), Constant.REQUEST_CODE_SELECT_FROM_GALLERY)
            }
        }
        bottomSheetDialog.show()
    }
    private val changeImage =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == Activity.RESULT_OK) {
                val data = it.data
                imageUri = data?.data!!
                val selectedImagePath = UriHelper.getPath(this, imageUri)
                fileUri = File(selectedImagePath!!)
                imagePath = Utils.getFilePath(context, imageUri).toString();
                Glide.with(context).load(imagePath).into(ivTakePhoto)
                ivPhotoIndicator.visibility = View.VISIBLE
                selectedPosition = -1;
                colorAdapter.notifyDataSetChanged()
                type = "1"
//                selectedImage.setImageURI(imgUri)
            }
        }
    private lateinit var imageUri: Uri
    var imagePath: String = ""
    lateinit var ivTakePhoto: ImageView
    lateinit var ivPhotoIndicator: ImageView
    internal var fileUri: File? = null
    private var isCameraClicked = false

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constant.REQUEST_CODE_SELECT_FROM_GALLERY &&
                resultCode == RESULT_OK && data != null && data.data != null) run {
//            imageUri = data.data!!
//            val selectedImagePath = UriHelper.getPath(this, imageUri)
//            fileUri = File(selectedImagePath!!)
//            imagePath = Utils.getFilePath(context, imageUri).toString();
//            Glide.with(context).load(imagePath).into(ivTakePhoto)
//            ivPhotoIndicator.visibility = View.VISIBLE
//            selectedPosition = -1;
//            colorAdapter.notifyDataSetChanged()
//            type = "1"
//            startCropActivity(imageUri)

        }
        else if (requestCode == Camera.REQUEST_TAKE_PHOTO && resultCode == RESULT_OK) run {
            fileUri = File( Camera.getFilePath())
            if (fileUri != null && fileUri!!.exists()) {

                imagePath = Camera.getFilePath()
                Glide.with(context).load(imagePath).into(ivTakePhoto)
                ivPhotoIndicator.visibility = View.VISIBLE
                selectedPosition = -1;
                colorAdapter.notifyDataSetChanged()
                startCropActivity(Uri.fromFile(fileUri))
            }
        }
//        else if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) run {
//            val result = CropImage.getActivityResult(data)
//            if (resultCode == Activity.RESULT_OK) {
//                val resultUri = result.uri
//                val selectedImagePath = UriHelper.getPath(this, resultUri)
//                fileUri = File(selectedImagePath!!)
//                if (isCameraClicked){
//                    imagePath = selectedImagePath
//                    Glide.with(context).load(selectedImagePath).into(ivTakePhoto)
//                    ivPhotoIndicator.visibility = View.VISIBLE
//                    selectedPosition = -1;
//                    colorAdapter.notifyDataSetChanged()
//                }else{
//                    imagePath = Utils.getFilePath(context, resultUri).toString();
//                    Glide.with(context).load(imagePath).into(ivTakePhoto)
//                    ivPhotoIndicator.visibility = View.VISIBLE
//                    selectedPosition = -1;
//                    colorAdapter.notifyDataSetChanged()
//                    type = "1"
//                }
//
//            } else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE) {
//                val error = result.error
//            }
//        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
    }


    fun startCropActivity(tmp_fileUri: Uri) {
//        CropImage.(tmp_fileUri)
//                .setGuidelines(CropImageView.Guidelines.OFF)
//                .setAllowRotation(true)
//                .setFixAspectRatio(false)
//                .start(this)
        Log.e("Start :: $tmp_fileUri", "")
    }

}
