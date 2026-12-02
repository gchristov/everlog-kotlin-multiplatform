package com.everlog.android.plan.data

import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanWeekDto
import com.everlog.android.template.data.model.RoutineDto

// Shows [routine]'s latest version on the days that have it
fun PlanDto.editRoutine(routine: RoutineDto) {
    weeks.forEach { week -> week.getDays().forEach { it.editRoutine(routine) } }
}

// Empties the days that had [routine]
fun PlanDto.deleteRoutine(routine: RoutineDto) {
    weeks.forEach { week -> week.getDays().forEach { it.deleteRoutine(routine) } }
}

// Fills in each day's template from [routineMap]; a day whose template is gone is cleared
fun PlanDto.resolveRoutines(routineMap: Map<String, RoutineDto>): Boolean {
    weeks.forEach { it.resolveRoutines(routineMap) }
    return true
}

fun PlanWeekDto.resolveRoutines(routineMap: Map<String, RoutineDto>): Boolean {
    getDays().forEach { it.resolveRoutines(routineMap) }
    return true
}

fun PlanDto.canAddWeek(): Boolean = weeks.size < PlanDto.MAX_WEEKS

// An empty week at the end, or null when the plan already has the most weeks it can
fun PlanDto.addNewWeek(): PlanWeekDto? {
    if (!canAddWeek()) return null
    return PlanWeekDto.newWeek().also { weeks.add(it) }
}

// The first [freeDays] days are open to everyone, the rest only to Pro users
fun PlanWeekDto.lockDays(freeDays: Int, userIsPro: Boolean) {
    getDays().forEachIndexed { index, day -> day.proLocked = index >= freeDays && !userIsPro }
}
