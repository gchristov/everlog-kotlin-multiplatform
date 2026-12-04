package com.everlog.android.workout.data

import com.everlog.android.workout.data.model.WorkoutDto

// What a module does once a workout is finished and saved. Each module contributes its own with
// @ContributesIntoSet(AppScope::class), so the order they run in doesn't matter.
interface WorkoutFinishedHook {
    // [fromPlan] when the workout was started as the ongoing plan's next day
    fun onWorkoutFinished(workout: WorkoutDto, fromPlan: Boolean, now: Long)
}
