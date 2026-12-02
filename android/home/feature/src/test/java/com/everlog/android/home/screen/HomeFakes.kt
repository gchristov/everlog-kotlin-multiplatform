package com.everlog.android.home.screen

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto

internal class FakeHomeServices : HomeServices {
    var ongoing: WorkoutDto? = null
    var started = 0
    var resumed = 0
    var paused = 0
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

    override fun onResumed() {
        resumed++
    }

    override fun onPaused() {
        paused++
    }

    override fun onDestroyed() = Unit

    override fun appUpdates(context: Context, launcher: ActivityResultLauncher<IntentSenderRequest>, onReady: () -> Unit) =
        error("The activity asks for app updates, not the view-model or the screen")
}
