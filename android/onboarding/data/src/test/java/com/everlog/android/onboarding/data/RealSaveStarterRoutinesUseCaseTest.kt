package com.everlog.android.onboarding.data

import arrow.core.Either
import com.everlog.android.common.test.FakeCoroutineDispatcher
import com.everlog.android.onboarding.data.RealSaveStarterRoutinesUseCase
import com.everlog.android.onboarding.data.SaveStarterRoutinesUseCase
import com.everlog.android.onboarding.data.StarterRoutinesEmptyException
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.toRoutine
import com.everlog.android.template.testfixtures.FakeRoutineRepository
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.io.IOException

class RealSaveStarterRoutinesUseCaseTest {

    private val dtos = listOf(RoutineDto(uuid = "upper", name = "Upper"), RoutineDto(uuid = "lower", name = "Lower"))
    private val routines = dtos.map { it.toRoutine(WorkoutBuilderIds()) }
    private val repository = FakeRoutineRepository()

    @Test
    fun `saves all the routines in one go`() = runTest { useCase ->
        val result = useCase(SaveStarterRoutinesUseCase.Dto(routines))

        assertThat(result).isEqualTo(Either.Right(Unit))
        assertThat(repository.saved).containsExactly(dtos)
    }

    @Test
    fun `fails when the routines don't save`() = runTest { useCase ->
        val error = IOException("Permission denied")
        repository.saveRoutines = Either.Left(error)

        val result = useCase(SaveStarterRoutinesUseCase.Dto(routines))

        assertThat(result).isEqualTo(Either.Left(error))
    }

    @Test
    fun `fails without saving when there are no routines`() = runTest { useCase ->
        val error = useCase(SaveStarterRoutinesUseCase.Dto(emptyList())).leftOrNull()

        assertThat(error).isInstanceOf(StarterRoutinesEmptyException::class.java)
        assertThat(repository.saved).isEmpty()
    }

    private fun runTest(
        testBlock: suspend CoroutineScope.(SaveStarterRoutinesUseCase) -> Unit
    ) = runBlocking {
        testBlock(RealSaveStarterRoutinesUseCase(dispatcher = FakeCoroutineDispatcher, routineRepository = repository))
    }
}
