package com.everlog.android.exercise.picker

import com.everlog.android.exercise.data.model.library.LibraryExercise
import com.everlog.android.exercise.data.model.library.toELExercise
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetType

/**
 * The picks as exercise groups: one per exercise, or one for all of them when they're linked as a superset or another
 * multi-exercise set.
 */
internal fun PickerResult.toExerciseGroups(): List<ExerciseGroupDto> {
    if (setType != SetType.SINGLE) {
        val group = ExerciseGroupDto.buildDefault(setType)
        exercises.forEach { group.exercises.add(RoutineExerciseDto.buildRoutineExercise(it.toELExercise())) }
        return listOf(group)
    }
    return exercises.map { exercise ->
        ExerciseGroupDto.buildDefault(setType).apply { this.exercises.add(RoutineExerciseDto.buildRoutineExercise(exercise.toELExercise())) }
    }
}
