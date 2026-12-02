package com.everlog.application.features

import com.everlog.android.workout.data.inRange
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.statistics.ui.UserStatsController
import com.everlog.android.workout.WorkoutStats
import com.everlog.android.workout.data.model.RangeType
import com.everlog.android.workout.data.model.WorkoutDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppWorkoutStats(private val settings: UserSettings) : WorkoutStats {
    override fun workoutsThisWeek(workouts: List<WorkoutDto>, onCount: (Int) -> Unit, onError: (Throwable) -> Unit) =
        UserStatsController(settings.weightUnit(), settings.firstDayOfWeek()).loadStats(RangeType.WEEK, workouts.thisWeek(), object : UserStatsController.OnCompleteListener {
            override fun onComplete(result: UserStatsController.StatsResult) = onCount(result.workoutsCompleted)

            override fun onError(throwable: Throwable) = onError(throwable)
        })

    // Only this week's are counted, so only they're mapped from the old store's whole list
    private fun List<WorkoutDto>.thisWeek(): List<Workout> =
        filter { it.inRange(RangeType.WEEK, settings.firstDayOfWeek()) }.map { it.toWorkout() }
}
