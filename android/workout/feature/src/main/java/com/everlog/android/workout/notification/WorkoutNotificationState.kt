package com.everlog.android.workout.notification

import com.everlog.android.workoutbuilder.data.SetRef
import java.io.Serializable

/**
 * What the ongoing workout notification should show, independent of how it's rendered or which
 * Android version it's rendered on. The workout screen works it out and sends it; see
 * [WorkoutNotificationBuilder] for the rendering.
 */
sealed class WorkoutNotificationState : Serializable {

    /**
     * The set to do next, with controls to tweak it.
     */
    data class NextSet(
            // The set the notification's buttons act on, which they send back to the workout screen
            val ref: SetRef,
            val exerciseName: String,
            // 1-based position of the exercise within a super/giant set, and how many exercises it has.
            val exercisePosition: Int,
            val exercisesInGroup: Int,
            // Raw SetType name, e.g. "SUPER"
            val setType: String,
            // 1-based
            val setNumber: Int,
            val totalSets: Int,
            // Time rather than reps, as the workout table decides. The values are null when they're empty.
            val timed: Boolean,
            val reps: Int?,
            // A running timer's seconds left
            val timeSeconds: Int?,
            val weightKg: Float?,
            val timerRunning: Boolean,
            // The main button starts the set's timer rather than completing it
            val startsTimer: Boolean = false
    ) : WorkoutNotificationState()

    /**
     * Resting between sets. [upNext] is null when the workout has no incomplete sets left.
     */
    data class Rest(
            val remainingSeconds: Int,
            // Percentage of rest time remaining, from 100 down to 0
            val remainingPercent: Int,
            val upNext: NextSet?
    ) : WorkoutNotificationState()

    /**
     * Every set is complete.
     */
    data object Done : WorkoutNotificationState()

    /**
     * The workout has no exercises yet.
     */
    data object NoExercises : WorkoutNotificationState()

    data class RestTimer(val remainingSeconds: Int, val remainingPercent: Int)
}
