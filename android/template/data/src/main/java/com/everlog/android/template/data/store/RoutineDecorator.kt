package com.everlog.android.template.data.store

import com.everlog.android.exercise.data.ExerciseLookup
import com.everlog.android.template.data.getExerciseUuids
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.resolveExercises
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

/**
 * Shows a routine's exercises as they are now, e.g. renamed or with a new image, rather than the copies saved in it.
 * One the lookup doesn't have keeps its saved copy. A workout's exercises are in its routine.
 */
@SingleIn(AppScope::class)
@Inject
class RoutineDecorator(
    // Built when first used: building it opens Firestore, which mustn't happen before the app has configured it
    private val lookup: Lazy<ExerciseLookup>,
) {
    fun decorate(routine: RoutineDto) {
        routine.resolveExercises(lookup.value.find(routine.getExerciseUuids()))
    }

    // [action] runs when the exercises arrive after decorating had to go without them, to decorate again
    fun onLateArrival(action: () -> Unit) = lookup.value.onLateArrival(action)
}
