package com.medication.tracker.fragment

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.medication.tracker.R
import com.medication.tracker.adapter.TodayMedicationAdapter
import com.medication.tracker.databases.DataBaseHelper
import com.medication.tracker.databinding.FragmentTodayBinding
import com.medication.tracker.model.ModelMedicine
import com.medication.tracker.model.TimeSlot
import com.medication.tracker.model.TodayListItem
import com.medication.tracker.model.TodayMedicationItem
import com.medication.tracker.model.WeekDayItem
import com.medication.tracker.view.SwipeLinearLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Daily schedule screen for the selected date.
 *
 * Dose state is read from the `"today_doses"` SharedPreferences file so checkbox
 * changes can refresh immediately without a database write.
 */
class TodayFragment : Fragment() {

    private companion object { const val TAG = "TodayFragment" }

    private var _binding: FragmentTodayBinding? = null
    private val binding get() = _binding!!

    private val today = Calendar.getInstance().midnight()
    private val selectedDate = today.clone() as Calendar

    // The Monday of the currently displayed week
    private val weekStart = today.clone() as Calendar

    private var isAnimating = false

    // References to per-day progress indicators for live ring updates
    private val dayGreenProgress = arrayOfNulls<CircularProgressIndicator>(7)
    private val dayRedProgress = arrayOfNulls<CircularProgressIndicator>(7)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodayBinding.inflate(inflater, container, false)
        weekStart.moveTo(Calendar.MONDAY, back = true)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.weekRow.onSwipeLeft  = { navigateWeek(+1) }
        binding.weekRow.onSwipeRight = { navigateWeek(-1) }
        binding.btnToday.setOnClickListener { jumpToToday() }
        applyHeaderInsets()
    }

    private fun applyHeaderInsets() {
        // Reason: shrink the scroll viewport itself below the status bar via
        // topMargin (not padding+clip) so the parent clips it at its real
        // bounds — content can never be drawn there, with no mid-scroll
        // clipping artifacts on elevated cards. Background stays seamless
        // since the transparent root still shows through above this line.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            (binding.todayScroll.layoutParams as ViewGroup.MarginLayoutParams).apply {
                topMargin = statusTop
                binding.todayScroll.layoutParams = this
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun navigateWeek(direction: Int) {
        if (isAnimating) return
        isAnimating = true
        val rowWidth = binding.weekRow.width.takeIf { it > 0 }?.toFloat()
            ?: (300 * resources.displayMetrics.density)
        val slideOutX = rowWidth * (if (direction > 0) -1f else 1f)
        binding.weekRow.animate().translationX(slideOutX).setDuration(180).withEndAction {
            val dow = (selectedDate.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
            weekStart.add(Calendar.WEEK_OF_YEAR, direction)
            selectedDate.timeInMillis = weekStart.timeInMillis
            selectedDate.add(Calendar.DAY_OF_YEAR, dow)
            refreshAll()
            binding.weekRow.translationX = -slideOutX
            binding.weekRow.animate().translationX(0f).setDuration(180)
                .withEndAction { isAnimating = false }.start()
        }.start()
    }

    private fun jumpToToday() {
        if (isAnimating) return
        isAnimating = true
        val todayWeekStart = (today.clone() as Calendar).also {
            it.moveTo(Calendar.MONDAY, back = true)
        }
        val direction = if (weekStart.before(todayWeekStart)) 1 else -1
        val rowWidth = binding.weekRow.width.takeIf { it > 0 }?.toFloat()
            ?: (300 * resources.displayMetrics.density)
        val slideOutX = rowWidth * (if (direction > 0) -1f else 1f)
        binding.weekRow.animate().translationX(slideOutX).setDuration(180).withEndAction {
            weekStart.timeInMillis = todayWeekStart.timeInMillis
            selectedDate.timeInMillis = today.timeInMillis
            refreshAll()
            binding.weekRow.translationX = -slideOutX
            binding.weekRow.animate().translationX(0f).setDuration(180)
                .withEndAction { isAnimating = false }.start()
        }.start()
    }

    override fun onResume() {
        super.onResume()
        refreshAll()
    }

    private fun refreshAll() {
        try {
            val allMeds = DataBaseHelper(requireContext()).getAllMedicineList()
            val prefs = requireContext().getSharedPreferences("today_doses", Context.MODE_PRIVATE)

            val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val weekRow = binding.weekRow
            weekRow.removeAllViews()

            for (i in 0..6) {
                val dayCal = (weekStart.clone() as Calendar).also { it.add(Calendar.DAY_OF_YEAR, i) }
                val items = buildItemsForDate(allMeds, dayCal.time)
                val total = items.size
                val taken = if (total > 0) items.count { prefs.getBoolean(it.preferenceKey, false) } else 0
                val missed = if (total > 0) computeMissed(items, dayCal, prefs) else 0

                val isSelected = dayCal.isSameDayAs(selectedDate)

                val item = WeekDayItem(
                    date = dayCal,
                    label = dayLabels[i],
                    number = dayCal.get(Calendar.DAY_OF_MONTH),
                    isSelected = isSelected,
                    taken = taken,
                    missed = missed,
                    total = total
                )

                val cellView = layoutInflater.inflate(R.layout.cell_week_day, weekRow, false)
                bindDayCell(cellView, item, i)
                weekRow.addView(cellView)
            }

            val selectedItems = buildItemsForDate(allMeds, selectedDate.time)
            updateSummaryStrip(selectedItems, prefs)
            val listItems = groupIntoSections(selectedItems)
            if (listItems.isEmpty()) {
                binding.rvToday.visibility = View.GONE
                binding.llEmpty.visibility = View.VISIBLE
            } else {
                binding.rvToday.layoutManager = LinearLayoutManager(requireContext())
                binding.rvToday.adapter = TodayMedicationAdapter(
                    requireContext(),
                    listItems
                ) {
                    onCheckboxToggled()
                }
                binding.rvToday.visibility = View.VISIBLE
                binding.llEmpty.visibility = View.GONE
            }

            updateTitle()
            updateMonthLabel()
            updateTodayChip()
        } catch (e: Exception) {
            Log.e(TAG, "refreshAll error", e)
        }
    }

    private fun onCheckboxToggled() {
        try {
            val allMeds = DataBaseHelper(requireContext()).getAllMedicineList()
            val prefs = requireContext().getSharedPreferences("today_doses", Context.MODE_PRIVATE)
            val selectedIndex = (0..6).firstOrNull { i ->
                val dayCal = (weekStart.clone() as Calendar).also { it.add(Calendar.DAY_OF_YEAR, i) }
                dayCal.isSameDayAs(selectedDate)
            } ?: return
            val items = buildItemsForDate(allMeds, selectedDate.time)
            val total = items.size
            val taken = if (total > 0) items.count { prefs.getBoolean(it.preferenceKey, false) } else 0
            val missed = if (total > 0) computeMissed(items, selectedDate, prefs) else 0
            dayGreenProgress[selectedIndex]?.progress = if (total > 0) taken * 100 / total else 0
            dayRedProgress[selectedIndex]?.progress = if (total > 0) (taken + missed) * 100 / total else 0
            updateSummaryStrip(items, prefs)
        } catch (e: Exception) {
            Log.e(TAG, "onCheckboxToggled error", e)
        }
    }

    private fun updateTitle() {
        val isSelectedToday = selectedDate.isSameDayAs(today)
        val titleFmt = SimpleDateFormat("EEEE", Locale.ENGLISH)
        val todaySubtitleFmt = SimpleDateFormat("EEEE, d MMM", Locale.ENGLISH)
        val dateSubtitleFmt = SimpleDateFormat("d MMM", Locale.ENGLISH)

        binding.tvTodayTitle.text = if (isSelectedToday) {
            "Today"
        } else {
            titleFmt.format(selectedDate.time)
        }
        binding.tvTodayDate.text = if (isSelectedToday) {
            todaySubtitleFmt.format(selectedDate.time)
        } else {
            dateSubtitleFmt.format(selectedDate.time)
        }
        binding.tvTodayDate.visibility = View.VISIBLE
    }

    private fun updateMonthLabel() {
        val fmt = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
        binding.tvWeekMonth.text = fmt.format(weekStart.time).uppercase(Locale.ENGLISH)
    }

    private fun updateTodayChip() {
        binding.btnToday.visibility = if (isCurrentWeek()) View.GONE else View.VISIBLE
    }

    private fun isCurrentWeek(): Boolean {
        val thisWeekStart = (today.clone() as Calendar).also { it.moveTo(Calendar.MONDAY, back = true) }
        return weekStart.isSameDayAs(thisWeekStart)
    }

    private fun bindDayCell(view: View, item: WeekDayItem, index: Int) {
        val tvLabel = view.findViewById<TextView>(R.id.tvDayLabel)
        val tvNumber = view.findViewById<TextView>(R.id.tvDayNumber)
        val progressGreen = view.findViewById<CircularProgressIndicator>(R.id.progressDayGreen)
        val progressRed = view.findViewById<CircularProgressIndicator>(R.id.progressDayRed)

        dayGreenProgress[index] = progressGreen
        dayRedProgress[index] = progressRed

        tvLabel.text = item.label
        tvNumber.text = item.number.toString()

        val white = ContextCompat.getColor(requireContext(), android.R.color.white)
        val black = ContextCompat.getColor(requireContext(), R.color.colorBlack)
        val gray = ContextCompat.getColor(requireContext(), R.color.gray_6)

        val density = view.resources.displayMetrics.density
        view.background = buildDayCellBackground(item)
        tvNumber.background = null
        if (item.isSelected) {
            view.elevation = 3f * density
            tvNumber.setTextColor(white)
            tvLabel.setTextColor(white)
        } else {
            view.elevation = 1f * density
            tvNumber.setTextColor(black)
            tvLabel.setTextColor(gray)
        }

        progressGreen.max = 100
        progressRed.max = 100
        progressGreen.progress = if (item.total > 0) item.taken * 100 / item.total else 0
        progressRed.progress = if (item.total > 0) (item.taken + item.missed) * 100 / item.total else 0

        val cellGap = (3 * density).toInt()
        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = cellGap
            marginEnd = cellGap
        }
        view.layoutParams = params

        view.setOnClickListener {
            selectedDate.timeInMillis = item.date.timeInMillis
            refreshAll()
        }
    }

    private fun buildDayCellBackground(item: WeekDayItem): android.graphics.drawable.Drawable {
        val baseRes = if (item.isSelected) R.drawable.bg_stitch_day_selected else R.drawable.bg_stitch_day_cell
        val base = ContextCompat.getDrawable(requireContext(), baseRes)!!.mutate()
        if (item.total <= 0 || item.taken <= 0) return base

        val fillRes = if (item.isSelected) {
            R.drawable.bg_day_progress_fill_selected
        } else {
            R.drawable.bg_day_progress_fill
        }
        val fill = ContextCompat.getDrawable(requireContext(), fillRes)!!.mutate()
        val clip = android.graphics.drawable.ClipDrawable(
            fill, android.view.Gravity.BOTTOM,
            android.graphics.drawable.ClipDrawable.VERTICAL
        )
        clip.level = item.taken * 10_000 / item.total
        return android.graphics.drawable.LayerDrawable(arrayOf(base, clip))
    }

    // Reason: lets the adapter classify each row as Taken / Log now / Upcoming
    // without duplicating day-comparison logic — past days are always "due",
    // future days are never due yet, and today compares against the clock.
    private fun referenceMinutesFor(dayCal: Calendar): Int = when {
        dayCal.isSameDayAs(today) -> {
            val now = Calendar.getInstance()
            now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        }
        dayCal.before(today) -> Int.MAX_VALUE
        else -> -1
    }

    private fun computeMissed(
        items: List<TodayMedicationItem>,
        dayCal: Calendar,
        prefs: SharedPreferences
    ): Int {
        val now = Calendar.getInstance()
        return items.count { item ->
            if (prefs.getBoolean(item.preferenceKey, false)) return@count false
            when {
                dayCal.before(today) -> true
                dayCal.isSameDayAs(today) -> {
                    val (hour, minute) = parseTimeHourMinute(item.timeLabel) ?: return@count false
                    val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
                    nowMinutes > hour * 60 + minute
                }
                else -> false
            }
        }
    }

    private fun groupIntoSections(items: List<TodayMedicationItem>): List<TodayListItem> {
        val buckets = linkedMapOf(
            TimeSlot.MORNING to mutableListOf<TodayMedicationItem>(),
            TimeSlot.AFTERNOON to mutableListOf(),
            TimeSlot.EVENING to mutableListOf()
        )
        items.forEach { buckets[toTimeSlot(it.timeLabel)]!!.add(it) }
        val result = mutableListOf<TodayListItem>()
        buckets.forEach { (slot, meds) ->
            val subtitle = if (meds.isNotEmpty()) formatSubtitle(meds.first().timeLabel) else ""
            result.add(TodayListItem.SectionHeader(slot, subtitle, meds))
            if (meds.isEmpty()) {
                result.add(TodayListItem.NoMedsPlaceholder(slot))
            } else {
                meds.forEachIndexed { index, med ->
                    result.add(
                        TodayListItem.MedicationRow(
                            item = med,
                            slot = slot,
                            isFirstInSection = index == 0,
                            isLastInSection = index == meds.lastIndex
                        )
                    )
                }
            }
        }
        return result
    }

    private fun parseTimeHourMinute(timeLabel: String): Pair<Int, Int>? {
        return try {
            val clean = timeLabel.replace("AM", "").replace("PM", "").trim()
            val parts = clean.split("/")
            if (parts.size == 2) Pair(parts[0].trim().toInt(), parts[1].trim().toInt()) else null
        } catch (_: Exception) { null }
    }

    private fun toTimeSlot(timeLabel: String): TimeSlot {
        val (hour, _) = parseTimeHourMinute(timeLabel) ?: return TimeSlot.MORNING
        return when {
            hour < 12 -> TimeSlot.MORNING
            hour < 18 -> TimeSlot.AFTERNOON
            else -> TimeSlot.EVENING
        }
    }

    private fun formatSubtitle(timeLabel: String): String {
        val (hour, minute) = parseTimeHourMinute(timeLabel) ?: return timeLabel
        val ampm = if (hour < 12) "AM" else "PM"
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "$hour12:${minute.toString().padStart(2, '0')} $ampm reminder"
    }

    private fun buildItemsForDate(medications: List<ModelMedicine>, date: Date): List<TodayMedicationItem> {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(date)
        val dayName = SimpleDateFormat("EEEE", Locale.ENGLISH).format(date).uppercase(Locale.ENGLISH)
        val dayNumber = mapOf(
            "MONDAY" to "1", "TUESDAY" to "2", "WEDNESDAY" to "3",
            "THURSDAY" to "4", "FRIDAY" to "5", "SATURDAY" to "6", "SUNDAY" to "7"
        )[dayName] ?: ""
        val dateCal = Calendar.getInstance().apply { time = date }
        dateCal.midnight()
        val refMinutes = referenceMinutesFor(dateCal)
        return medications
            .filter { it.mIsActive == "true" && isWithinDateRange(it.mStartDate, it.mEndDate, date) && isScheduledFor(it, dayNumber) }
            .flatMap { med ->
                med.mTime.split(",").mapNotNull { raw ->
                    val t = raw.replace("'", "").trim()
                    if (t.isBlank()) null else {
                        val scheduledMinutes = parseTimeHourMinute(t)?.let { (h, m) -> h * 60 + m }
                        val isLoggable = scheduledMinutes == null || scheduledMinutes <= refMinutes
                        TodayMedicationItem(med, t, "${med.mId}_${dateKey}_${t}", isLoggable)
                    }
                }
            }
            .sortedBy { parseSortTime(it.timeLabel) }
    }

    private fun isScheduledFor(medicine: ModelMedicine, dayNumber: String): Boolean {
        return when (medicine.mFrequencyType) {
            getString(R.string.str_everyday) -> true
            getString(R.string.str_specific_days) ->
                medicine.mDayOfWeek.split(",").map { it.replace("'", "").trim() }.contains(dayNumber)
            else -> false
        }
    }

    private fun isWithinDateRange(start: String, end: String, target: Date): Boolean {
        val fmt = SimpleDateFormat("dd MMM, yyyy", Locale.ENGLISH)
        val s = fmt.parse(start) ?: return false
        val e = fmt.parse(end) ?: return false
        val n = fmt.parse(fmt.format(target)) ?: target
        return !n.before(s) && !n.after(e)
    }

    private fun parseSortTime(timeLabel: String): Long {
        val (hour, minute) = parseTimeHourMinute(timeLabel) ?: return Long.MAX_VALUE
        return (hour * 60 + minute).toLong()
    }

    private fun updateSummaryStrip(items: List<TodayMedicationItem>, prefs: SharedPreferences) {
        val total = items.size
        val taken = items.count { prefs.getBoolean(it.preferenceKey, false) }
        binding.tvSummaryTaken.text = "$taken of $total taken"
        binding.vSummaryFill.post {
            val b = _binding ?: return@post
            val trackWidth = (b.vSummaryFill.parent as? ViewGroup)?.width ?: 0
            val newWidth = if (total > 0 && trackWidth > 0) trackWidth * taken / total else 0
            val lp = b.vSummaryFill.layoutParams
            if (lp.width != newWidth) {
                lp.width = newWidth
                b.vSummaryFill.layoutParams = lp
            }
        }
        binding.tvSummaryNextDose.text = nextDoseDisplay(items, prefs)
    }

    private fun nextDoseDisplay(items: List<TodayMedicationItem>, prefs: SharedPreferences): String {
        val refMinutes = referenceMinutesFor(selectedDate)
        if (refMinutes == Int.MAX_VALUE) return "—"
        val cutoff = if (refMinutes == -1) -1 else refMinutes
        return items
            .filter { !prefs.getBoolean(it.preferenceKey, false) }
            .mapNotNull { item ->
                val (h, m) = parseTimeHourMinute(item.timeLabel) ?: return@mapNotNull null
                val mins = h * 60 + m
                if (mins > cutoff) Pair(mins, formatDoseDisplayTime(h, m)) else null
            }
            .minByOrNull { it.first }
            ?.second
            ?: "—"
    }

    private fun formatDoseDisplayTime(hour: Int, minute: Int): String {
        val ampm = if (hour < 12) "AM" else "PM"
        val h12 = when { hour == 0 -> 12; hour > 12 -> hour - 12; else -> hour }
        return "$h12:${minute.toString().padStart(2, '0')} $ampm"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun Calendar.midnight(): Calendar = apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }

    private fun Calendar.isSameDayAs(other: Calendar) =
        get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
        get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

    /** Moves this calendar to the most recent [targetDayOfWeek] (or stays if already on it). */
    private fun Calendar.moveTo(targetDayOfWeek: Int, back: Boolean) {
        val current = get(Calendar.DAY_OF_WEEK)
        var diff = if (back) current - targetDayOfWeek else targetDayOfWeek - current
        if (diff < 0) diff += 7
        add(Calendar.DAY_OF_YEAR, if (back) -diff else diff)
        midnight()
    }

    private fun Calendar.before(other: Calendar) = timeInMillis < other.timeInMillis
    private fun Calendar.after(other: Calendar) = timeInMillis > other.timeInMillis
}
