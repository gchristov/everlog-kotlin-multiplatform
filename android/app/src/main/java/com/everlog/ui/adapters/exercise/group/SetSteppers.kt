package com.everlog.ui.adapters.exercise.group

import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.clearWeight
import com.everlog.android.common.data.model.set.getWeight
import com.everlog.android.common.data.model.set.isEmpty
import com.everlog.android.common.data.model.set.isRepBased
import com.everlog.android.common.data.model.set.isRepsEntered
import com.everlog.android.common.data.model.set.isTimeBased
import com.everlog.android.common.data.model.set.isWeightEntered
import com.everlog.android.common.data.model.set.updateWeight
import com.everlog.android.common.kotlin.WeightUnit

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
