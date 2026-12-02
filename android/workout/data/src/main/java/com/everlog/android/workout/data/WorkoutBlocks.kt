package com.everlog.android.workout.data

import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.WorkoutBlock
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.toBuilderBlock
import com.everlog.android.workoutbuilder.data.toExerciseGroup
import org.apache.commons.lang3.SerializationUtils

// Maps the ongoing workout between WorkoutDto and the builder's blocks

fun WorkoutDto.toBuilderBlocks(ids: WorkoutBuilderIds): List<WorkoutBlock> {
    return getExerciseGroups().map { it.toBuilderBlock(ids) }
}

// A copy of this workout with the builder's [blocks] as its exercise groups. [finished] is as toExerciseGroup takes it.
fun WorkoutDto.withBuilderBlocks(blocks: List<WorkoutBlock>, finished: Boolean = false): WorkoutDto {
    val copy = SerializationUtils.clone(this)
    copy.setExerciseGroups(blocks.mapNotNull { it.toExerciseGroup(finished) }.toMutableList())
    return copy
}
