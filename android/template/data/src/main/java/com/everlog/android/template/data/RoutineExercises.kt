package com.everlog.android.template.data

import com.everlog.android.exercise.data.domain.Exercise
import com.everlog.android.workoutbuilder.data.domain.withCurrentExercises

// The template with each exercise as [current] has it now, by uuid, e.g. renamed. One [current] doesn't have
// keeps its copy.
fun Routine.withCurrentExercises(current: Map<String, Exercise>) = copy(groups = groups.map { it.withCurrentExercises(current) })
