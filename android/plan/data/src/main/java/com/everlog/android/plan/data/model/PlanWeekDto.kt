package com.everlog.android.plan.data.model

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.RoutineDto
import java.io.Serializable
import java.util.*
import kotlin.collections.ArrayList

data class PlanWeekDto (

        private var days: ArrayList<PlanDayDto> = ArrayList(),

) : Serializable, FirestoreDto {

    companion object {

        @JvmStatic
        fun newWeek(): PlanWeekDto {
            val week = PlanWeekDto()
            // Add days
            val days = ArrayList<PlanDayDto>()
            for (i in 0..6) {
                days.add(PlanDayDto())
            }
            week.setDays(days)
            return week
        }
    }

    fun setDays(days: ArrayList<PlanDayDto>) {
        this.days = days
    }

    fun getDays(): ArrayList<PlanDayDto> {
        return days
    }

    override fun documentId(): String {
        return UUID.randomUUID().toString()
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        val list: MutableList<Map<String, Any?>> = ArrayList()
        for (day in days) {
            list.add(day.asMap())
        }
        map["days"] = list
        return map
    }

    fun editRoutine(routine: RoutineDto) {
        for (day in days) {
            day.editRoutine(routine)
        }
    }

    fun deleteRoutine(routine: RoutineDto) {
        for (day in days) {
            day.deleteRoutine(routine)
        }
    }

    fun resolveRoutines(routineMap: Map<String, RoutineDto>): Boolean {
        var success = true
        for (day in days) {
            if (!day.resolveRoutines(routineMap)) {
                success = false
            }
        }
        return success
    }

    fun getRoutinesToResolve(): Set<String> {
        val routinesToResolve: MutableSet<String> = HashSet()
        for ((routineUuid) in days) {
            if (routineUuid != null) {
                routinesToResolve.add(routineUuid)
            }
        }
        return routinesToResolve
    }

    fun isValid(): Boolean {
        return getTotalWorkouts() > 0
    }

    fun getTotalWorkouts(): Int {
        var workouts = 0
        for (day in days) {
            if (day.getRoutine() != null) {
                workouts++
            }
        }
        return workouts
    }

    // The first freeDays days are open to everyone, the rest only to Pro users
    fun lockDays(freeDays: Int, userIsPro: Boolean) {
        days.forEachIndexed { index, day -> day.proLocked = index >= freeDays && !userIsPro }
    }
}