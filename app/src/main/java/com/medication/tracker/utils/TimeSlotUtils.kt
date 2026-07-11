package com.medication.tracker.utils

import com.medication.tracker.model.TimeSlot

/**
 * Pure, Android-free functions for parsing and classifying medication dose times.
 *
 * Dose times in this app are stored as `"HH/mm AM"` or `"HH/mm PM"` strings where
 * `HH` is a zero-padded 24-hour hour and the AM/PM suffix is appended by the time
 * picker for display purposes only (the stored hour is already 24-hour format, so
 * the suffix is redundant and stripped during parsing).
 *
 * All functions are free of Android dependencies and can be exercised in host-side
 * JUnit 4 tests without a device or emulator.
 *
 * @see AdherenceCalculator for the complementary adherence-percentage calculations.
 */
object TimeSlotUtils {

    /**
     * Parses a dose time string into a (hour, minute) pair using 24-hour integers.
     *
     * Accepts both `"HH/mm AM"` and `"HH/mm PM"` format strings, discarding the
     * AM/PM suffix because the hour is already stored in 24-hour format.
     *
     * @param timeLabel Dose time in `"HH/mm AM"` or `"HH/mm PM"` format.
     * @return `Pair(hour, minute)` in 24-hour form, or `null` if the string cannot
     *         be parsed (e.g. blank, wrong separator, non-numeric parts).
     */
    fun parseHourMinute(timeLabel: String): Pair<Int, Int>? {
        return try {
            val clean = timeLabel.replace("AM", "").replace("PM", "").trim()
            val parts = clean.split("/")
            if (parts.size == 2) Pair(parts[0].trim().toInt(), parts[1].trim().toInt()) else null
        } catch (_: Exception) { null }
    }

    /**
     * Classifies a dose time into one of three daily [TimeSlot] buckets.
     *
     * Boundary rules:
     * - [TimeSlot.MORNING]   — hour 0–11  (00:00–11:59)
     * - [TimeSlot.AFTERNOON] — hour 12–17 (12:00–17:59)
     * - [TimeSlot.EVENING]   — hour ≥ 18  (18:00–23:59)
     *
     * Falls back to [TimeSlot.MORNING] when the time cannot be parsed so that
     * unparseable entries remain visible in the Morning section rather than
     * disappearing from the list entirely.
     *
     * @param timeLabel Dose time in `"HH/mm AM"` format.
     * @return The [TimeSlot] the time belongs to.
     */
    fun classify(timeLabel: String): TimeSlot {
        val (hour, _) = parseHourMinute(timeLabel) ?: return TimeSlot.MORNING
        return when {
            hour < 12 -> TimeSlot.MORNING
            hour < 18 -> TimeSlot.AFTERNOON
            else -> TimeSlot.EVENING
        }
    }

    /**
     * Converts a stored dose time label to a user-visible 12-hour clock string.
     *
     * Examples:
     * - `"08/00 AM"` → `"8:00 AM"`
     * - `"13/30 PM"` → `"1:30 PM"`
     * - `"00/00 AM"` → `"12:00 AM"` (midnight)
     * - `"12/00 PM"` → `"12:00 PM"` (noon)
     *
     * Returns [timeLabel] unchanged when parsing fails so the raw value stays
     * visible to the user rather than being silently replaced with an empty string.
     *
     * @param timeLabel Dose time in `"HH/mm AM"` format.
     * @return Display label in `"h:mm AM/PM"` format, or the original string on
     *         parse failure.
     */
    fun toDisplay(timeLabel: String): String {
        val (hour, minute) = parseHourMinute(timeLabel) ?: return timeLabel
        val ampm = if (hour < 12) "AM" else "PM"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "$h12:${minute.toString().padStart(2, '0')} $ampm"
    }

    /**
     * Classifies a medication's stored `mTime` field into a [TimeSlot], using its
     * first scheduled time as the primary slot.
     *
     * `mTime` holds one or more dose times as a comma-separated list (e.g.
     * `"'08/00 AM','20/00 PM'"`); entries may be wrapped in single quotes added by
     * the time picker. The first entry is used so a medication with multiple
     * scheduled times consistently maps to a single slot/color.
     *
     * Falls back to [TimeSlot.MORNING] (via [classify]) when `mTime` is blank or
     * unparseable, the same safe default used elsewhere for unparseable times.
     *
     * @param mTime Raw `mTime` field from [com.medication.tracker.model.ModelMedicine].
     * @return The [TimeSlot] of the medication's first scheduled time.
     */
    fun classifyPrimary(mTime: String): TimeSlot {
        val first = mTime.split(",").firstOrNull()?.replace("'", "")?.trim().orEmpty()
        return classify(first)
    }

    /**
     * Returns the number of minutes from midnight for use as a chronological sort key.
     *
     * Doses within a [TimeSlot] section are displayed in chronological order; this
     * value is passed to `sortedBy` in the data-loading pipeline to achieve that order.
     *
     * Returns [Long.MAX_VALUE] for unparseable labels so they sort to the very end
     * of the list rather than causing a crash.
     *
     * @param timeLabel Dose time in `"HH/mm AM"` format.
     * @return Minutes since midnight (0–1439), or [Long.MAX_VALUE] on parse failure.
     */
    fun toSortMinutes(timeLabel: String): Long {
        val (h, m) = parseHourMinute(timeLabel) ?: return Long.MAX_VALUE
        return (h * 60 + m).toLong()
    }
}
