package com.everlog.android.workout.setsuggestions

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.settings.data.MuscleGoal

/**
 * The setting the screen changes, stored as the muscle goal.
 */
interface SetSuggestionsSettings {
    fun muscleGoal(): MuscleGoal

    fun setMuscleGoal(goal: MuscleGoal)

    fun weightUnit(): WeightUnit
}
