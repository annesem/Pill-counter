package com.medication.tracker.fragment

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.medication.tracker.adapter.PillListAdapter
import com.medication.tracker.databases.DataBaseHelper
import com.medication.tracker.databinding.FragmentMedicationsBinding
import com.medication.tracker.utils.MedicineStatus
import com.medication.tracker.utils.MedicineStatusUtils

class MedicationsFragment : Fragment() {

    private var _binding: FragmentMedicationsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyHeaderInsets()
    }

    private fun applyHeaderInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            (binding.medsScroll.layoutParams as ViewGroup.MarginLayoutParams).apply {
                topMargin = statusTop
                binding.medsScroll.layoutParams = this
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    override fun onResume() {
        super.onResume()
        val context = requireContext()
        val medications = DataBaseHelper(context).getAllMedicineList()

        if (binding.rvPillList.itemDecorationCount == 0) {
            val sideInset = resources.getDimensionPixelSize(com.medication.tracker.R.dimen.spacing_section)
            val bottomGap = resources.getDimensionPixelSize(com.medication.tracker.R.dimen.medcard_gap)
            binding.rvPillList.addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect, view: View,
                    parent: RecyclerView, state: RecyclerView.State
                ) {
                    outRect.bottom = bottomGap
                    outRect.left = sideInset
                    outRect.right = sideInset
                }
            })
        }

        val activeCount = medications.count {
            MedicineStatusUtils.effectiveStatus(it) == MedicineStatus.ACTIVE
        }
        binding.tvMedsSubtitle.text =
            if (activeCount == 1) "1 active routine" else "$activeCount active routines"

        binding.rvPillList.layoutManager = LinearLayoutManager(context)
        binding.rvPillList.adapter = PillListAdapter(context, medications)
        binding.rltNoItem.visibility = if (medications.isEmpty()) View.VISIBLE else View.GONE
        binding.rvPillList.visibility = if (medications.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
