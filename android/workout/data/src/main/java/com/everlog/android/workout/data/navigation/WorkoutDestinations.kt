package com.everlog.android.workout.data.navigation

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.navigation.Destination

// The workout screens other features open
sealed interface WorkoutDestination : Destination

// Starts a workout from [routine]
data class StartWorkout(val routine: RoutineDto, val fromPlan: Boolean) : WorkoutDestination

// The workout left going, on its screen again
data class ResumeWorkout(val workout: WorkoutDto) : WorkoutDestination

// Shows [routine] with a button to start a workout from it
data class StartWorkoutConfirmation(val routine: RoutineDto, val fromPlan: Boolean) : WorkoutDestination

data class WorkoutDetails(
    val workout: WorkoutDto,
    val justFinished: Boolean = false,
    val fromPlan: Boolean = false,
) : WorkoutDestination

// The system share sheet with a summary of [workout]
data class ShareWorkout(val workout: WorkoutDto) : WorkoutDestination

// Asks for a rating after [workout], when the rating prompt's rules allow it, after [delayMillis]
data class RatePrompt(val workout: WorkoutDto, val delayMillis: Long) : WorkoutDestination
