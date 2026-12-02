package com.everlog.android.workoutbuilder.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetType

fun ExerciseGroupDto.getSetType(): SetType = SetType.valueOf(type!!)

// The most sets any of its exercises has: in a superset or circuit they can differ
fun ExerciseGroupDto.getTotalSetsCount(): Int = exercises.maxOfOrNull { it.sets.size } ?: 0

// The exercises that have a set at [setIndex]: one round of a superset or circuit
fun ExerciseGroupDto.getExercisesForSetIndex(setIndex: Int): List<RoutineExerciseDto> =
    exercises.filter { setIndex >= 0 && setIndex < it.sets.size }

// The group's entries for [exercise], or null when there are none or, given a [setType], the group is another type
fun ExerciseGroupDto.findExercise(exercise: ExerciseDto, setType: String?): List<RoutineExerciseDto>? {
    if (setType != null && !setType.equals(type, ignoreCase = true)) return null
    return exercises.filter { it.exercise?.uuid == exercise.uuid }.takeIf { it.isNotEmpty() }
}

fun ExerciseGroupDto.getExerciseUuids(): Set<String> = exercises.mapNotNullTo(HashSet()) { it.exercise?.uuid }
