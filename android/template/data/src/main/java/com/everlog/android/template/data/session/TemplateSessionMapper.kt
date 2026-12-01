package com.everlog.android.template.data.session

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.SetType
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.WorkoutSet
import com.everlog.android.workoutbuilder.data.toBuilderBlock
import org.apache.commons.lang3.SerializationUtils

// Maps a routine (a workout template) between RoutineDto and the session's blocks, so the template editor can use the
// workout screen's model, table and rules. A template's sets hold targets only, which RoutineDto stores as requiredReps
// or requiredTimeSeconds. In the blocks they sit in the sets' reps and time, the values the table shows and the
// keypad types into. Templates hold no weight.

fun RoutineDto.toTemplateBlocks(ids: WorkoutBuilderIds): List<WorkoutBlock> = exerciseGroups.map { it.toTemplateBlock(ids) }

fun ExerciseGroupDto.toTemplateBlock(ids: WorkoutBuilderIds): WorkoutBlock {
    val block = toBuilderBlock(ids)
    return block.copy(rounds = block.rounds.map { round -> round.copy(sets = round.sets.map { it.asTarget() }) })
}

private fun WorkoutSet.asTarget() = WorkoutSet(mode = mode, reps = requiredReps, timeSeconds = requiredTimeSeconds, removed = removed)

/**
 * The rest after each set. It's one time for the whole template, which every group holds a copy of.
 */
fun RoutineDto.templateRestSeconds(): Int = exerciseGroups.firstOrNull()?.restTimeSeconds ?: ExerciseGroupDto.DEFAULT_REST_TIME_SECONDS

/**
 * A copy of this routine with the editor's [blocks] as its exercise groups, each with [restSeconds] of rest. Removed
 * sets are left out, and so is anything left empty without them.
 */
fun RoutineDto.withTemplateBlocks(blocks: List<WorkoutBlock>, restSeconds: Int): RoutineDto {
    val copy = SerializationUtils.clone(this)
    copy.exerciseGroups = blocks.mapNotNull { it.toTemplateGroup(restSeconds) }.toMutableList()
    return copy
}

private fun WorkoutBlock.toTemplateGroup(restSeconds: Int): ExerciseGroupDto? {
    val exercises = exercises.mapIndexedNotNull { index, exercise ->
        val sets = rounds.map { it.sets[index] }.filterNot { it.removed }
        if (sets.isEmpty()) return@mapIndexedNotNull null
        RoutineExerciseDto(exercise.uuid, exercise.exercise, sets.map { it.toTargetSet() }.toMutableList())
    }
    if (exercises.isEmpty()) return null
    val type = if (exercises.size == 1 && this.exercises.size > 1) SetType.SINGLE.name else type
    return ExerciseGroupDto(uuid = uuid, type = type, exercises = exercises.toMutableList(), restTimeSeconds = restSeconds)
}

// Reps and time are separate in SetDto, so only the mode's target is saved
private fun WorkoutSet.toTargetSet() = SetDto(
    requiredReps = reps.takeIf { mode == SetMode.Reps },
    requiredTimeSeconds = timeSeconds.takeIf { mode == SetMode.Time },
)
