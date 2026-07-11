package com.medication.tracker.utils

/**
 * Converts a stored notification time string (e.g. `'13/06 PM'`) to a
 * human-readable 12-hour display string (e.g. `1:06 PM`).
 *
 * The stored format uses a `/` separator and optional surrounding single quotes,
 * because the time picker stores values as `'HH/mm AM/PM'`.
 */
fun formatNotificationTime(raw: String): String {
    return try {
        val cleaned = raw.replace("'", "").trim()
        val timePart = cleaned.substringBefore(" ")
        val slashIdx = timePart.indexOf('/')
        if (slashIdx < 0) return cleaned
        val hours24 = timePart.substring(0, slashIdx).toInt()
        val minutes = timePart.substring(slashIdx + 1).toInt()
        val ampm = if (hours24 < 12) "AM" else "PM"
        val hours12 = when {
            hours24 == 0 -> 12
            hours24 > 12 -> hours24 - 12
            else -> hours24
        }
        "%d:%02d %s".format(hours12, minutes, ampm)
    } catch (e: Exception) {
        raw.replace("'", "").trim()
    }
}
