package com.everlog.android.workoutbuilder.data.domain

import com.everlog.android.exercise.data.domain.Exercise

// The group with each exercise as [current] has it now, by uuid, e.g. renamed. One [current] doesn't have
// keeps its copy.
fun ExerciseGroup.withCurrentExercises(current: Map<String, Exercise>) = copy(
    exercises = exercises.map { entry -> entry.exercise?.uuid?.let(current::get)?.let { entry.copy(exercise = it) } ?: entry },
)
