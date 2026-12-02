package com.everlog.android.workout.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OngoingWorkoutRulesTest {

    private val plank = ExerciseDto(uuid = "plank", name = "Plank")
    private val fly = ExerciseDto(uuid = "fly", name = "Fly")
    private val raise = ExerciseDto(uuid = "raise", name = "Lateral raise")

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
    fun `the next set for the notification skips removed sets`() {
        val workout = WorkoutDto(routine = RoutineDto(exerciseGroups = mutableListOf(group("SUPER",
            fly to listOf(SetDto(completedDate = 100, reps = 15), SetDto(reps = 14)),
            raise to listOf(SetDto(reps = 12, removed = true), SetDto(reps = 10))))))

        val next = workout.getNextIncompleteState()!!

        assertThat(next.setIndex to next.exerciseIndex).isEqualTo(1 to 0)
    }

    private fun group(type: String, vararg exercises: Pair<ExerciseDto, List<SetDto>>) = ExerciseGroupDto(
        uuid = "group-$type",
        type = type,
        exercises = exercises.map { (exercise, sets) -> RoutineExerciseDto(exercise.uuid, exercise, sets.toMutableList()) }.toMutableList(),
    )
}
