package com.everlog.android.workout.exercisegroups.adapter

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.clearWeight
import com.everlog.android.workoutbuilder.data.getWeight
import com.everlog.android.workoutbuilder.data.isEmpty
import com.everlog.android.workoutbuilder.data.isRepBased
import com.everlog.android.workoutbuilder.data.isRepsEntered
import com.everlog.android.workoutbuilder.data.isTimeBased
import com.everlog.android.workoutbuilder.data.isWeightEntered
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.updateWeight

// The exercise groups editor's − and + buttons. Stepping up from nothing starts at 1; down to zero or below clears it.

internal fun SetDto.modifyWeight(offset: Float, unit: WeightUnit) {
    val next = getWeight(unit) + offset
    when {
        next > 0 -> updateWeight(next, unit)
        !isWeightEntered() && offset > 0 -> updateWeight(1f, unit)
        else -> clearWeight()
    }
}

internal fun SetDto.modifyReps(offset: Int) {
    val next = getReps() + offset
    when {
        next > 0 -> updateReps(next)
        !isRepsEntered() && offset > 0 -> updateReps(1)
        else -> clearReps()
    }
}

// Reps and time are separate: a set without either shows reps
internal fun SetDto.canShowRepOptions(): Boolean = isEmpty() || isRepBased()

internal fun SetDto.canShowTimeOptions(): Boolean = !isEmpty() && isTimeBased()
