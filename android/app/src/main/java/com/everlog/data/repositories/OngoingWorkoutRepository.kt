package com.everlog.data.repositories

import com.everlog.android.reminder.data.AppLaunches
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.session.WorkoutDraft
import com.everlog.android.workout.data.session.toDraft
import com.everlog.android.workout.data.session.toSnapshot
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.application.EverlogApplication
import com.google.firebase.firestore.SetOptions
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealOngoingWorkoutRepository(
    private val analytics: Analytics,
    private val launches: AppLaunches,
) : OngoingWorkoutRepository {
    override fun savedCopyOf(uuid: String, ids: WorkoutBuilderIds): WorkoutDraft? =
        WorkoutManager.manager.ongoingSnapshot()?.takeIf { it.uuid == uuid }?.toDraft(ids)

    override fun ongoing(): WorkoutDto? = WorkoutManager.manager.ongoingWorkout()

    override fun saveOngoing(draft: WorkoutDraft) = WorkoutManager.manager.setOngoingSnapshot(draft.toSnapshot())

    override fun clearOngoing() = WorkoutManager.manager.clearOngoingWorkout()

    override fun saveFinished(workout: Workout, fromPlan: Boolean) {
        val dto = workout.toDto()
        // Pushes back the app usage reminder, the user may not pass through the home screen for a while
        launches.recordActivity(System.currentTimeMillis())
        WorkoutStores.workoutStore().create(dto, SetOptions.merge())
        if (EverlogApplication.graph.planProgress.checkCompletedWorkout(dto, fromPlan)) analytics.log("plan_day_complete")
    }
}
