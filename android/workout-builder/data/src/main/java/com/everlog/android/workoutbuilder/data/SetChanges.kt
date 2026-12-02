package com.everlog.android.workoutbuilder.data

import com.everlog.android.common.kotlin.UnitUtils.Companion.kgToLb
import com.everlog.android.common.kotlin.UnitUtils.Companion.lbToKg
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.model.SetDto

// The weight in [unit], or -1 when none was entered. It's stored in kg whatever the user's unit.
fun SetDto.getWeight(unit: WeightUnit): Float {
    val kg = weight ?: return -1f
    return if (unit == WeightUnit.KILOGRAM) kg else kgToLb(kg)
}

// Stores [value], given in [unit], in kg. Nothing or zero clears it.
fun SetDto.updateWeight(value: Float?, unit: WeightUnit) {
    weight = when {
        value == null -> null
        value <= 0 -> null
        unit == WeightUnit.KILOGRAM -> value
        else -> lbToKg(value)
    }
}

fun SetDto.clearWeight() {
    weight = null
}

// Clears what was done, keeping the targets
fun SetDto.clearPerformedStats() {
    clearStartDate()
    clearCompletedDate()
    clearWeight()
    clearReps()
    clearTime()
}

// Makes what was done the new targets, then clears it, e.g. when a finished workout becomes a template
fun SetDto.convertPerformedStats() {
    if (isRepsEntered()) {
        updateRequiredReps(getReps())
    }
    if (isTimeEntered()) {
        updateRequiredTimeSeconds(getTimeSeconds())
    }
    clearPerformedStats()
}
