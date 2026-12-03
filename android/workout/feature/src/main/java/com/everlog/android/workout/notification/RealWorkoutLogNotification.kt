package com.everlog.android.workout.notification

import android.content.Context
import com.everlog.android.workout.log.WorkoutLogNotification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealWorkoutLogNotification(private val context: Context) : WorkoutLogNotification {
    override fun start(shown: WorkoutNotificationState) = WorkoutService.start(context, shown)

    override fun stop() = WorkoutService.stop(context)

    override fun update(shown: WorkoutNotificationState) = WorkoutService.update(context, shown)

    override fun showRest(remainingPercent: Int, remainingSeconds: Int) =
        WorkoutService.showRest(context, remainingPercent, remainingSeconds)
}
