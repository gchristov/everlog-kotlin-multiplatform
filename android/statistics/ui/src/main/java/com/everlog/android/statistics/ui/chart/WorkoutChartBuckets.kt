package com.everlog.android.statistics.ui.chart

import java.util.Date
import com.everlog.android.common.kotlin.toLocalDate
import com.everlog.android.workout.data.domain.Workout
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZoneOffset

// Where a workout falls on the statistics charts: its day, month or year, as the start of that day in UTC

internal fun Workout.getMonth(): Int = Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().monthValue

internal fun Workout.getYear(): Int = Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().year

internal fun Workout.getCompletedDateWithNoHourTimestamp(): Long = startOfDayUtc(Date(completedDate).toLocalDate())

internal fun Workout.getCompletedDateWithMonthOnlyTimestamp(): Long =
    startOfDayUtc(Date(completedDate).toLocalDate().withDayOfMonth(1))

internal fun Workout.getCompletedDateWithYearOnlyTimestamp(): Long =
    startOfDayUtc(Date(completedDate).toLocalDate().withDayOfMonth(1).withMonth(1))

private fun startOfDayUtc(date: LocalDate): Long = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
