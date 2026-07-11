package com.medication.tracker.adapter

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.medication.tracker.fragment.MedicationsFragment
import com.medication.tracker.fragment.TodayFragment

class HomeTabsAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return if (position == 0) {
            TodayFragment()
        } else {
            MedicationsFragment()
        }
    }
}
