package com.everlog.android.workoutbuilder.data

import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.common.data.model.exercise.getTotalSetsCount
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.SetType
import com.everlog.android.common.data.model.set.isRepsEntered
import com.everlog.android.common.data.model.workout.WorkoutDto
import org.apache.commons.lang3.SerializationUtils

// Maps the ongoing workout between WorkoutDto and the builder's blocks. A round is the sets at the same index
// across a group's exercises. An exercise with fewer sets than the others has removed sets in the rounds it's
// missing from, so the rounds still line up.

fun WorkoutDto.toBuilderBlocks(ids: WorkoutBuilderIds): List<WorkoutBlock> {
    return getExerciseGroups().map { it.toBuilderBlock(ids) }
}

fun ExerciseGroupDto.toBuilderBlock(ids: WorkoutBuilderIds): WorkoutBlock {
    return WorkoutBlock(
        id = ids.next(),
        uuid = uuid,
        type = type,
        restSeconds = restTimeSeconds,
        exercises = exercises.map { WorkoutExercise(it.uuid, it.exercise) },
        rounds = (0 until getTotalSetsCount()).map { index ->
            WorkoutRound(ids.next(), exercises.map { it.sets.getOrNull(index)?.toBuilderSet() ?: WorkoutSet(removed = true) })
        },
    )
}

/**
 * A copy of this workout with the builder's [blocks] as its exercise groups.
 *
 * @param finished Leaves out removed sets and anything left empty without them, for the workout that's saved to
 * Firestore. The ongoing workout keeps them, so its rounds line up when it's loaded again.
 */
fun WorkoutDto.withBuilderBlocks(blocks: List<WorkoutBlock>, finished: Boolean = false): WorkoutDto {
    val copy = SerializationUtils.clone(this)
    copy.setExerciseGroups(blocks.mapNotNull { it.toExerciseGroup(finished) }.toMutableList())
    return copy
}

private fun WorkoutBlock.toExerciseGroup(finished: Boolean): ExerciseGroupDto? {
    val exercises = exercises.mapIndexedNotNull { index, exercise ->
        val sets = rounds.map { it.sets[index] }
            // Removed sets after the exercise's last set aren't needed to line it up
            .dropLastWhile { it.removed }
            .filterNot { finished && it.removed }
        if (finished && sets.isEmpty()) return@mapIndexedNotNull null
        RoutineExerciseDto(exercise.uuid, exercise.exercise, sets.map { it.toELSet() }.toMutableList())
    }
    if (exercises.isEmpty()) {
        return null
    }
    // The rules take an exercise with no sets left out of its block already, this is in case one slips through
    val type = if (exercises.size == 1 && exercises.size < this.exercises.size) SetType.SINGLE.name else type
    return ExerciseGroupDto(uuid = uuid, type = type, exercises = exercises.toMutableList(), restTimeSeconds = restSeconds)
}

fun SetDto.toBuilderSet(): WorkoutSet {
    val requiredTime = if (isRequiredTimeEntered()) getRequiredTimeSeconds() else null
    val time = if (isTimeEntered()) getTimeSeconds() else null
    return WorkoutSet(
        // Time when there's a time, or only a target time
        mode = if (time != null || (!isRepsEntered() && requiredTime != null)) SetMode.Time else SetMode.Reps,
        reps = getReps().takeIf { it > 0 },
        timeSeconds = time,
        // Older app versions saved a missing weight as -1
        weightKg = weight?.takeIf { it > 0 },
        requiredReps = getRequiredReps().takeIf { it > 0 },
        requiredTimeSeconds = requiredTime,
        startedDate = getStartedDate().takeIf { it > 0 },
        completedDate = getCompletedDate().takeIf { it > 0 },
        removed = removed,
        suggestedKg = suggestedWeight,
        suggestedReps = suggestedReps,
        suggestedTimeSeconds = suggestedTimeSeconds,
    )
}

// Reps and time are separate in SetDto, so only the mode's are saved
fun WorkoutSet.toELSet(): SetDto {
    val reps = mode == SetMode.Reps
    return SetDto(
        startedDate = startedDate,
        completedDate = completedDate,
        requiredReps = requiredReps.takeIf { reps },
        reps = this.reps.takeIf { reps },
        weight = weightKg,
        requiredTimeSeconds = requiredTimeSeconds.takeUnless { reps },
        timeSeconds = timeSeconds.takeUnless { reps },
        removed = removed,
        suggestedWeight = suggestedKg,
        suggestedReps = suggestedReps.takeIf { reps },
        suggestedTimeSeconds = suggestedTimeSeconds.takeUnless { reps },
    )
}
