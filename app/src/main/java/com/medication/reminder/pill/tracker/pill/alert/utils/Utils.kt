package com.medication.tracker.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.preference.PreferenceManager
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.medication.tracker.BuildConfig
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.interfaces.CallbackListener
import com.medication.tracker.interfaces.ConfirmDialogCallBack
import java.io.*
import java.net.URISyntaxException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class Utils {

    companion object {


        fun openInternetDialog(
            context: Context,
            callbackListener: CallbackListener,
            isSplash: Boolean?
        ) {
            if (!isNetworkConnected(context)) {
                val builder = android.app.AlertDialog.Builder(context)
                builder.setTitle("No internet Connection")
                builder.setCancelable(false)
                builder.setMessage("Please turn on internet connection to continue")
                builder.setNegativeButton(
                    "Retry"
                ) { dialog, which ->
                    if (!isSplash!!) {
                        openInternetDialog(context, callbackListener, false)
                    }
                    dialog.dismiss()
                    callbackListener.onRetry()
                }
                builder.setPositiveButton(
                    "Close"
                ) { dialog, which ->
                    dialog.dismiss()
                    val homeIntent = Intent(Intent.ACTION_MAIN)
                    homeIntent.addCategory(Intent.CATEGORY_HOME)
                    homeIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    context.startActivity(homeIntent)
                    (context as Activity).finishAffinity()
                }
                val alertDialog = builder.create()
                alertDialog.show()
            }
        }


        fun isNetworkConnected(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            return cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
        }



        fun setPref(context: Context, key: String, value: String) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit().putString(key, value)
            editor.apply()
        }

        fun getPref(context: Context, key: String, value: String): String? {
            return PreferenceManager.getDefaultSharedPreferences(context).getString(key, value)
        }

        fun setPref(context: Context, key: String, value: Boolean) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean(key, value)
            editor.apply()
        }

        fun getPref(context: Context, key: String, value: Boolean): Boolean {
            return PreferenceManager.getDefaultSharedPreferences(context).getBoolean(key, value)
        }

        private var REQUEST_WRITE_STORAGE_REQUEST_CODE = 111

        fun checkPermission(context: Context): Boolean {

            return if (hasReadPermissions(context)) {
                true
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ActivityCompat.requestPermissions(context as Activity,
                            arrayOf(Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED), REQUEST_WRITE_STORAGE_REQUEST_CODE)
                    }else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        ActivityCompat.requestPermissions(context as Activity,
                            arrayOf(Manifest.permission.READ_MEDIA_IMAGES), REQUEST_WRITE_STORAGE_REQUEST_CODE)
                    }else {
                        ActivityCompat.requestPermissions(context as Activity,
                            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE), REQUEST_WRITE_STORAGE_REQUEST_CODE)
                    }
                }else {
                    ActivityCompat.requestPermissions(context as Activity,
                        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE), REQUEST_WRITE_STORAGE_REQUEST_CODE)
                } // your request code
                false
            }
        }

        private fun hasReadPermissions(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
            } else {
                return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

            }
        }

        private fun hasWritePermissions(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }

        fun checkCameraPermission(context: Context): Boolean {
            if (context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                return true
            } else {
                ActivityCompat.requestPermissions(context as Activity, arrayOf(Manifest.permission.CAMERA), 1)

                return false
            }
        }

        @SuppressLint("NewApi")
        @Throws(URISyntaxException::class)
        fun getFilePath(context: Context, uri: Uri): String? {
            var uri = uri
            var selection: String? = null
            var selectionArgs: Array<String>? = null
            // Uri is different in versions after KITKAT (Android 4.4), we need to
            if (Build.VERSION.SDK_INT >= 19 && DocumentsContract.isDocumentUri(context.applicationContext, uri)) {
                if (isExternalStorageDocument(uri)) {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    return Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                } else if (isDownloadsDocument(uri)) {
                    val id = DocumentsContract.getDocumentId(uri)
                    uri = ContentUris.withAppendedId(
                            Uri.parse("content://downloads/public_downloads"), java.lang.Long.valueOf(id))
                } else if (isMediaDocument(uri)) {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    val type = split[0]
                    if ("image" == type) {
                        uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    } else if ("video" == type) {
                        uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    } else if ("audio" == type) {
                        uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    }
                    selection = "_id=?"
                    selectionArgs = arrayOf(split[1])
                }
            }
            if ("content".equals(uri.scheme!!, ignoreCase = true)) {
                val projection = arrayOf(MediaStore.Images.Media.DATA)
                var cursor: Cursor? = null
                try {
                    cursor = context.contentResolver
                            .query(uri, projection, selection, selectionArgs, null)
                    val column_index = cursor!!.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                    if (cursor.moveToFirst()) {
                        return cursor.getString(column_index)
                    }
                } catch (e: Exception) {
                }

            } else if ("file".equals(uri.scheme!!, ignoreCase = true)) {
                return uri.path
            }
            return null
        }

        private fun isExternalStorageDocument(uri: Uri): Boolean {
            return "com.android.externalstorage.documents" == uri.authority
        }

        private fun isDownloadsDocument(uri: Uri): Boolean {
            return "com.android.providers.downloads.documents" == uri.authority
        }

        private fun isMediaDocument(uri: Uri): Boolean {
            return "com.android.providers.media.documents" == uri.authority
        }


        fun createImageFile(context: Context, dirName: String, fileName: String, fileType: String): File? {
            try {
                val file = createDir(context, dirName)
                val image = File(file.absoluteFile.toString() + File.separator + fileName + fileType)
                if (!image.parentFile.exists()) {
                    image.parentFile.mkdirs()
                }
                image.createNewFile()
                return image
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }

        }

        private fun createDir(context: Context, dirName: String): File {
            val file = File(context.filesDir.toString() + File.separator + dirName)
            if (!file.exists()) {
                file.mkdir()
            }
            return file
        }

        fun decodeFile(file: File, requiredHeight: Int): Bitmap? {
            try {
                // Decode image size
                val o = BitmapFactory.Options()
                o.inJustDecodeBounds = true
                BitmapFactory.decodeStream(FileInputStream(file), null, o)

                // Find the correct scale value. It should be the power of 2.
                var scale = 1
                while (o.outWidth / scale / 2 >= requiredHeight && o.outHeight / scale / 2 >= requiredHeight) {
                    scale *= 2
                }
                // Decode with inSampleSize
                val o2 = BitmapFactory.Options()
                o2.inSampleSize = scale
                return BitmapFactory.decodeStream(FileInputStream(file), null, o2)
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
                return null
            }

        }

        fun saveBitmap(bitmap: Bitmap, filePath: String, imageType: String, compression: Int) {

            var out: FileOutputStream? = null
            try {
                out = FileOutputStream(filePath)
                // PNG is a loss less format, the compression factor (100) is ignored
                when (imageType) {
                    "png", "PNG", ".png" -> bitmap.compress(Bitmap.CompressFormat.PNG, compression, out)
                    "jpg", "JPG", ".jpg", "jpeg", "JPEG", ".jpeg" -> bitmap.compress(Bitmap.CompressFormat.JPEG, compression, out)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try {
                    out?.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }

            }
        }

        fun getImageRotation(imagePath: String): Int {
            try {
                val imageFile = File(imagePath)
                if (imageFile.exists()) {
                    val exif = ExifInterface(imageFile.path)
                    val rotation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                    return exifToDegrees(rotation)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return 0
        }

        private fun exifToDegrees(exifOrientation: Int): Int {
            if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_90) {
                return 90
            } else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_180) {
                return 180
            } else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_270) {
                return 270
            }
            return 0
        }

        fun rotateBitmap(src: Bitmap, rotation: Int): Bitmap {
            val matrix = Matrix()
            if (rotation != 0) {
                matrix.preRotate(rotation.toFloat())
                return Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
            }
            return src
        }

        fun setListViewHeightBasedOnChildren(listView: ListView) {
            val listAdapter = listView.adapter ?: return
            val desiredWidth = MeasureSpec.makeMeasureSpec(listView.width, MeasureSpec.UNSPECIFIED)
            var totalHeight = 0
            var view: View? = null
            for (i in 0 until listAdapter.count) {
                view = listAdapter.getView(i, view, listView)
                if (i == 0)
                    view!!.layoutParams = ViewGroup.LayoutParams(desiredWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

                view!!.measure(desiredWidth, MeasureSpec.UNSPECIFIED)
                totalHeight += view.measuredHeight
            }
            val params = listView.layoutParams
            params.height = totalHeight + listView.dividerHeight * (listAdapter.count - 1)
            listView.layoutParams = params
        }

        fun get12HourFormatTime(fullTime: String): String {
            val displayFormat = SimpleDateFormat(Constant.CapTimeFullFormat, Locale.getDefault())
            val parseFormat = SimpleDateFormat(Constant.CapTimeShortFormat, Locale.getDefault())
            var date = Date()
            try {
                date = displayFormat.parse(fullTime)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return parseFormat.format(date)
        }




        fun confirmationDialog(
                content: Context,
                confirmCallBack: ConfirmDialogCallBack,
                strTitle: String,
                strMsg: String
        ): Boolean {

            val builder1 = AlertDialog.Builder(content)
            builder1.setTitle(strTitle)
            builder1.setMessage(strMsg)
            builder1.setCancelable(true)

            builder1.setPositiveButton(content.getString(R.string.yes)) { dialog, _ ->
                dialog.cancel()
                confirmCallBack.Okay()
            }

            builder1.setNegativeButton(content.getString(R.string.no)) { dialog, _ ->
                dialog.cancel()
                confirmCallBack.cancel()
            }

            val alert11 = builder1.create()
            alert11.show()

            return false
        }

        fun getSystemCurrentLanguage(context: Context): String {
            /*return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                LocaleList.getDefault()[0].displayLanguage
            } else {
                Locale.getDefault().displayLanguage
            }*/
            val lng = Resources.getSystem().configuration.locale.language
            val loc = Locale(lng)
            if (BuildConfig.DEBUG) {
                Log.d("TAG", "getSystemCurrentLanguage: " + loc.getDisplayLanguage(loc) + " " + Resources.getSystem().configuration.locale.language)
            }
            return Resources.getSystem().configuration.locale.language
        }

        fun getAllCodeWithName(context: Context):ArrayList<LanguageWithCode>{
            val data  = ArrayList<LanguageWithCode>()
            data.add(LanguageWithCode("en",context.resources.getString(R.string.english)))
            data.add(LanguageWithCode("hi",context.resources.getString(R.string.hindi)))
            data.add(LanguageWithCode("fr",context.resources.getString(R.string.french)))
            data.add(LanguageWithCode("ar",context.resources.getString(R.string.arabic)))
            data.add(LanguageWithCode("de",context.resources.getString(R.string.german)))
            data.add(LanguageWithCode("pt",context.resources.getString(R.string.portuguese)))
            data.add(LanguageWithCode("ru",context.resources.getString(R.string.russian)))
            data.add(LanguageWithCode("vi",context.resources.getString(R.string.vietnamese)))
            data.add(LanguageWithCode("ur",context.resources.getString(R.string.urdu)))
            data.add(LanguageWithCode("zh",context.resources.getString(R.string.chinese)))
            data.add(LanguageWithCode("zh-rTW",context.resources.getString(R.string.chinese_traditional)))
            data.add(LanguageWithCode("es",context.resources.getString(R.string.spanish)))
            data.add(LanguageWithCode("ja",context.resources.getString(R.string.japanese)))
            data.add(LanguageWithCode("in",context.resources.getString(R.string.indonesian)))
            data.add(LanguageWithCode("it",context.resources.getString(R.string.italian)))
            data.add(LanguageWithCode("ko",context.resources.getString(R.string.korean)))
            data.add(LanguageWithCode("tr",context.resources.getString(R.string.turkish)))
            data.add(LanguageWithCode("jv",context.resources.getString(R.string.javanese)))
            data.add(LanguageWithCode("bn",context.resources.getString(R.string.bengali)))
            data.add(LanguageWithCode("pa",context.resources.getString(R.string.punjabi)))
            data.add(LanguageWithCode("ta",context.resources.getString(R.string.tamil)))
            data.add(LanguageWithCode("te",context.resources.getString(R.string.telugu)))
            return data
        }

        class LanguageWithCode(var code:String,var languageName:String)

    }



}
