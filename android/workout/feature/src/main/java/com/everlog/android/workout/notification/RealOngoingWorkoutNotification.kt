package com.everlog.android.workout.notification

import android.content.Context
import com.everlog.android.workout.data.notification.OngoingWorkoutNotification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealOngoingWorkoutNotification(private val context: Context) : OngoingWorkoutNotification {
    override fun stop() = WorkoutService.stop(context)
}
