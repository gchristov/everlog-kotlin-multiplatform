package com.everlog.android.template.data

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExerciseTemplateCountsTest {

    @Test
    fun `each exercise counts the routines that use it, once per routine`() {
        val push = routine("push", "bench", "dips", "bench")
        val upper = routine("upper", "bench", "row")

        assertThat(exerciseTemplateCounts(listOf(push, upper))).containsExactly("bench", 2, "dips", 1, "row", 1)
    }

    @Test
    fun `no routines, no counts`() {
        assertThat(exerciseTemplateCounts(emptyList())).isEmpty()
    }

    private fun routine(uuid: String, vararg exercises: String) = RoutineDto(
        uuid = uuid,
        name = uuid,
        exerciseGroups = exercises.mapIndexed { index, exercise ->
            ExerciseGroupDto(uuid = "$uuid-$index", type = "SINGLE", exercises = mutableListOf(RoutineExerciseDto("$uuid-$index-item", ExerciseDto(uuid = exercise, name = exercise), mutableListOf())))
        }.toMutableList(),
    ).toRoutine()
}
