package com.everlog.android.workout.data.store

import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.kotlin.di.CommonGraph
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.workout.data.model.WorkoutDto

// The workout stores, one of each until destroy(). Test Lab runs keep workouts in memory, so robots don't create data.
object WorkoutStores {

    // Set by the app at startup, until the app's graph builds the stores
    lateinit var session: UserSession

    private var workouts: CollectionStore<WorkoutDto>? = null
    private var workout: DocumentStore<WorkoutDto>? = null

    @JvmStatic
    @Synchronized
    fun workoutsStore(): CollectionStore<WorkoutDto> =
        workouts ?: (if (inMemory()) UserWorkoutsInMemoryStore() else UserWorkoutsStore(session)).also { workouts = it }

    @JvmStatic
    @Synchronized
    fun workoutStore(): DocumentStore<WorkoutDto> =
        workout ?: (if (inMemory()) UserWorkoutInMemoryStore() else UserWorkoutStore(session)).also { workout = it }

    // The list it holds shows its exercises as they are now, e.g. once they've loaded late
    @Synchronized
    fun redecorate() {
        workouts?.redecorate()
    }

    @JvmStatic
    @Synchronized
    fun destroy() {
        workouts?.destroy()
        workouts = null
        workout?.destroy()
        workout = null
    }

    private fun inMemory() = AppContext.appGraph<CommonGraph>().testLab.isRun()
}
