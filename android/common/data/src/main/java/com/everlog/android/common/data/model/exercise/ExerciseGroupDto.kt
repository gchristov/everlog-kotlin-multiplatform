package com.everlog.android.common.data.model.exercise

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.SetType
import com.everlog.android.common.firebase.FirestoreFields
import java.io.Serializable
import java.util.*

data class ExerciseGroupDto (

        var uuid: String? = null,
        var type: String? = null,
        var exercises: MutableList<RoutineExerciseDto> = ArrayList(),
        var restTimeSeconds: Int = DEFAULT_REST_TIME_SECONDS

) : Serializable, FirestoreDto {

    companion object {
        const val DEFAULT_REST_TIME_SECONDS = 60

        @JvmStatic
        fun buildDefault(type: SetType): ExerciseGroupDto {
            val group = ExerciseGroupDto()
            group.uuid = UUID.randomUUID().toString()
            group.type = type.name
            return group
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map[FirestoreFields.TYPE] = type
        map["exercises"] = FirestoreDto.asMappedList(exercises)
        map["restTimeSeconds"] = restTimeSeconds
        return map
    }
}
