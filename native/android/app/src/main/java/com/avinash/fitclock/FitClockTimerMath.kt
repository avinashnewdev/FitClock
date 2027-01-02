package com.avinash.fitclock

import java.util.Locale

/** Pure countdown helpers so timer state math is testable without Android services. */
internal object FitClockTimerMath {
    const val MIN_DURATION_MILLIS = 60_000L
    const val MAX_DURATION_MILLIS = 10_800_000L

    fun clampDurationMillis(durationMillis: Long): Long =
        durationMillis.coerceIn(MIN_DURATION_MILLIS, MAX_DURATION_MILLIS)

    fun remainingMillis(endTimeMillis: Long, nowMillis: Long): Long =
        (endTimeMillis - nowMillis).coerceAtLeast(0L)

    /** Rounds up partial seconds so an active countdown never displays zero early. */
    fun formatDuration(durationMillis: Long): String {
        val totalSeconds = (durationMillis.coerceAtLeast(0L) + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
    }
}
