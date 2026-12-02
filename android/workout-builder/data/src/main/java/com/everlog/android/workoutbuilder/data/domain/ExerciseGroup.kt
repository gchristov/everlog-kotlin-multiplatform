package com.everlog.android.workoutbuilder.data.domain

import com.everlog.android.exercise.data.domain.Exercise

// Exercises done together: one on its own, or a superset or circuit going round them in turn
data class ExerciseGroup(
    val uuid: String?,
    // SetType's name, e.g. "SUPER"
    val type: String?,
    val restSeconds: Int,
    val exercises: List<GroupExercise>,
)

data class GroupExercise(
    val uuid: String?,
    val exercise: Exercise?,
    val sets: List<ExerciseSet>,
)

// A set's target, what was done and when. A template's sets hold only targets.
data class ExerciseSet(
    val requiredReps: Int? = null,
    val reps: Int? = null,
    val requiredTimeSeconds: Int? = null,
    val timeSeconds: Int? = null,
    val weightKg: Float? = null,
    val startedDate: Long? = null,
    val completedDate: Long? = null,
)
