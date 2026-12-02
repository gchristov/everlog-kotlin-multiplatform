package com.everlog.android.workout.data.domain

import com.everlog.android.workoutbuilder.data.domain.ExerciseGroup

data class Workout(
    val uuid: String,
    val name: String?,
    val createdDate: Long,
    // 0 until it's finished
    val completedDate: Long,
    // Started from one of the user's templates, rather than an empty workout
    val fromTemplate: Boolean,
    val note: String?,
    val template: WorkoutTemplate?,
    val groups: List<ExerciseGroup>,
)

// The template a workout was started from. Saving the workout as a template keeps its uuid and created date, so
// it replaces that template and keeps its place among the user's templates.
data class WorkoutTemplate(
    val uuid: String?,
    val createdDate: Long,
)
