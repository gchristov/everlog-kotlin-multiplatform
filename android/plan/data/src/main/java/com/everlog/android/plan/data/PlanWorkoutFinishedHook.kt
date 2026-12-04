package com.everlog.android.plan.data

import com.everlog.android.common.analytics.Analytics
import com.everlog.android.workout.data.WorkoutFinishedHook
import com.everlog.android.workout.data.model.WorkoutDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// A workout started from the ongoing plan checks its day off
@ContributesIntoSet(AppScope::class)
@Inject
class PlanWorkoutFinishedHook(
    private val progress: PlanProgress,
    private val analytics: Analytics,
) : WorkoutFinishedHook {
    override fun onWorkoutFinished(workout: WorkoutDto, fromPlan: Boolean, now: Long) {
        if (progress.checkCompletedWorkout(workout, fromPlan)) analytics.log("plan_day_complete")
    }
}
