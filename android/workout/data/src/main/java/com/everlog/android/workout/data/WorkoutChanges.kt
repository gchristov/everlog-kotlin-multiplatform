package com.everlog.android.workout.data

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.kotlin.timeOfDayMessage
import com.everlog.android.template.data.clearPerformedStats
import com.everlog.android.template.data.clearPerformedStats
import com.everlog.android.template.data.resolveExercises
import com.everlog.android.template.data.updateExercise
import org.apache.commons.lang3.SerializationUtils
import java.util.Date
import java.util.UUID

// A new workout from [routine], started now, with the template's targets and nothing done yet
fun newWorkoutFromRoutine(routine: RoutineDto, fromRoutine: Boolean): WorkoutDto {
    val workout = WorkoutDto()
    workout.uuid = UUID.randomUUID().toString()
    workout.setCreatedDateAsDate(Date())
    workout.fromRoutine = fromRoutine
    workout.routine = SerializationUtils.clone(routine).apply { clearPerformedStats() }
    return workout
}

// The routine for a workout started empty, named after the time of day
fun newEmptyWorkoutRoutine(): RoutineDto {
    val routine = RoutineDto()
    routine.setCreatedDateAsDate(Date())
    routine.uuid = UUID.randomUUID().toString()
    routine.name = Date().timeOfDayMessage() + " Workout"
    return routine
}

// Moves when it was finished, keeping how long it took
fun WorkoutDto.setCompletedDateAsDate(completedDate: Date) {
    val duration = getDurationMillis()
    this.completedDate = completedDate.time
    if (duration > 0) {
        createdDate = this.completedDate - duration
    }
}

fun WorkoutDto.resolveExercises(exerciseMap: Map<String, ExerciseDto>) {
    routine?.resolveExercises(exerciseMap)
}

// Replaces its copies of [exercise]. True when it had any.
fun WorkoutDto.updateExercise(exercise: ExerciseDto): Boolean = routine?.updateExercise(exercise) ?: false
