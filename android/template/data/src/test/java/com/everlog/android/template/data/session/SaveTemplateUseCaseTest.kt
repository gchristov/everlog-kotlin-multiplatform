package com.everlog.android.template.data.session

import arrow.core.Either
import com.everlog.android.template.data.Routine
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.session.OngoingPlanRepository
import com.everlog.android.template.data.session.RealSaveTemplateUseCase
import com.everlog.android.template.testfixtures.FakeRoutineRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Test

class SaveTemplateUseCaseTest {

    private val routine = Routine(uuid = "push", name = "Push", createdDate = 0, restSeconds = 60, blocks = emptyList())
    private val plan = FakeOngoingPlan()

    @Test
    fun `saves the routine and puts it in the ongoing plan`() = runBlocking<Unit> {
        val routines = FakeRoutineRepository()

        val result = RealSaveTemplateUseCase(Dispatchers.Unconfined, routines, plan)(routine)

        assertThat(result.isRight()).isTrue()
        assertThat(routines.saved).containsExactly(listOf(RoutineDto(uuid = "push", name = "Push")))
        assertThat(plan.replaced).containsExactly(RoutineDto(uuid = "push", name = "Push"))
    }

    @Test
    fun `a failed save leaves the plan as it was`() = runBlocking<Unit> {
        val error = IllegalStateException("No user")
        val routines = FakeRoutineRepository(saveRoutines = Either.Left(error))

        val result = RealSaveTemplateUseCase(Dispatchers.Unconfined, routines, plan)(routine)

        assertThat(result).isEqualTo(Either.Left(error))
        assertThat(plan.replaced).isEmpty()
    }

    private class FakeOngoingPlan : OngoingPlanRepository {
        val replaced = mutableListOf<RoutineDto>()

        override fun replaceRoutine(routine: RoutineDto) {
            replaced += routine
        }

        override fun removeRoutine(routine: RoutineDto) = Unit
    }
}
