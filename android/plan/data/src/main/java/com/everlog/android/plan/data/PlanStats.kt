package com.everlog.android.plan.data

import com.everlog.android.plan.data.model.PlanDayDto
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanWeekDto

fun PlanDto.getDaysCount(): Int = weeks.size * 7

// How far through the plan, as a percentage of its days done
fun PlanDto.getProgress(): Int = weeks.sumOf { week -> week.getDays().count { it.complete } } * 100 / getDaysCount()

// The days done before the first one that isn't, which is where the plan is up to
fun PlanDto.getDayIndex(): Int {
    var count = 0
    weeks.forEach { week ->
        week.getDays().forEach { day ->
            if (!day.complete) return count
            count++
        }
    }
    return count
}

// The next day to do, or null once the plan is finished
fun PlanDto.getNextDay(): PlanDayDto? {
    val index = getDayIndex()
    return weeks.getOrNull(index / 7)?.getDays()?.getOrNull(index % 7)
}

fun PlanDto.getRoutinesToResolve(): Set<String> = weeks.flatMapTo(HashSet()) { it.getRoutinesToResolve() }

fun PlanDto.isEditable(userId: String?): Boolean = createdByUserId == userId

fun PlanWeekDto.getRoutinesToResolve(): Set<String> = getDays().mapNotNullTo(HashSet()) { it.routineUuid }

fun PlanWeekDto.getTotalWorkouts(): Int = getDays().count { it.getRoutine() != null }

// A week with at least one workout
fun PlanWeekDto.isValid(): Boolean = getTotalWorkouts() > 0

// Neither a workout nor a rest day
fun PlanDayDto.isEmpty(): Boolean = getRoutine() == null && !getRest()
