package com.everlog.android.home.screen

import com.everlog.android.workout.data.domain.Workout

// What the Compose Home needs from the app, which the app binds
interface HomeServices {
    fun ongoingWorkout(): Workout?

    // Ends the ongoing workout without saving it, and its notification
    fun discardOngoingWorkout()

    // Once, when Home opens
    fun refreshPushToken()
}

// Play's in-app updates, which Home checks for as it comes to the front
interface HomeAppUpdates {
    fun check()

    // Play's update flow finished with [resultCode]
    fun onFlowResult(resultCode: Int)

    // Installs the downloaded update, which restarts the app
    fun restart()

    fun release()
}
