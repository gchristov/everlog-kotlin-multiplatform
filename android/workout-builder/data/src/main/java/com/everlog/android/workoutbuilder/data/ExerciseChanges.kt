package com.everlog.android.workoutbuilder.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.clearPerformedStats
import com.everlog.android.workoutbuilder.data.convertPerformedStats

// Swaps the stored exercise for the library's or the user's current one, so a rename shows
fun RoutineExerciseDto.resolveExercise(exerciseMap: Map<String, ExerciseDto>) {
    exercise?.uuid?.let { uuid -> exerciseMap[uuid]?.let { exercise = it } }
}

fun ExerciseGroupDto.resolveExercises(exerciseMap: Map<String, ExerciseDto>) {
    exercises.forEach { it.resolveExercise(exerciseMap) }
}

// Replaces the group's copies of [exercise]. True when it had any.
fun ExerciseGroupDto.updateExercise(exercise: ExerciseDto): Boolean {
    var updated = false
    exercises.forEach {
        if (it.exercise?.uuid == exercise.uuid) {
            it.exercise = exercise
            updated = true
        }
    }
    return updated
}

fun RoutineExerciseDto.clearPerformedStats() {
    sets.forEach { it.clearPerformedStats() }
}

fun RoutineExerciseDto.convertPerformedStats() {
    sets.forEach { it.convertPerformedStats() }
}

fun ExerciseGroupDto.clearPerformedStats() {
    exercises.forEach { it.clearPerformedStats() }
}

fun ExerciseGroupDto.convertPerformedStats() {
    exercises.forEach { it.convertPerformedStats() }
}
