package com.everlog.android.plan.data

import com.everlog.android.common.test.FakeAnalytics
import com.everlog.android.plan.testfixtures.FakePlanProgress
import com.everlog.android.workout.data.model.WorkoutDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlanWorkoutFinishedHookTest {

    private val analytics = FakeAnalytics()

    private fun progress(checksDayOff: Boolean) = object : PlanProgress by FakePlanProgress() {
        val checked = mutableListOf<Boolean>()

        override fun checkCompletedWorkout(workout: WorkoutDto, performingFromPlan: Boolean): Boolean {
            checked += performingFromPlan
            return checksDayOff
        }
    }

    @Test
    fun `a plan day checked off is logged`() {
        val progress = progress(checksDayOff = true)

        PlanWorkoutFinishedHook(progress, analytics).onWorkoutFinished(WorkoutDto(), fromPlan = true, now = 0)

        assertThat(progress.checked).containsExactly(true)
        assertThat(analytics.logged()).containsExactly("plan_day_complete")
    }

    @Test
    fun `a workout that isn't the plan's next day logs nothing`() {
        val progress = progress(checksDayOff = false)

        PlanWorkoutFinishedHook(progress, analytics).onWorkoutFinished(WorkoutDto(), fromPlan = false, now = 0)

        assertThat(progress.checked).containsExactly(false)
        assertThat(analytics.logged()).isEmpty()
    }
}
