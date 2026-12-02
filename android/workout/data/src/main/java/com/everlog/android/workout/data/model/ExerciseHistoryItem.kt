package com.everlog.android.workout.data.model

import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import java.io.Serializable

data class ExerciseHistoryItem (

        var exercise: RoutineExerciseDto? = null,
        var workout: WorkoutDto? = null

) : Serializable