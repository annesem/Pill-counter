package com.medication.tracker.utils

import com.medication.tracker.model.TimeSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeSlotUtilsTest {

    // ── parseHourMinute ──────────────────────────────────────────────────────

    @Test
    fun parseHourMinute_morningAM_returnsCorrectPair() {
        assertEquals(Pair(8, 0), TimeSlotUtils.parseHourMinute("08/00 AM"))
    }

    @Test
    fun parseHourMinute_afternoon24hour_returnsCorrectPair() {
        assertEquals(Pair(13, 30), TimeSlotUtils.parseHourMinute("13/30 PM"))
    }

    @Test
    fun parseHourMinute_midnight_returnsZeroZero() {
        assertEquals(Pair(0, 0), TimeSlotUtils.parseHourMinute("00/00 AM"))
    }

    @Test
    fun parseHourMinute_endOfDay_returns2359() {
        assertEquals(Pair(23, 59), TimeSlotUtils.parseHourMinute("23/59 PM"))
    }

    @Test
    fun parseHourMinute_noSuffix_parsesSuccessfully() {
        assertEquals(Pair(10, 15), TimeSlotUtils.parseHourMinute("10/15"))
    }

    @Test
    fun parseHourMinute_malformedString_returnsNull() {
        assertNull(TimeSlotUtils.parseHourMinute("not-a-time"))
    }

    @Test
    fun parseHourMinute_emptyString_returnsNull() {
        assertNull(TimeSlotUtils.parseHourMinute(""))
    }

    @Test
    fun parseHourMinute_tooManyParts_returnsNull() {
        assertNull(TimeSlotUtils.parseHourMinute("08/00/00 AM"))
    }

    // ── classify ─────────────────────────────────────────────────────────────

    @Test
    fun classify_earlyMorning_returnsMorning() {
        assertEquals(TimeSlot.MORNING, TimeSlotUtils.classify("06/00 AM"))
    }

    @Test
    fun classify_justBeforeNoon_returnsMorning() {
        assertEquals(TimeSlot.MORNING, TimeSlotUtils.classify("11/59 AM"))
    }

    @Test
    fun classify_noon_returnsAfternoon() {
        assertEquals(TimeSlot.AFTERNOON, TimeSlotUtils.classify("12/00 PM"))
    }

    @Test
    fun classify_midAfternoon_returnsAfternoon() {
        assertEquals(TimeSlot.AFTERNOON, TimeSlotUtils.classify("15/00 PM"))
    }

    @Test
    fun classify_justBeforeEvening_returnsAfternoon() {
        assertEquals(TimeSlot.AFTERNOON, TimeSlotUtils.classify("17/59 PM"))
    }

    @Test
    fun classify_eveningBoundary_returnsEvening() {
        assertEquals(TimeSlot.EVENING, TimeSlotUtils.classify("18/00 PM"))
    }

    @Test
    fun classify_lateNight_returnsEvening() {
        assertEquals(TimeSlot.EVENING, TimeSlotUtils.classify("22/30 PM"))
    }

    @Test
    fun classify_unparseable_defaultsToMorning() {
        assertEquals(TimeSlot.MORNING, TimeSlotUtils.classify("garbage"))
    }

    // ── toDisplay ─────────────────────────────────────────────────────────────

    @Test
    fun toDisplay_morningTime_formats12Hour() {
        assertEquals("8:00 AM", TimeSlotUtils.toDisplay("08/00 AM"))
    }

    @Test
    fun toDisplay_afternoonHour_convertsToPM() {
        assertEquals("1:30 PM", TimeSlotUtils.toDisplay("13/30 PM"))
    }

    @Test
    fun toDisplay_midnight_shows12AM() {
        assertEquals("12:00 AM", TimeSlotUtils.toDisplay("00/00 AM"))
    }

    @Test
    fun toDisplay_noon_shows12PM() {
        assertEquals("12:00 PM", TimeSlotUtils.toDisplay("12/00 PM"))
    }

    @Test
    fun toDisplay_minutesPadded_twoDigits() {
        assertEquals("9:05 AM", TimeSlotUtils.toDisplay("09/05 AM"))
    }

    @Test
    fun toDisplay_unparseable_returnsOriginalString() {
        assertEquals("bad-time", TimeSlotUtils.toDisplay("bad-time"))
    }

    // ── toSortMinutes ─────────────────────────────────────────────────────────

    @Test
    fun toSortMinutes_8am_returns480() {
        assertEquals(480L, TimeSlotUtils.toSortMinutes("08/00 AM"))
    }

    @Test
    fun toSortMinutes_midnight_returnsZero() {
        assertEquals(0L, TimeSlotUtils.toSortMinutes("00/00 AM"))
    }

    @Test
    fun toSortMinutes_unparseable_returnsMaxValue() {
        assertEquals(Long.MAX_VALUE, TimeSlotUtils.toSortMinutes("bad"))
    }

    @Test
    fun toSortMinutes_chronologicalOrderPreserved() {
        val morning = TimeSlotUtils.toSortMinutes("08/00 AM")
        val afternoon = TimeSlotUtils.toSortMinutes("13/30 PM")
        val evening = TimeSlotUtils.toSortMinutes("20/00 PM")
        assert(morning < afternoon && afternoon < evening) {
            "Expected $morning < $afternoon < $evening"
        }
    }
}
