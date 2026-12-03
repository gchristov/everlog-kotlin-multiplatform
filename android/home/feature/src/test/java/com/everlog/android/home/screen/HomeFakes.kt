package com.everlog.android.home.screen

import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto

internal class FakeHomeServices : HomeServices {
    var ongoing: WorkoutDto? = null
    var started = 0
    var discarded = 0

    // Read as the app reads the saved workout
    override fun ongoingWorkout() = ongoing?.takeIf { it.uuid != null }?.toWorkout()

    override fun discardOngoingWorkout() {
        discarded++
        ongoing = null
    }

    override fun onStarted() {
        started++
    }

    override fun onDestroyed() = Unit
}
