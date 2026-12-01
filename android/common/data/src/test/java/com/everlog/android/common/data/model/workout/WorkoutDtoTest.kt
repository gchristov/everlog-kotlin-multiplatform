package com.everlog.android.common.data.model.workout

import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.datatest.at
import com.everlog.android.common.datatest.loggedSet
import com.everlog.android.common.datatest.workout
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

    @Test
    fun `starting a workout copies template targets and clears timer countdowns`() {
        val set = SetDto(requiredTimeSeconds = 60, remainingTimeSeconds = 20)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(set))

        ongoing.prefillRequiredMetrics()

        assertThat(set.getTimeSeconds()).isEqualTo(60)
        assertThat(set.remainingTimeSeconds).isNull()
    }

    @Test
    fun `resuming a workout clears timer countdowns`() {
        // Saved while the set's timer was running, e.g. before the app was killed
        val set = SetDto(timeSeconds = 60, remainingTimeSeconds = 20)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(set))

        ongoing.clearRemainingTimes()

        assertThat(set.remainingTimeSeconds).isNull()
        assertThat(set.getTimeSeconds()).isEqualTo(60)
    }

    @Test
    fun `resuming a workout doesn't bring back cleared template targets`() {
        // The user cleared the template's time on this set
        val set = SetDto(requiredTimeSeconds = 60)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(set))

        ongoing.clearRemainingTimes()

        assertThat(set.isTimeEntered()).isFalse()
    }

    @Test
    fun `counts completed sets across exercises`() {
        val squat = ExerciseDto(uuid = "squat", name = "Squat")
        val done = SetDto(reps = 5).apply { updateCompletedDate(at(2026, 10, 1)) }
        val alsoDone = SetDto(reps = 5).apply { updateCompletedDate(at(2026, 10, 1)) }
        // Filled in but not ticked off
        val notDone = SetDto(reps = 5)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(done, notDone), squat to listOf(alsoDone))

        assertThat(ongoing.getCompletedSetsCount()).isEqualTo(2)
    }

    @Test
    fun `counts each exercise's set in a completed super set`() {
        val squat = ExerciseDto(uuid = "squat", name = "Squat")
        val plankSet = SetDto(timeSeconds = 60).apply { updateCompletedDate(at(2026, 10, 1)) }
        val squatSet = SetDto(reps = 5).apply { updateCompletedDate(at(2026, 10, 1)) }
        val superSet = ExerciseGroupDto(exercises = mutableListOf(
                RoutineExerciseDto(plank.uuid, plank, mutableListOf(plankSet)),
                RoutineExerciseDto(squat.uuid, squat, mutableListOf(squatSet))))
        val ongoing = WorkoutDto(routine = RoutineDto(exerciseGroups = mutableListOf(superSet)))

        assertThat(ongoing.getCompletedSetsCount()).isEqualTo(2)
    }

    @Test
    fun `counts no completed sets in a workout that's just started`() {
        val ongoing = workout(at(2026, 10, 1), plank to listOf(SetDto(requiredTimeSeconds = 60)))

        assertThat(ongoing.getCompletedSetsCount()).isEqualTo(0)
    }

    @Test
    fun `a workout with a set not ticked has unticked sets, even if it has values`() {
        val done = SetDto(reps = 5).apply { updateCompletedDate(at(2026, 10, 1)) }
        // Prefilled from the template, but not ticked
        val prefilled = SetDto(reps = 5)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(done, prefilled))

        assertThat(ongoing.hasUntickedSets()).isTrue()
    }

    @Test
    fun `a workout with every set ticked has no unticked sets, even ones without values`() {
        val done = SetDto(reps = 5).apply { updateCompletedDate(at(2026, 10, 1)) }
        // Saved as skipped, but the user ticked it
        val tickedEmpty = SetDto().apply { updateCompletedDate(at(2026, 10, 1)) }
        val ongoing = workout(at(2026, 10, 1), plank to listOf(done, tickedEmpty))

        assertThat(ongoing.hasUntickedSets()).isFalse()
    }

    @Test
    fun `counts unticked sets that would be saved as done`() {
        val done = SetDto(reps = 5).apply { updateCompletedDate(at(2026, 10, 1)) }
        val prefilledReps = SetDto(reps = 5)
        val prefilledTime = SetDto(timeSeconds = 60)
        // Saved as skipped: weight on its own doesn't count, and neither does nothing
        val weightOnly = SetDto(weight = 20f)
        val empty = SetDto()
        val ongoing = workout(at(2026, 10, 1), plank to listOf(done, prefilledReps, prefilledTime, weightOnly, empty))

        assertThat(ongoing.getUntickedSetsWithDataCount()).isEqualTo(2)
    }
}
