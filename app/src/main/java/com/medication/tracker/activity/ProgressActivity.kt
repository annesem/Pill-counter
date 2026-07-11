package com.medication.tracker.activity

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.databases.DataBaseHelper
import com.medication.tracker.databinding.ActivityProgressBinding
import com.medication.tracker.model.ModelMedicine
import com.medication.tracker.utils.AdherenceCalculator
import com.medication.tracker.utils.LocaleHelper
import java.text.SimpleDateFormat
import java.util.*

/** Displays this week's adherence against the goal saved in [GoalActivity]. */
class ProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgressBinding

    /** Applies the saved locale before view inflation resolves string resources. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    /** Keeps this screen's exit transition consistent with its no-animation entry. */
    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

    /**
     * Renders this week's adherence.
     *
     * When no doses are scheduled, the goal row is hidden so the screen does not
     * imply the user missed a target they never had.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        configureEdgeToEdge()
        applyHeaderInsets()

        val goal = PreferenceManager.getDefaultSharedPreferences(this)
            .getInt(Constant.GOAL_PREFS_KEY, Constant.GOAL_DEFAULT)

        val (taken, scheduled) = calculateWeeklyProgress()
        val achieved = AdherenceCalculator.achievedPercent(taken, scheduled)
        val goalMet = AdherenceCalculator.isGoalMet(achieved, goal)

        binding.ivBack.setOnClickListener { finish() }

        binding.progressCircle.max = 100
        binding.progressCircle.progress = achieved
        binding.tvAchievedPercent.text = "$achieved%"

        if (scheduled == 0) {
            binding.tvDosesDetail.text = getString(R.string.str_progress_no_meds)
            binding.tvGoalRow.visibility = View.GONE
            binding.tvGoalStatus.visibility = View.GONE
        } else {
            binding.tvDosesDetail.text = getString(R.string.str_progress_doses, taken, scheduled)
            binding.tvGoalRow.text = getString(R.string.str_progress_goal_label, goal)
            val color = ContextCompat.getColor(
                this, if (goalMet) R.color.progress_taken else R.color.progress_missed
            )
            binding.progressCircle.setIndicatorColor(color)
            binding.tvGoalStatus.setTextColor(color)
            binding.tvGoalStatus.text = getString(
                if (goalMet) R.string.str_progress_goal_met else R.string.str_progress_below_goal
            )
        }
    }

    /** Matches the edge-to-edge treatment used by the main screens. */
    private fun configureEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    /** Applies the same top-margin inset treatment used by TodayFragment. */
    private fun applyHeaderInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            (binding.progressScroll.layoutParams as ViewGroup.MarginLayoutParams).apply {
                topMargin = statusTop
                binding.progressScroll.layoutParams = this
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    /**
     * Counts taken and scheduled doses for the current week (Monday through today).
     *
     * Future days are deliberately excluded: including them would deflate the percentage
     * because their doses are scheduled but cannot yet be taken. For example, on a Monday
     * with an 80% goal, counting the unstarted Tue–Sun would make any result look like
     * failure even with perfect adherence.
     *
     * [daysElapsed] is computed from the day-of-week offset so the loop runs exactly the
     * right number of iterations without any `timeInMillis` comparison, which avoids
     * timezone and DST edge cases that could cause the loop to stop one day too early.
     *
     * Dose-taken state is keyed as `"${medicineId}_${yyyy-MM-dd}_${timeLabel}"`, matching
     * the format written by [com.medication.tracker.fragment.TodayFragment].
     *
     * @return [Pair] of (taken, scheduled) for the days elapsed in the current week so far.
     */
    private fun calculateWeeklyProgress(): Pair<Int, Int> {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val weekStart = (today.clone() as Calendar).also {
            var diff = it.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY
            if (diff < 0) diff += 7
            it.add(Calendar.DAY_OF_YEAR, -diff)
        }
        // Mon=1, Tue=2, … Sun=7 — number of days in the week that have started.
        val daysElapsed = ((today.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7) + 1

        val allMeds = DataBaseHelper(this).getAllMedicineList()
        val dosePref = getSharedPreferences("today_doses", Context.MODE_PRIVATE)
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val dayNameFmt = SimpleDateFormat("EEEE", Locale.ENGLISH)
        val dayMap = mapOf(
            "MONDAY" to "1", "TUESDAY" to "2", "WEDNESDAY" to "3",
            "THURSDAY" to "4", "FRIDAY" to "5", "SATURDAY" to "6", "SUNDAY" to "7"
        )
        var taken = 0
        var scheduled = 0
        for (i in 0 until daysElapsed) {
            val dayCal = (weekStart.clone() as Calendar).also { it.add(Calendar.DAY_OF_YEAR, i) }
            val date = dayCal.time
            val dateKey = dateFmt.format(date)
            val dayNumber = dayMap[dayNameFmt.format(date).uppercase(Locale.ENGLISH)] ?: ""
            allMeds
                .filter {
                    it.mIsActive == "true"
                        && isWithinDateRange(it.mStartDate, it.mEndDate, date)
                        && isScheduledFor(it, dayNumber)
                }
                .forEach { med ->
                    med.mTime.split(",").forEach { raw ->
                        val t = raw.replace("'", "").trim()
                        if (t.isNotBlank()) {
                            scheduled++
                            if (dosePref.getBoolean("${med.mId}_${dateKey}_${t}", false)) taken++
                        }
                    }
                }
        }
        return Pair(taken, scheduled)
    }

    /** Compares dates without time-of-day so a medication remains active through its end date. */
    private fun isWithinDateRange(start: String, end: String, target: Date): Boolean {
        val fmt = SimpleDateFormat("dd MMM, yyyy", Locale.ENGLISH)
        val s = fmt.parse(start) ?: return false
        val e = fmt.parse(end) ?: return false
        val n = fmt.parse(fmt.format(target)) ?: target
        return !n.before(s) && !n.after(e)
    }

    /** Compares against localized frequency strings instead of hard-coded literals. */
    private fun isScheduledFor(medicine: ModelMedicine, dayNumber: String): Boolean {
        return when (medicine.mFrequencyType) {
            getString(R.string.str_everyday) -> true
            getString(R.string.str_specific_days) ->
                medicine.mDayOfWeek.split(",")
                    .map { it.replace("'", "").trim() }
                    .contains(dayNumber)
            else -> false
        }
    }
}
