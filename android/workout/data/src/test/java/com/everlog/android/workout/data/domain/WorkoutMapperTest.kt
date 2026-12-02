package com.everlog.android.workout.data.domain

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.domain.ExerciseGroup
import com.everlog.android.workoutbuilder.data.domain.ExerciseSet
import com.everlog.android.workoutbuilder.data.domain.GroupExercise
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WorkoutMapperTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")

    private val fromTemplate = WorkoutDto(
        uuid = "w1",
        routine = RoutineDto(
            uuid = "push",
            name = "Push day",
            createdDate = 500L,
            exerciseGroups = mutableListOf(
                ExerciseGroupDto(
                    uuid = "g1",
                    type = "SINGLE",
                    restTimeSeconds = 120,
                    exercises = mutableListOf(RoutineExerciseDto("e1", bench, mutableListOf(SetDto(requiredReps = 5, reps = 5, weight = 100f)))),
                ),
            ),
        ),
        createdDate = 1_000L,
        completedDate = 4_000L,
        fromRoutine = true,
        note = "Felt strong",
    )

    @Test
    fun `a workout comes back as it was stored`() {
        assertThat(fromTemplate.toWorkout().toDto().asMap()).isEqualTo(fromTemplate.asMap())
    }

    @Test
    fun `the name and exercises stored in its template copy are the workout's own`() {
        val workout = fromTemplate.toWorkout()

        assertThat(workout.name).isEqualTo("Push day")
        assertThat(workout.template).isEqualTo(WorkoutTemplate("push", 500L))
        assertThat(workout.groups.single().exercises.single().sets.single()).isEqualTo(ExerciseSet(requiredReps = 5, reps = 5, weightKg = 100f))
    }

    @Test
    fun `a workout stored without a template copy comes back without one`() {
        val bare = WorkoutDto(uuid = "w2", createdDate = 1_000L)

        assertThat(bare.toWorkout().toDto().asMap()).isEqualTo(bare.asMap())
    }

    @Test
    fun `exercises are stored even when the workout has no template`() {
        val group = ExerciseGroup(uuid = "g", type = "SINGLE", restSeconds = 60, exercises = listOf(GroupExercise("e", null, listOf(ExerciseSet(reps = 10)))))
        val workout = Workout("w3", name = null, createdDate = 0, completedDate = 0, fromTemplate = false, note = null, template = null, groups = listOf(group))

        assertThat(workout.toDto().toWorkout()).isEqualTo(workout)
    }
}
