package com.everlog.android.template.data.store

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.exercise.data.ExerciseLookup
import com.everlog.android.template.data.getExerciseUuids
import com.everlog.android.template.data.resolveExercises

/**
 * Shows a routine's or workout's exercises as they are now, e.g. renamed or with a new image, rather than the copies
 * saved in it. One the lookup doesn't have keeps its saved copy.
 */
class RoutineDecorator(private val lookup: ExerciseLookup = exerciseLookup.value) {

    companion object {
        // Set by the app at startup. Built when first used: building it opens Firestore, which mustn't happen before
        // the app has configured it.
        lateinit var exerciseLookup: Lazy<ExerciseLookup>
    }

    fun decorate(routine: RoutineDto) {
        routine.resolveExercises(lookup.find(routine.getExerciseUuids()))
    }

    fun decorate(workout: WorkoutDto) {
        workout.routine?.let { decorate(it) }
    }
}
