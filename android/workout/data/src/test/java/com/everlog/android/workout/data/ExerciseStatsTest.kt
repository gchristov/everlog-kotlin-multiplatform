package com.everlog.android.workout.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.findExercise
import com.everlog.android.workoutbuilder.data.getExerciseUuids
import com.everlog.android.workoutbuilder.data.getExercisesForSetIndex
import com.everlog.android.workoutbuilder.data.getName
import com.everlog.android.workoutbuilder.data.getTotalSetsCount
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.resolveExercises
import com.everlog.android.workoutbuilder.data.updateExercise
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExerciseStatsTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")

    @Test
    fun `total weight is weight times reps, or the weight alone without reps`() {
        val exercise = RoutineExerciseDto("e", bench, mutableListOf(SetDto(reps = 5, weight = 100f), SetDto(weight = 20f), SetDto(reps = 10)))

        assertThat(exercise.getTotalWeight(WeightUnit.KILOGRAM)).isEqualTo(520f)
        assertThat(exercise.getTotalReps()).isEqualTo(15)
    }

    @Test
    fun `the best set is the heaviest, or with most reps, and the first on a tie`() {
        val first = SetDto(reps = 5, weight = 100f)
        val heavierLessReps = SetDto(reps = 3, weight = 110f)
        val sameWeight = SetDto(reps = 8, weight = 100f)
        val exercise = RoutineExerciseDto("e", bench, mutableListOf(first, heavierLessReps, sameWeight))

        assertThat(exercise.getBestSet(compareWeight = true)).isSameInstanceAs(heavierLessReps)
        assertThat(exercise.getBestSet(compareWeight = false)).isSameInstanceAs(sameWeight)
        assertThat(RoutineExerciseDto("e", bench).getBestSet(compareWeight = true)).isEqualTo(SetDto())
    }

    @Test
    fun `a round only counts the exercises with a set at that index`() {
        val group = ExerciseGroupDto(
            type = "SUPER",
            exercises = mutableListOf(
                RoutineExerciseDto("a", bench, mutableListOf(SetDto(), SetDto())),
                RoutineExerciseDto("b", ExerciseDto(uuid = "row"), mutableListOf(SetDto())),
            ),
        )

        assertThat(group.getTotalSetsCount()).isEqualTo(2)
        assertThat(group.getExercisesForSetIndex(1).map { it.uuid }).containsExactly("a")
        assertThat(group.getExerciseUuids()).containsExactly("bench", "row")
    }

    @Test
    fun `finding an exercise checks the group's type when one is given`() {
        val group = ExerciseGroupDto(type = "SINGLE", exercises = mutableListOf(RoutineExerciseDto("a", bench)))

        assertThat(group.findExercise(bench, null)).hasSize(1)
        assertThat(group.findExercise(bench, "single")).hasSize(1)
        assertThat(group.findExercise(bench, "SUPER")).isNull()
        assertThat(group.findExercise(ExerciseDto(uuid = "squat"), null)).isNull()
    }

    @Test
    fun `resolving swaps in the current exercise, and updating replaces the copies`() {
        val renamed = ExerciseDto(uuid = "bench", name = "Barbell bench press")
        val group = ExerciseGroupDto(exercises = mutableListOf(RoutineExerciseDto("a", bench)))

        group.resolveExercises(mapOf("bench" to renamed))
        assertThat(group.exercises[0].getName()).isEqualTo("Barbell bench press")

        assertThat(group.updateExercise(ExerciseDto(uuid = "bench", name = "Bench"))).isTrue()
        assertThat(group.updateExercise(ExerciseDto(uuid = "squat"))).isFalse()
        assertThat(group.exercises[0].getName()).isEqualTo("Bench")
    }
}
