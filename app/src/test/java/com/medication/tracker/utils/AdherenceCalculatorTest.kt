package com.medication.tracker.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdherenceCalculatorTest {

    // ── achievedPercent ───────────────────────────────────────────────────────

    @Test
    fun zeroScheduled_returnsZero() {
        assertEquals(0, AdherenceCalculator.achievedPercent(taken = 0, scheduled = 0))
    }

    @Test
    fun allDosesTaken_returns100() {
        assertEquals(100, AdherenceCalculator.achievedPercent(taken = 5, scheduled = 5))
    }

    @Test
    fun noDosesTaken_returnsZero() {
        assertEquals(0, AdherenceCalculator.achievedPercent(taken = 0, scheduled = 5))
    }

    @Test
    fun partialDosesTaken_returnsCorrectPercent() {
        assertEquals(60, AdherenceCalculator.achievedPercent(taken = 3, scheduled = 5))
    }

    @Test
    fun integerDivision_truncatesDown() {
        assertEquals(33, AdherenceCalculator.achievedPercent(taken = 1, scheduled = 3))
    }

    @Test
    fun singleDoseTakenOfMany_returnsCorrectPercent() {
        assertEquals(10, AdherenceCalculator.achievedPercent(taken = 1, scheduled = 10))
    }

    @Test
    fun takenExceedsScheduled_returnsOver100() {
        assertEquals(120, AdherenceCalculator.achievedPercent(taken = 6, scheduled = 5))
    }

    @Test
    fun zeroScheduledWithTaken_returnsZero() {
        assertEquals(0, AdherenceCalculator.achievedPercent(taken = 3, scheduled = 0))
    }

    // ── isGoalMet ─────────────────────────────────────────────────────────────

    @Test
    fun achievedEqualsGoal_isGoalMet() {
        assertTrue(AdherenceCalculator.isGoalMet(achieved = 80, goal = 80))
    }

    @Test
    fun achievedAboveGoal_isGoalMet() {
        assertTrue(AdherenceCalculator.isGoalMet(achieved = 90, goal = 80))
    }

    @Test
    fun achievedBelowGoal_isNotMet() {
        assertFalse(AdherenceCalculator.isGoalMet(achieved = 70, goal = 80))
    }

    @Test
    fun zeroAchieved_isNotMet() {
        assertFalse(AdherenceCalculator.isGoalMet(achieved = 0, goal = 80))
    }

    @Test
    fun hundredPercent_meetsAnyGoal() {
        assertTrue(AdherenceCalculator.isGoalMet(achieved = 100, goal = 100))
    }

    @Test
    fun zeroGoal_isAlwaysMet() {
        assertTrue(AdherenceCalculator.isGoalMet(achieved = 0, goal = 0))
    }

    @Test
    fun overHundredAchieved_stillMeetsHighGoal() {
        assertTrue(AdherenceCalculator.isGoalMet(achieved = 120, goal = 100))
    }

    @Test
    fun justBelowHundredGoal_isNotMet() {
        assertFalse(AdherenceCalculator.isGoalMet(achieved = 99, goal = 100))
    }
}
