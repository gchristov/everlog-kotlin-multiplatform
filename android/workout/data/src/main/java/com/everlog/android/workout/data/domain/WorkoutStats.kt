package com.everlog.android.workout.data.domain

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.exercise.data.domain.Exercise
import com.everlog.android.workout.data.isSameDay
import com.everlog.android.workout.data.isSameMonth
import com.everlog.android.workout.data.isSameWeek
import com.everlog.android.workout.data.isSameYear
import com.everlog.android.workout.data.model.RangeType
import com.everlog.android.workoutbuilder.data.domain.GroupExercise
import com.everlog.android.workoutbuilder.data.domain.getWeight
import com.everlog.android.workoutbuilder.data.domain.isComplete
import org.threeten.bp.DayOfWeek
import org.threeten.bp.Instant
import org.threeten.bp.ZoneId
import java.util.Date
import kotlin.math.max

fun Workout.getDurationMillis(): Long = completedDate - createdDate

fun Workout.getTotalExercises(): Int = groups.sumOf { it.exercises.size }

fun Workout.hasExercises(): Boolean = groups.isNotEmpty()

fun Workout.getTotalSets(): Int = groups.sumOf { group -> group.exercises.sumOf { it.sets.size } }

// Sets ticked so far. Each exercise in a super set counts separately.
fun Workout.getCompletedSetsCount(): Int = groups.sumOf { group ->
    group.exercises.sumOf { exercise -> exercise.sets.count { it.isComplete() } }
}

fun Workout.getTotalWeight(unit: WeightUnit): Float =
    groups.fold(0f) { total, group -> group.exercises.fold(total) { sum, exercise -> sum + exercise.getTotalWeight(unit) } }

fun Workout.hasWeight(): Boolean = getTotalWeight(WeightUnit.KILOGRAM) > 0

// The heaviest set of any exercise
fun Workout.getMaxWeight(unit: WeightUnit): Float = groups.fold(0f) { heaviest, group ->
    group.exercises.fold(heaviest) { most, exercise -> max(most, exercise.getBestSet(true).getWeight(unit)) }
}

// How many of its exercises are in each category
fun Workout.getCategoryCounts(): Map<String, Int> {
    val categories = HashMap<String, Int>()
    groups.forEach { group ->
        group.exercises.forEach { exercise ->
            val category = exercise.exercise!!.category!!
            categories[category] = (categories[category] ?: 0) + 1
        }
    }
    return categories
}

// Every entry of [exercise] across the workout's groups, or null when it isn't in it
fun Workout.findExercise(exercise: Exercise): List<GroupExercise>? =
    groups.flatMap { group -> group.exercises.filter { it.exercise?.uuid == exercise.uuid } }.takeIf { it.isNotEmpty() }

fun Workout.getExerciseUuids(): Set<String> = groups.flatMap { group -> group.exercises.mapNotNull { it.exercise?.uuid } }.toSet()

// Whether it was finished in [range], counted from now
fun Workout.inRange(range: RangeType, firstDayOfWeek: DayOfWeek): Boolean = when (range) {
    RangeType.TODAY -> Date().isSameDay(completedDate)
    RangeType.WEEK -> Date().isSameWeek(completedDate, firstDayOfWeek)
    RangeType.MONTH -> Date().isSameMonth(completedDate)
    RangeType.YEAR -> Date().isSameYear(completedDate)
    else -> true
}

// The day of the month it was finished on
fun Workout.getDay(): Int = Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().dayOfMonth
