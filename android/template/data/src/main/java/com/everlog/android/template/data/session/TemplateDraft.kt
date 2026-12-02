package com.everlog.android.template.data.session

import com.everlog.android.exercise.data.domain.toDto
import com.everlog.android.template.data.Routine
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.WorkoutSet
import com.everlog.android.workoutbuilder.data.domain.toDto
import com.everlog.android.workoutbuilder.data.domain.toExerciseGroup
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
import com.everlog.android.workoutbuilder.data.toBuilderBlock

/**
 * A template as the editor works on it. Its sets hold their target in their reps or time, the values the table shows
 * and the keypad types into, and one rest after each set goes for the whole template. Templates hold no weight.
 */
data class TemplateDraft(
    val uuid: String,
    val name: String?,
    val createdDate: Long,
    val restSeconds: Int,
    val blocks: List<WorkoutBlock>,
)

// [ids] are the screen's, so the blocks' ids don't clash with blocks it adds
fun Routine.toDraft(ids: WorkoutBuilderIds) = TemplateDraft(
    uuid = uuid,
    name = name,
    createdDate = createdDate,
    // One time for the whole template, which every group holds a copy of
    restSeconds = groups.firstOrNull()?.restSeconds ?: ExerciseGroupDto.DEFAULT_REST_TIME_SECONDS,
    blocks = groups.map { it.toDto().toTemplateBlock(ids) },
)

// What saving writes: every group with the template's rest, removed sets left out, and anything left empty without them
fun TemplateDraft.toRoutine() = Routine(
    uuid = uuid,
    name = name,
    createdDate = createdDate,
    groups = blocks.mapNotNull { it.toTemplateGroup(restSeconds)?.toExerciseGroup() },
)

fun ExerciseGroupDto.toTemplateBlock(ids: WorkoutBuilderIds): WorkoutBlock {
    val block = toBuilderBlock(ids)
    return block.copy(rounds = block.rounds.map { round -> round.copy(sets = round.sets.map { it.asTarget() }) })
}

// Very old templates kept the values last done instead of a target, which stand in for one
private fun WorkoutSet.asTarget() =
    WorkoutSet(mode = mode, reps = requiredReps ?: reps, timeSeconds = requiredTimeSeconds ?: timeSeconds, removed = removed)

private fun WorkoutBlock.toTemplateGroup(restSeconds: Int): ExerciseGroupDto? {
    val exercises = exercises.mapIndexedNotNull { index, exercise ->
        val sets = rounds.map { it.sets[index] }.filterNot { it.removed }
        if (sets.isEmpty()) return@mapIndexedNotNull null
        RoutineExerciseDto(exercise.uuid, exercise.exercise?.toDto(), sets.map { it.toTargetSet() }.toMutableList())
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
