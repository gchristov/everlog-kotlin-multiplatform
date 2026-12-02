package com.everlog.android.exercise.data.domain

// An exercise as templates and workouts keep a copy of it: the library's or one the user made
data class Exercise(
    val uuid: String?,
    val name: String?,
    val category: String?,
    val splitSides: Boolean,
    val createdDate: Long,
    val imageUrl: String?,
    // Who made it, for the user's own exercises; null for the library's
    val createdByUserId: String?,
    val privateToUser: Boolean,
)
