package com.medication.tracker.activity

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.util.TypedValue
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.medication.tracker.R
import com.medication.tracker.databinding.ActivityAlertSoundBinding
import com.medication.tracker.databinding.ActivityBaseBinding
import com.medication.tracker.interfaces.ConfirmDialogCallBack
import com.medication.tracker.utils.LocaleHelper
import com.medication.tracker.utils.Utils
import java.util.*
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper


open class BaseActivity : AppCompatActivity(), AdapterView.OnItemClickListener {

    lateinit var drawerLayout: DrawerLayout
    private lateinit var context: Context
    private lateinit var listOfMenuItem: ListView
    private lateinit var arrDrawerItem: ArrayList<String>
    private lateinit var arrDrawerImg: ArrayList<Int>
    private lateinit var binding: ActivityBaseBinding

    override fun setContentView(layoutResID: Int) {
        drawerLayout = LayoutInflater.from(this).inflate(R.layout.activity_base, null) as DrawerLayout
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val activityContainer: FrameLayout = drawerLayout.findViewById(R.id.activity_content)
        LayoutInflater.from(this).inflate(layoutResID, activityContainer, true)
        super.setContentView(drawerLayout)
        context = this
        listOfMenuItem = findViewById(R.id.listOfMenuItem)

        binding.llBase.post(Runnable {
            val resources: Resources = resources
            val width = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    300f,
                    resources.displayMetrics
            )
            val params =
                binding.llBase.layoutParams
            params.width = width.toInt()
            binding.llBase.layoutParams = params
        })
        setCommunicationListAdapter()
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(base))
    }

    private lateinit var menuAdapter: MenuAdapter
    private fun setCommunicationListAdapter() {

        arrDrawerItem = ArrayList()

        arrDrawerItem.add(context.resources.getString(R.string.home))
        arrDrawerImg = ArrayList()

        arrDrawerImg.add(R.drawable.ic_menu_home)


        listOfMenuItem.onItemClickListener = this
        menuAdapter = MenuAdapter()
        listOfMenuItem.adapter = menuAdapter

    }

    inner class MenuAdapter : BaseAdapter() {

        override fun getView(p0: Int, p1: View?, p2: ViewGroup?): View {
            var menuView = LayoutInflater.from(context).inflate(R.layout.row_of_drawer_item, null)
            val imgItem = menuView.findViewById(R.id.imgItem) as ImageView
            val txtItem = menuView.findViewById(R.id.txtItem) as TextView
            imgItem.setImageResource(arrDrawerImg[p0])
            txtItem.text = arrDrawerItem[p0]
            return menuView
        }

        override fun getItem(p0: Int): Any {
            return p0
        }

        override fun getItemId(p0: Int): Long {
            return p0.toLong()
        }

        override fun getCount(): Int {
            return arrDrawerItem.size
        }
    }
    @SuppressLint("WrongConstant")
    override fun onItemClick(parent: AdapterView<*>, view: View, position: Int, id: Long) {
        drawerLayout.closeDrawer(Gravity.START)
        drawerLayout.closeDrawer(Gravity.START)
    }
    @SuppressLint("WrongConstant")
    fun onClickHome(view: View) {
        drawerLayout.closeDrawer(Gravity.START)
    }

    @SuppressLint("WrongConstant")
    fun onClickExit(view: View) {
        drawerLayout.closeDrawer(Gravity.START)
        Utils.confirmationDialog(this,object :ConfirmDialogCallBack{
            override fun Okay() {
                finish()
            }

            override fun cancel() {

            }

        },"", getString(R.string.exit_confirmation))

    }
}
