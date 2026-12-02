package com.everlog.android.workout.data

import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.session.WorkoutDraft
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds

/**
 * The workout in progress, saved on the device so it can be resumed, and saved to Firestore once it's finished.
 */
interface OngoingWorkoutRepository {
    // The saved copy of the workout [uuid], with its blocks' ids from [ids]. Null unless it's the ongoing workout.
    fun savedCopyOf(uuid: String, ids: WorkoutBuilderIds): WorkoutDraft?

    // The workout in progress as a workout screen is opened with it, if there is one
    fun ongoing(): WorkoutDto?

    fun saveOngoing(draft: WorkoutDraft)

    fun clearOngoing()

    // Also checks it off the ongoing plan
    fun saveFinished(workout: Workout, fromPlan: Boolean)
}
