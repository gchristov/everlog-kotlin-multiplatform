package com.everlog.android.template.data

import com.everlog.android.workoutbuilder.data.WorkoutBlock

/**
 * A workout template, the domain side of RoutineDto (see RoutineMapper). Its exercises are the workout screen's
 * blocks, with each set's target in its reps or time, and one rest after each set for the whole template.
 */
data class Routine(
    val uuid: String,
    val name: String?,
    val createdDate: Long,
    val restSeconds: Int,
    val blocks: List<WorkoutBlock>,
)
