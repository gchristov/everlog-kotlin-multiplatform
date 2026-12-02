package com.everlog.android.template.data.model

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.firebase.FirestoreFields
import java.io.Serializable
import java.util.*

data class RoutineDto(

        var uuid: String? = null,
        var name: String? = null,
        var exerciseGroups: MutableList<ExerciseGroupDto> = ArrayList(),
        var createdDate: Long = 0

) : Serializable, FirestoreDto {

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        val list: MutableList<Map<String, Any?>> = ArrayList()
        for (setGroup in exerciseGroups) {
            list.add(setGroup.asMap())
        }
        map["exerciseGroups"] = list
        map[FirestoreFields.NAME] = name
        map[FirestoreFields.CREATED_DATE] = createdDate
        return map
    }

    fun getCreatedDateAsDate(): Date? {
        return Date(createdDate)
    }

    fun setCreatedDateAsDate(createdDate: Date) {
        this.createdDate = createdDate.time
    }
}
