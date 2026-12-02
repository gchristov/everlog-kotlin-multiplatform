package com.everlog.android.workout.data.prefill

import com.everlog.android.common.kotlin.UnitUtils
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.WorkoutSet
import com.everlog.android.workoutbuilder.data.domain.getWeight
import com.everlog.android.workoutbuilder.data.domain.isRepsEntered
import com.everlog.android.workoutbuilder.data.domain.isTimeEntered
import com.everlog.android.workoutbuilder.data.domain.isWeightEntered
import com.everlog.android.workoutbuilder.data.domain.isWithoutData

/**
 * The set's empty values filled in from its exercise's [source]: the weight from the muscle goal's 1RM target, or
 * else from the last session's set at the same place ([index]), and reps or a time from that set.
 */
fun WorkoutSet.filledFrom(source: PrefillSource, index: Int, settings: PrefillSettings): WorkoutSet =
    withGoalWeight(source, settings).withLastSessionValues(source, index, settings.weightUnit)

/**
 * A set just added copied the previous set's values, targets included. The last session's set at its place
 * replaces them, when that set was logged.
 */
fun WorkoutSet.addedFilledFrom(source: PrefillSource, index: Int, settings: PrefillSettings): WorkoutSet {
    val last = source.lastSession?.exercise?.sets?.getOrNull(index)
    if (last == null || last.isWithoutData()) return this
    return copy(
        reps = null,
        timeSeconds = null,
        weightKg = null,
        requiredReps = null,
        requiredTimeSeconds = null,
        startedDate = null,
        completedDate = null,
    ).filledFrom(source, index, settings)
}

private fun WorkoutSet.withGoalWeight(source: PrefillSource, settings: PrefillSettings): WorkoutSet {
    if (!settings.muscleGoal.is1RMBased || source.orm <= 0 || hasWeight()) return this
    return copy(weightKg = kg(goalWeight(source.orm, settings.muscleGoal), settings.weightUnit))
}

private fun WorkoutSet.withLastSessionValues(source: PrefillSource, index: Int, unit: WeightUnit): WorkoutSet {
    val last = source.lastSession?.exercise?.sets?.getOrNull(index) ?: return this
    val weighed = if (!hasWeight() && last.isWeightEntered()) copy(weightKg = kg(last.getWeight(unit), unit)) else this
    // Reps and time replace each other, so only a set with neither, not even as a template target, takes one
    if (weighed.hasValue() || weighed.hasTarget()) return weighed
    return when {
        last.isRepsEntered() -> weighed.copy(mode = SetMode.Reps, reps = last.reps)
        last.isTimeEntered() -> weighed.copy(mode = SetMode.Time, timeSeconds = last.timeSeconds)
        else -> weighed
    }
}

private fun WorkoutSet.hasWeight(): Boolean = (weightKg ?: 0f) > 0

// The reps or time of the set's mode, as only those are saved
private fun WorkoutSet.hasValue(): Boolean = when (mode) {
    SetMode.Reps -> (reps ?: 0) > 0
    SetMode.Time -> timeSeconds != null
}

private fun WorkoutSet.hasTarget(): Boolean = when (mode) {
    SetMode.Reps -> (requiredReps ?: 0) > 0
    SetMode.Time -> requiredTimeSeconds != null
}

// The weight in kg, as sets store it. Nothing at 0 or below.
private fun kg(weight: Float, unit: WeightUnit): Float? = when {
    weight <= 0 -> null
    unit == WeightUnit.KILOGRAM -> weight
    else -> UnitUtils.lbToKg(weight)
}
