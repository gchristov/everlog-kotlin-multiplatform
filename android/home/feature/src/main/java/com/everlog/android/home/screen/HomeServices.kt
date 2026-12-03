package com.everlog.android.home.screen

import com.everlog.android.workout.data.domain.Workout

// What the Compose Home needs from the app, which the app binds
interface HomeServices {
    fun ongoingWorkout(): Workout?

    // Ends the ongoing workout without saving it, and its notification
    fun discardOngoingWorkout()

    // Once, when Home opens: the push token, pending exercise image uploads, and the launch count
    fun onStarted()

    // Each time Home comes to the front: no app use reminder while it's open, and fresh Remote Config
    fun onResumed()

    // Home going to the back: the app use reminder for if the user doesn't come back
    fun onPaused()

    // Home closing: the old data stores' listeners go
    fun onDestroyed()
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
