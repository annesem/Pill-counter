package com.medication.tracker.adapter

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import com.bumptech.glide.Glide
import com.medication.tracker.R
import com.medication.tracker.activity.AddPillActivity
import com.medication.tracker.classes.Constant
import com.medication.tracker.model.ModelMedicine
import com.medication.tracker.utils.MedicationIconUtils
import com.medication.tracker.utils.MedicineStatus
import com.medication.tracker.utils.MedicineStatusUtils
import com.medication.tracker.utils.TimeSlotUtils
import java.io.Serializable
import java.util.*

class PillListAdapter(var context: Context, var arrOfPillList: ArrayList<ModelMedicine>) :
    RecyclerView.Adapter<PillListAdapter.CustomViewHolder>() {

    override fun onCreateViewHolder(view: ViewGroup, position: Int): CustomViewHolder {
        val viewPillAdapter = LayoutInflater.from(context)
            .inflate(R.layout.cell_of_pill_adapter, null)
        return CustomViewHolder(viewPillAdapter)
    }

    override fun getItemCount(): Int = arrOfPillList.size

    // TYPE 1 = Photo from gallery  |  TYPE 2 / "" = vector icon  |  TYPE 3 = color swatch
    override fun onBindViewHolder(holder: CustomViewHolder, position: Int) {
        val item = arrOfPillList[position]
        holder.tvCellMedicineName.text = item.mName

        val status = MedicineStatusUtils.effectiveStatus(item)
        val statusWord = when (status) {
            MedicineStatus.ACTIVE -> "Active"
            MedicineStatus.PAUSED -> "Paused"
            MedicineStatus.COMPLETED -> "Completed"
        }
        val statusColor = ContextCompat.getColor(context, MedicineStatusUtils.colorResFor(status))
        val full = "${item.mDosage} · $statusWord"
        val span = SpannableString(full)
        val start = full.lastIndexOf(statusWord)
        span.setSpan(ForegroundColorSpan(statusColor), start, full.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        holder.tvCellDosage.text = span

        when (item.mColorPhotoType) {
            "1" -> {
                holder.civDosagePhotoColor.imageTintList = null
                holder.civDosagePhotoColor.setBackgroundColor(0)
                holder.rltCircle.setBackgroundResource(R.drawable.bg_tile_teal)
                Glide.with(context).load(item.mColorPhoto).into(holder.civDosagePhotoColor)
            }
            "3" -> {
                holder.civDosagePhotoColor.imageTintList = null
                holder.civDosagePhotoColor.setImageDrawable(null)
                val colorArray: IntArray = context.resources.getIntArray(R.array.colorArray)
                holder.civDosagePhotoColor.setBackgroundColor(
                    colorArray[item.mColorPhoto.toInt()]
                )
                holder.rltCircle.setBackgroundResource(R.drawable.bg_tile_teal)
            }
            else -> {
                val slot = TimeSlotUtils.classifyPrimary(item.mTime)
                holder.civDosagePhotoColor.setBackgroundColor(0)
                holder.rltCircle.setBackgroundResource(MedicationIconUtils.tileBackgroundFor(slot))
                holder.civDosagePhotoColor.setImageResource(
                    MedicationIconUtils.iconFor(item.mName, item.mDosage)
                )
                holder.civDosagePhotoColor.imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, MedicationIconUtils.tintColorFor(slot))
                )
            }
        }

        holder.rltCellPillMain.tag = position
    }

    inner class CustomViewHolder(view: View) :
        RecyclerView.ViewHolder(view), View.OnClickListener {

        val civDosagePhotoColor: ImageView = view.findViewById(R.id.civDosagePhotoColor)
        val tvCellMedicineName: TextView = view.findViewById(R.id.tvCellMedicineName)
        val tvCellDosage: TextView = view.findViewById(R.id.tvCellDosage)
        val rltCellPillMain: LinearLayout = view.findViewById(R.id.rltCellPillMain)
        val rltCircle: RelativeLayout = view.findViewById(R.id.rltCircle)

        init {
            rltCellPillMain.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            if (view.id == R.id.rltCellPillMain) {
                val position = view.tag as Int
                val intent = Intent(context, AddPillActivity::class.java)
                intent.putExtra(Constant.IS_ADD_UPDATE, "2")
                intent.putExtra(Constant.ARRAY_OF_MEDICINE, arrOfPillList[position] as Serializable)
                context.startActivity(intent)
            }
        }
    }
}
