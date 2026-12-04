package com.everlog.android.reminder.data

import com.everlog.android.workout.data.WorkoutFinishedHook
import com.everlog.android.workout.data.model.WorkoutDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// A finished workout counts as activity, pushing the usage reminder back: the user may not pass through Home for a while
@ContributesIntoSet(AppScope::class)
@Inject
class ReminderWorkoutFinishedHook(private val launches: AppLaunches) : WorkoutFinishedHook {
    override fun onWorkoutFinished(workout: WorkoutDto, fromPlan: Boolean, now: Long) = launches.recordActivity(now)
}
