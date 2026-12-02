package com.everlog.android.workout.data

import com.everlog.android.common.kotlin.format.SetValues
import com.everlog.android.workoutbuilder.data.isRepBased
import com.everlog.android.workoutbuilder.data.isRepsEntered
import com.everlog.android.workoutbuilder.data.isTimeBased
import com.everlog.android.workoutbuilder.data.isWeightEntered
import com.everlog.android.workoutbuilder.data.model.SetDto

/**
 * What the set shows: its reps or its time, with its weight when one was entered. With [useTemplate], a value
 * not entered yet shows the template's target instead.
 */
fun SetDto.summaryValues(useTemplate: Boolean): SetValues {
    val weightKg = weight?.takeIf { isWeightEntered() }
    return when {
        isRepBased() -> SetValues(reps = if (isRepsEntered() || !useTemplate) getReps() else getRequiredReps(), weightKg = weightKg)
        isTimeBased() -> SetValues(timeSeconds = if (isTimeEntered() || !useTemplate) getTimeSeconds() else getRequiredTimeSeconds(), weightKg = weightKg)
        else -> SetValues()
    }
}
