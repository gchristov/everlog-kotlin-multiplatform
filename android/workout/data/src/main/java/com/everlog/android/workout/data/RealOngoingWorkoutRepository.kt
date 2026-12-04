package com.everlog.android.workout.data

import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.session.WorkoutDraft
import com.everlog.android.workout.data.session.toDraft
import com.everlog.android.workout.data.session.toSnapshot
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.google.firebase.firestore.SetOptions
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealOngoingWorkoutRepository(
    private val finishedHooks: Set<WorkoutFinishedHook>,
    private val stores: WorkoutStores,
) : OngoingWorkoutRepository {

    override fun savedCopyOf(uuid: String, ids: WorkoutBuilderIds): WorkoutDraft? =
        WorkoutManager.manager.ongoingSnapshot()?.takeIf { it.uuid == uuid }?.toDraft(ids)

    override fun ongoing(): WorkoutDto? = WorkoutManager.manager.ongoingWorkout()

    override fun saveOngoing(draft: WorkoutDraft) = WorkoutManager.manager.setOngoingSnapshot(draft.toSnapshot())

    override fun clearOngoing() = WorkoutManager.manager.clearOngoingWorkout()

    override fun saveFinished(workout: Workout, fromPlan: Boolean) {
        val dto = workout.toDto()
        stores.workoutStore().create(dto, SetOptions.merge())
        val now = System.currentTimeMillis()
        finishedHooks.forEach { it.onWorkoutFinished(dto, fromPlan, now) }
    }
}
