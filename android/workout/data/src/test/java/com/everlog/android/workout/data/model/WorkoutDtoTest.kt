package com.everlog.android.workout.data.model

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WorkoutDtoTest {

    private val plank = ExerciseDto(uuid = "plank", name = "Plank")

    // Screens drop a copy equal to the one they show, so an edited set would never reach them
    @Test
    fun `a workout whose set was edited isn't equal to the one before`() {
        val before = workout(at(2026, 11, 4), plank to listOf(loggedSet(reps = 15, weightKg = 10f)))
        val edited = workout(at(2026, 11, 4), plank to listOf(loggedSet(reps = 15, weightKg = 15f)))

        assertThat(edited).isNotEqualTo(before)
    }
}
