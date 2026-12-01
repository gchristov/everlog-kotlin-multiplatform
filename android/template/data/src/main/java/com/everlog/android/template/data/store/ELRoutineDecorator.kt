package com.everlog.android.template.data.store

import com.everlog.android.common.data.model.ELRoutine
import com.everlog.android.common.data.model.workout.ELWorkout
import com.everlog.android.exercise.data.ExerciseLookup

/**
 * Shows a routine's or workout's exercises as they are now, e.g. renamed or with a new image, rather than the copies
 * saved in it. One the lookup doesn't have keeps its saved copy.
 */
class ELRoutineDecorator(private val lookup: ExerciseLookup = exerciseLookup.value) {

    companion object {
        // Set by the app at startup. Built when first used: building it opens Firestore, which mustn't happen before
        // the app has configured it.
        lateinit var exerciseLookup: Lazy<ExerciseLookup>
    }

    fun decorate(routine: ELRoutine) {
        routine.resolveExercises(lookup.find(routine.getExerciseUuids()))
    }

    fun decorate(workout: ELWorkout) {
        workout.resolveExercises(lookup.find(workout.getExerciseUuids()))
    }
}
