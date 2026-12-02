package com.everlog.android.template.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RoutineRulesTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")
    private val row = ExerciseDto(uuid = "row", name = "Row")

    private fun routine(vararg groups: ExerciseGroupDto) = RoutineDto(uuid = "r", exerciseGroups = groups.toMutableList())

    @Test
    fun `counts exercises, and a superset's sets as rounds`() {
        val superset = ExerciseGroupDto(type = "SUPER", restTimeSeconds = 90, exercises = mutableListOf(
            RoutineExerciseDto("a", bench, mutableListOf(SetDto(), SetDto())),
            RoutineExerciseDto("b", row, mutableListOf(SetDto(), SetDto())),
        ))
        val single = ExerciseGroupDto(type = "SINGLE", exercises = mutableListOf(RoutineExerciseDto("c", bench, mutableListOf(SetDto()))))
        val template = routine(superset, single)

        assertThat(template.getTotalExercises()).isEqualTo(3)
        assertThat(template.getTotalSets()).isEqualTo(3)
        assertThat(template.getRestTimeSeconds()).isEqualTo(90)
        assertThat(template.getExerciseUuids()).containsExactly("bench", "row")
    }

    @Test
    fun `a template without exercises can't be started and has no rest time`() {
        val empty = routine()

        assertThat(empty.canBePerformed()).isFalse()
        assertThat(empty.getRestTimeSeconds()).isEqualTo(-1)
    }

    @Test
    fun `saving a finished workout as a template makes what was done the targets`() {
        val set = SetDto(reps = 10, weight = 50f, completedDate = 1L)
        val template = routine(ExerciseGroupDto(exercises = mutableListOf(RoutineExerciseDto("a", bench, mutableListOf(set)))))

        template.convertPerformedStats()

        assertThat(set.getRequiredReps()).isEqualTo(10)
        assertThat(set.getReps()).isEqualTo(-1)
        assertThat(set.weight).isNull()
    }

    @Test
    fun `updating replaces every copy of the exercise`() {
        val template = routine(
            ExerciseGroupDto(exercises = mutableListOf(RoutineExerciseDto("a", bench))),
            ExerciseGroupDto(exercises = mutableListOf(RoutineExerciseDto("b", bench))),
        )

        assertThat(template.updateExercise(ExerciseDto(uuid = "bench", name = "Barbell bench press"))).isTrue()
        assertThat(template.exerciseGroups.map { it.exercises[0].exercise?.name }).containsExactly("Barbell bench press", "Barbell bench press")
    }
}
