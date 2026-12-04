package com.everlog.android.workout.data.notification

// The ongoing workout's notification, for screens outside the workout that end it
interface OngoingWorkoutNotification {
    // Removes it, also when the process was killed mid-workout and Android hasn't restarted its service yet
    fun stop()
}
