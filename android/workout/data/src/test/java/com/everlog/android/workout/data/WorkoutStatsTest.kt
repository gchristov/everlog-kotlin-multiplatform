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

class WorkoutStatsTest {

    private val plank = ExerciseDto(uuid = "plank", name = "Plank")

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
}
