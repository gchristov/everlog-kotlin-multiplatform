package com.everlog.android.statistics.ui.chart

import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.kotlin.toLocalDate
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZoneOffset

// Where a workout falls on the statistics charts: its day, month or year, as the start of that day in UTC

internal fun WorkoutDto.getMonth(): Int = Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().monthValue

internal fun WorkoutDto.getYear(): Int = Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().year

internal fun WorkoutDto.getCompletedDateWithNoHourTimestamp(): Long = startOfDayUtc(getCompletedDateAsDate().toLocalDate())

internal fun WorkoutDto.getCompletedDateWithMonthOnlyTimestamp(): Long =
    startOfDayUtc(getCompletedDateAsDate().toLocalDate().withDayOfMonth(1))

internal fun WorkoutDto.getCompletedDateWithYearOnlyTimestamp(): Long =
    startOfDayUtc(getCompletedDateAsDate().toLocalDate().withDayOfMonth(1).withMonth(1))

private fun startOfDayUtc(date: LocalDate): Long = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
