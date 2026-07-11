package com.medication.tracker.model

import java.util.Calendar

data class WeekDayItem(
    val date: Calendar,
    val label: String,
    val number: Int,
    val isSelected: Boolean,
    val taken: Int,
    val missed: Int,
    val total: Int
) {
    val progress: Int get() = if (total > 0) (taken + missed) * 100 / total else 0
    val hasMeds: Boolean get() = total > 0
}
