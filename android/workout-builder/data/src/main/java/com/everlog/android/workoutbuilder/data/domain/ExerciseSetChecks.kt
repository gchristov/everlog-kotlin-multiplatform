package com.everlog.android.workoutbuilder.data.domain

import com.everlog.android.common.kotlin.UnitUtils
import com.everlog.android.common.kotlin.WeightUnit

// What a set holds. A missing value counts as not entered, as do reps and weights of 0 or less.

fun ExerciseSet.isRequiredRepsEntered(): Boolean = (requiredReps ?: 0) > 0

fun ExerciseSet.isRepsEntered(): Boolean = (reps ?: 0) > 0

fun ExerciseSet.isWeightEntered(): Boolean = (weightKg ?: 0f) > 0

fun ExerciseSet.isTimeEntered(): Boolean = timeSeconds != null

fun ExerciseSet.isRequiredTimeEntered(): Boolean = requiredTimeSeconds != null

fun ExerciseSet.isRepBased(): Boolean = isRequiredRepsEntered() || isRepsEntered()

fun ExerciseSet.isTimeBased(): Boolean = isRequiredTimeEntered() || isTimeEntered()

// Neither reps nor a time was done, so it's saved as skipped. Weight on its own doesn't count.
fun ExerciseSet.isWithoutData(): Boolean = !isRepsEntered() && !isTimeEntered()

// Ticked during a workout
fun ExerciseSet.isComplete(): Boolean = (completedDate ?: 0) > 0

// Heavier, or with [compareWeight] off, more reps
fun ExerciseSet.isBetterThan(other: ExerciseSet?, compareWeight: Boolean): Boolean = when {
    other == null -> false
    compareWeight -> (weightKg ?: -1f) > (other.weightKg ?: -1f)
    else -> (reps ?: -1) > (other.reps ?: -1)
}

// In [unit]; -1 without a weight
fun ExerciseSet.getWeight(unit: WeightUnit): Float {
    val kg = weightKg ?: return -1f
    return if (unit == WeightUnit.KILOGRAM) kg else UnitUtils.kgToLb(kg)
}
