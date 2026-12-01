package com.everlog.android.common.data.model.exercise

import com.everlog.android.common.data.model.workout.WorkoutDto
import java.io.Serializable

data class ExerciseHistoryItem (

        var exercise: RoutineExerciseDto? = null,
        var workout: WorkoutDto? = null

) : Serializable