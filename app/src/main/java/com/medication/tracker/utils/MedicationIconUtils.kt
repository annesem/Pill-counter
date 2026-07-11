package com.medication.tracker.utils

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.medication.tracker.R
import com.medication.tracker.model.TimeSlot
import java.util.Locale

/**
 * Shared medicine-icon shape and time-of-day tile color selection logic for the
 * Today and Medications screens.
 *
 * Both screens previously implemented their own `iconResFor()` heuristics that
 * had drifted apart, which let some dosage units (e.g. "CARTON" on Today,
 * "TABLET" on Medications) resolve to a broken icon. [iconFor] is now the single
 * source of truth so both screens always show the same icon shape for the same
 * medicine name/dosage combination.
 *
 * Icon tile background and tint are driven by [TimeSlot] (the medication's
 * scheduled time of day) via [tileBackgroundFor] and [tintColorFor], so the same
 * medicine shows the same tile color on both screens when scheduled for the same
 * time of day.
 *
 * @see com.medication.tracker.adapter.TodayMedicationAdapter
 * @see com.medication.tracker.adapter.PillListAdapter
 */
object MedicationIconUtils {

    /**
     * Picks an icon resource for a medicine based on its name and dosage text.
     *
     * Matching is done on the lowercase combination of [name] and [dosage] so
     * units stored in `mDosage` (e.g. "1 CARTON", "5 DROPS") and descriptive
     * words in the medicine name (e.g. "Eye Drops") are both recognised.
     * Any unit that doesn't match a more specific family (including
     * CARTON/BOX/PACKAGE/CREAM/GEL/OINTMENT and unknown units) falls back to
     * [R.drawable.ic_pill], which is a safe generic medicine icon.
     *
     * @param name Medicine name, e.g. `medicine.mName`.
     * @param dosage Dosage amount and unit, e.g. `medicine.mDosage`.
     * @return Drawable resource id for the icon to display.
     */
    @DrawableRes
    fun iconFor(name: String, dosage: String): Int {
        val text = "$name $dosage".lowercase(Locale.ROOT)
        return when {
            text.contains("spray") -> R.drawable.ic_spray
            text.contains("drop") || text.contains("eye") -> R.drawable.ic_drop
            text.contains("vitamin") || text.contains("omega") || text.contains("calcium") ||
                text.contains("magnesium") || text.contains("supplement") -> R.drawable.ic_leaf
            text.contains("liquid") || text.contains("syrup") || text.contains(" ml") ||
                text.contains(" cc") || text.contains("spoon") -> R.drawable.ic_drop
            text.contains("tablet") -> R.drawable.ic_tablet
            else -> R.drawable.ic_pill
        }
    }

    /**
     * Picks the icon tile background for a medication's scheduled time of day.
     *
     * Pastel tile per slot — warm for morning, mint for afternoon, lavender for
     * evening — gives each section's cards a distinct, calm color direction while
     * [iconFor] still varies by medicine type.
     *
     * @param slot Time-of-day section the medication is scheduled in.
     * @return Drawable resource id for the icon tile background.
     */
    @DrawableRes
    fun tileBackgroundFor(slot: TimeSlot): Int = when (slot) {
        TimeSlot.MORNING -> R.drawable.bg_icon_tile_warm
        TimeSlot.AFTERNOON -> R.drawable.bg_icon_tile_mint
        TimeSlot.EVENING -> R.drawable.bg_icon_tile_lavender
    }

    /**
     * Picks the icon tint color for a medication's scheduled time of day, paired
     * with [tileBackgroundFor] so the icon reads clearly against its tile.
     *
     * @param slot Time-of-day section the medication is scheduled in.
     * @return Color resource id for the icon tint.
     */
    @ColorRes
    fun tintColorFor(slot: TimeSlot): Int = when (slot) {
        TimeSlot.MORNING -> R.color.morning
        TimeSlot.AFTERNOON -> R.color.primary
        TimeSlot.EVENING -> R.color.evening
    }
}
