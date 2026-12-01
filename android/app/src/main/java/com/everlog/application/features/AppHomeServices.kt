package com.everlog.application.features

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.Utils
import com.everlog.android.home.screen.HomeAppUpdates
import com.everlog.android.home.screen.HomeServices
import com.everlog.android.workout.notification.WorkoutService
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.application.EverlogApplication
import com.everlog.data.datastores.AppDatastore
import com.everlog.managers.AppUsageReminderManager
import com.everlog.managers.ErrorManager
import com.everlog.managers.RemoteConfigManager
import com.everlog.managers.analytics.AnalyticsManager
import com.everlog.managers.apprate.AppLaunchManager
import com.everlog.managers.appupdate.AppUpdateController
import com.everlog.utils.FCMUtils
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppHomeServices : HomeServices {

    override fun ongoingWorkout(): WorkoutDto? = WorkoutManager.manager.ongoingWorkout()

    override fun discardOngoingWorkout() {
        WorkoutManager.manager.clearOngoingWorkout()
        // Removes the notification if the process was killed mid-workout and Android hasn't restarted the service
        // yet, which removes it too
        WorkoutService.stop(AppContext)
    }

    override fun onStarted() {
        EverlogApplication.graph.userSession.user()?.id?.let { id ->
            AnalyticsManager.manager.userIdentify(id)
            ErrorManager.manager.userIdentify(id)
        }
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

    override fun appUpdates(context: Context, launcher: ActivityResultLauncher<IntentSenderRequest>, onReady: () -> Unit): HomeAppUpdates {
        val controller = AppUpdateController(context, launcher, onReady)
        return object : HomeAppUpdates {
            override fun check() = controller.checkForUpdate()

            override fun onFlowResult(resultCode: Int) = controller.onUpdateFlowResult(resultCode)

            override fun restart() = controller.completeUpdate()

            override fun release() = controller.release()
        }
    }
}
