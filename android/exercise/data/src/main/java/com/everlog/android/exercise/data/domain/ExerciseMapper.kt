package com.everlog.android.exercise.data.domain

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.exercise.data.model.library.LibraryExercise
import com.everlog.android.exercise.data.model.library.toELExercise

fun ExerciseDto.toExercise() = Exercise(
    uuid = uuid,
    name = name,
    category = category,
    splitSides = splitSides,
    createdDate = createdDate,
    imageUrl = imageUrl,
    createdByUserId = createdByUserId,
    privateToUser = privateToUser,
)

fun Exercise.toDto() = ExerciseDto(
    uuid = uuid,
    name = name,
    category = category,
    splitSides = splitSides,
    createdDate = createdDate,
    imageUrl = imageUrl,
    createdByUserId = createdByUserId,
    privateToUser = privateToUser,
)

// The library's or the user's own exercise as templates and workouts keep a copy of it
fun LibraryExercise.toExercise() = toELExercise().toExercise()
