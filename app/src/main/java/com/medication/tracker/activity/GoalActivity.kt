package com.medication.tracker.activity

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.databinding.ActivityGoalBinding
import com.medication.tracker.utils.LocaleHelper

/**
 * Screen that lets the user set their personal weekly medication adherence goal.
 *
 * The goal is stored as an integer percentage (10–100, step 10) under
 * [Constant.GOAL_PREFS_KEY] in the default SharedPreferences file, which
 * [ProgressActivity] reads when it displays the weekly summary.
 */
class GoalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGoalBinding

    /**
     * Applies the user's chosen app locale before the layout is inflated.
     *
     * Locale must be set here rather than in [onCreate] because string resources
     * are resolved during view inflation; setting it after the fact would leave
     * labels in the wrong language.
     *
     * @param newBase The base context provided by the system.
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase))
    }

    /**
     * Suppresses the default slide transition on exit, whether triggered by the
     * back button, the save action, or the system back gesture, so returning to
     * the previous screen matches its enter transition (also suppressed).
     */
    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

    /**
     * Inflates the layout, restores the saved goal into the SeekBar, and wires
     * the save action.
     *
     * SeekBar encoding: `max` is 9, so each index step represents 10 percentage
     * points. Index 0 → 10%, index 7 → 80% (the default), index 9 → 100%.
     * This avoids the `android:min` SeekBar attribute, which requires API 26
     * while the app's minSdk is 23.
     *
     * @param savedInstanceState Standard Activity saved-state bundle; not used here.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoalBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        configureEdgeToEdge()
        applyHeaderInsets()

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val savedGoal = prefs.getInt(Constant.GOAL_PREFS_KEY, Constant.GOAL_DEFAULT)

        binding.sbGoal.progress = (savedGoal / 10) - 1
        binding.tvGoalPercent.text = "$savedGoal%"

        binding.ivBack.setOnClickListener { finish() }

        binding.sbGoal.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding.tvGoalPercent.text = "${(progress + 1) * 10}%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        binding.btnSaveGoal.setOnClickListener {
            val goal = (binding.sbGoal.progress + 1) * 10
            prefs.edit().putInt(Constant.GOAL_PREFS_KEY, goal).apply()
            Toast.makeText(this, getString(R.string.str_goal_saved), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    /**
     * Draws the gradient background behind the status/navigation bars, matching
     * the edge-to-edge treatment used on Today and Health Progress.
     */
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

    /**
     * Pushes the scroll viewport below the status bar via topMargin so the back
     * button + title sit just under it initially and then scroll away naturally
     * with the rest of the content, instead of staying pinned.
     */
    private fun applyHeaderInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            (binding.goalScroll.layoutParams as ViewGroup.MarginLayoutParams).apply {
                topMargin = statusTop
                binding.goalScroll.layoutParams = this
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }
}
