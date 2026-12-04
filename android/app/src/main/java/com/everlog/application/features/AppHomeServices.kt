package com.everlog.application.features

import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.home.screen.HomeServices
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.notification.WorkoutService
import com.everlog.utils.FCMUtils
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppHomeServices(private val workouts: WorkoutManager) : HomeServices {

    // Every workout gets a uuid as it starts; a saved copy without one can't be resumed
    override fun ongoingWorkout(): Workout? = workouts.ongoingWorkout()?.takeIf { it.uuid != null }?.toWorkout()

    override fun discardOngoingWorkout() {
        workouts.clearOngoingWorkout()
        // Removes the notification if the process was killed mid-workout and Android hasn't restarted the service
        // yet, which removes it too
        WorkoutService.stop(AppContext)
    }

    override fun refreshPushToken() {
        FCMUtils.refreshFCMToken()
    }
}
