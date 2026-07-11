package com.medication.tracker.utils

import androidx.annotation.ColorRes
import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.model.ModelMedicine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Effective, display-only status for a medicine on the Meds and Medicine
 * Details screens. Never persisted — always derived from the stored
 * [ModelMedicine.mIsActive] flag and [ModelMedicine.mEndDate].
 */
enum class MedicineStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
}

/**
 * Derives the effective display status of a medicine for the Meds list and
 * Medicine Details screen.
 *
 * Today already filters medicines by start/end date, so an expired medicine
 * simply stops appearing there. Meds intentionally keeps showing the full
 * history of every added medicine, but [ModelMedicine.mIsActive] only tracks
 * the user's manual Active/Paused choice, so expired medicines were still
 * labelled "Active". [effectiveStatus] combines that manual choice with the
 * end date so expired medicines display as [MedicineStatus.COMPLETED] without
 * changing the stored value or Today's behavior.
 *
 * @see com.medication.tracker.adapter.PillListAdapter
 * @see com.medication.tracker.activity.AddPillActivity
 */
object MedicineStatusUtils {

    /**
     * Derives the effective status to display for [medicine].
     *
     * - A manually paused/suspended medicine ([ModelMedicine.mIsActive] != `"true"`)
     *   always displays as [MedicineStatus.PAUSED], regardless of end date.
     * - Otherwise, if [ModelMedicine.mEndDate] is before [now]'s date, displays
     *   as [MedicineStatus.COMPLETED]. A medicine ending today still displays as
     *   [MedicineStatus.ACTIVE] for the rest of that day.
     * - Otherwise displays as [MedicineStatus.ACTIVE].
     *
     * If [ModelMedicine.mEndDate] is missing or cannot be parsed in the app's
     * stored `"dd MMM, yyyy"` format, the stored Active/Paused status is
     * preserved rather than guessing [MedicineStatus.COMPLETED].
     *
     * @param medicine Medicine to evaluate.
     * @param now Reference date/time to compare the end date against (defaults to now).
     */
    fun effectiveStatus(medicine: ModelMedicine, now: Date = Date()): MedicineStatus {
        if (medicine.mIsActive != "true") {
            return MedicineStatus.PAUSED
        }
        val endDate = parseDate(medicine.mEndDate) ?: return MedicineStatus.ACTIVE
        val today = parseDate(formatDate(now)) ?: return MedicineStatus.ACTIVE
        return if (endDate.before(today)) MedicineStatus.COMPLETED else MedicineStatus.ACTIVE
    }

    /**
     * Color resource used to color-code [status] on the Meds list and
     * Medicine Details screens.
     */
    @ColorRes
    fun colorResFor(status: MedicineStatus): Int = when (status) {
        MedicineStatus.ACTIVE -> R.color.primary_700
        MedicineStatus.PAUSED -> R.color.status_paused
        MedicineStatus.COMPLETED -> R.color.status_completed
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat(Constant.CapDateFormat, Locale.ENGLISH).format(date)

    private fun parseDate(value: String): Date? {
        if (value.isBlank()) return null
        return try {
            SimpleDateFormat(Constant.CapDateFormat, Locale.ENGLISH).parse(value)
        } catch (e: Exception) {
            null
        }
    }
}
