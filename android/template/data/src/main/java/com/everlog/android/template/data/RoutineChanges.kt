package com.everlog.android.template.data

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.clearPerformedStats
import com.everlog.android.common.data.model.exercise.convertPerformedStats
import com.everlog.android.common.data.model.exercise.resolveExercises
import com.everlog.android.common.data.model.exercise.updateExercise

// Shows the library's or the user's current version of each exercise, so a rename shows
fun RoutineDto.resolveExercises(exerciseMap: Map<String, ExerciseDto>) {
    exerciseGroups.forEach { it.resolveExercises(exerciseMap) }
}

// Replaces its copies of [exercise]. True when it had any.
fun RoutineDto.updateExercise(exercise: ExerciseDto): Boolean {
    var updated = false
    exerciseGroups.forEach {
        if (it.updateExercise(exercise)) {
            updated = true
        }
    }
    return updated
}

// Clears what was done, keeping the targets, e.g. for a new workout from a template
fun RoutineDto.clearPerformedStats() {
    exerciseGroups.forEach { it.clearPerformedStats() }
}

// Makes what was done the new targets, e.g. when a finished workout is saved as a template
fun RoutineDto.convertPerformedStats() {
    exerciseGroups.forEach { it.convertPerformedStats() }
}
