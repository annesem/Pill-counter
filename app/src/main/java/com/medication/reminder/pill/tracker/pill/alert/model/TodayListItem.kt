package com.medication.tracker.model

sealed class TodayListItem {
    data class SectionHeader(
        val slot: TimeSlot,
        val subtitle: String,
        val items: List<TodayMedicationItem>
    ) : TodayListItem()

    data class MedicationRow(
        val item: TodayMedicationItem,
        val slot: TimeSlot,
        val isFirstInSection: Boolean,
        val isLastInSection: Boolean
    ) : TodayListItem()

    data class NoMedsPlaceholder(val slot: TimeSlot) : TodayListItem()
}

enum class TimeSlot(val displayName: String) {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening")
}
