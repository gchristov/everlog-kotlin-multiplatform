package com.everlog.application.features

import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.Utils
import com.everlog.android.home.screen.HomeServices
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.notification.WorkoutService
import com.everlog.application.EverlogApplication
import com.everlog.data.datastores.AppDatastore
import com.everlog.managers.AppUsageReminderManager
import com.everlog.managers.RemoteConfigManager
import com.everlog.managers.apprate.AppLaunchManager
import com.everlog.utils.FCMUtils
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppHomeServices : HomeServices {

    // Every workout gets a uuid as it starts; a saved copy without one can't be resumed
    override fun ongoingWorkout(): Workout? = WorkoutManager.manager.ongoingWorkout()?.takeIf { it.uuid != null }?.toWorkout()

    override fun discardOngoingWorkout() {
        WorkoutManager.manager.clearOngoingWorkout()
        // Removes the notification if the process was killed mid-workout and Android hasn't restarted the service
        // yet, which removes it too
        WorkoutService.stop(AppContext)
    }

    override fun onStarted() {
        FCMUtils.refreshFCMToken()
        Utils.runInBackground {
            EverlogApplication.graph.exerciseImageStorage.resumePendingUploads()
            // Counts the launch, for the rating prompt
            AppLaunchManager.manager.launchApp()
        }
    }

    override fun onResumed() {
        AppUsageReminderManager.cancel()
        RemoteConfigManager.manager.refreshAppConfig()
    }

    override fun onPaused() {
        AppUsageReminderManager.schedule()
    }

    override fun onDestroyed() {
        AppDatastore.destroy()
    }

}
