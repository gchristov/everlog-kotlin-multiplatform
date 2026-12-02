package com.everlog.android.workout.data.domain

import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.domain.toDto
import com.everlog.android.workoutbuilder.data.domain.toExerciseGroup

// A workout is stored with a copy of the template it was started from, which holds the workout's name and
// exercises; in the domain model they're the workout's own.

fun WorkoutDto.toWorkout() = Workout(
    uuid = uuid!!,
    name = routine?.name,
    createdDate = createdDate,
    completedDate = completedDate,
    fromTemplate = fromRoutine,
    note = note,
    // A copy without a uuid or date stores nothing about a template, only the workout's name and exercises
    template = routine?.takeIf { it.uuid != null || it.createdDate != 0L }?.let { WorkoutTemplate(it.uuid, it.createdDate) },
    groups = routine?.exerciseGroups.orEmpty().map { it.toExerciseGroup() },
)

fun Workout.toDto() = WorkoutDto(
    uuid = uuid,
    // Only a workout stored without one has neither a template, a name nor exercises
    routine = if (template == null && name == null && groups.isEmpty()) null else RoutineDto(
        uuid = template?.uuid,
        name = name,
        exerciseGroups = groups.map { it.toDto() }.toMutableList(),
        createdDate = template?.createdDate ?: 0,
    ),
    createdDate = createdDate,
    completedDate = completedDate,
    fromRoutine = fromTemplate,
    note = note,
)
