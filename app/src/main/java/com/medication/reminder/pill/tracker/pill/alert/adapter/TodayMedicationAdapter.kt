package com.medication.tracker.adapter

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.medication.tracker.R
import com.medication.tracker.activity.AddPillActivity
import com.medication.tracker.classes.Constant
import com.medication.tracker.model.TimeSlot
import com.medication.tracker.model.TodayListItem
import com.medication.tracker.model.TodayMedicationItem
import com.medication.tracker.utils.MedicationIconUtils
import java.io.Serializable

/**
 * RecyclerView adapter for the Today screen dose list.
 *
 * Renders a flat list of [TodayListItem] entries that represent section headers,
 * individual medication rows, and empty-section placeholders. Items are grouped
 * into Morning / Afternoon / Evening sections by [com.medication.tracker.fragment.TodayFragment].
 *
 * **State machine** (per [TodayListItem.MedicationRow]):
 * - `item.isLoggable == false` → status pill shows "Upcoming"; click is ignored.
 * - `item.isLoggable == true && not taken` → pill shows "Log now"; click writes
 *   `true` to `"today_doses"` SharedPreferences and refreshes the section header count.
 * - `item.isLoggable == true && taken` → pill shows "Taken"; click writes `false`
 *   (un-log) and refreshes the section header count.
 *
 * **Section count pill** — display-only; shows `"taken / total"` for the section.
 * It carries no click listener and does not change any dose state itself.
 *
 * @param context Android context used for resource access and SharedPreferences.
 * @param items Flat list of [TodayListItem] entries produced by the fragment.
 * @param onProgressChanged Callback invoked after any dose-state change so the
 *        fragment can update the weekly progress rings and summary strip.
 */
