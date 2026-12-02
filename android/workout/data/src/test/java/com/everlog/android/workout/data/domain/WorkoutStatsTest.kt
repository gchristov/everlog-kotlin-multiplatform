package com.everlog.android.workout.data.domain

import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workout.testfixtures.read
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WorkoutStatsTest {

    private val plank = ExerciseDto(uuid = "plank", name = "Plank", category = "Core")
    private val squat = ExerciseDto(uuid = "squat", name = "Squat", category = "Legs")
    private val lunge = ExerciseDto(uuid = "lunge", name = "Lunge", category = "Legs")

    @Test
    fun `counts completed sets across exercises`() {
        val done = SetDto(reps = 5, completedDate = at(2026, 10, 1))
        val alsoDone = SetDto(reps = 5, completedDate = at(2026, 10, 1))
        // Filled in but not ticked off
        val notDone = SetDto(reps = 5)
        val ongoing = workout(at(2026, 10, 1), plank to listOf(done, notDone), squat to listOf(alsoDone)).read()

        assertThat(ongoing.getCompletedSetsCount()).isEqualTo(2)
    }

    @Test
    fun `counts each exercise's set in a completed super set`() {
        val superSet = ExerciseGroupDto(exercises = mutableListOf(
            RoutineExerciseDto(plank.uuid, plank, mutableListOf(SetDto(timeSeconds = 60, completedDate = at(2026, 10, 1)))),
            RoutineExerciseDto(squat.uuid, squat, mutableListOf(SetDto(reps = 5, completedDate = at(2026, 10, 1)))),
        ))
        val ongoing = WorkoutDto(routine = RoutineDto(exerciseGroups = mutableListOf(superSet))).read()

        assertThat(ongoing.getCompletedSetsCount()).isEqualTo(2)
    }

    @Test
    fun `counts no completed sets in a workout that's just started`() {
        val ongoing = workout(at(2026, 10, 1), plank to listOf(SetDto(requiredTimeSeconds = 60))).read()

        assertThat(ongoing.getCompletedSetsCount()).isEqualTo(0)
    }

    @Test
    fun `has exercises once it has a group`() {
        assertThat(workout(at(2026, 10, 1)).read().hasExercises()).isFalse()
        assertThat(workout(at(2026, 10, 1), plank to listOf(SetDto())).read().hasExercises()).isTrue()
    }

    @Test
    fun `has weight when a set with a weight was done`() {
        assertThat(workout(at(2026, 10, 1), plank to listOf(SetDto(timeSeconds = 60))).read().hasWeight()).isFalse()
        // Older app versions saved a missing weight as -1
        assertThat(workout(at(2026, 10, 1), squat to listOf(SetDto(reps = 5, weight = -1f))).read().hasWeight()).isFalse()
        assertThat(workout(at(2026, 10, 1), squat to listOf(loggedSet(5, 100f))).read().hasWeight()).isTrue()
    }

    @Test
    fun `counts each exercise towards its category`() {
        val workout = workout(at(2026, 10, 1), squat to listOf(SetDto()), lunge to listOf(SetDto()), plank to listOf(SetDto())).read()

        assertThat(workout.getCategoryCounts()).containsExactly("Legs", 2, "Core", 1)
    }

    @Test
    fun `finds every entry of an exercise, or none`() {
        val workout = workout(at(2026, 10, 1), squat to listOf(loggedSet(5, 100f)), plank to listOf(SetDto()), squat to listOf(loggedSet(3, 110f))).read()

        assertThat(workout.findExercise(squat.toExercise())!!.map { it.sets.single().weightKg }).containsExactly(100f, 110f).inOrder()
        assertThat(workout.findExercise(lunge.toExercise())).isNull()
    }

    @Test
    fun `lists each exercise once`() {
        val workout = workout(at(2026, 10, 1), squat to listOf(SetDto()), plank to listOf(SetDto()), squat to listOf(SetDto())).read()

        assertThat(workout.getExerciseUuids()).containsExactly("squat", "plank")
    }

    @Test
    fun `its day is the day of the month it was finished on`() {
        assertThat(workout(at(2026, 10, 14)).read().getDay()).isEqualTo(14)
    }
}
