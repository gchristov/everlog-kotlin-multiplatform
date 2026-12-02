package com.everlog.android.template.data.session

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.kotlin.Load
import com.everlog.android.exercise.data.model.library.LibraryExercise
import com.everlog.android.exercise.testfixtures.FakeExerciseRepository
import com.everlog.android.template.data.Routine
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.session.RealLoadTemplateUseCase
import com.everlog.android.template.data.session.TemplateNotFoundException
import com.everlog.android.template.data.session.templateOf
import com.everlog.android.template.testfixtures.FakeRoutineRepository
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Test

class LoadTemplateUseCaseTest {

    private val error = IllegalStateException("offline")
    private val routine = RoutineDto(
        uuid = "push",
        name = "Push",
        exerciseGroups = mutableListOf(
            ExerciseGroupDto(uuid = "g1", type = "SINGLE", exercises = mutableListOf(item("bench", "Bench press (old name)"))),
            ExerciseGroupDto(uuid = "g2", type = "SINGLE", exercises = mutableListOf(item("mine", "My curl (old name)"))),
            ExerciseGroupDto(uuid = "g3", type = "SINGLE", exercises = mutableListOf(item("deleted", "Deleted exercise"))),
        ),
    )
    private val library = listOf(LibraryExercise(uuid = "bench", name = "Barbell Bench Press"))
    private val own = listOf(LibraryExercise(uuid = "mine", name = "My curl"))

    @Test
    fun `exercises show as the library and the user's own exercises have them now, others as recorded`() {
        val template = templateOf(Load.Ready(routine), Load.Ready(library), Load.Ready(own))

        assertThat(names(template)).containsExactly("Barbell Bench Press", "My curl", "Deleted exercise").inOrder()
        assertThat((template as Load.Ready).value.exerciseGroups[0].exercises.single().sets.single().getRequiredReps()).isEqualTo(10)
    }

    @Test
    fun `the cached routine isn't changed`() {
        templateOf(Load.Ready(routine), Load.Ready(library), Load.Ready(own))

        assertThat(routine.exerciseGroups[0].exercises.single().exercise?.name).isEqualTo("Bench press (old name)")
    }

    @Test
    fun `exercises that can't be read leave the names as recorded`() {
        val template = templateOf(Load.Ready(routine), Load.Unavailable(error), Load.Unavailable(error))

        assertThat(names(template)).containsExactly("Bench press (old name)", "My curl (old name)", "Deleted exercise").inOrder()
    }

    @Test
    fun `it waits for the routine and the exercises`() {
        assertThat(templateOf(Load.Loading, Load.Ready(library), Load.Ready(own))).isEqualTo(Load.Loading)
        assertThat(templateOf(Load.Ready(routine), Load.Loading, Load.Ready(own))).isEqualTo(Load.Loading)
        assertThat(templateOf(Load.Ready(routine), Load.Ready(library), Load.Loading)).isEqualTo(Load.Loading)
    }

    @Test
    fun `a routine that can't be read, or doesn't exist, is unavailable`() {
        assertThat(templateOf(Load.Unavailable(error), Load.Ready(library), Load.Ready(own))).isEqualTo(Load.Unavailable(error))
        val missing = templateOf(Load.Ready(null), Load.Ready(library), Load.Ready(own))
        assertThat((missing as Load.Unavailable).error).isInstanceOf(TemplateNotFoundException::class.java)
    }

    @Test
    fun `the use case joins the repositories' routine and exercises`() = runBlocking<Unit> {
        val useCase = RealLoadTemplateUseCase(
            Dispatchers.Unconfined,
            FakeRoutineRepository(routine = flowOf(Load.Ready(routine))),
            FakeExerciseRepository(),
        )

        assertThat(blockNames(useCase("push", WorkoutBuilderIds()).first())).containsExactly("Bench press (old name)", "My curl (old name)", "Deleted exercise").inOrder()
    }

    private fun item(uuid: String, name: String) =
        RoutineExerciseDto("$uuid-item", ExerciseDto(uuid = uuid, name = name), mutableListOf(SetDto(requiredReps = 10)))

    private fun blockNames(template: Load<Routine>) =
        (template as Load.Ready).value.blocks.map { it.exercises.single().exercise?.name }

    private fun names(template: Load<RoutineDto>) =
        (template as Load.Ready).value.exerciseGroups.map { it.exercises.single().exercise?.name }
}
