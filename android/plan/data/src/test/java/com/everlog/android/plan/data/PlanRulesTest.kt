package com.everlog.android.plan.data

import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.template.data.model.RoutineDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlanRulesTest {

    private val push = RoutineDto(uuid = "push", name = "Push")
    private val pull = RoutineDto(uuid = "pull", name = "Pull")

    private fun twoWeeks() = PlanDto.newPlan("user").apply { addNewWeek() }

    @Test
    fun `the next day is the first one not done, across weeks`() {
        val plan = twoWeeks()
        plan.weeks[0].getDays().forEach { it.complete = true }

        assertThat(plan.getDayIndex()).isEqualTo(7)
        assertThat(plan.getNextDay()).isSameInstanceAs(plan.weeks[1].getDays()[0])
        assertThat(plan.getProgress()).isEqualTo(50)
    }

    @Test
    fun `a finished plan has no next day`() {
        val plan = twoWeeks()
        plan.weeks.forEach { week -> week.getDays().forEach { it.complete = true } }

        assertThat(plan.getNextDay()).isNull()
        assertThat(plan.getProgress()).isEqualTo(100)
    }

    @Test
    fun `a plan stops adding weeks at its maximum`() {
        val plan = PlanDto.newPlan("user")
        repeat(PlanDto.MAX_WEEKS) { plan.addNewWeek() }

        assertThat(plan.weeks).hasSize(PlanDto.MAX_WEEKS)
        assertThat(plan.addNewWeek()).isNull()
    }

    @Test
    fun `templates are resolved, edited and deleted on every day that has them`() {
        val plan = twoWeeks()
        plan.weeks[0].getDays()[0].setRoutine(push)
        plan.weeks[1].getDays()[2].setRoutine(pull)
        plan.weeks[1].getDays()[2].complete = true

        assertThat(plan.getRoutinesToResolve()).containsExactly("push", "pull")
        assertThat(plan.weeks[0].isValid()).isTrue()

        val renamed = pull.copy(name = "Pull day")
        plan.editRoutine(renamed)
        // Editing keeps a done day done
        assertThat(plan.weeks[1].getDays()[2].getRoutine()?.name).isEqualTo("Pull day")
        assertThat(plan.weeks[1].getDays()[2].complete).isTrue()

        plan.deleteRoutine(push)
        assertThat(plan.weeks[0].getDays()[0].isEmpty()).isTrue()
        assertThat(plan.weeks[0].isValid()).isFalse()
    }

    @Test
    fun `a day whose template is gone is cleared when resolving`() {
        val plan = twoWeeks()
        plan.weeks[0].getDays()[0].routineUuid = "deleted"

        plan.resolveRoutines(mapOf("push" to push))

        assertThat(plan.weeks[0].getDays()[0].routineUuid).isNull()
        assertThat(plan.isEditable("user")).isTrue()
        assertThat(plan.isEditable("someone else")).isFalse()
    }
}
