package com.everlog.android.workout.data.prefill

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.estimated1RM
import com.everlog.android.workout.data.exercisehistory.ExerciseSession
import com.everlog.android.workout.data.exercisehistory.sessionsOf
import java.util.concurrent.TimeUnit

// How far back a 1RM still counts. After a longer break, the last session's weights are a safer place to restart
// than a percentage of an old 1RM.
internal val OrmWindowMillis = TimeUnit.DAYS.toMillis(90)

// How far back a last session still counts. Older than that, entering the weights again is easier than working
// from a session that may no longer reflect what the user lifts, and the history read stays small.
internal val LastSessionWindowMillis = TimeUnit.DAYS.toMillis(365)

/**
 * What an exercise's sets are filled in from.
 *
 * @param lastSession the most recent session that logged the exercise, if any
 * @param orm the 1RM to target, or 0 if there's no recent set to estimate it from, in which case the last session's
 * weights are used instead
 */
data class PrefillSource(val lastSession: ExerciseSession?, val orm: Float)

/**
 * What each exercise would be filled in from, by exercise uuid. Looks at the last year of [history] rather than a
 * calendar range, so filling in doesn't reset when a new month starts.
 */
fun prefillSources(exercises: List<ExerciseDto>, history: List<Workout>, now: Long, weightUnit: WeightUnit): Map<String, PrefillSource> {
    // The repository orders by created date, which can differ from when the workout was completed
    val newestFirst = history.sortedByDescending { it.completedDate }
    return exercises.mapNotNull { it.uuid }.associateWith { prefillSource(it, newestFirst, now, weightUnit) }
}

internal fun prefillSource(exerciseUuid: String, newestFirst: List<Workout>, now: Long, weightUnit: WeightUnit): PrefillSource {
    val sessions = newestFirst
        .filter { now - it.completedDate <= LastSessionWindowMillis }
        .flatMap { it.sessionsOf(exerciseUuid) }
    val orm = sessions
        .filter { now - it.completedDate <= OrmWindowMillis }
        .maxOfOrNull { it.exercise.estimated1RM(weightUnit) } ?: 0f
    return PrefillSource(sessions.firstOrNull(), orm)
}
