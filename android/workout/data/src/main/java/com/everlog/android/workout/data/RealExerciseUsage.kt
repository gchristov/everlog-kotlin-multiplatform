package com.everlog.android.workout.data

import arrow.core.Either
import com.everlog.android.exercise.data.ExerciseUsage
import com.everlog.android.template.data.RoutineRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

// Here rather than in exercise:data, which can't see the templates and workouts that use its exercises
@ContributesBinding(AppScope::class)
@Inject
class RealExerciseUsage(
    private val routines: RoutineRepository,
    private val workouts: WorkoutRepository,
) : ExerciseUsage {
    override suspend fun templateCounts(): Either<Throwable, Map<String, Int>> = routines.exerciseTemplateCounts()

    override suspend fun lastDone(): Either<Throwable, Map<String, Long>> = workouts.exerciseLastDone()
}
