package com.everlog.android.workoutbuilder.data.domain

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExerciseGroupMapperTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press", imageUrl = "https://images/bench.png")
    private val fly = ExerciseDto(uuid = "fly", name = "Fly")

    @Test
    fun `a group comes back as it was stored`() {
        val group = ExerciseGroupDto(
            uuid = "superset",
            type = "SUPER",
            restTimeSeconds = 90,
            exercises = mutableListOf(
                RoutineExerciseDto(
                    "a",
                    bench,
                    mutableListOf(
                        SetDto(requiredReps = 8, reps = 8, weight = 60f, startedDate = 1_000L, completedDate = 2_000L),
                        SetDto(requiredReps = 8),
                    ),
                ),
                RoutineExerciseDto("b", fly, mutableListOf(SetDto(requiredTimeSeconds = 45, timeSeconds = 40))),
            ),
        )

        assertThat(group.toExerciseGroup().toDto().asMap()).isEqualTo(group.asMap())
    }

    @Test
    fun `missing values stay missing rather than becoming 0`() {
        val set = SetDto().toExerciseSet()

        assertThat(set).isEqualTo(ExerciseSet())
        assertThat(set.toDto().asMap()).isEqualTo(SetDto().asMap())
    }

    @Test
    fun `a weight older versions saved as -1 means none`() {
        assertThat(SetDto(reps = 10, weight = -1f).toExerciseSet()).isEqualTo(ExerciseSet(reps = 10))
    }

    @Test
    fun `the ongoing workout's state isn't part of a set`() {
        val set = SetDto(reps = 8).apply {
            removed = true
            suggestedWeight = 60f
            suggestedReps = 8
            remainingTimeSeconds = 30
        }

        val back = set.toExerciseSet().toDto()

        assertThat(back.removed).isFalse()
        assertThat(back.suggestedWeight).isNull()
        assertThat(back.suggestedReps).isNull()
        assertThat(back.remainingTimeSeconds).isNull()
        assertThat(back.asMap()).isEqualTo(set.asMap())
    }
}
