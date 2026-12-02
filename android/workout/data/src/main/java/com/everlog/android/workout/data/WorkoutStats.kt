package com.everlog.android.workout.data

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.template.data.getTotalExercises
import com.everlog.android.workout.data.getBestSet
import com.everlog.android.workout.data.getTotalWeight
import com.everlog.android.workout.data.model.RangeType
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.getWeight
import org.threeten.bp.DayOfWeek
import java.util.Date
import kotlin.math.max

fun WorkoutDto.getDurationMillis(): Long = completedDate - createdDate

fun WorkoutDto.getTotalExercises(): Int = routine?.getTotalExercises() ?: 0

fun WorkoutDto.getTotalSets(): Int = getExerciseGroups().sumOf { group -> group.exercises.sumOf { it.sets.size } }

fun WorkoutDto.getTotalWeight(unit: WeightUnit): Float = getExerciseGroups()
    .fold(0f) { total, group -> group.exercises.fold(total) { sum, exercise -> sum + exercise.getTotalWeight(unit) } }

// The heaviest set of any exercise
fun WorkoutDto.getMaxWeight(unit: WeightUnit): Float = getExerciseGroups()
    .fold(0f) { heaviest, group -> group.exercises.fold(heaviest) { most, exercise -> max(most, exercise.getBestSet(true).getWeight(unit)) } }

// Whether it was finished in [range], counted from now
fun WorkoutDto.inRange(range: RangeType, firstDayOfWeek: DayOfWeek): Boolean = when (range) {
    RangeType.TODAY -> Date().isSameDay(completedDate)
    RangeType.WEEK -> Date().isSameWeek(completedDate, firstDayOfWeek)
    RangeType.MONTH -> Date().isSameMonth(completedDate)
    RangeType.YEAR -> Date().isSameYear(completedDate)
    else -> true
}
