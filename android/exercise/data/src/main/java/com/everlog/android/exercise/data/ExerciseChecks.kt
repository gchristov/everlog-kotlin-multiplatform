package com.everlog.android.exercise.data

import com.everlog.android.exercise.data.model.ExerciseDto

// One of the user's own exercises, which they can edit and delete
fun ExerciseDto.isEditable(userId: String?): Boolean = createdByUserId == userId
