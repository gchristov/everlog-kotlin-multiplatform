package com.everlog.android.template.data

import com.everlog.android.workoutbuilder.data.domain.ExerciseGroup

// A workout template as the user saved it
data class Routine(
    val uuid: String,
    val name: String?,
    val createdDate: Long,
    val groups: List<ExerciseGroup>,
)
