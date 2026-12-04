package com.everlog.android.workout.testfixtures

import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.session.WorkoutDraft
import com.everlog.android.workout.data.session.toDraft
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds

// The workout in progress held in memory, what the workout screen last saved of it, and the workouts finished
class FakeOngoingWorkoutRepository : OngoingWorkoutRepository {
    var ongoing: WorkoutDto? = null
    var saved: WorkoutDraft? = null
    val finished = mutableListOf<WorkoutDto>()

    override fun savedCopyOf(uuid: String, ids: WorkoutBuilderIds): WorkoutDraft? =
        ongoing?.takeIf { it.uuid == uuid }?.toDraft(ids)

    override fun ongoing(): WorkoutDto? = ongoing

    override fun saveOngoing(draft: WorkoutDraft) {
        saved = draft
    }

    override fun clearOngoing() {
        ongoing = null
        saved = null
    }

    override fun saveFinished(workout: Workout, fromPlan: Boolean) {
        finished += workout.toDto()
    }
}
