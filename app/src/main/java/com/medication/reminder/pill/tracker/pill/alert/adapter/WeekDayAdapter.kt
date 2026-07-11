package com.medication.tracker.adapter

import android.content.Context
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.medication.tracker.R
import com.medication.tracker.model.WeekDayItem

class WeekDayAdapter(
    private val context: Context,
    private var items: List<WeekDayItem>,
    private val onDayClick: (WeekDayItem) -> Unit
) : RecyclerView.Adapter<WeekDayAdapter.DayVH>() {

    fun updateItems(newItems: List<WeekDayItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        DayVH(LayoutInflater.from(context).inflate(R.layout.cell_week_day, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: DayVH, position: Int) = holder.bind(items[position])

    inner class DayVH(view: View) : RecyclerView.ViewHolder(view) {
        private val tvLabel: TextView = view.findViewById(R.id.tvDayLabel)
        private val tvNumber: TextView = view.findViewById(R.id.tvDayNumber)
        // Ring views kept for legacy compatibility; they are gone in the XML layout.
        private val progressGreen: CircularProgressIndicator = view.findViewById(R.id.progressDayGreen)
        private val progressRed: CircularProgressIndicator = view.findViewById(R.id.progressDayRed)

        fun bind(item: WeekDayItem) {
            tvLabel.text = item.label
            tvNumber.text = item.number.toString()

            val white = ContextCompat.getColor(context, android.R.color.white)
            val black = ContextCompat.getColor(context, R.color.colorBlack)
            val gray  = ContextCompat.getColor(context, R.color.gray_6)

            if (item.isSelected) {
                // Selected: solid teal cell, white text, no progress overlay needed.
                itemView.background =
                    ContextCompat.getDrawable(context, R.drawable.bg_stitch_day_selected)
                tvNumber.background = null
                tvNumber.setTextColor(white)
                tvLabel.setTextColor(white)
            } else {
                // Unselected: grey cell + optional bottom-to-top teal fill based on adherence.
                itemView.background = buildProgressBackground(item)
                tvNumber.background = null
                tvNumber.setTextColor(black)
                tvLabel.setTextColor(gray)
            }

            // Update ring values (views are gone in XML, so these are no-ops visually).
            progressGreen.max = 100
            progressRed.max = 100
            progressGreen.progress = if (item.total > 0) item.taken * 100 / item.total else 0
            progressRed.progress =
                if (item.total > 0) (item.taken + item.missed) * 100 / item.total else 0

            itemView.setOnClickListener { onDayClick(item) }
        }

        /**
         * Returns the cell background for a non-selected day.
         * When doses have been taken, a semi-transparent teal ClipDrawable is layered
         * on top of the grey base and clipped from the bottom up proportional to
         * `taken / total`.  At 0 % the fill is invisible; at 100 % it fills the cell.
         */
        private fun buildProgressBackground(item: WeekDayItem): android.graphics.drawable.Drawable {
            val base = ContextCompat.getDrawable(context, R.drawable.bg_stitch_day_cell)!!
                .mutate()
            if (item.total <= 0 || item.taken <= 0) return base

            val fill = ContextCompat.getDrawable(context, R.drawable.bg_day_progress_fill)!!
                .mutate()
            // ClipDrawable with BOTTOM gravity grows the fill from the bottom upward.
            // level range is 0 (nothing visible) – 10 000 (fully visible).
            val clip = ClipDrawable(fill, Gravity.BOTTOM, ClipDrawable.VERTICAL)
            clip.level = item.taken * 10_000 / item.total

            return LayerDrawable(arrayOf(base, clip))
        }
    }
}
