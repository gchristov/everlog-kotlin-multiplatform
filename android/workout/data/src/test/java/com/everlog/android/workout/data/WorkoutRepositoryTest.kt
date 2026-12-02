package com.everlog.android.workout.data

import com.everlog.android.workout.testfixtures.read
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workout.testfixtures.workout
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WorkoutRepositoryTest {

    private val bench = ExerciseDto(uuid = "bench")
    private val row = ExerciseDto(uuid = "row")

    @Test
    fun `an exercise was last done in its newest workout, whatever the order`() {
        val older = workout(0L, bench to listOf(loggedSet(5, 100f)), row to listOf(loggedSet(8, 60f))).apply { createdDate = 100L }
        val newer = workout(0L, bench to listOf(loggedSet(5, 100f))).apply { createdDate = 200L }

        assertThat(exerciseLastDone(listOf(older, newer).map { it.read() })).containsExactly("bench", 200L, "row", 100L)
        assertThat(exerciseLastDone(listOf(newer, older).map { it.read() })).containsExactly("bench", 200L, "row", 100L)
    }
}
