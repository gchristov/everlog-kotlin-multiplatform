package com.everlog.android.home.data.workouts

import com.everlog.android.workout.testfixtures.read
import com.everlog.android.workout.data.model.WorkoutDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TemplateHistoryTest {

    @Test
    fun `lists each workout's template, oldest first`() {
        val workouts = workoutsFrom("push", "pull", "legs").reversed()

        assertThat(templateHistory(workouts.map { it.read() }).order).containsExactly("push", "pull", "legs").inOrder()
    }

    @Test
    fun `leaves out empty workouts`() {
        val empty = WorkoutDto(uuid = "empty", createdDate = 5 * DayMillis, fromRoutine = false)

        assertThat(templateHistory((workoutsFrom("push") + empty).map { it.read() }).order).containsExactly("push")
    }

    @Test
    fun `knows when each template was last done, and its latest name`() {
        val workouts = workoutsFrom("push", "pull", "push")
        workouts.last().routine!!.name = "Push day"

        val history = templateHistory(workouts.map { it.read() })

        assertThat(history.lastDone).containsExactly("push", 2 * DayMillis, "pull", DayMillis)
        assertThat(history.names["push"]).isEqualTo("Push day")
    }
}
