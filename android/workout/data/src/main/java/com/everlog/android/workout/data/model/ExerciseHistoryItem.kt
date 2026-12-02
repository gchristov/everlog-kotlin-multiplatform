package com.everlog.android.workout.data.model

import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import java.io.Serializable

data class ExerciseHistoryItem (

        var exercise: RoutineExerciseDto? = null,
        var workout: WorkoutDto? = null

) : Serializable