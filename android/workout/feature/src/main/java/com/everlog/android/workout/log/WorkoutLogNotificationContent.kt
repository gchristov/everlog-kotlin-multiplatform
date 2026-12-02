package com.everlog.android.workout.log

import com.everlog.android.workout.notification.WorkoutNotificationState
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.SetRef

// What the notification shows: the set the screen's main action does next, done once every set is, or no exercises
internal fun WorkoutLogState.notificationState(): WorkoutNotificationState {
    if (blocks.isEmpty()) return WorkoutNotificationState.NoExercises
    return target?.let(::nextSet) ?: WorkoutNotificationState.Done
}

private fun WorkoutLogState.nextSet(ref: SetRef): WorkoutNotificationState.NextSet? {
    val block = blocks.firstOrNull { it.id == ref.blockId } ?: return null
    val roundIndex = block.rounds.indexOfFirst { it.id == ref.roundId }
    val round = block.rounds.getOrNull(roundIndex) ?: return null
    val set = round.sets.getOrNull(ref.index) ?: return null
    // The round's exercises, leaving out any whose set was removed from it
    val inRound = round.sets.indices.filterNot { round.sets[it].removed }
    val timing = isTiming(ref)
    return WorkoutNotificationState.NextSet(
        ref = ref,
        exerciseName = block.exercises.getOrNull(ref.index)?.exercise?.name.orEmpty(),
        exercisePosition = inRound.indexOf(ref.index) + 1,
        exercisesInGroup = inRound.size,
        setType = block.type.orEmpty(),
        setNumber = roundIndex + 1,
        totalSets = block.rounds.size,
        timed = set.mode == SetMode.Time,
        reps = set.reps,
        timeSeconds = if (timing) timerRemainingSeconds() else set.timeSeconds,
        weightKg = set.weightKg,
        timerRunning = timing,
        startsTimer = startsTimer(ref),
    )
}
