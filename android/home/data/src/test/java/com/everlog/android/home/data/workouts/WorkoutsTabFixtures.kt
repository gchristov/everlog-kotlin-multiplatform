package com.everlog.android.home.data.workouts

import com.everlog.android.template.data.toRoutine
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.template.data.Routine
import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto

internal fun template(uuid: String, name: String = uuid, createdDate: Long = 0) = RoutineDto(uuid = uuid, name = name, createdDate = createdDate)

// The template as the tab gets it
internal fun RoutineDto.domain(): Routine = toRoutine(WorkoutBuilderIds())

// A workout started from each template in turn, a day apart
internal fun workoutsFrom(vararg templates: String): List<WorkoutDto> = templates.mapIndexed { day, uuid ->
    WorkoutDto(uuid = "w$day", routine = template(uuid), createdDate = day * DayMillis, fromRoutine = true)
}

internal fun history(vararg templates: String) = templateHistory(workoutsFrom(*templates))

internal const val DayMillis = 86_400_000L
