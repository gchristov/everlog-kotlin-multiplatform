package com.everlog.android.exercise.data

import com.everlog.android.common.data.model.exercise.ExerciseDto

// One of the user's own exercises, which they can edit and delete
fun ExerciseDto.isEditable(userId: String?): Boolean = createdByUserId == userId
