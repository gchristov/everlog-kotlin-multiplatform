package com.everlog.android.workout.data.domain

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workout.data.domain.estimate1RM
import com.everlog.android.workoutbuilder.data.SetValues
import com.everlog.android.workoutbuilder.data.domain.ExerciseSet
import com.everlog.android.workoutbuilder.data.domain.GroupExercise
import com.everlog.android.workoutbuilder.data.domain.getWeight
import com.everlog.android.workoutbuilder.data.domain.isBetterThan
import com.everlog.android.workoutbuilder.data.domain.isRepBased
import com.everlog.android.workoutbuilder.data.domain.isRepsEntered
import com.everlog.android.workoutbuilder.data.domain.isTimeBased
import com.everlog.android.workoutbuilder.data.domain.isTimeEntered
import com.everlog.android.workoutbuilder.data.domain.isWeightEntered
import com.everlog.android.workoutbuilder.data.domain.isWithoutData

// 1RM formulas are only reliable up to ~10 reps, beyond that they wildly overestimate
private const val ORM_MAX_REPS = 10

// The sets with reps or a time done, leaving out the ones saved as skipped
fun GroupExercise.getSetsWithData(): List<ExerciseSet> = sets.filter { !it.isWithoutData() }

// Weight times reps for each set with a weight, or the weight alone for a set without reps
fun GroupExercise.getTotalWeight(unit: WeightUnit): Float = sets
    .filter { it.isWeightEntered() }
    .fold(0f) { total, set -> total + if (set.isRepsEntered()) set.reps!! * set.getWeight(unit) else set.getWeight(unit) }

fun GroupExercise.getTotalReps(): Int = sets.filter { it.isRepsEntered() }.sumOf { it.reps!! }

fun GroupExercise.getTotalTimeSeconds(): Int = sets.filter { it.isTimeBased() }.sumOf { it.timeSeconds ?: 0 }

// The heaviest set, or with [compareWeight] off the one with the most reps; the first one on a tie
fun GroupExercise.getBestSet(compareWeight: Boolean): ExerciseSet {
    var best = sets.firstOrNull()
    sets.forEach {
        if (it.isBetterThan(best, compareWeight)) {
            best = it
        }
    }
    return best ?: ExerciseSet()
}

/**
 * The exercise's 1RM in [unit], estimated from its heaviest set that has weight and at most [ORM_MAX_REPS] reps,
 * or 0 without such a set.
 */
fun GroupExercise.estimated1RM(unit: WeightUnit): Float {
    val heaviestSet = sets
        .filter { it.isWeightEntered() && (it.reps ?: -1) in 1..ORM_MAX_REPS }
        .maxByOrNull { it.getWeight(unit) }
        ?: return 0f
    return estimate1RM(heaviestSet.getWeight(unit), heaviestSet.reps!!)
}

/**
 * What the set shows: its reps or its time, with its weight when one was entered. With [useTemplate], a value
 * not entered yet shows the template's target instead.
 */
fun ExerciseSet.summaryValues(useTemplate: Boolean): SetValues {
    val weightKg = weightKg?.takeIf { isWeightEntered() }
    return when {
        isRepBased() -> SetValues(reps = if (isRepsEntered() || !useTemplate) reps ?: -1 else requiredReps ?: 0, weightKg = weightKg)
        isTimeBased() -> SetValues(
            timeSeconds = if (isTimeEntered() || !useTemplate) timeSeconds ?: 0 else requiredTimeSeconds ?: 0,
            weightKg = weightKg,
        )
        else -> SetValues()
    }
}
