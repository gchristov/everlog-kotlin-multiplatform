package com.everlog.android.plan.testfixtures

import android.content.Context
import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanStateDto

// The ongoing plan in memory: set [plan] to start one
class FakePlanProgress(var plan: PlanDto? = null) : PlanProgress {
    private var state: PlanStateDto? = null

    override fun checkCompletedWorkout(workout: WorkoutDto, performingFromPlan: Boolean) = false

    override fun updateRoutineForPlan(context: Context, toSave: RoutineDto) = Unit

    override fun deleteRoutineForPlan(context: Context, toSave: RoutineDto) = Unit

    override fun isOngoing(plan: PlanDto?) = plan != null && plan.uuid == this.plan?.uuid

    override fun hasOngoingPlan() = plan != null

    override fun clearOngoingPlan() {
        plan = null
        state = null
    }

    override fun ongoingPlan() = plan

    override fun ongoingPlanState() = state ?: plan?.let { PlanStateDto() }

    override fun setOngoingPlan(plan: PlanDto?) {
        this.plan = plan
    }

    override fun setOngoingState(state: PlanStateDto) {
        this.state = state
    }
}
