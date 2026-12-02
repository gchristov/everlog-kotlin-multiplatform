package com.everlog.data.repositories

import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.session.WorkoutDraft
import com.everlog.android.workout.data.session.toDraft
import com.everlog.android.workout.data.session.toOngoingDto
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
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
    override fun savedCopyOf(uuid: String, ids: WorkoutBuilderIds): WorkoutDraft? =
        WorkoutManager.manager.ongoingWorkout()?.takeIf { it.uuid == uuid }?.toDraft(ids)

    override fun ongoing(): WorkoutDto? = WorkoutManager.manager.ongoingWorkout()

    override fun saveOngoing(draft: WorkoutDraft) = WorkoutManager.manager.setOngoingWorkout(draft.toOngoingDto())

    override fun clearOngoing() = WorkoutManager.manager.clearOngoingWorkout()

    override fun saveFinished(workout: Workout, fromPlan: Boolean) {
        val dto = workout.toDto()
        // Pushes back the app usage reminder, the user may not pass through the home screen for a while
        AppLaunchManager.manager.recordActivity(Date())
        WorkoutStores.workoutStore().create(dto, SetOptions.merge())
        if (EverlogApplication.graph.planProgress.checkCompletedWorkout(dto, fromPlan)) AnalyticsManager.manager.planDayComplete()
    }
}
