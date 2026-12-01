package com.everlog.android.workoutbuilder.data

import com.everlog.android.common.data.model.exercise.RoutineExerciseDto

fun RoutineExerciseDto.getName(): String? = exercise!!.name

fun RoutineExerciseDto.getCategory(): String? = exercise!!.category
