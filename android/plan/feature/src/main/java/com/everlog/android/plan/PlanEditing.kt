package com.everlog.android.plan

import com.everlog.android.plan.data.canAddWeek
import com.everlog.android.plan.data.isValid
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanWeekDto
import org.apache.commons.lang3.SerializationUtils

// How the create plan and plan details screens change a plan's weeks

internal fun PlanDto.hasWeeksWithWorkouts(): Boolean = weeks.any { it.isValid() }

// A copy of [week] at the end, or null when the plan already has the most weeks it can
internal fun PlanDto.duplicateWeek(week: PlanWeekDto): PlanWeekDto? {
    if (!canAddWeek()) return null
    return SerializationUtils.clone(week).also { weeks.add(it) }
}

internal fun PlanDto.duplicatePreviousWeek(): PlanWeekDto? = duplicateWeek(weeks[weeks.size - 1])

internal fun PlanDto.removeWeek(index: Int) {
    if (index in weeks.indices) {
        weeks.removeAt(index)
    }
}
