package com.everlog.android.workout.data.session

import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.WorkoutTemplate
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.toBuilderBlocks
import com.everlog.android.workout.data.withBuilderBlocks
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds

/**
 * The workout in progress as the workout screen works on it: the workout's own details, and its exercises as the
 * screen's blocks, which also hold what the screen keeps while it runs (removed sets, suggestions).
 */
data class WorkoutDraft(
    val uuid: String,
    val name: String?,
    val createdDate: Long,
    val fromTemplate: Boolean,
    val note: String?,
    val template: WorkoutTemplate?,
    val blocks: List<WorkoutBlock>,
)

// [ids] are the screen's, so the blocks' ids don't clash with blocks it adds
fun WorkoutDto.toDraft(ids: WorkoutBuilderIds): WorkoutDraft {
    val workout = toWorkout()
    return WorkoutDraft(
        uuid = workout.uuid,
        name = workout.name,
        createdDate = workout.createdDate,
        fromTemplate = workout.fromTemplate,
        note = workout.note,
        template = workout.template,
        blocks = toBuilderBlocks(ids),
    )
}

// How the ongoing workout is saved on the phone: removed sets and suggestions included, so it resumes as it was
fun WorkoutDraft.toOngoingDto(): WorkoutDto = stored().withBuilderBlocks(blocks)

// The finished workout, without the screen's removed sets and suggestions
fun WorkoutDraft.toWorkout(completedDate: Long): Workout =
    stored().withBuilderBlocks(blocks, finished = true).apply { this.completedDate = completedDate }.toWorkout()

// The workout as stored, without its exercises. Its name and exercises go in a copy of its template.
private fun WorkoutDraft.stored() = WorkoutDto(
    uuid = uuid,
    routine = RoutineDto(uuid = template?.uuid, name = name, createdDate = template?.createdDate ?: 0),
    createdDate = createdDate,
    fromRoutine = fromTemplate,
    note = note,
)
