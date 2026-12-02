package com.everlog.android.plan.data

import android.content.Context
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.session.OngoingPlanRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealOngoingPlanRepository(
    private val context: Context,
    private val planProgress: PlanProgress,
) : OngoingPlanRepository {

    override fun replaceRoutine(routine: RoutineDto) = planProgress.updateRoutineForPlan(context, routine)

    override fun removeRoutine(routine: RoutineDto) = planProgress.deleteRoutineForPlan(context, routine)
}
