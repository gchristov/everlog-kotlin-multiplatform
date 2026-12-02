package com.everlog.android.workoutbuilder.data

import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SetRulesTest {

    @Test
    fun `a set is rep or time based by what was done or targeted`() {
        assertThat(SetDto(requiredReps = 8).isRepBased()).isTrue()
        assertThat(SetDto(reps = 8).isRepBased()).isTrue()
        assertThat(SetDto(requiredTimeSeconds = 60).isTimeBased()).isTrue()
        assertThat(SetDto(timeSeconds = 60).isTimeBased()).isTrue()
        assertThat(SetDto(weight = 20f).isEmpty()).isTrue()
    }

    @Test
    fun `weight on its own is saved as skipped`() {
        assertThat(SetDto(weight = 20f).isWithoutData()).isTrue()
        assertThat(SetDto(requiredReps = 8).isWithoutData()).isTrue()
        assertThat(SetDto(reps = 8).isWithoutData()).isFalse()
        assertThat(SetDto(timeSeconds = 60).isWithoutData()).isFalse()
    }

    @Test
    fun `a set is complete once it has a completed date`() {
        val set = SetDto(reps = 8)
        assertThat(set.isComplete()).isFalse()

        set.updateCompletedDate(1_000L)

        assertThat(set.isComplete()).isTrue()
    }

    @Test
    fun `clearing what was done keeps the targets`() {
        val set = SetDto(requiredReps = 8, reps = 10, weight = 50f, startedDate = 1L, completedDate = 2L)

        set.clearPerformedStats()

        assertThat(set.getRequiredReps()).isEqualTo(8)
        assertThat(set.isRepsEntered()).isFalse()
        assertThat(set.weight).isNull()
        assertThat(set.isComplete()).isFalse()
        assertThat(set.getStartedDate()).isEqualTo(0L)
    }

    @Test
    fun `converting makes what was done the new targets`() {
        val reps = SetDto(requiredReps = 8, reps = 10, weight = 50f, completedDate = 2L)
        val timed = SetDto(timeSeconds = 45)

        reps.convertPerformedStats()
        timed.convertPerformedStats()

        assertThat(reps.getRequiredReps()).isEqualTo(10)
        assertThat(reps.isRepsEntered()).isFalse()
        assertThat(reps.weight).isNull()
        assertThat(timed.getRequiredTimeSeconds()).isEqualTo(45)
        assertThat(timed.isTimeEntered()).isFalse()
    }
}
