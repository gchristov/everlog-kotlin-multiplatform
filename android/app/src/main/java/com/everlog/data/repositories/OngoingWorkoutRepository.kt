package com.everlog.data.repositories

import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.application.EverlogApplication
import com.everlog.managers.analytics.AnalyticsManager
import com.everlog.managers.apprate.AppLaunchManager
import com.google.firebase.firestore.SetOptions
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import java.util.Date

@ContributesBinding(AppScope::class)
@Inject
class RealOngoingWorkoutRepository : OngoingWorkoutRepository {
    override fun savedCopyOf(workout: WorkoutDto): WorkoutDto? = WorkoutManager.manager.savedCopyOf(workout)

    override fun ongoing(): WorkoutDto? = WorkoutManager.manager.ongoingWorkout()

    override fun saveOngoing(workout: WorkoutDto) = WorkoutManager.manager.setOngoingWorkout(workout)

    override fun clearOngoing() = WorkoutManager.manager.clearOngoingWorkout()

    override fun saveFinished(workout: WorkoutDto, fromPlan: Boolean) {
        // Pushes back the app usage reminder, the user may not pass through the home screen for a while
        AppLaunchManager.manager.recordActivity(Date())
        WorkoutStores.workoutStore().create(workout, SetOptions.merge())
        if (EverlogApplication.graph.planProgress.checkCompletedWorkout(workout, fromPlan)) AnalyticsManager.manager.planDayComplete()
    }
}
