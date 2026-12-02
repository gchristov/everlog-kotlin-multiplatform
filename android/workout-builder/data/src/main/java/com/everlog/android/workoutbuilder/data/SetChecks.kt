package com.everlog.android.workoutbuilder.data

import com.everlog.android.workoutbuilder.data.model.SetDto

fun SetDto.isRequiredRepsEntered(): Boolean = getRequiredReps() > 0

fun SetDto.isRepsEntered(): Boolean = getReps() > 0

fun SetDto.isWeightEntered(): Boolean = (weight ?: -1f) > 0

fun SetDto.isRepBased(): Boolean = isRequiredRepsEntered() || isRepsEntered()

fun SetDto.isTimeBased(): Boolean = isRequiredTimeEntered() || isTimeEntered()

// Neither reps nor a time was done, so it's saved as skipped. Weight on its own doesn't count.
fun SetDto.isWithoutData(): Boolean = !isRepsEntered() && !isTimeEntered()

// Ticked during a workout
fun SetDto.isComplete(): Boolean = getCompletedDate() > 0

// No reps or time, done or as a target
fun SetDto.isEmpty(): Boolean = !isRepBased() && !isTimeBased()

// Heavier, or with [compareWeight] off, more reps
fun SetDto.isBetterThan(other: SetDto?, compareWeight: Boolean): Boolean = when {
    other == null -> false
    compareWeight -> (weight ?: -1f) > (other.weight ?: -1f)
    else -> getReps() > other.getReps()
}
