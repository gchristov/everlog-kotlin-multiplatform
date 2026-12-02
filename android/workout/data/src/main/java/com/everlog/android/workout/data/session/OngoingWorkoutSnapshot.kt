package com.everlog.android.workout.data.session

import com.everlog.android.exercise.data.domain.toDto
import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.workout.data.domain.WorkoutTemplate
import com.everlog.android.workout.data.model.ongoing.OngoingExerciseJson
import com.everlog.android.workout.data.model.ongoing.OngoingGroupJson
import com.everlog.android.workout.data.model.ongoing.OngoingSetJson
import com.everlog.android.workout.data.model.ongoing.OngoingTemplateJson
import com.everlog.android.workout.data.model.ongoing.OngoingWorkoutJson
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.WorkoutExercise
import com.everlog.android.workoutbuilder.data.WorkoutRound
import com.everlog.android.workoutbuilder.data.WorkoutSet
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto

// Maps the workout in progress to and from how it's saved on the phone. A round is the sets at the same index across a
// group's exercises; an exercise with fewer sets than the others has removed sets in the rounds it's missing from.

// [ids] are the screen's, so the blocks' ids don't clash with blocks it adds
fun OngoingWorkoutJson.toDraft(ids: WorkoutBuilderIds): WorkoutDraft {
    // A template copy without a uuid or date stores nothing about a template, as for a stored workout
    val template = routine?.takeIf { it.uuid != null || (it.createdDate ?: 0) != 0L }
    return WorkoutDraft(
        uuid = uuid!!,
        name = routine?.name,
        createdDate = createdDate ?: 0,
        fromTemplate = fromRoutine ?: false,
        note = note,
        template = template?.let { WorkoutTemplate(it.uuid, it.createdDate ?: 0) },
        blocks = routine?.exerciseGroups.orEmpty().map { it.toBlock(ids) },
    )
}

fun WorkoutDraft.toSnapshot() = OngoingWorkoutJson(
    uuid = uuid,
    routine = OngoingTemplateJson(
        uuid = template?.uuid,
        name = name,
        exerciseGroups = blocks.mapNotNull { it.toGroupJson() },
        createdDate = template?.createdDate ?: 0,
    ),
    createdDate = createdDate,
    completedDate = 0,
    fromRoutine = fromTemplate,
    note = note,
)

private fun OngoingGroupJson.toBlock(ids: WorkoutBuilderIds): WorkoutBlock {
    val exercises = exercises.orEmpty()
    val rounds = exercises.maxOfOrNull { it.sets.orEmpty().size } ?: 0
    return WorkoutBlock(
        id = ids.next(),
        uuid = uuid,
        type = type,
        restSeconds = restTimeSeconds ?: ExerciseGroupDto.DEFAULT_REST_TIME_SECONDS,
        exercises = exercises.map { WorkoutExercise(it.uuid, it.exercise?.toExercise()) },
        rounds = (0 until rounds).map { index ->
            WorkoutRound(ids.next(), exercises.map { it.sets.orEmpty().getOrNull(index)?.toWorkoutSet() ?: WorkoutSet(removed = true) })
        },
    )
}

private fun WorkoutBlock.toGroupJson(): OngoingGroupJson? {
    if (exercises.isEmpty()) return null
    return OngoingGroupJson(
        uuid = uuid,
        type = type,
        exercises = exercises.mapIndexed { index, exercise ->
            // Removed sets after the exercise's last set aren't needed to line it up
            val sets = rounds.map { it.sets[index] }.dropLastWhile { it.removed }
            OngoingExerciseJson(exercise.uuid, exercise.exercise?.toDto(), sets.map { it.toSetJson() })
        },
        restTimeSeconds = restSeconds,
    )
}

private fun OngoingSetJson.toWorkoutSet(): WorkoutSet {
    val repsEntered = (reps ?: 0) > 0
    return WorkoutSet(
        // Time when there's a time, or only a target time
        mode = if (timeSeconds != null || (!repsEntered && requiredTimeSeconds != null)) SetMode.Time else SetMode.Reps,
        reps = reps?.takeIf { it > 0 },
        timeSeconds = timeSeconds,
        // Older app versions saved a missing weight as -1
        weightKg = weight?.takeIf { it > 0 },
        requiredReps = requiredReps?.takeIf { it > 0 },
        requiredTimeSeconds = requiredTimeSeconds,
        startedDate = startedDate?.takeIf { it > 0 },
        completedDate = completedDate?.takeIf { it > 0 },
        removed = removed ?: false,
        suggestedKg = suggestedWeight,
        suggestedReps = suggestedReps,
        suggestedTimeSeconds = suggestedTimeSeconds,
    )
}

// Reps and time are kept apart, so only the mode's are saved
private fun WorkoutSet.toSetJson(): OngoingSetJson {
    val reps = mode == SetMode.Reps
    return OngoingSetJson(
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

