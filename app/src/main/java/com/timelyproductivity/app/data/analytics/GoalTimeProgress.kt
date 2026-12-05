package com.timelyproductivity.app.data.analytics

import com.timelyproductivity.app.util.MILLIS_IN_MINUTE

data class GoalTimeProgress(
    val loggedMillis: Long = 0L,
    val totalScheduledMillis: Long = 0L
){
    val remainingMillis: Long
        get() = (totalScheduledMillis - loggedMillis)
            .coerceAtLeast(0L)

    val loggedMinutes: Int
        get() = (loggedMillis / MILLIS_IN_MINUTE).toInt()

    val scheduledMinutes: Int
        get() = (totalScheduledMillis / MILLIS_IN_MINUTE).toInt()

    val remainingMinutes: Int
        get() = (remainingMillis / MILLIS_IN_MINUTE).toInt()

    val loggedTimeFraction: Float
        get() = if (totalScheduledMillis > 0L) {
            (loggedMillis.toFloat() / totalScheduledMillis)
                .coerceIn(0f, 1f)
        } else {
            0f
        }

    val loggedTimePercentage: Float
        get() = loggedTimeFraction * 100f
}
