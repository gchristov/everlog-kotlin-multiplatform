package com.everlog.android.template.data

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RoutineMapperTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")
    private val fly = ExerciseDto(uuid = "fly", name = "Fly")

    @Test
    fun `a template comes back exactly as it was stored`() {
        // What the editor would tidy up stays: each group's own rest, done values, an exercise without sets
        val routine = RoutineDto(
            uuid = "push",
            name = "Push day",
            createdDate = 1_000L,
            exerciseGroups = mutableListOf(
                ExerciseGroupDto(
                    uuid = "g1",
                    type = "SINGLE",
                    restTimeSeconds = 120,
                    exercises = mutableListOf(RoutineExerciseDto("e1", bench, mutableListOf(SetDto(requiredReps = 5, reps = 5, weight = 100f)))),
                ),
                ExerciseGroupDto(
                    uuid = "g2",
                    type = "SUPER",
                    restTimeSeconds = 45,
                    exercises = mutableListOf(RoutineExerciseDto("e2", fly, mutableListOf()), RoutineExerciseDto("e3", bench, mutableListOf(SetDto(requiredTimeSeconds = 30)))),
                ),
            ),
        )

        assertThat(routine.toRoutine().toDto().asMap()).isEqualTo(routine.asMap())
    }
}
