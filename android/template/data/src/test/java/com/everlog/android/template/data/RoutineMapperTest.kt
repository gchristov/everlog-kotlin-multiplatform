package com.everlog.android.template.data

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.session.DefaultTimeSeconds
import com.everlog.android.template.data.session.setExerciseMode
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.SetRef
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.WorkoutSet
import com.everlog.android.workoutbuilder.data.deleteSet
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RoutineMapperTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")
    private val fly = ExerciseDto(uuid = "fly", name = "Fly")
    private val raise = ExerciseDto(uuid = "raise", name = "Lateral raise")

    @Test
    fun `a template's targets become the values the editor shows`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(requiredReps = 10), SetDto(requiredReps = 8), SetDto())))

        val sets = routine.toRoutine(WorkoutBuilderIds()).blocks.single().rounds.map { it.sets.single() }

        assertThat(sets).containsExactly(WorkoutSet(reps = 10), WorkoutSet(reps = 8), WorkoutSet()).inOrder()
    }

    @Test
    fun `a timed target is a time set`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(requiredTimeSeconds = 45))))

        val set = routine.toRoutine(WorkoutBuilderIds()).blocks.single().rounds.single().sets.single()

        assertThat(set).isEqualTo(WorkoutSet(mode = SetMode.Time, timeSeconds = 45))
    }

    @Test
    fun `performed values and weights in a template are ignored`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(requiredReps = 10, reps = 8, weight = 60f, completedDate = 1L))))

        val set = routine.toRoutine(WorkoutBuilderIds()).blocks.single().rounds.single().sets.single()

        assertThat(set).isEqualTo(WorkoutSet(reps = 10))
    }

    @Test
    fun `a set without a target shows the values last done instead`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(reps = 8, weight = 60f), SetDto(timeSeconds = 30))))

        val sets = routine.toRoutine(WorkoutBuilderIds()).blocks.single().rounds.map { it.sets.single() }

        assertThat(sets).containsExactly(WorkoutSet(reps = 8), WorkoutSet(mode = SetMode.Time, timeSeconds = 30)).inOrder()
    }

    @Test
    fun `a template comes back as it was, with its uuids, name, date, exercises and rest`() {
        val routine = routine(group("SUPER",
            fly to listOf(SetDto(requiredReps = 15), SetDto(requiredReps = 12)),
            raise to listOf(SetDto(requiredTimeSeconds = 30), SetDto(requiredTimeSeconds = 40))))

        val saved = routine.toRoutine(WorkoutBuilderIds()).toDto()

        assertThat(saved.asMap()).isEqualTo(routine.asMap())
        assertThat(saved.exerciseGroups.single().exercises.map { it.exercise }).containsExactly(fly, raise).inOrder()
    }

    @Test
    fun `only the set's kind of target is saved, never a weight`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(requiredReps = 10)))).toRoutine(WorkoutBuilderIds())
        val timed = routine.copy(blocks = routine.blocks.setExerciseMode(blockId = 1, exercise = 0, mode = SetMode.Time))

        val set = timed.toDto().exerciseGroups.single().exercises.single().sets.single()

        assertThat(set.asMap()).containsAtLeast("requiredTimeSeconds", DefaultTimeSeconds, "requiredReps", null, "weight", null)
    }

    @Test
    fun `removed sets are left out, and a group left with one exercise is a single`() {
        val routine = routine(group("SUPER",
            fly to listOf(SetDto(requiredReps = 15), SetDto(requiredReps = 12)),
            raise to listOf(SetDto(requiredReps = 10)))).toRoutine(WorkoutBuilderIds())
        val block = routine.blocks.single()
        val (edited, _) = routine.blocks.deleteSet(SetRef(block.id, block.rounds[0].id, 0))!!

        val group = routine.copy(blocks = edited).toDto().exerciseGroups.single()

        assertThat(group.exercises.map { it.exercise }).containsExactly(fly, raise).inOrder()
        assertThat(group.exercises[0].sets.map { it.getRequiredReps() }).containsExactly(12)

        val (onlyFly, _) = edited.deleteSet(SetRef(block.id, block.rounds[0].id, 1))!!
        val single = routine.copy(blocks = onlyFly).toDto().exerciseGroups.single()
        assertThat(single.type).isEqualTo("SINGLE")
        assertThat(single.exercises.map { it.exercise }).containsExactly(fly)
    }

    @Test
    fun `every group gets the template's rest`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(requiredReps = 5))), group("SINGLE", fly to listOf(SetDto(requiredReps = 12))))

        val saved = routine.toRoutine(WorkoutBuilderIds()).copy(restSeconds = 90).toDto()

        assertThat(saved.exerciseGroups.map { it.restTimeSeconds }).containsExactly(90, 90)
    }

    @Test
    fun `the template's rest is its first group's, no rest included, or the default without groups`() {
        val ids = WorkoutBuilderIds()
        assertThat(routine(group("SINGLE", bench to listOf(SetDto()), rest = 45)).toRoutine(ids).restSeconds).isEqualTo(45)
        assertThat(routine(group("SINGLE", bench to listOf(SetDto()), rest = 0)).toRoutine(ids).restSeconds).isEqualTo(0)
        assertThat(routine().toRoutine(ids).restSeconds).isEqualTo(ExerciseGroupDto.DEFAULT_REST_TIME_SECONDS)
    }

    @Test
    fun `mapping leaves the routine it came from as it was`() {
        val routine = routine(group("SINGLE", bench to listOf(SetDto(requiredReps = 5))))

        val saved = routine.toRoutine(WorkoutBuilderIds()).copy(blocks = emptyList()).toDto()

        assertThat(saved.exerciseGroups).isEmpty()
        assertThat(saved.uuid).isEqualTo("routine")
        assertThat(routine.exerciseGroups).hasSize(1)
    }

    private fun group(type: String, vararg exercises: Pair<ExerciseDto, List<SetDto>>, rest: Int = 60) = ExerciseGroupDto(
        uuid = "group",
        type = type,
        exercises = exercises.map { (exercise, sets) -> RoutineExerciseDto("${exercise.uuid}-item", exercise, sets.toMutableList()) }.toMutableList(),
        restTimeSeconds = rest,
    )

    private fun routine(vararg groups: ExerciseGroupDto) =
        RoutineDto(uuid = "routine", name = "Push", exerciseGroups = groups.toMutableList(), createdDate = 1_000L)
}
