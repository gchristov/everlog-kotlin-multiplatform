package com.everlog.android.workout.details

import com.everlog.android.workout.data.model.WorkoutDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.concurrent.TimeUnit

class WorkoutRatePromptTest {

    private fun workoutLasting(minutes: Long, seconds: Long = 0, uuid: String = "abc"): WorkoutDto {
        val createdDate = 1_000_000L
        return WorkoutDto(uuid = uuid, createdDate = createdDate, completedDate = createdDate + TimeUnit.MINUTES.toMillis(minutes) + TimeUnit.SECONDS.toMillis(seconds))
    }

    private fun promptAfter(workout: WorkoutDto) = WorkoutRatePrompt.forFinished(workout, delayMillis = 1_500)

    @Test
    fun `a 5 minute workout asks`() {
        assertThat(promptAfter(workoutLasting(minutes = 5))).isNotNull()
    }

    @Test
    fun `a long workout asks`() {
        assertThat(promptAfter(workoutLasting(minutes = 75))).isNotNull()
    }

    @Test
    fun `a workout just under 5 minutes doesn't ask`() {
        assertThat(promptAfter(workoutLasting(minutes = 4, seconds = 59))).isNull()
    }

    @Test
    fun `logs the workout source, after the delay`() {
        val prompt = promptAfter(workoutLasting(minutes = 5))!!

        assertThat(prompt.source).isEqualTo("workout_completed")
        assertThat(prompt.delayMillis).isEqualTo(1_500)
    }

    @Test
    fun `identifies the action by workout`() {
        assertThat(promptAfter(workoutLasting(minutes = 5, uuid = "abc"))!!.actionId)
            .isEqualTo(promptAfter(workoutLasting(minutes = 5, uuid = "abc"))!!.actionId)
        assertThat(promptAfter(workoutLasting(minutes = 5, uuid = "abc"))!!.actionId)
            .isNotEqualTo(promptAfter(workoutLasting(minutes = 5, uuid = "def"))!!.actionId)
    }
}
