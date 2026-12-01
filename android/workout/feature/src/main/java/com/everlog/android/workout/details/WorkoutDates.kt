package com.everlog.android.workout.details

import com.everlog.android.common.kotlin.toLocalDate
import com.everlog.android.workout.data.isSameDay
import com.everlog.android.workout.data.isSameYear
import org.threeten.bp.Instant
import org.threeten.bp.ZoneId
import org.threeten.bp.format.DateTimeFormatter
import java.util.Date

// A day after today
internal fun Date.isFuture(): Boolean = toLocalDate().isAfter(Date().toLocalDate())

// When a workout was done: "Today, 18:30", "4 Nov, 18:30" this year, or "4 Nov 2025, 18:30"
internal fun Date.workoutFormatted(): String {
    val now = Date().time
    val pattern = when {
        isSameDay(now) -> "HH:mm"
        isSameYear(now) -> "d LLL, HH:mm"
        else -> "d LLL yyyy, HH:mm"
    }
    val formatted = DateTimeFormatter.ofPattern(pattern).format(Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDateTime())
    return if (isSameDay(now)) "Today, $formatted" else formatted
}
