package com.everlog.android.common.navigation

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto

// Starts a workout from [routine]
data class StartWorkout(val routine: RoutineDto, val fromPlan: Boolean) : Destination

// The workout left going, on its screen again
data class ResumeWorkout(val workout: WorkoutDto) : Destination

// Starts a workout with no template, adding exercises as it goes
data object StartEmptyWorkout : Destination

// Shows [routine] with a button to start a workout from it
data class StartWorkoutConfirmation(val routine: RoutineDto, val fromPlan: Boolean) : Destination

data class WorkoutDetails(
    val workout: WorkoutDto,
    val justFinished: Boolean = false,
    val fromPlan: Boolean = false,
) : Destination

// The system share sheet with a summary of [workout]
data class ShareWorkout(val workout: WorkoutDto) : Destination

// Asks for a rating after [workout], when the rating prompt's rules allow it, after [delayMillis]
data class RatePrompt(val workout: WorkoutDto, val delayMillis: Long) : Destination
