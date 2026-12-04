package com.everlog.android.workout.data

import com.everlog.android.common.data.store.OnStoreItemsListener
import com.everlog.android.exercise.data.ExerciseCopies
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.template.data.updateExercise
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.store.WorkoutStores
import com.google.firebase.firestore.SetOptions
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import timber.log.Timber

/**
 * Copies an edited exercise into the templates and workouts that hold it, in the background. A newer edit cancels the
 * copying of the one before.
 */
@ContributesBinding(AppScope::class)
@Inject
class RealExerciseCopies(
    private val templates: TemplateStores,
    private val workouts: WorkoutStores,
) : ExerciseCopies {

    override fun update(exercise: ExerciseDto) {
        previous?.cancel()
        previous = CopyThread(exercise).also { it.start() }
    }

    private inner class CopyThread(private val changedExercise: ExerciseDto) : Thread() {
        @Volatile
        private var cancelled = false

        fun cancel() {
            cancelled = true
        }

        override fun run() {
            Timber.tag(TAG).i("Starting migration in background")
            copyIntoRoutines()
            copyIntoHistory()
        }

        private fun copyIntoRoutines() {
            Timber.tag(TAG).i("Running routines migration")
            templates.routinesStore().getItems(object : OnStoreItemsListener<RoutineDto> {
                override fun onItemsLoaded(items: List<RoutineDto>, fromCache: Boolean) {
                    for (routine in items) {
                        if (cancelled) {
                            Timber.tag(TAG).i("Cancelled")
                            return
                        }
                        if (routine.updateExercise(changedExercise)) {
                            Timber.tag(TAG).d("Found matching routine, saving")
                            templates.routineStore().create(routine, SetOptions.merge())
                        }
                    }
                    Timber.tag(TAG).i("Finished routines migration")
                }

                override fun onItemsLoadingError(throwable: Throwable) {
                    Timber.tag(TAG).e("Failed to fetch routines: error=%s", throwable.message)
                }
            })
        }

        private fun copyIntoHistory() {
            Timber.tag(TAG).i("Running history migration")
            workouts.workoutsStore().getItems(object : OnStoreItemsListener<WorkoutDto> {
                override fun onItemsLoaded(items: List<WorkoutDto>, fromCache: Boolean) {
                    for (workout in items) {
                        if (cancelled) {
                            Timber.tag(TAG).i("Cancelled")
                            return
                        }
                        if (workout.updateExercise(changedExercise)) {
                            Timber.tag(TAG).d("Found matching history item, saving")
                            workouts.workoutStore().create(workout, SetOptions.merge())
                        }
                    }
                    Timber.tag(TAG).i("Finished history migration")
                }

                override fun onItemsLoadingError(throwable: Throwable) {
                    Timber.tag(TAG).e("Failed to fetch history: error=%s", throwable.message)
                }
            })
        }
    }

    private companion object {
        const val TAG = "ExerciseCopies"

        // Process-wide, so a newer edit cancels the copying of the one before
        @Volatile
        private var previous: CopyThread? = null
    }
}
