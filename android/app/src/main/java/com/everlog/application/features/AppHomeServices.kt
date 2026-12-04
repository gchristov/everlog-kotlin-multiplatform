package com.everlog.application.features

import com.everlog.android.auth.data.store.AuthStores
import com.everlog.android.plan.data.store.PlanStores
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.android.reminder.data.AppLaunches
import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.Utils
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
class AppHomeServices(
    private val launches: AppLaunches,
    private val workouts: WorkoutManager,
    private val workoutStores: WorkoutStores,
    private val templateStores: TemplateStores,
    private val planStores: PlanStores,
    private val authStores: AuthStores,
) : HomeServices {

    // Every workout gets a uuid as it starts; a saved copy without one can't be resumed
    override fun ongoingWorkout(): Workout? = workouts.ongoingWorkout()?.takeIf { it.uuid != null }?.toWorkout()

    override fun discardOngoingWorkout() {
        workouts.clearOngoingWorkout()
        // Removes the notification if the process was killed mid-workout and Android hasn't restarted the service
        // yet, which removes it too
        WorkoutService.stop(AppContext)
    }

    override fun onStarted() {
        FCMUtils.refreshFCMToken()
        Utils.runInBackground {
            launches.launch()
        }
    }

    override fun onDestroyed() {
        workoutStores.destroy()
        templateStores.destroy()
        planStores.destroy()
        authStores.destroy()
    }

}
