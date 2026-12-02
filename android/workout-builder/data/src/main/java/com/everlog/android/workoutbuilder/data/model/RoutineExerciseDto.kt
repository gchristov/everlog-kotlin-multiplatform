package com.everlog.android.workoutbuilder.data.model

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.firebase.FirestoreFields
import java.io.Serializable
import java.util.*

data class RoutineExerciseDto(

        var uuid: String? = null,
        var exercise: ExerciseDto? = null,
        var sets: MutableList<SetDto> = ArrayList()

) : Serializable, FirestoreDto {

    companion object {

        @JvmStatic
        fun buildRoutineExercise(exercise: ExerciseDto): RoutineExerciseDto {
            val routineExercise = RoutineExerciseDto(UUID.randomUUID().toString(), exercise)
            // Add default sets to exercise
            val setCount = 1
            for (j in 0 until setCount) {
                routineExercise.sets.add(SetDto())
            }
            return routineExercise
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map["exercise"] = exercise?.asMap()
        map["sets"] = FirestoreDto.asMappedList(sets)
        return map
    }
}
