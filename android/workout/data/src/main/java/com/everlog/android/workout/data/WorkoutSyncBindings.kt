package com.everlog.android.workout.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@ContributesTo(AppScope::class)
@BindingContainer
object WorkoutSyncBindings {
    // The workouts each due sync reads again: the 1RM window set suggestions use (90 days). Older ones sync with the
    // full history, weekly.
    @Provides
    @WorkoutSyncMonths
    fun workoutSyncMonths(): Int = 3
}
