package com.everlog.android.plan.data

import android.content.Context
import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanStateDto

// The plan the user is following and how far into it they are, kept on the device
interface PlanProgress {
    // Marks the plan's next day done, and says whether it did
    fun checkCompletedWorkout(workout: WorkoutDto, performingFromPlan: Boolean): Boolean

    fun updateRoutineForPlan(context: Context, toSave: RoutineDto)

    fun deleteRoutineForPlan(context: Context, toSave: RoutineDto)

    fun isOngoing(plan: PlanDto?): Boolean

    fun hasOngoingPlan(): Boolean

    fun clearOngoingPlan()

    fun ongoingPlan(): PlanDto?

    fun ongoingPlanState(): PlanStateDto?

    fun setOngoingPlan(plan: PlanDto?)

    fun setOngoingState(state: PlanStateDto)
}
