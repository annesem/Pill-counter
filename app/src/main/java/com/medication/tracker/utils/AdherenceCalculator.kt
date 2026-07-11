package com.medication.tracker.utils

/**
 * Pure arithmetic for medication adherence calculations.
 *
 * Contains no Android dependencies so it can be exercised in host-side JUnit4
 * tests without a device or emulator.
 */
object AdherenceCalculator {

    /**
     * Returns the percentage of scheduled doses that were taken, truncated to the
     * nearest integer.
     *
     * Returns 0 when [scheduled] is 0 to avoid division by zero. A zero scheduled
     * count means no medications were due in the period, not a failure state, so
     * 0 is the correct neutral value rather than an exception.
     *
     * Integer truncation is intentional: 1 of 3 doses yields 33, not 34, which
     * matches the floor-based expectation in the UI and the test suite.
     *
     * Note: when [taken] exceeds [scheduled] the result will be greater than 100.
     * Callers that display a progress bar or percentage label should clamp the
     * return value to 100 if values above 100 are not meaningful in their context.
     *
     * @param taken Number of doses the user marked as taken.
     * @param scheduled Total number of doses due in the measurement period.
     * @return Adherence percentage in [0, 100], truncated (not rounded).
     */
    fun achievedPercent(taken: Int, scheduled: Int): Int =
        if (scheduled > 0) taken * 100 / scheduled else 0

    /**
     * Returns true when the achieved percentage meets or exceeds the user's goal.
     *
     * Exactly reaching the goal counts as met, matching the "Goal Met ✓" label shown
     * in [ProgressActivity]. A strict greater-than comparison would cause the boundary
     * case (e.g. 80% achieved vs 80% goal) to display "Below Goal", which would be
     * misleading.
     *
     * @param achieved Adherence percentage for the period, typically from [achievedPercent].
     * @param goal Target percentage the user configured in GoalActivity.
     * @return True if [achieved] >= [goal].
     */
    fun isGoalMet(achieved: Int, goal: Int): Boolean =
        achieved >= goal
}
