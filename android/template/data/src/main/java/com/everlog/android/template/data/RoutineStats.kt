package com.everlog.android.template.data

import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workoutbuilder.data.getExerciseUuids
import com.everlog.android.workoutbuilder.data.getTotalSetsCount

fun RoutineDto.getTotalExercises(): Int = exerciseGroups.sumOf { it.exercises.size }

fun Routine.getTotalExercises(): Int = groups.sumOf { it.exercises.size }

// Rounds: a superset's sets count once
fun RoutineDto.getTotalSets(): Int = exerciseGroups.sumOf { it.getTotalSetsCount() }

// A template without exercises can't be started
fun RoutineDto.canBePerformed(): Boolean = getTotalExercises() > 0

// The rest after each set, read from its first group; -1 for a template without exercises
fun RoutineDto.getRestTimeSeconds(): Int = if (canBePerformed()) exerciseGroups.first().restTimeSeconds else -1

fun RoutineDto.getExerciseUuids(): Set<String> = exerciseGroups.flatMapTo(HashSet()) { it.getExerciseUuids() }
