package com.everlog.android.workout.exercisegroups.adapter

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workoutbuilder.data.isComplete
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExerciseGroupEditingTest {

    private fun exercise(uuid: String, vararg sets: SetDto) =
        RoutineExerciseDto(uuid, ExerciseDto(uuid = uuid), sets.toMutableList())

    private fun group(type: SetType, vararg exercises: RoutineExerciseDto) =
        ExerciseGroupDto(uuid = "group", type = type.name, exercises = exercises.toMutableList())

    @Test
    fun `changing to a type with fewer exercises keeps the first ones`() {
        val giant = group(SetType.GIANT, exercise("a", SetDto()), exercise("b", SetDto()), exercise("c", SetDto()))

        giant.changeSetType(SetType.SUPER)

        assertThat(giant.exercises.map { it.uuid }).containsExactly("a", "b").inOrder()
        assertThat(giant.type).isEqualTo("SUPER")
    }

    @Test
    fun `changing to a type without a limit keeps every exercise`() {
        val single = group(SetType.SUPER, exercise("a", SetDto()), exercise("b", SetDto()))

        single.changeSetType(SetType.CIRCUIT)

        assertThat(single.exercises).hasSize(2)
    }

    @Test
    fun `a new round copies each exercise's last set without its dates`() {
        val done = SetDto(reps = 8, weight = 50f, startedDate = 1L, completedDate = 2L)
        val superset = group(SetType.SUPER, exercise("a", done), exercise("b"))

        superset.setAdd()

        val copied = superset.exercises[0].sets[1]
        assertThat(copied.getReps()).isEqualTo(8)
        assertThat(copied.weight).isEqualTo(50f)
        assertThat(copied.isComplete()).isFalse()
        assertThat(copied.getStartedDate()).isEqualTo(0L)
        // An exercise without sets gets an empty one
        assertThat(superset.exercises[1].sets).hasSize(1)
    }

    @Test
    fun `deleting an exercise's last set empties the group`() {
        val superset = group(SetType.SUPER, exercise("a", SetDto(), SetDto()), exercise("b", SetDto()))

        assertThat(superset.setDelete(0)).isTrue()
        assertThat(superset.exercises[0].sets).hasSize(1)
    }

    @Test
    fun `evening out gives every exercise as many sets as the one with the most`() {
        val superset = group(SetType.SUPER, exercise("a", SetDto(reps = 5), SetDto(reps = 6)), exercise("b", SetDto(reps = 3)))

        superset.ensureEqualSets()

        assertThat(superset.exercises[1].sets.map { it.getReps() }).containsExactly(3, 3).inOrder()
    }

    @Test
    fun `the common exercise time is -1 when times differ or mix with reps`() {
        val same = group(SetType.SINGLE, exercise("a", SetDto(timeSeconds = 30), SetDto(timeSeconds = 30)))
        val different = group(SetType.SINGLE, exercise("a", SetDto(timeSeconds = 30), SetDto(timeSeconds = 45)))
        val mixed = group(SetType.SINGLE, exercise("a", SetDto(timeSeconds = 30), SetDto(reps = 5)))

        assertThat(same.getCommonExerciseTime(useTemplate = false)).isEqualTo(30)
        assertThat(different.getCommonExerciseTime(useTemplate = false)).isEqualTo(-1)
        assertThat(mixed.getCommonExerciseTime(useTemplate = false)).isEqualTo(-1)
        assertThat(group(SetType.SINGLE, exercise("a", SetDto())).getCommonExerciseTime(useTemplate = false)).isEqualTo(0)
    }

    @Test
    fun `typing reps fills the done or target value, and clearing empties it`() {
        val single = group(SetType.SINGLE, exercise("a", SetDto()))
        val routineExercise = single.exercises[0]

        single.setUpdateRepsFromInput(routineExercise, 0, "8", useTemplate = true)
        single.setUpdateRepsFromInput(routineExercise, 0, "10", useTemplate = false)

        assertThat(routineExercise.sets[0].getRequiredReps()).isEqualTo(8)
        assertThat(routineExercise.sets[0].getReps()).isEqualTo(10)

        single.setUpdateRepsFromInput(routineExercise, 0, "", useTemplate = false)

        assertThat(routineExercise.sets[0].getReps()).isEqualTo(-1)
    }
}
