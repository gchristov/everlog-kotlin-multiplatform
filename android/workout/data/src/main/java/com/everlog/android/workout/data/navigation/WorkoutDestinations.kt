package com.everlog.android.workout.data.navigation

import com.everlog.android.common.navigation.Destination
import com.everlog.android.template.data.Routine
import com.everlog.android.workout.data.domain.Workout

// The workout screens other features open
sealed interface WorkoutDestination : Destination

// Starts a workout from [routine]
data class StartWorkout(val routine: Routine, val fromPlan: Boolean) : WorkoutDestination

// The workout left going, on its screen again
data object ResumeWorkout : WorkoutDestination

// Shows [routine] with a button to start a workout from it
data class StartWorkoutConfirmation(val routine: Routine, val fromPlan: Boolean) : WorkoutDestination

data class WorkoutDetails(
    val workout: Workout,
    val justFinished: Boolean = false,
    val fromPlan: Boolean = false,
) : WorkoutDestination

// The system share sheet with a summary of [workout]
data class ShareWorkout(val workout: Workout) : WorkoutDestination

// Asks for a rating after [workout], when the rating prompt's rules allow it, after [delayMillis]
data class RatePrompt(val workout: Workout, val delayMillis: Long) : WorkoutDestination
