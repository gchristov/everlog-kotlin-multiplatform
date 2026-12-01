package com.everlog.android.workout.data

import com.everlog.android.common.kotlin.toLocalDate
import org.threeten.bp.DayOfWeek
import org.threeten.bp.temporal.WeekFields
import java.util.Calendar
import java.util.Date

fun Date.isSameYear(time: Long): Boolean = toLocalDate().year == Date(time).toLocalDate().year

fun Date.isSameMonth(time: Long): Boolean = toLocalDate().month == Date(time).toLocalDate().month && isSameYear(time)

// The same week of the same year, with weeks starting on [firstDayOfWeek]
fun Date.isSameWeek(time: Long, firstDayOfWeek: DayOfWeek): Boolean {
    val weekOfYear = (if (firstDayOfWeek == DayOfWeek.SUNDAY) WeekFields.SUNDAY_START else WeekFields.ISO).weekOfWeekBasedYear()
    return toLocalDate().get(weekOfYear) == Date(time).toLocalDate().get(weekOfYear) && isSameYear(time)
}

fun Date.isSameDay(time: Long): Boolean = toLocalDate().dayOfMonth == Date(time).toLocalDate().dayOfMonth && isSameMonth(time)

// Morning, Afternoon or Evening, for naming a workout started now
internal fun Date.timeOfDayMessage(): String {
    val hour = Calendar.getInstance().apply { time = this@timeOfDayMessage }.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 0..11 -> "Morning"
        in 12..15 -> "Afternoon"
        else -> "Evening"
    }
}
