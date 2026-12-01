package com.everlog.android.plan.data.model

import com.everlog.android.common.data.model.FirestoreDto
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
}
