package com.everlog.application.features

import android.content.Context
import com.everlog.android.workout.log.WorkoutLogAlerts
import com.everlog.android.workout.log.WorkoutLogNotification
import com.everlog.android.workout.notification.WorkoutNotificationState
import com.everlog.android.workout.notification.WorkoutService
import com.everlog.utils.SoundUtils
import com.everlog.utils.VibrationUtils
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppWorkoutLogNotification(private val context: Context) : WorkoutLogNotification {
    override fun start(shown: WorkoutNotificationState) = WorkoutService.start(context, shown)

    override fun stop() = WorkoutService.stop(context)

    override fun update(shown: WorkoutNotificationState) = WorkoutService.update(context, shown)

    override fun showRest(remainingPercent: Int, remainingSeconds: Int) =
        WorkoutService.showRest(context, remainingPercent, remainingSeconds)
}

@ContributesBinding(AppScope::class)
@Inject
class AppWorkoutLogAlerts(private val context: Context) : WorkoutLogAlerts {
    override fun timerRanOut() {
        SoundUtils.playTimerSound(context)
        VibrationUtils.vibrate(context)
    }
}
