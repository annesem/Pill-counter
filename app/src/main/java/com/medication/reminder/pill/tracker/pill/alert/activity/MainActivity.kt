package com.medication.tracker.activity
import android.widget.TextView
import java.text.SimpleDateFormat
import androidx.activity.OnBackPressedCallback

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.medication.tracker.R
import com.medication.tracker.BuildConfig
import androidx.annotation.RequiresApi
import com.medication.tracker.adapter.HomeTabsAdapter
import com.medication.tracker.classes.Constant
import com.medication.tracker.databinding.ActivityMainBinding
import com.medication.tracker.interfaces.CallbackListener
import com.medication.tracker.interfaces.ConfirmDialogCallBack
import com.medication.tracker.utils.Utils
import java.util.*


/**
 * Primary navigation host for the application.
 *
 * Hosts a [androidx.viewpager2.widget.ViewPager2] containing [com.medication.tracker.fragment.TodayFragment]
 * (index 0) and the Medications fragment (index 1), controlled by a bottom navigation bar.
 * The Progress and Goal screens are separate activities launched from nav bar items
 * rather than fragments, so they own the full window chrome when open.
 *
 * Responsibilities:
 * - Edge-to-edge system bar configuration applied once and shared by all hosted views.
 * - Notification permission request on Android 13+ (POST_NOTIFICATIONS).
 * - Back-press confirmation dialog to prevent accidental app exit.
 * - Stopping any in-progress alarm/ringtone playback when the user returns here.
 */
class MainActivity : BaseActivity(), View.OnClickListener, CallbackListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var onBackPressedCallback: OnBackPressedCallback
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureEdgeToEdgeSystemBars()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        window.callback.onWindowFocusChanged(true)
        // Clear Material's automatic backgroundTint on the nav so the FrameLayout
        // wrapper's rounded white background shows through correctly.
        binding.bottomNav.setBackgroundColor(android.graphics.Color.TRANSPARENT)

        applySystemBarInsets()
        setupNavigation()
        binding.ivAddPill.setOnClickListener(this)
        binding.ivGoal.setOnClickListener {
            startActivity(Intent(this, GoalActivity::class.java))
            overridePendingTransition(0, 0)
        }
        binding.ivProgress.setOnClickListener {
            startActivity(Intent(this, ProgressActivity::class.java))
            overridePendingTransition(0, 0)
        }
        if (Constant.IS_INSERT) {
            Constant.IS_INSERT = false
        }
        if (Constant.IS_UPDATE) {
            Constant.IS_UPDATE = false
        }
        try {
            if (Constant.mediaPlayer.isPlaying) {
                Constant.mediaPlayer.stop()
            }
            if (Constant.ringtone?.isPlaying == true) {
                Constant.ringtone?.stop()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkPermission()
        }
        onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                Utils.confirmationDialog(this@MainActivity, object : ConfirmDialogCallBack {
                    override fun Okay() {
                        try {
                            Constant.mediaPlayer.takeIf { it.isPlaying }?.stop()
                            Constant.ringtone?.takeIf { it.isPlaying }?.stop()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        onBackPressedCallback.isEnabled = false
                        finish()
                    }

                    override fun cancel() {
                        // Do nothing, stay on the screen
                    }
                }, "", getString(R.string.exit_confirmation))
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

    override fun onResume() {
        super.onResume()
        binding.bottomNav.visibility = View.VISIBLE
        if (Constant.IS_INSERT || Constant.IS_UPDATE) {
            binding.viewPager.setCurrentItem(0, false)
            binding.bottomNav.selectedItemId = R.id.nav_today
            Constant.IS_INSERT = false
            Constant.IS_UPDATE = false
        } else {
            syncSelectedBottomTab()
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkPermission() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED -> {
                if (BuildConfig.DEBUG) {
                    Log.d("TAG", "User accepted the notifications!")
                }
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                // Notifications can be posted immediately after grant.
            } else {
                // The app continues to work without notification permission.
            }
        }

    /**
     * Wires the [androidx.viewpager2.widget.ViewPager2] and bottom navigation bar together.
     *
     * Today (index 0) and Medications (index 1) are hosted as fragments inside the pager.
     * Progress and Goal are full activities, launched imperatively from their nav items.
     * The Add spacer item starts [AddPillActivity] without selecting a pager page, so
     * `setOnItemSelectedListener` returns `false` for it to leave the current selection unchanged.
     */
    private fun setupNavigation() {
        binding.viewPager.adapter = HomeTabsAdapter(this)
        binding.viewPager.isUserInputEnabled = false
        binding.viewPager.offscreenPageLimit = 2
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_today -> {
                    binding.viewPager.setCurrentItem(0, false)
                    true
                }
                R.id.nav_progress -> {
                    startActivity(Intent(this, ProgressActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                R.id.nav_add_spacer -> {
                    startAddPillActivity()
                    false
                }
                R.id.nav_goal -> {
                    startActivity(Intent(this, GoalActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                R.id.nav_medications -> {
                    binding.viewPager.setCurrentItem(1, false)
                    true
                }
                else -> false
            }
        }
        binding.bottomNav.selectedItemId = R.id.nav_today
    }

    private fun syncSelectedBottomTab() {
        binding.bottomNav.selectedItemId = when (binding.viewPager.currentItem) {
            1 -> R.id.nav_medications
            else -> R.id.nav_today
        }
    }

    /**
     * Configures the window for edge-to-edge display.
     *
     * Sets both status and navigation bar colours to transparent and requests
     * the layout to extend behind them. Light icon tints are applied for
     * readability against the app's light mint background. Called once in
     * [onCreate] before the content view is set.
     */
    private fun configureEdgeToEdgeSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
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
     * Adjusts the bottom navigation bar and FAB margins to sit above the system
     * navigation bar gesture area.
     *
     * Uses [ViewCompat.setOnApplyWindowInsetsListener] so the margins are updated
     * whenever the insets change (e.g. switching between gesture and button nav).
     * The FAB overlaps the nav bar by an offset so it appears to "float" above it
     * without an awkward gap.
     */
    private fun applySystemBarInsets() {
        val baseNavMargin = resources.getDimensionPixelSize(R.dimen.nav_margin_bottom)
        val navHeight = resources.getDimensionPixelSize(R.dimen.nav_height)
        val fabOverlapOffset = resources.getDimensionPixelSize(R.dimen.fab_size) - dpToPx(14)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            val navBottomMargin = maxOf(baseNavMargin, bottomInset + dpToPx(10))

            (binding.bottomNavContainer.layoutParams as ViewGroup.MarginLayoutParams).apply {
                bottomMargin = navBottomMargin
                binding.bottomNavContainer.layoutParams = this
            }

            (binding.ivAddPill.layoutParams as ViewGroup.MarginLayoutParams).apply {
                bottomMargin = navBottomMargin + navHeight - fabOverlapOffset
                binding.ivAddPill.layoutParams = this
            }

            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun dpToPx(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onClick(view: View) {
        if (view.id == R.id.ivAddPill) {
            startAddPillActivity()
        }
    }

    private fun startAddPillActivity() {
        val intent = Intent(this, AddPillActivity::class.java)
        intent.putExtra(Constant.IS_ADD_UPDATE, "1")
        startActivity(intent)
    }

    override fun onSuccess() {

    }

    override fun onCancel() {

    }

    override fun onRetry() {

    }


}
