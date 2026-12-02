package com.everlog.android.workout.testfixtures

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

/**
 * Epoch millis for 9am on the given day, in the device time zone.
 */
fun at(year: Int, month: Int, day: Int): Long {
    return LocalDateTime.of(year, month, day, 9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

/**
 * A set that was performed, as found in workout history.
 */
fun loggedSet(reps: Int, weightKg: Float) = SetDto(reps = reps, weight = weightKg)

/**
 * A set that hasn't been performed yet, as found in a workout that's just been started.
 */
fun plannedSet() = SetDto(requiredReps = 8)

/**
 * A workout with one exercise group per given exercise.
 */
fun workout(completedDate: Long, vararg exercises: Pair<ExerciseDto, List<SetDto>>): WorkoutDto {
    val groups = exercises.map { (exercise, sets) ->
        ExerciseGroupDto(exercises = mutableListOf(RoutineExerciseDto(exercise.uuid, exercise, sets.toMutableList())))
    }
    return WorkoutDto(routine = RoutineDto(exerciseGroups = groups.toMutableList()), completedDate = completedDate)
}

// A workout as the repository reads it back. Stored workouts always have a uuid, which fixtures may leave out.
fun WorkoutDto.read(): Workout = (if (uuid == null) copy(uuid = UUID.randomUUID().toString()) else this).toWorkout()
