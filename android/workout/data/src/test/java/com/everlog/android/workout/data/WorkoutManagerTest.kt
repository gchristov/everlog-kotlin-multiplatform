package com.everlog.android.workout.data

import com.everlog.android.common.test.InMemorySharedPreferences
import com.everlog.android.common.test.install
import com.everlog.android.common.test.uninstall
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.workout.data.model.WorkoutDto
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test

class WorkoutManagerTest {

    @Before
    fun setUp() {
        InMemorySharedPreferences.install()
    }

    @After
    fun tearDown() {
        InMemorySharedPreferences.uninstall()
    }

    @Test
    fun `a resumed workout is the ongoing one`() {
        WorkoutManager().setOngoingWorkout(WorkoutDto(uuid = "ongoing"))

        // Resuming passes a copy of the saved workout
        assertThat(WorkoutManager().isOngoingWorkout(WorkoutDto(uuid = "ongoing"))).isTrue()
    }

    @Test
    fun `a new workout isn't the ongoing one while another is saved`() {
        WorkoutManager().setOngoingWorkout(WorkoutDto(uuid = "ongoing"))

        assertThat(WorkoutManager().isOngoingWorkout(WorkoutDto(uuid = "new"))).isFalse()
    }

    @Test
    fun `a new workout isn't the ongoing one when none is saved`() {
        assertThat(WorkoutManager().isOngoingWorkout(WorkoutDto(uuid = "new"))).isFalse()
    }

    @Test
    fun `a finished or stopped workout isn't the ongoing one`() {
        val workout = WorkoutDto(uuid = "ongoing")
        WorkoutManager().setOngoingWorkout(workout)

        // As done by finishing or stopping the workout
        WorkoutManager().clearOngoingWorkout()

        assertThat(WorkoutManager().isOngoingWorkout(workout)).isFalse()
    }

    @Test
    fun `the saved copy has what was done since the workout started`() {
        // As when Android rebuilds the workout screen from its launch intent after the app was killed
        val launched = WorkoutDto(uuid = "ongoing", routine = RoutineDto())
        val saved = WorkoutDto(uuid = "ongoing", routine = RoutineDto(name = "Push day"))
        WorkoutManager().setOngoingWorkout(saved)

        assertThat(WorkoutManager().savedCopyOf(launched)?.routine?.name).isEqualTo("Push day")
    }

    @Test
    fun `a new workout has no saved copy while another one is saved`() {
        WorkoutManager().setOngoingWorkout(WorkoutDto(uuid = "ongoing"))

        assertThat(WorkoutManager().savedCopyOf(WorkoutDto(uuid = "new"))).isNull()
    }

    @Test
    fun `a workout without a uuid is never the ongoing one`() {
        WorkoutManager().setOngoingWorkout(WorkoutDto())

        assertThat(WorkoutManager().isOngoingWorkout(WorkoutDto())).isFalse()
    }
}
