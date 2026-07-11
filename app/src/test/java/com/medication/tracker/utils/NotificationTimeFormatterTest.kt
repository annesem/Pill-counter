package com.medication.tracker.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationTimeFormatterTest {

    @Test
    fun `quoted slash time 1306 PM converts to 1 06 PM`() {
        assertEquals("1:06 PM", formatNotificationTime("'13/06 PM'"))
    }

    @Test
    fun `unquoted slash time 0830 AM converts to 8 30 AM`() {
        assertEquals("8:30 AM", formatNotificationTime("8/30 AM"))
    }

    @Test
    fun `midnight 0000 converts to 12 00 AM`() {
        assertEquals("12:00 AM", formatNotificationTime("'00/00 AM'"))
    }

    @Test
    fun `noon 1200 converts to 12 00 PM`() {
        assertEquals("12:00 PM", formatNotificationTime("'12/00 PM'"))
    }

    @Test
    fun `single digit hour 0905 formats minutes with leading zero`() {
        assertEquals("9:05 AM", formatNotificationTime("'09/05 AM'"))
    }

    @Test
    fun `2359 converts to 11 59 PM`() {
        assertEquals("11:59 PM", formatNotificationTime("'23/59 PM'"))
    }

    @Test
    fun `malformed input falls back to stripped string`() {
        assertEquals("invalid", formatNotificationTime("'invalid'"))
    }
}
