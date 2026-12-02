package com.everlog.android.workout.data

import com.everlog.android.workout.data.model.WorkoutDto

/**
 * The workout in progress, saved on the device so it can be resumed, and saved to Firestore once it's finished.
 */
interface OngoingWorkoutRepository {
    // Null unless it's the ongoing workout
    fun savedCopyOf(workout: WorkoutDto): WorkoutDto?

    // The workout in progress, if there is one
    fun ongoing(): WorkoutDto?

    fun saveOngoing(workout: WorkoutDto)

    fun clearOngoing()

    // Also checks it off the ongoing plan
    fun saveFinished(workout: WorkoutDto, fromPlan: Boolean)
}
