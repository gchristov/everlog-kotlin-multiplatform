package com.everlog.android.exercise.data.domain

import com.everlog.android.exercise.data.model.ExerciseDto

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
