package com.medication.tracker.model

data class TodayMedicationItem(
    val medicine: ModelMedicine,
    val timeLabel: String,
    val preferenceKey: String,
    val isLoggable: Boolean = true
)
