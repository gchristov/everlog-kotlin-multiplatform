package com.everlog.android.workout.data.domain

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workoutbuilder.data.domain.toGroupExercise
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GroupExerciseTotalsTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")

    @Test
    fun `1RM is estimated from the heaviest set`() {
        val exercise = exercise(loggedSet(8, 60f), loggedSet(5, 70f), loggedSet(8, 65f))

        // 70 / (1.0278 - 0.0278 * 5)
        assertThat(exercise.estimated1RM(WeightUnit.KILOGRAM)).isWithin(0.01f).of(78.76f)
    }

    @Test
    fun `1RM ignores sets with more than 10 reps`() {
        // 80kg x 12 would give a 1RM of 115
        val exercise = exercise(loggedSet(12, 80f), loggedSet(5, 70f))

        assertThat(exercise.estimated1RM(WeightUnit.KILOGRAM)).isWithin(0.01f).of(78.76f)
    }

    @Test
    fun `1RM counts sets with exactly 10 reps`() {
        val exercise = exercise(loggedSet(10, 80f))

        // 80 / (1.0278 - 0.0278 * 10)
        assertThat(exercise.estimated1RM(WeightUnit.KILOGRAM)).isWithin(0.01f).of(106.70f)
    }

    @Test
    fun `1RM is 0 without a set to estimate it from`() {
        val exercise = exercise(loggedSet(30, 20f), SetDto(reps = 5), SetDto(weight = 60f))

        assertThat(exercise.estimated1RM(WeightUnit.KILOGRAM)).isEqualTo(0f)
    }

    @Test
    fun `sets with data are those with reps or a time, not a weight or a target alone`() {
        val exercise = exercise(loggedSet(8, 60f), SetDto(weight = 60f), SetDto(requiredReps = 8), SetDto(timeSeconds = 30))

        assertThat(exercise.getSetsWithData().map { it.reps to it.timeSeconds }).containsExactly(8 to null, null to 30).inOrder()
    }

    private fun exercise(vararg sets: SetDto) = RoutineExerciseDto("entry", bench, sets.toMutableList()).toGroupExercise()
}
