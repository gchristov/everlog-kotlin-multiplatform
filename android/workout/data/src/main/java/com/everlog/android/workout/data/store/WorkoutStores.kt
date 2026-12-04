package com.everlog.android.workout.data.store

import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.workout.data.model.WorkoutDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// The workout stores, one of each until destroy(). Test Lab runs keep workouts in memory, so robots don't create data.
@SingleIn(AppScope::class)
@Inject
class WorkoutStores(
    private val session: UserSession,
    private val testLab: TestLab,
    private val decorator: RoutineDecorator,
) {
    private var workouts: CollectionStore<WorkoutDto>? = null
    private var workout: DocumentStore<WorkoutDto>? = null

    @Synchronized
    fun workoutsStore(): CollectionStore<WorkoutDto> = workouts ?: (
        if (testLab.isRun()) UserWorkoutsInMemoryStore(decorator) else UserWorkoutsStore(session, decorator)
    ).also {
        workouts = it
        // The list it holds shows its exercises as they are now, e.g. once they've loaded late
        decorator.onLateArrival { redecorate() }
    }

    @Synchronized
    fun workoutStore(): DocumentStore<WorkoutDto> =
        workout ?: (if (testLab.isRun()) UserWorkoutInMemoryStore(decorator) else UserWorkoutStore(session, decorator, testLab)).also { workout = it }

    @Synchronized
    fun destroy() {
        workouts?.destroy()
        workouts = null
        workout?.destroy()
        workout = null
    }

    @Synchronized
    private fun redecorate() {
        workouts?.redecorate()
    }
}
