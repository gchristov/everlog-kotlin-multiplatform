package com.everlog.android.workout.data

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OngoingWorkoutRulesTest {

    private val plank = ExerciseDto(uuid = "plank", name = "Plank")

    @Test
    fun `starting a workout copies template targets`() {
        val set = SetDto(requiredTimeSeconds = 60)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(set))

        ongoing.prefillRequiredMetrics()

        assertThat(set.getTimeSeconds()).isEqualTo(60)
    }
}
