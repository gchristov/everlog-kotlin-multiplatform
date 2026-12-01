package com.everlog.android.plan.data.model

import com.everlog.android.common.data.model.workout.WorkoutDto
import java.io.Serializable

data class PlanStateDto (

        var totalWorkouts: Int = 0,
        var totalWorkoutTimeMS: Int = 0

) : Serializable {

    fun finishWorkout(workout: WorkoutDto) {
        totalWorkouts++
        totalWorkoutTimeMS += workout.getDurationMillis().toInt()
    }
}
