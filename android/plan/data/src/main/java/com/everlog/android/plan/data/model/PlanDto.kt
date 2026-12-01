package com.everlog.android.plan.data.model

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.plan.data.addNewWeek
import java.io.Serializable
import java.util.*
import kotlin.collections.ArrayList

data class PlanDto (

        var uuid: String? = null,
        var name: String? = null,
        var createdDate: Long = 0,
        var imageUrl: String? = null,
        var createdByUserId: String? = null,
        var privateToUser: Boolean = false,
        var weeks: ArrayList<PlanWeekDto> = ArrayList()

) : Serializable, FirestoreDto {

    companion object {

        const val MAX_WEEKS = 20

        fun newPlan(userId: String?): PlanDto {
            val plan = PlanDto()
            plan.setCreatedDateAsDate(Date())
            plan.uuid = UUID.randomUUID().toString()
            plan.createdByUserId = userId
            plan.privateToUser = true
            plan.addNewWeek()
            return plan
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map["imageUrl"] = imageUrl
        map[FirestoreFields.CREATED_BY_USER_ID] = createdByUserId
        map["privateToUser"] = privateToUser
        val list: MutableList<Map<String, Any?>> = ArrayList()
        for (week in weeks) {
            list.add(week.asMap())
        }
        map["weeks"] = list
        map[FirestoreFields.NAME] = name
        map[FirestoreFields.CREATED_DATE] = createdDate
        return map
    }

    private fun setCreatedDateAsDate(date: Date) {
        createdDate = date.time
    }
}