package com.everlog.android.workoutbuilder.data.domain

import com.everlog.android.exercise.data.domain.toDto
import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto

// Maps exercise groups to and from what Firestore stores. Only the stored values come across: the ongoing
// workout's state (removed sets, suggestions, the rest timer) isn't part of a group.

fun List<ExerciseGroupDto>.toExerciseGroups(): List<ExerciseGroup> = map { it.toExerciseGroup() }

fun List<ExerciseGroup>.toDtos(): List<ExerciseGroupDto> = map { it.toDto() }

fun ExerciseGroupDto.toExerciseGroup() = ExerciseGroup(
    uuid = uuid,
    type = type,
    restSeconds = restTimeSeconds,
    exercises = exercises.map { it.toGroupExercise() },
)

fun ExerciseGroup.toDto() = ExerciseGroupDto(
    uuid = uuid,
    type = type,
    exercises = exercises.map { it.toDto() }.toMutableList(),
    restTimeSeconds = restSeconds,
)

fun RoutineExerciseDto.toGroupExercise() = GroupExercise(
    uuid = uuid,
    exercise = exercise?.toExercise(),
    sets = sets.map { it.toExerciseSet() },
)

fun GroupExercise.toDto() = RoutineExerciseDto(
    uuid = uuid,
    exercise = exercise?.toDto(),
    sets = sets.map { it.toDto() }.toMutableList(),
)

fun SetDto.toExerciseSet() = ExerciseSet(
    requiredReps = rawRequiredReps(),
    reps = rawReps(),
    requiredTimeSeconds = rawRequiredTimeSeconds(),
    timeSeconds = rawTimeSeconds(),
    // Older app versions saved a missing weight as -1
    weightKg = weight?.takeUnless { it < 0 },
    startedDate = rawStartedDate(),
    completedDate = rawCompletedDate(),
)

fun ExerciseSet.toDto() = SetDto(
    startedDate = startedDate,
    completedDate = completedDate,
    requiredReps = requiredReps,
    reps = reps,
    weight = weightKg,
    requiredTimeSeconds = requiredTimeSeconds,
    timeSeconds = timeSeconds,
)
