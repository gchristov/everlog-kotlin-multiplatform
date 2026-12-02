package com.everlog.android.workout.data

import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.isRepsEntered
import com.everlog.android.workoutbuilder.data.isRequiredRepsEntered

// Fills in the template's reps and time where nothing was entered, so a set ticked as it is counts them
fun WorkoutDto.prefillRequiredMetrics() {
    getExerciseGroups().forEach { group ->
        group.exercises.forEach { exercise ->
            exercise.sets.forEach { set ->
                if (!set.isRepsEntered() && set.isRequiredRepsEntered()) {
                    set.updateReps(set.getRequiredReps())
                }
                if (!set.isTimeEntered() && set.isRequiredTimeEntered()) {
                    set.updateTimeSeconds(set.getRequiredTimeSeconds())
                }
            }
        }
    }
}

