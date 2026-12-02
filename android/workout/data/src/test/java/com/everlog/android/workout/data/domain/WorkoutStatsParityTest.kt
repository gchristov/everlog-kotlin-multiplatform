package com.everlog.android.workout.data.domain

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.getBestSet
import com.everlog.android.workout.data.getDurationMillis
import com.everlog.android.workout.data.getMaxWeight
import com.everlog.android.workout.data.getTotalExercises
import com.everlog.android.workout.data.getTotalReps
import com.everlog.android.workout.data.getTotalSets
import com.everlog.android.workout.data.getTotalTimeSeconds
import com.everlog.android.workout.data.getTotalWeight
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.summaryValues
import com.everlog.android.workoutbuilder.data.domain.toExerciseSet
import com.everlog.android.workoutbuilder.data.domain.toGroupExercise
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The domain models' derived values give what the DTOs' did, on workouts with the edge cases stored data has: a
 * weight saved as -1, sets without values or with only a target, timed sets, a superset, sets done and skipped.
 */
class WorkoutStatsParityTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press", category = "Chest")
    private val plank = ExerciseDto(uuid = "plank", name = "Plank", category = "Core")
    private val fly = ExerciseDto(uuid = "fly", name = "Fly", category = "Chest")

    private val workouts = listOf(
        workout(
            group(bench to listOf(
                SetDto(requiredReps = 8, reps = 8, weight = 60f, startedDate = 1_000L, completedDate = 1_100L),
                SetDto(requiredReps = 8, reps = 10, weight = 62.5f, completedDate = 1_200L),
                SetDto(requiredReps = 8, weight = -1f),
                SetDto(reps = 12),
                SetDto(),
            )),
            group(plank to listOf(SetDto(requiredTimeSeconds = 60, timeSeconds = 45, completedDate = 1_300L), SetDto(requiredTimeSeconds = 60), SetDto(timeSeconds = 30, weight = 10f))),
            group(fly to listOf(SetDto(reps = 15, weight = 12f), SetDto(reps = 12, weight = 14f)), bench to listOf(SetDto(reps = 6, weight = 80f, completedDate = 1_400L))),
        ),
        workout(group(bench to listOf(SetDto(weight = 70f), SetDto(reps = 20)))),
        workout(),
    )

    @Test
    fun `workout totals match`() {
        workouts.forEach { dto ->
            val workout = dto.toWorkout()
            assertThat(workout.getDurationMillis()).isEqualTo(dto.getDurationMillis())
            assertThat(workout.getTotalExercises()).isEqualTo(dto.getTotalExercises())
            assertThat(workout.getTotalSets()).isEqualTo(dto.getTotalSets())
            WeightUnit.entries.forEach { unit ->
                assertThat(workout.getTotalWeight(unit)).isEqualTo(dto.getTotalWeight(unit))
                assertThat(workout.getMaxWeight(unit)).isEqualTo(dto.getMaxWeight(unit))
            }
        }
    }

    @Test
    fun `exercise totals match`() {
        val exercises = workouts.flatMap { it.getExerciseGroups() }.flatMap { it.exercises }
        exercises.forEach { dto ->
            val exercise = dto.toGroupExercise()
            WeightUnit.entries.forEach { unit ->
                assertThat(exercise.getTotalWeight(unit)).isEqualTo(dto.getTotalWeight(unit))
            }
            assertThat(exercise.getTotalReps()).isEqualTo(dto.getTotalReps())
            assertThat(exercise.getTotalTimeSeconds()).isEqualTo(dto.getTotalTimeSeconds())
            listOf(true, false).forEach { compareWeight ->
                assertThat(exercise.getBestSet(compareWeight)).isEqualTo(dto.getBestSet(compareWeight).toExerciseSet())
            }
        }
    }

    @Test
    fun `what a set shows matches`() {
        val sets = workouts.flatMap { it.getExerciseGroups() }.flatMap { it.exercises }.flatMap { it.sets }
        sets.forEach { dto ->
            listOf(true, false).forEach { useTemplate ->
                assertThat(dto.toExerciseSet().summaryValues(useTemplate)).isEqualTo(dto.summaryValues(useTemplate))
            }
        }
    }

    private fun group(vararg exercises: Pair<ExerciseDto, List<SetDto>>) = ExerciseGroupDto(
        uuid = "group-${exercises.first().first.uuid}",
        type = if (exercises.size > 1) "SUPER" else "SINGLE",
        exercises = exercises.map { (exercise, sets) -> RoutineExerciseDto("${exercise.uuid}-entry", exercise, sets.toMutableList()) }.toMutableList(),
    )

    private fun workout(vararg groups: ExerciseGroupDto) = WorkoutDto(
        uuid = "workout",
        routine = RoutineDto(uuid = "push", name = "Push", exerciseGroups = groups.toMutableList()),
        createdDate = 1_000L,
        completedDate = 3_600_000L,
    )
}
