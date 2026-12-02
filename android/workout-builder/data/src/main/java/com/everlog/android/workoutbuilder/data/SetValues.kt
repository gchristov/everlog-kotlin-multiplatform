package com.everlog.android.workoutbuilder.data

// What a set shows: its reps or its time, and its weight in kg when it has one
data class SetValues(
    val reps: Int? = null,
    val timeSeconds: Int? = null,
    val weightKg: Float? = null,
)
