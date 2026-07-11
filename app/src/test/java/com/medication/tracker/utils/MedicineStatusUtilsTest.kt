package com.medication.tracker.utils

import com.medication.tracker.R
import com.medication.tracker.classes.Constant
import com.medication.tracker.model.ModelMedicine
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MedicineStatusUtilsTest {

    private fun medicine(isActive: String, endDate: String): ModelMedicine {
        val medicine = ModelMedicine()
        medicine.mIsActive = isActive
        medicine.mEndDate = endDate
        return medicine
    }

    private fun dateAt(dateStr: String, hourOfDay: Int = 12): Date {
        val parsed = SimpleDateFormat(Constant.CapDateFormat, Locale.ENGLISH).parse(dateStr)!!
        val calendar = Calendar.getInstance(Locale.ENGLISH)
        calendar.time = parsed
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        return calendar.time
    }

    // ── manual status ─────────────────────────────────────────────────────────

    @Test
    fun effectiveStatus_storedFalse_returnsPaused() {
        val medicine = medicine(isActive = "false", endDate = "20 Jun, 2024")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.PAUSED, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_unexpectedCasedValue_returnsPaused() {
        val medicine = medicine(isActive = "False", endDate = "20 Jun, 2024")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.PAUSED, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_pausedWithPastEndDate_pausedTakesPriorityOverCompleted() {
        val medicine = medicine(isActive = "false", endDate = "14 Jun, 2024")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.PAUSED, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    // ── active / completed dates ─────────────────────────────────────────────

    @Test
    fun effectiveStatus_activeWithEndDateYesterday_returnsCompleted() {
        val medicine = medicine(isActive = "true", endDate = "14 Jun, 2024")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.COMPLETED, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_activeWithEndDateToday_returnsActive() {
        val medicine = medicine(isActive = "true", endDate = "15 Jun, 2024")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.ACTIVE, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_activeWithFutureEndDate_returnsActive() {
        val medicine = medicine(isActive = "true", endDate = "16 Jun, 2024")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.ACTIVE, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    // ── invalid / missing dates ──────────────────────────────────────────────

    @Test
    fun effectiveStatus_activeWithBlankEndDate_returnsActive() {
        val medicine = medicine(isActive = "true", endDate = "")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.ACTIVE, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_activeWithMalformedEndDate_returnsActive() {
        val medicine = medicine(isActive = "true", endDate = "2024-06-14")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.ACTIVE, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_pausedWithMalformedEndDate_returnsPaused() {
        val medicine = medicine(isActive = "false", endDate = "2024-06-14")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.PAUSED, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    // ── date/time normalization ──────────────────────────────────────────────

    @Test
    fun effectiveStatus_lateInDayWithEndDateToday_returnsActive() {
        val medicine = medicine(isActive = "true", endDate = "15 Jun, 2024")
        val now = dateAt("15 Jun, 2024", hourOfDay = 23)
        assertEquals(MedicineStatus.ACTIVE, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    @Test
    fun effectiveStatus_firstDayAfterEndDate_returnsCompleted() {
        val medicine = medicine(isActive = "true", endDate = "15 Jun, 2024")
        val now = dateAt("16 Jun, 2024", hourOfDay = 0)
        assertEquals(MedicineStatus.COMPLETED, MedicineStatusUtils.effectiveStatus(medicine, now))
    }

    // ── parsing ───────────────────────────────────────────────────────────────

    @Test
    fun effectiveStatus_differentEnglishMonthNames_parsedCorrectly() {
        val pastMedicine = medicine(isActive = "true", endDate = "31 Dec, 2023")
        val futureMedicine = medicine(isActive = "true", endDate = "01 Jan, 2025")
        val now = dateAt("15 Jun, 2024")
        assertEquals(MedicineStatus.COMPLETED, MedicineStatusUtils.effectiveStatus(pastMedicine, now))
        assertEquals(MedicineStatus.ACTIVE, MedicineStatusUtils.effectiveStatus(futureMedicine, now))
    }

    // ── colorResFor ───────────────────────────────────────────────────────────

    @Test
    fun colorResFor_active_returnsPrimaryColor() {
        assertEquals(R.color.primary_700, MedicineStatusUtils.colorResFor(MedicineStatus.ACTIVE))
    }

    @Test
    fun colorResFor_paused_returnsStatusPausedColor() {
        assertEquals(R.color.status_paused, MedicineStatusUtils.colorResFor(MedicineStatus.PAUSED))
    }

    @Test
    fun colorResFor_completed_returnsStatusCompletedColor() {
        assertEquals(R.color.status_completed, MedicineStatusUtils.colorResFor(MedicineStatus.COMPLETED))
    }
}
