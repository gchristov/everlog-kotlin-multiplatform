package com.everlog.android.workout.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.common.data.model.exercise.findExercise
import com.everlog.android.common.data.model.exercise.getBestSet
import com.everlog.android.common.data.model.exercise.getCategory
import com.everlog.android.common.data.model.exercise.getTotalWeight
import com.everlog.android.common.data.model.set.getWeight
import com.everlog.android.common.data.model.set.isComplete
import com.everlog.android.common.data.model.workout.RangeType
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.common.kotlin.isSameDay
import com.everlog.android.common.kotlin.isSameMonth
import com.everlog.android.common.kotlin.isSameWeek
import com.everlog.android.common.kotlin.isSameYear
import com.everlog.android.template.data.getExerciseUuids
import com.everlog.android.template.data.getTotalExercises
import org.threeten.bp.DayOfWeek
import org.threeten.bp.Instant
import org.threeten.bp.ZoneId
import java.util.Date
import kotlin.math.max

fun WorkoutDto.getDurationMillis(): Long = completedDate - createdDate

fun WorkoutDto.getTotalExercises(): Int = routine?.getTotalExercises() ?: 0

fun WorkoutDto.hasExercises(): Boolean = getExerciseGroups().isNotEmpty()

fun WorkoutDto.getTotalSets(): Int = getExerciseGroups().sumOf { group -> group.exercises.sumOf { it.sets.size } }

// Sets ticked so far. Each exercise in a super set counts separately.
fun WorkoutDto.getCompletedSetsCount(): Int = getExerciseGroups().sumOf { group ->
    group.exercises.sumOf { exercise -> exercise.sets.count { it.isComplete() } }
}

fun WorkoutDto.getTotalWeight(unit: WeightUnit): Float = getExerciseGroups()
    .fold(0f) { total, group -> group.exercises.fold(total) { sum, exercise -> sum + exercise.getTotalWeight(unit) } }

fun WorkoutDto.hasWeight(): Boolean = getTotalWeight(WeightUnit.KILOGRAM) > 0

// The heaviest set of any exercise
fun WorkoutDto.getMaxWeight(unit: WeightUnit): Float = getExerciseGroups()
    .fold(0f) { heaviest, group -> group.exercises.fold(heaviest) { most, exercise -> max(most, exercise.getBestSet(true).getWeight(unit)) } }

// How many of its exercises are in each category
fun WorkoutDto.getCategoryCounts(): Map<String, Int> {
    val categories = HashMap<String, Int>()
    getExerciseGroups().forEach { group ->
        group.exercises.forEach { exercise ->
            val category = exercise.getCategory()!!
            categories[category] = (categories[category] ?: 0) + 1
        }
    }
    return categories
}

// Every entry of [exercise] across the workout's groups, or null when it isn't in it
fun WorkoutDto.findExercise(exercise: ExerciseDto): List<RoutineExerciseDto>? =
    getExerciseGroups().flatMap { it.findExercise(exercise, null).orEmpty() }.takeIf { it.isNotEmpty() }

fun WorkoutDto.getExerciseUuids(): Set<String> = routine?.getExerciseUuids() ?: HashSet()

// Whether it was finished in [range], counted from now
fun WorkoutDto.inRange(range: RangeType, firstDayOfWeek: DayOfWeek): Boolean = when (range) {
    RangeType.TODAY -> Date().isSameDay(completedDate)
    RangeType.WEEK -> Date().isSameWeek(completedDate, firstDayOfWeek)
    RangeType.MONTH -> Date().isSameMonth(completedDate)
    RangeType.YEAR -> Date().isSameYear(completedDate)
    else -> true
}

// The day of the month it was finished on
fun WorkoutDto.getDay(): Int = Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().dayOfMonth
