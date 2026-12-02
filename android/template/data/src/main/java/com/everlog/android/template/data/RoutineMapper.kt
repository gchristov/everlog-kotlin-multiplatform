package com.everlog.android.template.data

import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workoutbuilder.data.domain.toDto
import com.everlog.android.workoutbuilder.data.domain.toExerciseGroup

fun RoutineDto.toRoutine() = Routine(
    uuid = uuid!!,
    name = name,
    createdDate = createdDate,
    groups = exerciseGroups.map { it.toExerciseGroup() },
)

fun Routine.toDto() = RoutineDto(
    uuid = uuid,
    name = name,
    exerciseGroups = groups.map { it.toDto() }.toMutableList(),
    createdDate = createdDate,
)