class TodayMedicationAdapter(
    private val context: Context,
    private val items: List<TodayListItem>,
    private val onProgressChanged: () -> Unit = {}
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val prefs = context.getSharedPreferences("today_doses", Context.MODE_PRIVATE)

    companion object {
        private const val TYPE_SECTION = 0
        private const val TYPE_MED = 1
        private const val TYPE_EMPTY = 2
    }

    override fun getItemViewType(position: Int) = when (items[position]) {
        is TodayListItem.SectionHeader -> TYPE_SECTION
        is TodayListItem.MedicationRow -> TYPE_MED
        is TodayListItem.NoMedsPlaceholder -> TYPE_EMPTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(context)
        return when (viewType) {
            TYPE_SECTION -> SectionVH(inf.inflate(R.layout.cell_today_section, parent, false))
            TYPE_EMPTY -> EmptyVH(inf.inflate(R.layout.cell_today_no_meds, parent, false))
            else -> MedVH(inf.inflate(R.layout.cell_today_medication, parent, false))
        }
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = items[position]) {
            is TodayListItem.SectionHeader -> (holder as SectionVH).bind(row)
            is TodayListItem.MedicationRow -> (holder as MedVH).bind(
                row.item, row.slot, row.isFirstInSection, row.isLastInSection
            )
            is TodayListItem.NoMedsPlaceholder -> (holder as EmptyVH).bind(row.slot)
        }
    }

    // Times are stored as "HH/mm AM" or "HH/mm PM" (24-hour HH with redundant AM/PM suffix)
    private fun parseTimeParts(timeLabel: String): Pair<Int, Int>? {
        return try {
            val clean = timeLabel.replace("AM", "").replace("PM", "").trim()
            val parts = clean.split("/")
            if (parts.size == 2) Pair(parts[0].trim().toInt(), parts[1].trim().toInt()) else null
        } catch (_: Exception) { null }
    }

    private fun formatDisplayTime(timeLabel: String): String {
        val (hour, minute) = parseTimeParts(timeLabel) ?: return timeLabel
        val ampm = if (hour < 12) "AM" else "PM"
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "$hour12:${minute.toString().padStart(2, '0')} $ampm"
    }

    private data class SectionColors(val iconRes: Int, val accentRes: Int, val bgRes: Int)

    // Connecting line color per section: starts from the calm `_50` accent and is dimmed
    // further at runtime so the local rhythm reads as soft and decorative, not technical.
    private fun lineColorFor(slot: TimeSlot): Int {
        val base = ContextCompat.getColor(
            context,
            when (slot) {
                TimeSlot.MORNING -> R.color.morning_50
                TimeSlot.AFTERNOON -> R.color.afternoon_50
                TimeSlot.EVENING -> R.color.evening_50
            }
        )
        return ColorUtils.setAlphaComponent(base, 72)
    }

    // Renders the dot's logged/unlogged state in the section's own accent: an unlogged dot is a
    // hollow ring (white core, section-colored stroke), a logged one is solid-filled — the
    // fill/stroke must be set directly (not via tint) so the white core stays white, not tinted.
    private fun applyNodeState(node: View, taken: Boolean, slot: TimeSlot) {
        val accentColor = ContextCompat.getColor(context, MedicationIconUtils.tintColorFor(slot))
        val strokeWidthPx = context.resources.getDimensionPixelSize(R.dimen.timeline_line_width)
        val drawable = ContextCompat.getDrawable(
            context,
            if (taken) R.drawable.bg_timeline_node_filled else R.drawable.bg_timeline_node_outline
        )!!.mutate() as GradientDrawable
        if (taken) {
            drawable.setColor(accentColor)
            drawable.setStroke(0, Color.TRANSPARENT)
        } else {
            drawable.setColor(ContextCompat.getColor(context, R.color.surface))
            drawable.setStroke(strokeWidthPx, accentColor)
        }
        node.background = drawable
        node.backgroundTintList = null
    }

    inner class SectionVH(view: View) : RecyclerView.ViewHolder(view) {
        private val circle: FrameLayout = view.findViewById(R.id.ivSectionCircle)
        private val icon: ImageView = view.findViewById(R.id.ivSectionIcon)
        private val title: TextView = view.findViewById(R.id.tvSectionTitle)
        private val subtitle: TextView = view.findViewById(R.id.tvSectionSubtitle)
        private val countPill: TextView = view.findViewById(R.id.tvLogAll)

        fun bind(section: TodayListItem.SectionHeader) {
            title.text = section.slot.displayName
            subtitle.text = section.subtitle
            subtitle.visibility = if (section.subtitle.isEmpty()) View.GONE else View.VISIBLE
            countPill.visibility = if (section.items.isEmpty()) View.INVISIBLE else View.VISIBLE

            val (iconRes, accentRes, bgRes) = when (section.slot) {
                TimeSlot.MORNING -> SectionColors(R.drawable.ic_sun, R.color.section_morning, R.color.morning_bg)
                // afternoon_bg is a mint tone close to the screen's own mint backdrop, so the
                // tile itself disappeared into the page. surface_2 (near-white) gives the tile
                // its own shape against the background, while primary_700 keeps the icon a
                // deeper, more legible teal — both stay inside the soft mint family.
                TimeSlot.AFTERNOON -> SectionColors(R.drawable.ic_sun_high, R.color.primary_700, R.color.surface_2)
                TimeSlot.EVENING -> SectionColors(R.drawable.ic_moon, R.color.section_evening, R.color.evening_bg)
            }
            icon.setImageResource(iconRes)
            icon.imageTintList = ContextCompat.getColorStateList(context, accentRes)
            circle.backgroundTintList = ContextCompat.getColorStateList(context, bgRes)

            // Count pill is display-only: shows taken/total for this section, no click action.
            val taken = section.items.count { prefs.getBoolean(it.preferenceKey, false) }
            countPill.text = context.getString(R.string.today_section_count_format, taken, section.items.size)
            countPill.backgroundTintList = ContextCompat.getColorStateList(context, bgRes)
            countPill.setTextColor(ContextCompat.getColor(context, accentRes))
            countPill.setOnClickListener(null)
            countPill.isClickable = false
        }
    }

    inner class EmptyVH(view: View) : RecyclerView.ViewHolder(view) {
        private val node: View = view.findViewById(R.id.nodeEmptyTimeline)

        fun bind(slot: TimeSlot) {
            applyNodeState(node, taken = false, slot = slot)
        }
    }

    inner class MedVH(view: View) : RecyclerView.ViewHolder(view) {
        private val root: LinearLayout = view.findViewById(R.id.todayItemRoot)
        private val lineTop: View = view.findViewById(R.id.lineMedTop)
        private val lineBottom: View = view.findViewById(R.id.lineMedBottom)
        private val node: View = view.findViewById(R.id.ivMedNode)
        private val photo: ImageView = view.findViewById(R.id.ivMedPhoto)
        private val checkBadge: ImageView = view.findViewById(R.id.ivCheckBadge)
        private val name: TextView = view.findViewById(R.id.tvMedicineName)
        private val details: TextView = view.findViewById(R.id.tvMedDetails)
        private val time: TextView = view.findViewById(R.id.tvMedTime)
        private val statusColumn: View = view.findViewById(R.id.rightStatusColumn)
        private val statusPill: TextView = view.findViewById(R.id.tvStatusPill)

        fun bind(item: TodayMedicationItem, slot: TimeSlot, isFirst: Boolean, isLast: Boolean) {
            name.text = item.medicine.mName
            val dosage = item.medicine.mDosage.ifBlank { context.getString(R.string.today_default_dose) }
            details.text = dosage
            time.text = formatDisplayTime(item.timeLabel)

            // Local timeline only ever spans between this section's own nodes: a single-item
            // section shows just a dot, while multi-item sections connect consecutive nodes —
            // the line never extends above the first or below the last node of its section.
            val lineColor = ColorStateList.valueOf(lineColorFor(slot))
            lineTop.backgroundTintList = lineColor
            lineBottom.backgroundTintList = lineColor
            lineTop.visibility = if (isFirst) View.INVISIBLE else View.VISIBLE
            lineBottom.visibility = if (isLast) View.INVISIBLE else View.VISIBLE

            refreshState(item, slot)

            root.setOnClickListener {
                val intent = Intent(context, AddPillActivity::class.java)
                intent.putExtra(Constant.IS_ADD_UPDATE, "2")
                intent.putExtra(Constant.ARRAY_OF_MEDICINE, item.medicine as Serializable)
                context.startActivity(intent)
            }

            statusColumn.setOnClickListener {
                if (!item.isLoggable) return@setOnClickListener
                val next = !prefs.getBoolean(item.preferenceKey, false)
                prefs.edit { putBoolean(item.preferenceKey, next) }
                refreshState(item, slot)
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val sectionPos = (0 until pos).lastOrNull { items[it] is TodayListItem.SectionHeader }
                    if (sectionPos != null) notifyItemChanged(sectionPos)
                }
                onProgressChanged()
            }

            loadPhoto(item, slot)
        }

        private fun refreshState(item: TodayMedicationItem, slot: TimeSlot) {
            val taken = prefs.getBoolean(item.preferenceKey, false)
            checkBadge.visibility = if (taken) View.VISIBLE else View.GONE
            applyNodeState(node, taken = taken, slot = slot)
            when {
                !item.isLoggable -> applyFilledPill(R.string.today_status_upcoming, R.color.evening_bg, R.color.evening)
                taken -> applyFilledPill(R.string.today_status_taken, R.color.tint, R.color.primary_700)
                else -> applyOutlinePill(R.string.today_status_log_now, R.color.primary)
            }
        }

        private fun applyFilledPill(textRes: Int, bgColorRes: Int, textColorRes: Int) {
            statusPill.text = context.getString(textRes)
            statusPill.setBackgroundResource(R.drawable.bg_status_pill_filled)
            statusPill.backgroundTintList = ContextCompat.getColorStateList(context, bgColorRes)
            statusPill.setTextColor(ContextCompat.getColor(context, textColorRes))
        }

        private fun applyOutlinePill(textRes: Int, textColorRes: Int) {
            statusPill.text = context.getString(textRes)
            statusPill.setBackgroundResource(R.drawable.bg_status_pill_outline)
            statusPill.backgroundTintList = null
            statusPill.setTextColor(ContextCompat.getColor(context, textColorRes))
        }

        private fun loadPhoto(item: TodayMedicationItem, slot: TimeSlot) {
            val type = item.medicine.mColorPhotoType
            val value = item.medicine.mColorPhoto
            when {
                type.contains("photo", ignoreCase = true) && value.isNotBlank() -> {
                    photo.imageTintList = null
                    photo.setBackgroundResource(R.drawable.bg_tile_teal)
                    Glide.with(context).load(value).centerCrop()
                        .placeholder(R.drawable.ic_no_item).into(photo)
                }
                type.contains("color", ignoreCase = true) && value.isNotBlank() && value != "None" -> {
                    val idx = value.toIntOrNull() ?: 0
                    val colors = context.resources.getIntArray(R.array.colorArray)
                    val color = if (idx in colors.indices) colors[idx] else colors[0]
                    photo.imageTintList = null
                    photo.setImageDrawable(null)
                    photo.setBackgroundColor(color)
                }
                else -> {
                    val name = item.medicine.mName
                    val dosage = item.medicine.mDosage
                    photo.setBackgroundResource(MedicationIconUtils.tileBackgroundFor(slot))
                    photo.imageTintList = ContextCompat.getColorStateList(
                        context, MedicationIconUtils.tintColorFor(slot)
                    )
                    Glide.with(context).load(MedicationIconUtils.iconFor(name, dosage)).centerInside().into(photo)
                }
            }
        }
    }
}
